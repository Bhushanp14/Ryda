import secrets
from django.db import models


def generate_beta_pass_id() -> str:
    """Generate a unique RYDA Wave 1 beta pass code like RYDA-B1-4821."""
    for _ in range(10):
        candidate = f"RYDA-B1-{secrets.randbelow(9000) + 1000}"
        if not BetaSignup.objects.filter(pass_id=candidate).exists():
            return candidate
    return f"RYDA-B1-{secrets.token_hex(3).upper()}"


class BetaSignup(models.Model):
    name = models.CharField(max_length=120)
    email = models.EmailField(unique=True)
    city = models.CharField(max_length=120, blank=True, default='')
    motorcycle = models.CharField(max_length=150, blank=True, default='')
    riding_style = models.CharField(max_length=80, blank=True, default='Weekend Touring')
    device = models.CharField(max_length=150, blank=True, default='')
    notes = models.TextField(blank=True, default='')
    consent = models.BooleanField(default=True)
    pass_id = models.CharField(max_length=24, unique=True, default=generate_beta_pass_id)
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        ordering = ['-created_at']

    def save(self, *args, **kwargs):
        if self.email:
            self.email = self.email.strip().lower()
        if not self.pass_id:
            self.pass_id = generate_beta_pass_id()
        super().save(*args, **kwargs)

    def __str__(self):
        return f"{self.pass_id} - {self.name} ({self.email})"


class UserSocialAuth(models.Model):
    user = models.ForeignKey('auth.User', on_delete=models.CASCADE, related_name='social_auths')
    provider = models.CharField(max_length=30, default='google')
    uid = models.CharField(max_length=255, db_index=True)
    email = models.EmailField(blank=True, default='')
    extra_data = models.JSONField(default=dict, blank=True)
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        app_label = 'accounts'
        unique_together = ('provider', 'uid')

    def __str__(self):
        return f"{self.provider}:{self.uid} -> {self.user.username}"


class EmailVerificationToken(models.Model):
    user = models.ForeignKey('auth.User', on_delete=models.CASCADE, related_name='email_verification_tokens')
    email = models.EmailField()
    token = models.CharField(max_length=64, unique=True, db_index=True)
    created_at = models.DateTimeField(auto_now_add=True)
    expires_at = models.DateTimeField()
    is_used = models.BooleanField(default=False)

    class Meta:
        app_label = 'accounts'
        ordering = ['-created_at']

    def is_valid(self):
        from django.utils import timezone
        return not self.is_used and self.expires_at > timezone.now()

    def __str__(self):
        return f"EmailVerifyToken for {self.user.username} ({self.email})"


class PasswordResetToken(models.Model):
    user = models.ForeignKey('auth.User', on_delete=models.CASCADE, related_name='password_reset_tokens')
    email = models.EmailField()
    token = models.CharField(max_length=64, unique=True, db_index=True)
    created_at = models.DateTimeField(auto_now_add=True)
    expires_at = models.DateTimeField()
    is_used = models.BooleanField(default=False)

    class Meta:
        app_label = 'accounts'
        ordering = ['-created_at']

    def is_valid(self):
        from django.utils import timezone
        return not self.is_used and self.expires_at > timezone.now()

    def __str__(self):
        return f"PasswordResetToken for {self.user.username} ({self.email})"
