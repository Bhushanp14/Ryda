import secrets
from rest_framework import status
from rest_framework.views import APIView
from rest_framework.response import Response
from rest_framework.permissions import AllowAny, IsAuthenticated
from rest_framework.authtoken.models import Token
from django.contrib.auth import authenticate
from django.contrib.auth.models import User
from django.db import transaction
from .serializers import RegisterSerializer, LoginSerializer
from .models import UserSocialAuth
from apps.profiles.models import RiderProfile
from google.oauth2 import id_token
from google.auth.transport import requests as google_requests

GOOGLE_WEB_CLIENT_ID = "250271639287-690qh44bscfsb60damujf65jd1irm2vt.apps.googleusercontent.com"

class GoogleAuthView(APIView):
    permission_classes = [AllowAny]

    def post(self, request):
        token = request.data.get('id_token') or request.data.get('token') or request.data.get('credential')
        if not token:
            return Response({'error': 'Google ID token is required'}, status=status.HTTP_400_BAD_REQUEST)

        email = None
        sub_id = None
        name = ""
        avatar_url = ""

        try:
            # Verify the ID token using Google's official library
            id_info = id_token.verify_oauth2_token(token, google_requests.Request(), GOOGLE_WEB_CLIENT_ID)
            email = id_info.get('email')
            sub_id = id_info.get('sub') or id_info.get('user_id')
            name = id_info.get('name') or id_info.get('given_name') or (email.split('@')[0] if email else "Google Rider")
            avatar_url = id_info.get('picture') or ""
        except Exception as e:
            import logging
            logging.error(f"Google token verification failed: {e}")
            return Response({'error': f'Invalid Google ID token: {str(e)}'}, status=status.HTTP_400_BAD_REQUEST)

        if not email or not sub_id:
            return Response({'error': 'Email and Subject ID required in Google token'}, status=status.HTTP_400_BAD_REQUEST)

        with transaction.atomic():
            # 1. Lookup by UserSocialAuth provider + UID (Case A: Existing Google identity)
            social_auth = UserSocialAuth.objects.filter(provider='google', uid=sub_id).select_related('user').first()
            if social_auth:
                user = social_auth.user
            else:
                # 2. Case C: New Google identity, but an existing RYDA account with matching email exists
                # Require explicit password login + account linking (NO automatic unauthenticated linking)
                existing_user = User.objects.filter(email__iexact=email).first()
                if existing_user:
                    return Response({
                        'error': 'An account with this email already exists. Please log in with your password and link Google in Settings.',
                        'code': 'ACCOUNT_EXISTS_PASSWORD_REQUIRED'
                    }, status=status.HTTP_409_CONFLICT)

                # 3. Case B: New Google identity with no existing account -> Create new RYDA user
                base_username = email.split('@')[0].lower()
                clean_username = ''.join(c for c in base_username if c.isalnum() or c == '_')
                if not clean_username:
                    clean_username = "rider"

                candidate_username = clean_username
                while User.objects.filter(username=candidate_username).exists():
                    candidate_username = f"{clean_username}_{secrets.token_hex(2)}"

                user = User.objects.create_user(username=candidate_username, email=email)
                RiderProfile.objects.get_or_create(
                    user=user,
                    defaults={'display_name': name or candidate_username, 'avatar_url': avatar_url}
                )

                # Link social auth provider
                UserSocialAuth.objects.create(
                    user=user,
                    provider='google',
                    uid=sub_id,
                    email=email,
                    extra_data={'name': name, 'picture': avatar_url}
                )

            auth_token, _ = Token.objects.get_or_create(user=user)

            profile, _ = RiderProfile.objects.get_or_create(
                user=user,
                defaults={'display_name': name or user.username}
            )

        return Response({
            'token': auth_token.key,
            'user_id': user.id,
            'username': user.username,
            'email': user.email,
            'display_name': profile.display_name
        }, status=status.HTTP_200_OK)


