import uuid
from django.db import models
from django.contrib.auth.models import User


class FeedbackType(models.TextChoices):
    BUG_REPORT = 'BUG_REPORT', 'Bug Report'
    SUGGESTION = 'SUGGESTION', 'Feature Suggestion'
    REVIEW = 'REVIEW', 'App Review / Opinion'
    GENERAL = 'GENERAL', 'General Feedback'


class FeedbackSeverity(models.TextChoices):
    LOW = 'LOW', 'Low'
    MEDIUM = 'MEDIUM', 'Medium'
    HIGH = 'HIGH', 'High'
    CRITICAL = 'CRITICAL', 'Critical'


class BetaFeedback(models.Model):
    id = models.UUIDField(primary_key=True, default=uuid.uuid4, editable=False)
    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name='beta_feedbacks', null=True, blank=True)
    feedback_type = models.CharField(max_length=30, choices=FeedbackType.choices, default=FeedbackType.REVIEW)
    severity = models.CharField(max_length=20, choices=FeedbackSeverity.choices, default=FeedbackSeverity.MEDIUM)
    title = models.CharField(max_length=200)
    description = models.TextField()
    rating = models.PositiveIntegerField(default=5)
    device_info = models.CharField(max_length=255, blank=True, default='')
    app_version = models.CharField(max_length=50, default='1.0-beta')
    image_url = models.CharField(max_length=500, blank=True, default='')
    is_resolved = models.BooleanField(default=False)
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        app_label = 'support'
        ordering = ['-created_at']

    def __str__(self):
        return f"[{self.feedback_type}] {self.title} by {self.user.username if self.user else 'Anonymous'}"
