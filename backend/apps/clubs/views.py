import secrets
from datetime import timedelta
from django.db import models, transaction
from django.db.models import Q
from django.shortcuts import get_object_or_404
from django.utils import timezone
from django.utils.html import escape
from django.contrib.auth.models import User
from rest_framework import views, generics, permissions, status
from rest_framework.response import Response
from .models import Club, ClubMember, RidingEvent, EventRsvp, ClubPolicy, ClubInvitation
from .serializers import ClubSerializer, RidingEventSerializer, ClubMemberSerializer


def _check_club_creation_eligibility(user):
    """
    Returns (eligible: bool, completed_rides: int, public_ride_posts: int).
    Eligibility requires: ≥5 completed rides AND ≥1 public ride post,
    unless BETA_ALLOW_ALL_CLUB_CREATION feature flag is True.
    """
    from django.conf import settings
    from apps.rides.models import Ride, RideStatus

    completed_rides = Ride.objects.filter(rider=user, status=RideStatus.COMPLETED).count()
    try:
        from apps.community.models import Post
        public_posts = Post.objects.filter(
            author=user,
            post_type='RIDE',
            ride__is_private=False
        ).count()
    except Exception:
        public_posts = 0

    original_eligible = completed_rides >= 5 and public_posts >= 1

    if getattr(settings, 'BETA_ALLOW_ALL_CLUB_CREATION', False):
        return True, completed_rides, public_posts

    return original_eligible, completed_rides, public_posts


class ClubEligibilityView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def get(self, request):
        eligible, completed_rides, public_posts = _check_club_creation_eligibility(request.user)
        return Response({
            'eligible': eligible,
            'completed_rides': completed_rides,
            'public_posts': public_posts,
            'needs_rides': max(0, 5 - completed_rides),
            'needs_posts': max(0, 1 - public_posts),
            'requirements': {
                'min_completed_rides': 5,
                'min_public_ride_posts': 1,
            }
        }, status=status.HTTP_200_OK)


class ClubListView(generics.ListCreateAPIView):
    serializer_class = ClubSerializer
    permission_classes = [permissions.IsAuthenticatedOrReadOnly]

    def get_queryset(self):
        city = self.request.query_params.get('city')
        qs = Club.objects.all().prefetch_related('members', 'events')
        if city:
            qs = qs.filter(city__icontains=city)
        return qs

    def perform_create(self, serializer):
        eligible, completed_rides, public_posts = _check_club_creation_eligibility(self.request.user)
        if not eligible:
            from rest_framework.exceptions import PermissionDenied
            msg = []
            if completed_rides < 5:
                msg.append(f"You need {5 - completed_rides} more completed ride(s) (have {completed_rides}, need 5).")
            if public_posts < 1:
                msg.append("You need at least 1 public ride post in the community.")
            raise PermissionDenied(" ".join(msg))
        club = serializer.save(created_by=self.request.user)
        # Creator is automatically a LEADER member
        ClubMember.objects.create(club=club, user=self.request.user, role='LEADER')

