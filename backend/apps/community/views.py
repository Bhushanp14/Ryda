from datetime import timedelta
from django.db.models import Q
from django.shortcuts import get_object_or_404
from django.contrib.auth.models import User
from django.utils import timezone
from rest_framework import views, generics, permissions, status
from rest_framework.response import Response
from .models import (
    Post, PostLike, PostComment, RiderFollow, PostReport, RiderBlock,
    HiddenPost, PostEngagementLog, EngagementEventType,
    ModerationStatus, ReportStatus, AdminAlert
)
from .ranking import (
    RANK_WINDOW_DAYS,
    enforce_max_consecutive_author,
    get_ranked_discover_post_ids,
    recalculate_discover_scores,
)
from .serializers import PostSerializer, PostCreateSerializer, PostCommentSerializer


def _log_engagement(user, post, event_type: str, metadata: dict = None):
    try:
        PostEngagementLog.objects.create(
            user=user if (user and user.is_authenticated) else None,
            post=post,
            event_type=event_type,
            metadata=metadata or {},
        )
    except Exception:
        pass


class PostFeedView(views.APIView):
    permission_classes = [permissions.IsAuthenticatedOrReadOnly]

    def _base_visible_queryset(self, request):
        qs = Post.objects.filter(moderation_status=ModerationStatus.APPROVED).select_related(
            'author', 'author__rider_profile', 'ride', 'ride__motorcycle', 'club'
        )
        if request.user.is_authenticated:
            blocked_ids = list(
                RiderBlock.objects.filter(blocker=request.user).values_list('blocked_user_id', flat=True)
            )
            if blocked_ids:
                qs = qs.exclude(author_id__in=blocked_ids)
            hidden_ids = list(
                HiddenPost.objects.filter(user=request.user).values_list('post_id', flat=True)
            )
            if hidden_ids:
                qs = qs.exclude(id__in=hidden_ids)
        return qs

    def get(self, request):
        club_id = request.query_params.get('club_id')
        base_qs = self._base_visible_queryset(request)

        if club_id:
            from apps.clubs.models import Club, ClubMember, ClubPolicy
            try:
                club = Club.objects.get(id=club_id)
                if club.policy == ClubPolicy.INVITE_ONLY:
                    if not request.user.is_authenticated or not ClubMember.objects.filter(club=club, user=request.user).exists():
                        return Response({'error': 'You must be a member of this private club to view its feed.'}, status=status.HTTP_403_FORBIDDEN)
                feed_posts = list(base_qs.filter(club=club).order_by('-created_at')[:50])
            except Exception:
                feed_posts = []
        else:
            tab = request.query_params.get('tab', 'following').lower()
            public_qs = base_qs.filter(Q(club__isnull=True) | Q(club__policy='OPEN'))

            if tab == 'following' and request.user.is_authenticated:
                following_user_ids = list(
                    RiderFollow.objects.filter(follower=request.user).values_list('following_id', flat=True)
                )
                if not following_user_ids:
                    feed_posts = []
                else:
                    allowed_ids = following_user_ids + [request.user.id]
                    feed_posts = list(public_qs.filter(author_id__in=allowed_ids).order_by('-created_at')[:50])
            else:
                # Discover tab: 7-day time-decay ranked from Redis sorted sets (city-boosted)
                # followed by older posts newest-first, with max 2 consecutive posts per rider.
                rider_city = request.query_params.get('city', '').strip()
                if not rider_city and request.user.is_authenticated:
                    try:
                        rider_city = request.user.rider_profile.city or ''
                    except Exception:
                        rider_city = ''

                ranked_ids = get_ranked_discover_post_ids(city=rider_city, limit=200)
                if ranked_ids:
                    ranked_map = {str(p.id): p for p in public_qs.filter(id__in=ranked_ids)}
                    ranked_posts = [ranked_map[pid] for pid in ranked_ids if pid in ranked_map]
                else:
                    ranked_posts = []

                older_qs = public_qs.exclude(id__in=ranked_ids).order_by('-created_at') if ranked_ids else public_qs.order_by('-created_at')
                older_posts = list(older_qs[:100])

                combined = ranked_posts + older_posts
                feed_posts = enforce_max_consecutive_author(combined, max_consecutive=2)[:50]

        serializer = PostSerializer(feed_posts, many=True, context={'request': request})
        return Response(serializer.data, status=status.HTTP_200_OK)

    def post(self, request):
        if not request.user.is_authenticated:
            return Response({'error': 'Authentication required'}, status=status.HTTP_401_UNAUTHORIZED)
        serializer = PostCreateSerializer(data=request.data, context={'request': request})
        if serializer.is_valid():
            post = serializer.save(author=request.user)
            recalculate_discover_scores()
            out = PostSerializer(post, context={'request': request}).data
            return Response(out, status=status.HTTP_201_CREATED)
        return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)

class PostLikeToggleView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, post_id):
        post = get_object_or_404(Post, id=post_id)
        like = PostLike.objects.filter(user=request.user, post=post).first()
        if like:
            like.delete()
            is_liked = False
            _log_engagement(request.user, post, EngagementEventType.UNLIKE)
        else:
            PostLike.objects.create(user=request.user, post=post)
            is_liked = True
            _log_engagement(request.user, post, EngagementEventType.LIKE)
        return Response({
            'post_id': str(post.id),
            'is_liked': is_liked,
            'likes_count': post.likes.count()
        }, status=status.HTTP_200_OK)

