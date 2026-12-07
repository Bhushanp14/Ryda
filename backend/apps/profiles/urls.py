from django.urls import path
from .views import ProfileMeView, ProfileDataExportView, ProfileAvatarUploadView, OnboardingStatusView

urlpatterns = [
    path('me/', ProfileMeView.as_view(), name='profile-me'),
    path('onboarding/', OnboardingStatusView.as_view(), name='onboarding-status'),
    path('avatar/', ProfileAvatarUploadView.as_view(), name='profile-avatar-upload'),
    path('export/', ProfileDataExportView.as_view(), name='profile-export'),
]