class ClubDetailView(views.APIView):
    permission_classes = [permissions.IsAuthenticatedOrReadOnly]

    def get(self, request, pk):
        club = get_object_or_404(Club.objects.prefetch_related('members', 'events'), id=pk)
        serializer = ClubSerializer(club, context={'request': request})
        return Response(serializer.data, status=status.HTTP_200_OK)

    def patch(self, request, pk):
        if not request.user.is_authenticated:
            return Response({'error': 'Authentication required'}, status=status.HTTP_401_UNAUTHORIZED)
        with transaction.atomic():
            club = get_object_or_404(Club.objects.select_for_update(), id=pk)
            actor_membership = ClubMember.objects.filter(club=club, user=request.user).first()
            if not actor_membership or actor_membership.role not in ['LEADER', 'CO_LEADER']:
                return Response({'error': 'Only leaders or co-leaders can update club details.'}, status=status.HTTP_403_FORBIDDEN)

            serializer = ClubSerializer(club, data=request.data, partial=True, context={'request': request})
            if serializer.is_valid():
                serializer.save()
                return Response(serializer.data, status=status.HTTP_200_OK)
            return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)

    def delete(self, request, pk):
        if not request.user.is_authenticated:
            return Response({'error': 'Authentication required'}, status=status.HTTP_401_UNAUTHORIZED)
        with transaction.atomic():
            club = get_object_or_404(Club.objects.select_for_update(), id=pk)
            actor_membership = ClubMember.objects.filter(club=club, user=request.user).first()
            if not actor_membership or actor_membership.role != 'LEADER':
                return Response({'error': 'Only the club leader can delete the club.'}, status=status.HTTP_403_FORBIDDEN)

            if club.members.count() > 1:
                return Response({'error': 'Clubs can only be deleted when the leader is the sole remaining member.'}, status=status.HTTP_400_BAD_REQUEST)

            club.delete()
            return Response({'message': 'Club deleted successfully.'}, status=status.HTTP_200_OK)


class ClubMemberListDetailView(views.APIView):
    permission_classes = [permissions.IsAuthenticatedOrReadOnly]

    def get(self, request, club_id):
        club = get_object_or_404(Club, id=club_id)
        if club.policy == ClubPolicy.INVITE_ONLY:
            if not request.user.is_authenticated or not ClubMember.objects.filter(club=club, user=request.user).exists():
                return Response({'error': 'You must be a member of this private club to view the member list.'}, status=status.HTTP_403_FORBIDDEN)

        members = club.members.all().select_related('user', 'user__rider_profile').order_by('joined_at')
        serializer = ClubMemberSerializer(members, many=True, context={'request': request})
        return Response(serializer.data, status=status.HTTP_200_OK)


class ClubMemberManageView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def patch(self, request, club_id, user_id):
        with transaction.atomic():
            club = get_object_or_404(Club.objects.select_for_update(), id=club_id)
            actor_membership = ClubMember.objects.filter(club=club, user=request.user).first()
            if not actor_membership or actor_membership.role not in ['LEADER', 'CO_LEADER']:
                return Response({'error': 'Only leaders or co-leaders can manage member roles.'}, status=status.HTTP_403_FORBIDDEN)

            target_user = get_object_or_404(User, id=user_id)
            if target_user.id == request.user.id:
                return Response({'error': 'You cannot change your own role through this endpoint.'}, status=status.HTTP_400_BAD_REQUEST)

            target_membership = ClubMember.objects.filter(club=club, user=target_user).first()
            if not target_membership:
                return Response({'error': 'Target user is not a member of this club.'}, status=status.HTTP_404_NOT_FOUND)

            if target_membership.role == 'LEADER':
                return Response({'error': "The Leader's role cannot be modified through this endpoint. Use leadership transfer instead."}, status=status.HTTP_400_BAD_REQUEST)

            new_role = request.data.get('role', '').upper()
            if new_role not in ['CO_LEADER', 'MEMBER']:
                return Response({'error': 'Invalid role specified. Must be CO_LEADER or MEMBER.'}, status=status.HTTP_400_BAD_REQUEST)

            # Permission Matrix:
            # - Promote Member to Co-leader: LEADER and CO_LEADER allowed
            # - Demote Co-leader to Member: LEADER allowed ONLY
            if new_role == 'MEMBER' and target_membership.role == 'CO_LEADER':
                if actor_membership.role != 'LEADER':
                    return Response({'error': 'Co-leaders cannot demote other co-leaders.'}, status=status.HTTP_403_FORBIDDEN)

            target_membership.role = new_role
            target_membership.save()

            serializer = ClubMemberSerializer(target_membership, context={'request': request})
            return Response(serializer.data, status=status.HTTP_200_OK)

    def delete(self, request, club_id, user_id):
        with transaction.atomic():
            club = get_object_or_404(Club.objects.select_for_update(), id=club_id)
            target_user = get_object_or_404(User, id=user_id)
            target_membership = ClubMember.objects.filter(club=club, user=target_user).first()

            if not target_membership:
                return Response({'error': 'Target user is not a member of this club.'}, status=status.HTTP_404_NOT_FOUND)

            if target_membership.role == 'LEADER':
                return Response({'error': 'The Leader cannot be removed or leave without transferring leadership.'}, status=status.HTTP_400_BAD_REQUEST)

            # Self removal (User leaving the club)
            if request.user.id == target_user.id:
                target_membership.delete()
                return Response({'message': 'You have left the club.'}, status=status.HTTP_200_OK)

            # Removing another member
            actor_membership = ClubMember.objects.filter(club=club, user=request.user).first()
            if not actor_membership or actor_membership.role not in ['LEADER', 'CO_LEADER']:
                return Response({'error': 'Only leaders or co-leaders can remove members.'}, status=status.HTTP_403_FORBIDDEN)

            target_membership.delete()
            return Response({'message': 'Member removed from club successfully.'}, status=status.HTTP_200_OK)


