from django.urls import path
from .views import (
    RegisterView, LoginView, LogoutView, DeleteAccountView, GoogleAuthView, GoogleLinkAccountView,
    VerifyEmailView, ResendVerificationEmailView, VerificationStatusView,
    PasswordResetRequestView, PasswordResetConfirmView
)

urlpatterns = [
    path('register/', RegisterView.as_view(), name='register'),
    path('login/', LoginView.as_view(), name='login'),
    path('google/', GoogleAuthView.as_view(), name='auth-google'),
    path('google/link/', GoogleLinkAccountView.as_view(), name='auth-google-link'),
    path('logout/', LogoutView.as_view(), name='logout'),
    path('delete-account/', DeleteAccountView.as_view(), name='delete-account'),
    path('verify-email/', VerifyEmailView.as_view(), name='verify-email'),
    path('resend-verification/', ResendVerificationEmailView.as_view(), name='resend-verification'),
    path('verification-status/', VerificationStatusView.as_view(), name='verification-status'),
    path('password-reset/request/', PasswordResetRequestView.as_view(), name='password-reset-request'),
    path('password-reset/confirm/', PasswordResetConfirmView.as_view(), name='password-reset-confirm'),
]
