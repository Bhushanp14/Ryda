import uuid
from django.db import models
from django.contrib.auth.models import User
from apps.rides.models import Ride

class PostType(models.TextChoices):
    RIDE = 'RIDE', 'Ride'
    THOUGHT = 'THOUGHT', 'Photo/Thought'


class ModerationStatus(models.TextChoices):
    APPROVED = 'APPROVED', 'Approved'
    UNDER_REVIEW = 'UNDER_REVIEW', 'Under Review (Reported)'
    REMOVED = 'REMOVED', 'Removed'


class Post(models.Model):
    id = models.UUIDField(primary_key=True, default=uuid.uuid4, editable=False)
    author = models.ForeignKey(User, on_delete=models.CASCADE, related_name='posts')
    club = models.ForeignKey('clubs.Club', on_delete=models.CASCADE, null=True, blank=True, related_name='posts')
    ride = models.ForeignKey(Ride, on_delete=models.SET_NULL, null=True, blank=True, related_name='community_posts')
    post_type = models.CharField(max_length=10, choices=PostType.choices, default=PostType.RIDE)
    caption = models.TextField(blank=True, default='')
    image_url = models.CharField(max_length=500, blank=True, default='')
    moderation_status = models.CharField(
        max_length=20,
        choices=ModerationStatus.choices,
        default=ModerationStatus.APPROVED,
    )
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        app_label = 'community'
        ordering = ['-created_at']

    def __str__(self):
        return f"Post by {self.author.username} at {self.created_at}"

class PostLike(models.Model):
    id = models.UUIDField(primary_key=True, default=uuid.uuid4, editable=False)
    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name='post_likes')
    post = models.ForeignKey(Post, on_delete=models.CASCADE, related_name='likes')
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        app_label = 'community'
        unique_together = ('user', 'post')

class PostComment(models.Model):
    id = models.UUIDField(primary_key=True, default=uuid.uuid4, editable=False)
    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name='post_comments')
    post = models.ForeignKey(Post, on_delete=models.CASCADE, related_name='comments')
    text = models.TextField()
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        app_label = 'community'
        ordering = ['created_at']

class RiderFollow(models.Model):
    id = models.UUIDField(primary_key=True, default=uuid.uuid4, editable=False)
    follower = models.ForeignKey(User, on_delete=models.CASCADE, related_name='following')
    following = models.ForeignKey(User, on_delete=models.CASCADE, related_name='followers')
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        app_label = 'community'
        unique_together = ('follower', 'following')


class ReportStatus(models.TextChoices):
    PENDING = 'PENDING', 'Pending Review'
    APPROVED = 'APPROVED', 'Approved (Restored)'
    REMOVED = 'REMOVED', 'Removed'


class PostReport(models.Model):
    id = models.UUIDField(primary_key=True, default=uuid.uuid4, editable=False)
    reporter = models.ForeignKey(User, on_delete=models.CASCADE, related_name='post_reports')
    post = models.ForeignKey(Post, on_delete=models.CASCADE, related_name='reports')
    reason = models.CharField(max_length=120, default='Inappropriate Content')
    status = models.CharField(max_length=20, choices=ReportStatus.choices, default=ReportStatus.PENDING)
    reviewed_by = models.ForeignKey(User, on_delete=models.SET_NULL, null=True, blank=True, related_name='reviewed_reports')
    reviewed_at = models.DateTimeField(null=True, blank=True)
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        app_label = 'community'
        unique_together = ('reporter', 'post')
        ordering = ['-created_at']


class AdminAlert(models.Model):
    id = models.UUIDField(primary_key=True, default=uuid.uuid4, editable=False)
    alert_type = models.CharField(max_length=40, default='POST_REPORTED')
    title = models.CharField(max_length=200)
    message = models.TextField(blank=True, default='')
    post = models.ForeignKey(Post, on_delete=models.CASCADE, null=True, blank=True, related_name='admin_alerts')
    report = models.ForeignKey(PostReport, on_delete=models.CASCADE, null=True, blank=True, related_name='admin_alerts')
    is_resolved = models.BooleanField(default=False)
    resolved_by = models.ForeignKey(User, on_delete=models.SET_NULL, null=True, blank=True, related_name='resolved_alerts')
    resolved_at = models.DateTimeField(null=True, blank=True)
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        app_label = 'community'
        ordering = ['is_resolved', '-created_at']


class RiderBlock(models.Model):
    id = models.UUIDField(primary_key=True, default=uuid.uuid4, editable=False)
    blocker = models.ForeignKey(User, on_delete=models.CASCADE, related_name='blocking')
    blocked_user = models.ForeignKey(User, on_delete=models.CASCADE, related_name='blocked_by')
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        app_label = 'community'
        unique_together = ('blocker', 'blocked_user')


class HiddenPost(models.Model):
    id = models.UUIDField(primary_key=True, default=uuid.uuid4, editable=False)
    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name='hidden_posts')
    post = models.ForeignKey(Post, on_delete=models.CASCADE, related_name='hidden_by')
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        app_label = 'community'
        unique_together = ('user', 'post')


class EngagementEventType(models.TextChoices):
    VIEW = 'VIEW', 'View'
    LIKE = 'LIKE', 'Like'
    UNLIKE = 'UNLIKE', 'Unlike'
    COMMENT = 'COMMENT', 'Comment'
    SHARE = 'SHARE', 'Share'
    HIDE = 'HIDE', 'Hide'


class PostEngagementLog(models.Model):
    id = models.UUIDField(primary_key=True, default=uuid.uuid4, editable=False)
    user = models.ForeignKey(User, on_delete=models.SET_NULL, null=True, blank=True, related_name='post_engagement_logs')
    post = models.ForeignKey(Post, on_delete=models.CASCADE, related_name='engagement_logs')
    event_type = models.CharField(max_length=16, choices=EngagementEventType.choices, db_index=True)
    metadata = models.JSONField(default=dict, blank=True)
    created_at = models.DateTimeField(auto_now_add=True, db_index=True)

    class Meta:
        app_label = 'community'
        ordering = ['-created_at']