class ClubLeadershipTransferView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, club_id):
        with transaction.atomic():
            club = get_object_or_404(Club.objects.select_for_update(), id=club_id)
            actor_membership = ClubMember.objects.filter(club=club, user=request.user).first()

            if not actor_membership or actor_membership.role != 'LEADER':
                return Response({'error': 'Only the current Leader can transfer leadership.'}, status=status.HTTP_403_FORBIDDEN)

            target_user_id = request.data.get('target_user_id')
            if not target_user_id:
                return Response({'error': 'target_user_id is required.'}, status=status.HTTP_400_BAD_REQUEST)

            target_user = get_object_or_404(User, id=target_user_id)
            if target_user.id == request.user.id:
                return Response({'error': 'You are already the Leader of this club.'}, status=status.HTTP_400_BAD_REQUEST)

            target_membership = ClubMember.objects.filter(club=club, user=target_user).first()
            if not target_membership:
                return Response({'error': 'Target user is not a member of this club.'}, status=status.HTTP_404_NOT_FOUND)

            # Transfer leadership
            actor_membership.role = 'CO_LEADER'
            actor_membership.save()

            target_membership.role = 'LEADER'
            target_membership.save()

            return Response({
                'message': f'Leadership successfully transferred to {target_user.username}.',
                'new_leader_id': target_user.id,
                'my_role': 'CO_LEADER'
            }, status=status.HTTP_200_OK)

class ClubJoinToggleView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, club_id):
        club = get_object_or_404(Club, id=club_id)
        membership = ClubMember.objects.filter(club=club, user=request.user).first()
        if membership:
            if membership.role == 'LEADER' and club.members.count() > 1:
                return Response({'error': 'Leaders must transfer leadership before leaving a club with active members.'}, status=status.HTTP_400_BAD_REQUEST)
            membership.delete()
            is_member = False
        else:
            if club.policy == ClubPolicy.INVITE_ONLY:
                return Response(
                    {'error': 'This club is invite-only. You need an invitation link to join.'},
                    status=status.HTTP_403_FORBIDDEN
                )
            ClubMember.objects.create(club=club, user=request.user, role='MEMBER')
            is_member = True

        return Response({
            'club_id': str(club.id),
            'is_member': is_member,
            'members_count': club.members.count()
        }, status=status.HTTP_200_OK)


