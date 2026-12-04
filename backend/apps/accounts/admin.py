from django.contrib import admin
from .models import BetaSignup, UserSocialAuth


@admin.register(BetaSignup)
class BetaSignupAdmin(admin.ModelAdmin):
    list_display = ('pass_id', 'name', 'email', 'motorcycle', 'city', 'riding_style', 'created_at')
    list_filter = ('riding_style', 'created_at')
    search_fields = ('pass_id', 'name', 'email', 'motorcycle', 'city')
    readonly_fields = ('pass_id', 'created_at')
    ordering = ('-created_at',)


@admin.register(UserSocialAuth)
class UserSocialAuthAdmin(admin.ModelAdmin):
    list_display = ('provider', 'uid', 'user', 'email', 'created_at')
    search_fields = ('uid', 'user__username', 'email')
    list_filter = ('provider', 'created_at')

