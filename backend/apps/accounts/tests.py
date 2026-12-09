from django.test import TestCase
from django.contrib.auth.models import User
from django.utils import timezone
from rest_framework.test import APIClient
from rest_framework import status
from apps.accounts.models import UserSocialAuth
from apps.profiles.models import RiderProfile
from apps.garage.models import Motorcycle
from apps.rides.models import Ride

class AccountDeletionTests(TestCase):
    def setUp(self):
        self.client = APIClient()
        self.user = User.objects.create_user(
            username='delete_me',
            email='delete_me@example.com',
            password='Password123!'
        )
        self.user_id = self.user.id
        self.profile = RiderProfile.objects.create(
            user=self.user,
            display_name='Delete Candidate'
        )
        self.bike = Motorcycle.objects.create(
            owner=self.user,
            brand='KTM',
            model='Duke 390',
            year=2023,
            engine_cc=373
        )
        self.ride = Ride.objects.create(
            rider=self.user,
            motorcycle=self.bike,
            title='Last Ride',
            start_time=timezone.now()
        )
        self.client.force_authenticate(user=self.user)

    def test_in_app_account_deletion_cascades(self):
        response = self.client.delete('/api/v1/auth/delete-account/')
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.assertEqual(User.objects.filter(id=self.user_id).count(), 0)
        self.assertEqual(RiderProfile.objects.filter(display_name='Delete Candidate').count(), 0)
        self.assertEqual(Motorcycle.objects.filter(owner_id=self.user_id).count(), 0)
        self.assertEqual(Ride.objects.filter(rider_id=self.user_id).count(), 0)

    def test_web_deletion_request_get(self):
        response = self.client.get('/privacy/delete-account/')
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.assertContains(response, 'Account & Data Deletion Request')
        self.assertContains(response, 'DPDP')

    def test_web_deletion_request_post_existing_user(self):
        response = self.client.post('/privacy/delete-account/', {
            'username': 'delete_me@example.com',
            'reason': 'Moving to another platform'
        })
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.assertContains(response, 'Request Received')


class BetaSignupTests(TestCase):
    def setUp(self):
        self.client = APIClient()

    def test_create_beta_signup_returns_pass_id(self):
        response = self.client.post('/api/v1/beta-signup/', {
            'name': 'Rohan Mehta',
            'email': 'Rohan.Mehta@Gmail.com',
            'city': 'Pune',
            'motorcycle': 'RE Himalayan 450',
            'riding_style': 'Weekend Touring',
            'device': 'Pixel 8',
            'notes': 'Offline ghat tracking',
            'consent': True,
        }, format='json')
        self.assertEqual(response.status_code, status.HTTP_201_CREATED)
        data = response.json()
        self.assertTrue(data['pass_id'].startswith('RYDA-B1-'))
        self.assertEqual(data['email'], 'rohan.mehta@gmail.com')
        self.assertFalse(data['already_registered'])

        # Duplicate email is idempotent and returns existing pass_id
        dup = self.client.post('/api/v1/beta-signup/', {
            'name': 'Rohan Mehta',
            'email': 'rohan.mehta@gmail.com',
            'consent': True,
        }, format='json')
        self.assertEqual(dup.status_code, status.HTTP_200_OK)
        self.assertEqual(dup.json()['pass_id'], data['pass_id'])
        self.assertTrue(dup.json()['already_registered'])

        # Public GET only exposes total_signups count, never emails
        summary = self.client.get('/api/v1/beta-signup/')
        self.assertEqual(summary.status_code, status.HTTP_200_OK)
        self.assertEqual(summary.json(), {'total_signups': 1})

    def test_beta_signup_rejects_invalid_payload(self):
        bad_email = self.client.post('/api/v1/beta-signup/', {
            'name': 'Rider',
            'email': 'not-an-email',
            'consent': True,
        }, format='json')
        self.assertEqual(bad_email.status_code, status.HTTP_400_BAD_REQUEST)

        no_consent = self.client.post('/api/v1/beta-signup/', {
            'name': 'Rider',
            'email': 'rider@example.com',
            'consent': False,
        }, format='json')
        self.assertEqual(no_consent.status_code, status.HTTP_400_BAD_REQUEST)


class GoogleAuthIsolationTests(TestCase):
    def setUp(self):
        self.client = APIClient()

    def test_social_auth_model_creation(self):
        user = User.objects.create_user(username='rider1', email='rider1@example.com')
        social = UserSocialAuth.objects.create(
            user=user,
            provider='google',
            uid='google_sub_12345',
            email='rider1@example.com'
        )
        self.assertEqual(social.provider, 'google')
        self.assertEqual(social.uid, 'google_sub_12345')
        self.assertEqual(social.user, user)


class EmailVerificationAndResetTests(TestCase):
    def setUp(self):
        self.client = APIClient()

    def test_registration_sends_verification_token(self):
        res = self.client.post('/api/v1/auth/register/', {
            'username': 'new_rider',
            'email': 'new_rider@example.com',
            'password': 'Password123!'
        }, format='json')
        self.assertEqual(res.status_code, status.HTTP_201_CREATED)
        self.assertFalse(res.json()['email_verified'])

        # Verify token was created
        user = User.objects.get(username='new_rider')
        profile = RiderProfile.objects.get(user=user)
        self.assertFalse(profile.email_verified)
        tokens = user.email_verification_tokens.all()
        self.assertEqual(tokens.count(), 1)
        token = tokens.first().token

        # Confirm verification via POST API
        v_res = self.client.post('/api/v1/auth/verify-email/', {'token': token}, format='json')
        self.assertEqual(v_res.status_code, status.HTTP_200_OK)
        self.assertTrue(v_res.json()['email_verified'])

        profile.refresh_from_db()
        self.assertTrue(profile.email_verified)

    def test_password_reset_flow(self):
        user = User.objects.create_user(username='reset_user', email='reset_user@example.com', password='OldPassword123!')

        # Request password reset
        req_res = self.client.post('/api/v1/auth/password-reset/request/', {'email': 'reset_user@example.com'}, format='json')
        self.assertEqual(req_res.status_code, status.HTTP_200_OK)

        tokens = user.password_reset_tokens.all()
        self.assertEqual(tokens.count(), 1)
        reset_token = tokens.first().token

        # Confirm reset
        confirm_res = self.client.post('/api/v1/auth/password-reset/confirm/', {
            'token': reset_token,
            'new_password': 'NewPassword123!'
        }, format='json')
        self.assertEqual(confirm_res.status_code, status.HTTP_200_OK)

        # Login with new password
        login_res = self.client.post('/api/v1/auth/login/', {
            'username': 'reset_user',
            'password': 'NewPassword123!'
        }, format='json')
        self.assertEqual(login_res.status_code, status.HTTP_200_OK)