class ClubInviteCreateView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, club_id):
        with transaction.atomic():
            club = get_object_or_404(Club.objects.select_for_update(), id=club_id)
            is_authorized = ClubMember.objects.filter(club=club, user=request.user, role__in=['LEADER', 'CO_LEADER']).exists()
            if not is_authorized:
                return Response({'error': 'Only active leaders or co-leaders can create invitation links.'}, status=status.HTTP_403_FORBIDDEN)

            # Generate a new cryptographically secure invitation token
            raw_token = secrets.token_urlsafe(32)
            token_hash = ClubInvitation.hash_token(raw_token)
            expires_at = timezone.now() + timedelta(days=7)

            # Revoke any prior active invites for this club to maintain single active link
            ClubInvitation.objects.filter(club=club, revoked_at__isnull=True).update(revoked_at=timezone.now())

            # Store ONLY token_hash in database, returning raw_token only once upon creation
            ClubInvitation.objects.create(
                club=club,
                token_hash=token_hash,
                created_by=request.user,
                expires_at=expires_at
            )

            invite_url = f"https://api.ryda.bhushanparab.com/api/v1/clubs/invite/{raw_token}/"
            return Response({
                'club_id': str(club.id),
                'token': raw_token,
                'invite_url': invite_url,
                'expires_at': expires_at.isoformat()
            }, status=status.HTTP_201_CREATED)


class ClubInviteValidateView(views.APIView):
    permission_classes = [permissions.IsAuthenticatedOrReadOnly]

    def get(self, request, token):
        token_hash = ClubInvitation.hash_token(token)
        inv = ClubInvitation.objects.filter(token_hash=token_hash).select_related('club', 'created_by').first()
        is_html = 'text/html' in request.META.get('HTTP_ACCEPT', '')

        if not inv or not inv.is_valid():
            if is_html:
                from django.http import HttpResponse
                html = """<!DOCTYPE html>
<html>
<head><title>Invalid Invitation - RYDA</title><meta name="viewport" content="width=device-width, initial-scale=1"></head>
<body style="font-family:-apple-system,BlinkMacSystemFont,sans-serif;background:#0d0d0d;color:#fff;text-align:center;padding:40px 20px;">
  <div style="max-width:400px;margin:0 auto;background:#1a1a1a;padding:30px;border-radius:16px;border:1px solid #333;">
    <h1 style="color:#e53935;font-size:20px;">Invitation Expired or Invalid</h1>
    <p style="color:#aaa;font-size:14px;line-height:1.5;">This chapter invitation link is invalid, expired, or has been revoked.</p>
  </div>
</body>
</html>"""
                return HttpResponse(html, status=400, content_type="text/html; charset=utf-8")
            return Response({'error': 'Invitation link is invalid, expired, or revoked.'}, status=status.HTTP_400_BAD_REQUEST)

        is_member = False
        if request.user.is_authenticated:
            is_member = ClubMember.objects.filter(club=inv.club, user=request.user).exists()

        if is_html:
            from django.http import HttpResponse
            c_name = escape(inv.club.name)
            c_city = escape(inv.club.city or 'Mumbai')
            c_desc = escape(inv.club.description or 'You have been invited to join this motorcycle chapter on RYDA.')
            c_token = escape(token)
            html = f"""<!DOCTYPE html>
<html>
<head>
  <title>Join {c_name} on RYDA</title>
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta property="og:title" content="Join {c_name} on RYDA">
  <meta property="og:description" content="You have been invited to join {c_name} ({c_city}) on RYDA.">
</head>
<body style="font-family:-apple-system,BlinkMacSystemFont,sans-serif;background:#0d0d0d;color:#fff;text-align:center;padding:40px 20px;">
  <div style="max-width:420px;margin:0 auto;background:#1a1a1a;padding:32px;border-radius:16px;border:1px solid #333;">
    <div style="font-size:12px;color:#ff6600;font-weight:bold;letter-spacing:1px;margin-bottom:8px;">CHAPTER INVITATION</div>
    <h1 style="font-size:24px;margin:0 0 8px 0;color:#fff;">{c_name}</h1>
    <p style="color:#888;font-size:14px;margin:0 0 20px 0;">📍 {c_city} • {inv.club.members.count()} Members</p>
    <p style="color:#ccc;font-size:14px;line-height:1.5;margin-bottom:28px;">{c_desc}</p>
    <a href="intent://api.ryda.bhushanparab.com/api/v1/clubs/invite/{c_token}/#Intent;scheme=https;package=com.ryda.app;end;" style="display:block;padding:14px;background:#ff6600;color:#000;text-decoration:none;border-radius:10px;font-weight:bold;font-size:15px;margin-bottom:12px;">Open in RYDA App</a>
    <p style="font-size:12px;color:#666;">Requires the RYDA Android App installed on your mobile device.</p>
  </div>
</body>
</html>"""
            return HttpResponse(html, status=200, content_type="text/html; charset=utf-8")

        return Response({
            'club_id': str(inv.club.id),
            'club_name': inv.club.name,
            'club_city': inv.club.city,
            'club_policy': inv.club.policy,
            'is_valid': True,
            'is_member': is_member,
            'expires_at': inv.expires_at.isoformat()
        }, status=status.HTTP_200_OK)


