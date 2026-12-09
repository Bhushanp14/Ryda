from django.db import models
from django.contrib.auth.models import User

class RiderProfile(models.Model):
    user = models.OneToOneField(User, on_delete=models.CASCADE, related_name='rider_profile')
    display_name = models.CharField(max_length=100)
    bio = models.TextField(blank=True, default='')
    city = models.CharField(max_length=100, blank=True, default='')
    avatar_url = models.CharField(max_length=255, blank=True, default='')
    is_profile_public = models.BooleanField(default=False)
    email_verified = models.BooleanField(default=False)

    # V1.2 Age Eligibility & Consent Management
    age_eligibility_confirmed = models.BooleanField(default=False)
    age_eligibility_confirmed_at = models.DateTimeField(null=True, blank=True)
    age_policy_version = models.CharField(max_length=20, default='1.0')
    onboarding_completed = models.BooleanField(default=False)
    terms_accepted_version = models.CharField(max_length=20, default='')
    terms_accepted_at = models.DateTimeField(null=True, blank=True)
    privacy_acknowledged_version = models.CharField(max_length=20, default='')
    privacy_acknowledged_at = models.DateTimeField(null=True, blank=True)
    marketing_consent_opt_in = models.BooleanField(default=False)
    marketing_consent_updated_at = models.DateTimeField(null=True, blank=True)

    total_rides = models.PositiveIntegerField(default=0)
    total_distance_km = models.FloatField(default=0.0)
    total_time_hours = models.FloatField(default=0.0)
    longest_ride_km = models.FloatField(default=0.0)
    highest_monthly_distance_km = models.FloatField(default=0.0)
    most_rides_monthly = models.PositiveIntegerField(default=0)
    longest_duration_seconds = models.PositiveIntegerField(default=0)
    active_tag_ids = models.JSONField(default=list, blank=True)
    showcased_achievement_ids = models.JSONField(default=list, blank=True)
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    def __str__(self):
        return f"{self.display_name} ({self.user.username})"


class LegalAcceptanceRecord(models.Model):
    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name='legal_acceptances')
    document_type = models.CharField(max_length=50) # 'TERMS', 'PRIVACY', 'AGE_ELIGIBILITY', 'MARKETING'
    document_version = models.CharField(max_length=20)
    accepted = models.BooleanField(default=True)
    accepted_at = models.DateTimeField(auto_now_add=True)
    ip_address = models.CharField(max_length=50, blank=True, default='')

    class Meta:
        app_label = 'profiles'
        ordering = ['-accepted_at']

    def __str__(self):
        return f"{self.user.username} accepted {self.document_type} v{self.document_version} at {self.accepted_at}"