class PostCommentsView(views.APIView):
    permission_classes = [permissions.IsAuthenticatedOrReadOnly]

    def get(self, request, post_id):
        post = get_object_or_404(Post, id=post_id)
        comments = post.comments.all().select_related('user', 'user__rider_profile')
        serializer = PostCommentSerializer(comments, many=True)
        return Response(serializer.data, status=status.HTTP_200_OK)

    def post(self, request, post_id):
        if not request.user.is_authenticated:
            return Response({'error': 'Authentication required'}, status=status.HTTP_401_UNAUTHORIZED)
        post = get_object_or_404(Post, id=post_id)
        text = request.data.get('text', '').strip()
        if not text:
            return Response({'error': 'Comment text cannot be empty'}, status=status.HTTP_400_BAD_REQUEST)
        comment = PostComment.objects.create(user=request.user, post=post, text=text)
        _log_engagement(request.user, post, EngagementEventType.COMMENT, {'comment_id': str(comment.id)})
        serializer = PostCommentSerializer(comment)
        return Response(serializer.data, status=status.HTTP_201_CREATED)

class RiderFollowToggleView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, user_id):
        target_user = get_object_or_404(User, id=user_id)
        if target_user == request.user:
            return Response({'error': 'Cannot follow yourself'}, status=status.HTTP_400_BAD_REQUEST)

        follow = RiderFollow.objects.filter(follower=request.user, following=target_user).first()
        if follow:
            follow.delete()
            is_following = False
        else:
            RiderFollow.objects.create(follower=request.user, following=target_user)
            is_following = True

        return Response({
            'target_user_id': target_user.id,
            'is_following': is_following,
            'followers_count': target_user.followers.count()
        }, status=status.HTTP_200_OK)


class PostDetailView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def delete(self, request, post_id):
        post = get_object_or_404(Post, id=post_id)
        if post.author != request.user:
            return Response({'error': 'You can only delete your own posts.'}, status=status.HTTP_403_FORBIDDEN)
        post.delete()
        return Response({'message': 'Post deleted.'}, status=status.HTTP_200_OK)


class PostReportView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, post_id):
        post = get_object_or_404(Post, id=post_id)
        reason = request.data.get('reason', 'Inappropriate Content').strip() or 'Inappropriate Content'
        report, _ = PostReport.objects.update_or_create(
            reporter=request.user,
            post=post,
            defaults={
                'reason': reason[:120],
                'status': ReportStatus.PENDING,
                'reviewed_by': None,
                'reviewed_at': None,
            },
        )
        if post.moderation_status == ModerationStatus.APPROVED:
            post.moderation_status = ModerationStatus.UNDER_REVIEW
            post.save(update_fields=['moderation_status', 'updated_at'])

        AdminAlert.objects.create(
            alert_type='POST_REPORTED',
            title=f"Reported post by @{post.author.username}",
            message=f"Reported by @{request.user.username} — Reason: {reason[:120]}",
            post=post,
            report=report,
        )
        return Response({'message': 'Post reported and hidden for admin review.'}, status=status.HTTP_200_OK)


class RiderBlockView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, user_id):
        target_user = get_object_or_404(User, id=user_id)
        if target_user == request.user:
            return Response({'error': 'Cannot block yourself.'}, status=status.HTTP_400_BAD_REQUEST)
        RiderBlock.objects.get_or_create(blocker=request.user, blocked_user=target_user)
        RiderFollow.objects.filter(follower=request.user, following=target_user).delete()
        RiderFollow.objects.filter(follower=target_user, following=request.user).delete()
        return Response({'target_user_id': target_user.id, 'is_blocked': True, 'message': 'Rider blocked.'}, status=status.HTTP_200_OK)


class PostShareLogView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, post_id):
        post = get_object_or_404(Post, id=post_id)
        channel = str(request.data.get('channel', 'android_share'))[:40]
        _log_engagement(request.user, post, EngagementEventType.SHARE, {'channel': channel})
        return Response({'message': 'Share logged.'}, status=status.HTTP_200_OK)


class PostHideView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, post_id):
        post = get_object_or_404(Post, id=post_id)
        _, created = HiddenPost.objects.get_or_create(user=request.user, post=post)
        if created:
            _log_engagement(request.user, post, EngagementEventType.HIDE)
        return Response({'message': 'Post hidden.'}, status=status.HTTP_200_OK)


class PostViewLogView(views.APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request):
        post_ids = request.data.get('post_ids', [])
        tab = str(request.data.get('tab', 'discover'))[:24]
        if not isinstance(post_ids, list) or not post_ids:
            return Response({'logged': 0}, status=status.HTTP_200_OK)

        clean_ids = [str(pid) for pid in post_ids[:50] if pid]
        recent_cutoff = timezone.now() - timedelta(hours=1)
        already_logged_ids = set(
            str(pid) for pid in PostEngagementLog.objects.filter(
                user=request.user,
                event_type=EngagementEventType.VIEW,
                post_id__in=clean_ids,
                created_at__gte=recent_cutoff,
            ).values_list('post_id', flat=True)
        )
        to_log_ids = [pid for pid in clean_ids if pid not in already_logged_ids]
        if not to_log_ids:
            return Response({'logged': 0}, status=status.HTTP_200_OK)

        posts = Post.objects.filter(id__in=to_log_ids)
        logs = [
            PostEngagementLog(
                user=request.user,
                post=p,
                event_type=EngagementEventType.VIEW,
                metadata={'tab': tab},
            )
            for p in posts
        ]
        if logs:
            PostEngagementLog.objects.bulk_create(logs)
        return Response({'logged': len(logs)}, status=status.HTTP_200_OK)