class ClubInviteAcceptView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, token):
        token_hash = ClubInvitation.hash_token(token)
        inv = ClubInvitation.objects.filter(token_hash=token_hash).select_related('club').first()
        if not inv or not inv.is_valid():
            return Response({'error': 'Invitation link is invalid, expired, or revoked.'}, status=status.HTTP_400_BAD_REQUEST)

        club = inv.club
        membership, created = ClubMember.objects.get_or_create(
            club=club,
            user=request.user,
            defaults={'role': 'MEMBER'}
        )

        return Response({
            'club_id': str(club.id),
            'club_name': club.name,
            'is_member': True,
            'message': f"You have successfully joined {club.name}!"
        }, status=status.HTTP_200_OK)


class ClubInviteRevokeView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, club_id):
        with transaction.atomic():
            club = get_object_or_404(Club.objects.select_for_update(), id=club_id)
            is_authorized = ClubMember.objects.filter(club=club, user=request.user, role__in=['LEADER', 'CO_LEADER']).exists()
            if not is_authorized:
                return Response({'error': 'Only active leaders or co-leaders can revoke invitation links.'}, status=status.HTTP_403_FORBIDDEN)

            updated_count = ClubInvitation.objects.filter(
                club=club,
                revoked_at__isnull=True
            ).update(revoked_at=timezone.now())

            return Response({
                'club_id': str(club.id),
                'revoked_count': updated_count,
                'message': 'All active invitation links for this club have been revoked.'
            }, status=status.HTTP_200_OK)

class ClubEventsView(views.APIView):
    permission_classes = [permissions.IsAuthenticatedOrReadOnly]

    def get(self, request, club_id):
        club = get_object_or_404(Club, id=club_id)
        if club.policy == ClubPolicy.INVITE_ONLY:
            if not request.user.is_authenticated or not ClubMember.objects.filter(club=club, user=request.user).exists():
                return Response({'error': 'You must be a member of this private club to view events.'}, status=status.HTTP_403_FORBIDDEN)
        events = club.events.all().prefetch_related('rsvps')
        serializer = RidingEventSerializer(events, many=True, context={'request': request})
        return Response(serializer.data, status=status.HTTP_200_OK)

    def post(self, request, club_id):
        if not request.user.is_authenticated:
            return Response({'error': 'Authentication required'}, status=status.HTTP_401_UNAUTHORIZED)
        club = get_object_or_404(Club, id=club_id)
        is_authorized = ClubMember.objects.filter(club=club, user=request.user, role__in=['LEADER', 'CO_LEADER']).exists()
        if not is_authorized:
            return Response({'error': 'Only leaders or co-leaders can create events.'}, status=status.HTTP_403_FORBIDDEN)
        serializer = RidingEventSerializer(data=request.data, context={'request': request})
        if serializer.is_valid():
            event = serializer.save(club=club, created_by=request.user)
            # Creator is automatically RSVP'd as GOING
            EventRsvp.objects.create(event=event, user=request.user, status='GOING')
            out = RidingEventSerializer(event, context={'request': request}).data
            return Response(out, status=status.HTTP_201_CREATED)
        return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)

