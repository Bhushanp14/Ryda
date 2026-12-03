from rest_framework import serializers
from .models import BetaFeedback


class BetaFeedbackSerializer(serializers.ModelSerializer):
    username = serializers.CharField(source='user.username', read_only=True)

    class Meta:
        model = BetaFeedback
        fields = (
            'id', 'user', 'username', 'feedback_type', 'severity',
            'title', 'description', 'rating', 'device_info',
            'app_version', 'image_url', 'is_resolved', 'created_at'
        )
        read_only_fields = ('id', 'user', 'created_at')
