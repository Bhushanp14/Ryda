from rest_framework import serializers
from django.contrib.auth.models import User
from .models import BetaSignup

class RegisterSerializer(serializers.ModelSerializer):
    password = serializers.CharField(write_only=True)

    class Meta:
        model = User
        fields = ('id', 'username', 'email', 'password')

    def create(self, validated_data):
        user = User.objects.create_user(
            username=validated_data['username'],
            email=validated_data.get('email', ''),
            password=validated_data['password']
        )
        return user

class LoginSerializer(serializers.Serializer):
    username = serializers.CharField()
    password = serializers.CharField(write_only=True)


class BetaSignupSerializer(serializers.Serializer):
    name = serializers.CharField(max_length=120)
    email = serializers.EmailField()
    city = serializers.CharField(max_length=120, required=False, allow_blank=True, default='')
    motorcycle = serializers.CharField(max_length=150, required=False, allow_blank=True, default='')
    riding_style = serializers.CharField(max_length=80, required=False, allow_blank=True, default='Weekend Touring')
    device = serializers.CharField(max_length=150, required=False, allow_blank=True, default='')
    notes = serializers.CharField(required=False, allow_blank=True, default='')
    consent = serializers.BooleanField(default=True)

    def validate_name(self, value):
        cleaned = value.strip()
        if not cleaned:
            raise serializers.ValidationError('Rider name is required.')
        return cleaned

    def validate_email(self, value):
        return value.strip().lower()

    def validate_consent(self, value):
        if not value:
            raise serializers.ValidationError('Beta testing consent is required.')
        return value

    def to_representation(self, instance):
        if isinstance(instance, BetaSignup):
            return {
                'pass_id': instance.pass_id,
                'name': instance.name,
                'email': instance.email,
                'city': instance.city,
                'motorcycle': instance.motorcycle,
                'riding_style': instance.riding_style,
                'device': instance.device,
                'notes': instance.notes,
                'created_at': instance.created_at.isoformat(),
            }
        return super().to_representation(instance)