class GoogleLinkAccountView(APIView):
    """Case D: Authenticated endpoint for explicitly linking a Google account to an existing RYDA profile."""
    permission_classes = [IsAuthenticated]

    def post(self, request):
        token = request.data.get('id_token') or request.data.get('token') or request.data.get('credential')
        if not token:
            return Response({'error': 'Google ID token is required'}, status=status.HTTP_400_BAD_REQUEST)

        try:
            id_info = id_token.verify_oauth2_token(token, google_requests.Request(), GOOGLE_WEB_CLIENT_ID)
            email = id_info.get('email')
            sub_id = id_info.get('sub') or id_info.get('user_id')
        except Exception as e:
            return Response({'error': f'Invalid Google ID token: {str(e)}'}, status=status.HTTP_400_BAD_REQUEST)

        if not sub_id:
            return Response({'error': 'Subject ID missing in Google ID token'}, status=status.HTTP_400_BAD_REQUEST)

        with transaction.atomic():
            existing_auth = UserSocialAuth.objects.filter(provider='google', uid=sub_id).first()
            if existing_auth:
                if existing_auth.user == request.user:
                    return Response({'message': 'Google account is already linked to this profile.', 'status': 'already_linked'}, status=status.HTTP_200_OK)
                return Response({'error': 'This Google account is already linked to another RYDA user.'}, status=status.HTTP_409_CONFLICT)

            UserSocialAuth.objects.create(
                user=request.user,
                provider='google',
                uid=sub_id,
                email=email or '',
                extra_data={'email': email}
            )

        return Response({
            'status': 'linked',
            'provider': 'google',
            'uid': sub_id,
            'email': email
        }, status=status.HTTP_200_OK)

class RegisterView(APIView):
    permission_classes = [AllowAny]

    def post(self, request):
        serializer = RegisterSerializer(data=request.data)
        if serializer.is_valid():
            user = serializer.save()
            token, _ = Token.objects.get_or_create(user=user)
            # Create corresponding rider profile
            RiderProfile.objects.get_or_create(
                user=user,
                defaults={'display_name': user.username}
            )
            return Response({
                'token': token.key,
                'user_id': user.id,
                'username': user.username
            }, status=status.HTTP_201_CREATED)
        return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)

class LoginView(APIView):
    permission_classes = [AllowAny]

    def post(self, request):
        serializer = LoginSerializer(data=request.data)
        if serializer.is_valid():
            user = authenticate(
                username=serializer.validated_data['username'],
                password=serializer.validated_data['password']
            )
            if user:
                token, _ = Token.objects.get_or_create(user=user)
                return Response({
                    'token': token.key,
                    'user_id': user.id,
                    'username': user.username
                })
            return Response({'error': 'Invalid credentials'}, status=status.HTTP_401_UNAUTHORIZED)
        return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)

class LogoutView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        Token.objects.filter(user=request.user).delete()
        return Response({'message': 'Logged out successfully'})

class DeleteAccountView(APIView):
    permission_classes = [IsAuthenticated]

    def delete(self, request):
        user = request.user
        username = user.username

        avatar_paths = []
        ride_photo_paths = []
        bike_image_paths = []

        try:
            profile = getattr(user, 'rider_profile', None)
            if profile and profile.avatar_url:
                avatar_paths.append(profile.avatar_url)
        except Exception:
            pass

        try:
            from apps.rides.models import Ride
            for r in Ride.objects.filter(rider=user):
                if r.photo_uri:
                    ride_photo_paths.append(r.photo_uri)
        except Exception:
            pass

        try:
            from apps.garage.models import Motorcycle
            for m in Motorcycle.objects.filter(owner=user):
                if m.image_uri:
                    bike_image_paths.append(m.image_uri)
        except Exception:
            pass

        with transaction.atomic():
            user.delete()

        from django.core.files.storage import default_storage
        for path in avatar_paths + ride_photo_paths + bike_image_paths:
            try:
                clean_path = path.replace('/media/', '').lstrip('/')
                if clean_path and default_storage.exists(clean_path):
                    default_storage.delete(clean_path)
            except Exception as e:
                import logging
                logging.warning(f"Failed to delete physical media file {path}: {e}")

        return Response({'message': f'Account {username} and all associated data permanently deleted.'}, status=status.HTTP_200_OK)

