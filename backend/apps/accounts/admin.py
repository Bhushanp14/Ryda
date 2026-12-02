from django.contrib import admin
from .models import BetaSignup


@admin.register(BetaSignup)
class BetaSignupAdmin(admin.ModelAdmin):
    list_display = ('pass_id', 'name', 'email', 'motorcycle', 'city', 'riding_style', 'created_at')
    list_filter = ('riding_style', 'created_at')
    search_fields = ('pass_id', 'name', 'email', 'motorcycle', 'city')
    readonly_fields = ('pass_id', 'created_at')
    ordering = ('-created_at',)