class ExploreEventsView(views.APIView):
    permission_classes = [permissions.IsAuthenticatedOrReadOnly]

    def get(self, request):
        # Global Club Events endpoint must not expose any Club Events (neither OPEN nor INVITE_ONLY)
        return Response([], status=status.HTTP_200_OK)

class EventRsvpToggleView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, event_id):
        event = get_object_or_404(RidingEvent, id=event_id)
        if event.club.policy == ClubPolicy.INVITE_ONLY:
            if not ClubMember.objects.filter(club=event.club, user=request.user).exists():
                return Response(
                    {'error': 'You must be a member of this private club to RSVP for its events.'},
                    status=status.HTTP_403_FORBIDDEN
                )

        desired_status = request.data.get('status', 'GOING').upper()
        if desired_status not in ['GOING', 'INTERESTED', 'DECLINED']:
            desired_status = 'GOING'

        rsvp = EventRsvp.objects.filter(event=event, user=request.user).first()
        if rsvp and rsvp.status == desired_status:
            # Tapping the same button again cancels RSVP
            rsvp.delete()
            current_status = None
        else:
            rsvp, _ = EventRsvp.objects.update_or_create(
                event=event,
                user=request.user,
                defaults={'status': desired_status}
            )
            current_status = rsvp.status

        return Response({
            'event_id': str(event.id),
            'my_rsvp': current_status,
            'confirmed_count': event.rsvps.filter(status='GOING').count(),
            'interested_count': event.rsvps.filter(status='INTERESTED').count()
        }, status=status.HTTP_200_OK)

class ClubLeaderboardView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def get(self, request, club_id):
        club = get_object_or_404(Club, id=club_id)
        if club.policy == ClubPolicy.INVITE_ONLY:
            if not ClubMember.objects.filter(club=club, user=request.user).exists():
                return Response({'error': 'You must be a member of this private club to view the leaderboard.'}, status=status.HTTP_403_FORBIDDEN)
        period = request.query_params.get('period', 'monthly').lower()

        member_users = set(ClubMember.objects.filter(club=club).values_list('user', flat=True))
        if club.created_by_id:
            member_users.add(club.created_by_id)

        users = User.objects.filter(id__in=member_users).select_related('rider_profile')

        leaderboard_entries = []
        now = timezone.now()

        from apps.rides.models import Ride, RideStatus
        from django.db.models import Sum

        for u in users:
            profile = getattr(u, 'rider_profile', None)
            disp_name = profile.display_name if profile else u.username
            avatar = profile.avatar_url if profile else ''
            membership = ClubMember.objects.filter(club=club, user=u).first()
            role = membership.role if membership else ('LEADER' if club.created_by == u else 'MEMBER')

            if period == 'monthly':
                dist_m = Ride.objects.filter(
                    rider=u,
                    status=RideStatus.COMPLETED,
                    start_time__year=now.year,
                    start_time__month=now.month
                ).aggregate(total=Sum('total_distance_meters'))['total'] or 0.0
            else: # 'all_time'
                dist_m = Ride.objects.filter(
                    rider=u,
                    status=RideStatus.COMPLETED
                ).aggregate(total=Sum('total_distance_meters'))['total'] or 0.0

            dist_km = dist_m / 1000.0
            leaderboard_entries.append({
                'user_id': u.id,
                'username': u.username,
                'display_name': disp_name,
                'avatar_url': avatar,
                'role': role,
                'distance_km': round(dist_km, 1)
            })

        leaderboard_entries.sort(key=lambda x: x['distance_km'], reverse=True)

        for idx, entry in enumerate(leaderboard_entries):
            entry['rank'] = idx + 1

        return Response({
            'club_id': str(club.id),
            'club_name': club.name,
            'period': period,
            'leaderboard': leaderboard_entries
        }, status=status.HTTP_200_OK)