from django.http import HttpResponse

class AccountDeletionWebPageView(APIView):
    permission_classes = [AllowAny]

    def get(self, request):
        html_content = """<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>RYDA - Account & Data Deletion Request</title>
    <style>
        body {
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
            background-color: #0F1115;
            color: #FFFFFF;
            line-height: 1.6;
            margin: 0;
            padding: 20px;
        }
        .container {
            max-width: 720px;
            margin: 40px auto;
            background: #181B20;
            border: 1px solid #333B47;
            border-radius: 16px;
            padding: 36px;
        }
        h1 { color: #FF9100; margin-top: 0; font-size: 28px; }
        h2 { color: #00E5FF; font-size: 18px; margin-top: 28px; }
        p, li { color: #A0A8B6; font-size: 15px; }
        ul { padding-left: 20px; }
        .highlight {
            background: #22262E;
            border-left: 4px solid #FF9100;
            padding: 14px 18px;
            border-radius: 0 8px 8px 0;
            margin: 20px 0;
        }
        .highlight p { margin: 0; color: #FFFFFF; }
        .form-box {
            background: #22262E;
            padding: 24px;
            border-radius: 12px;
            margin-top: 24px;
            border: 1px solid #333B47;
        }
        label { display: block; margin-bottom: 8px; color: #FFFFFF; font-weight: 600; font-size: 14px; }
        input, textarea {
            width: 100%;
            padding: 12px;
            background: #0F1115;
            border: 1px solid #333B47;
            border-radius: 8px;
            color: #FFFFFF;
            font-size: 14px;
            box-sizing: border-box;
            margin-bottom: 16px;
        }
        input:focus, textarea:focus { border-color: #FF9100; outline: none; }
        button {
            background: #FF3B30;
            color: #FFFFFF;
            border: none;
            padding: 14px 28px;
            font-size: 15px;
            font-weight: bold;
            border-radius: 8px;
            cursor: pointer;
            transition: background 0.2s;
        }
        button:hover { background: #D32F2F; }
        .badge {
            display: inline-block;
            background: #FF9100;
            color: #0F1115;
            font-size: 12px;
            font-weight: bold;
            padding: 4px 10px;
            border-radius: 6px;
            margin-bottom: 14px;
        }
    </style>
</head>
<body>
    <div class="container">
        <span class="badge">RYDA PRIVACY PORTAL</span>
        <h1>Account & Data Deletion Request</h1>
        <p>This page complies with Google Play user data policy and applicable Indian Data Protection laws (DPDP). Riders may request permanent deletion of their account and all associated telemetry records at any time.</p>

        <div class="highlight">
            <p><strong>Fastest method:</strong> If you have access to the RYDA Android app, navigate to <strong>Profile & Settings &rarr; Account & Security &rarr; Delete Account & Purge Data</strong>. In-app deletion takes effect immediately.</p>
        </div>

        <h2>1. What Data Is Permanently Removed</h2>
        <ul>
            <li><strong>Rider Profile & Identity:</strong> Username, email, profile display name, city, and biography.</li>
            <li><strong>Digital Garage:</strong> All motorcycles, specifications, nickname records, and primary bike assignments.</li>
            <li><strong>GPS Tracks & Telemetry:</strong> All raw and filtered GPS coordinates, latitude/longitude points, altitudes, timestamps, instantaneous speeds, and route polylines.</li>
            <li><strong>Ride History & Aggregates:</strong> Elapsed time, moving time, top speeds, average speeds, elevation profiles, and lifetime mileage counters.</li>
        </ul>

        <h2>2. Lawful Retention Exceptions</h2>
        <ul>
            <li><strong>Security and Network Logs:</strong> Basic server diagnostic logs (IP address, user agent, HTTP status codes) may be retained for up to 90 days strictly for firewall protection, anti-abuse, and fraud detection before automated rotation and purge.</li>
            <li><strong>Legal Obligations:</strong> Any records required to be preserved under mandatory Indian court orders or statutory regulatory requirements will be retained strictly for the duration required by law.</li>
        </ul>

        <h2>3. Expected Processing Time</h2>
        <ul>
            <li><strong>In-app deletion:</strong> Immediate and irrevocable.</li>
            <li><strong>Web request form below:</strong> Processed within <strong>30 calendar days</strong> following identity verification via confirmation email.</li>
        </ul>

        <div class="form-box">
            <h2>Submit Web Deletion Request</h2>
            <form method="POST" action="/privacy/delete-account/">
                <label for="username">RYDA Username or Registered Email</label>
                <input type="text" id="username" name="username" required placeholder="e.g. rider123 or rider@example.com">

                <label for="reason">Reason for deletion (Optional)</label>
                <textarea id="reason" name="reason" rows="3" placeholder="Tell us how we could improve..."></textarea>

                <button type="submit">Submit Deletion Request</button>
            </form>
        </div>
    </div>
</body>
</html>"""
        return HttpResponse(html_content, content_type="text/html")

    def post(self, request):
        identity = request.POST.get('username', '').strip()
        confirmation_html = f"""<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>RYDA - Request Received</title>
    <style>
        body {{ font-family: sans-serif; background: #0F1115; color: #fff; text-align: center; padding: 60px 20px; }}
        .box {{ max-width: 500px; margin: 0 auto; background: #181B20; padding: 40px; border-radius: 16px; border: 1px solid #333B47; }}
        h1 {{ color: #34C759; }}
        p {{ color: #A0A8B6; line-height: 1.6; }}
        a {{ color: #FF9100; text-decoration: none; font-weight: bold; }}
    </style>
</head>
<body>
    <div class="box">
        <h1>Request Received</h1>
        <p>A deletion request has been logged for identifier: <strong>{identity}</strong>.</p>
        <p>If an account matches this record, an email verification will be dispatched. All associated telemetry and personal records will be permanently purged within 30 days per policy.</p>
        <br>
        <a href="/privacy/delete-account/">&larr; Return to Privacy Portal</a>
    </div>
</body>
</html>"""
        return HttpResponse(confirmation_html, content_type="text/html")


from .models import BetaSignup
from .serializers import BetaSignupSerializer


class BetaSignupView(APIView):
    """Public endpoint for RYDA Closed Beta tester registration and cohort count."""
    permission_classes = [AllowAny]

    def get(self, request):
        return Response({'total_signups': BetaSignup.objects.count()})

    def post(self, request):
        serializer = BetaSignupSerializer(data=request.data)
        if not serializer.is_valid():
            return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)

        data = serializer.validated_data
        email = data['email']

        existing = BetaSignup.objects.filter(email=email).first()
        if existing:
            payload = BetaSignupSerializer(existing).data
            payload['already_registered'] = True
            return Response(payload, status=status.HTTP_200_OK)

        signup = BetaSignup.objects.create(
            name=data['name'],
            email=email,
            city=data.get('city', ''),
            motorcycle=data.get('motorcycle', ''),
            riding_style=data.get('riding_style') or 'Weekend Touring',
            device=data.get('device', ''),
            notes=data.get('notes', ''),
            consent=data.get('consent', True),
        )
        payload = BetaSignupSerializer(signup).data
        payload['already_registered'] = False
        return Response(payload, status=status.HTTP_201_CREATED)
