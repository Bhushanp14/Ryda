from django.contrib import admin
from django.urls import path, include
from django.conf import settings
from django.conf.urls.static import static
from apps.accounts.views import AccountDeletionWebPageView, BetaSignupView
from apps.community.admin_portal import ryda_admin_dashboard, ryda_admin_login, ryda_admin_logout
from rest_framework import views, permissions
from rest_framework.response import Response

class AssetLinksView(views.APIView):
    permission_classes = [permissions.AllowAny]

    def get(self, request):
        asset_links = [
            {
                "relation": ["delegate_permission/common.handle_all_urls"],
                "target": {
                    "namespace": "android_app",
                    "package_name": "com.ryda.app",
                    "sha256_cert_fingerprints": [
                        "FA:C6:17:45:DC:09:03:78:6F:B9:ED:E6:2A:96:2B:39:9F:73:48:F0:BB:6F:89:9B:83:32:66:75:91:03:3B:9C"
                    ]
                }
            }
        ]
        return Response(asset_links, status=200)

urlpatterns = [
    path('admin/', admin.site.urls),
    path('ryda-admin/login/', ryda_admin_login, name='ryda-admin-login'),
    path('ryda-admin/logout/', ryda_admin_logout, name='ryda-admin-logout'),
    path('ryda-admin/', ryda_admin_dashboard, name='ryda-admin-dashboard'),
    path('.well-known/assetlinks.json', AssetLinksView.as_view(), name='assetlinks-json'),
    path('privacy/delete-account/', AccountDeletionWebPageView.as_view(), name='privacy-delete-account'),
    path('api/v1/beta-signup/', BetaSignupView.as_view(), name='beta-signup'),
    path('api/beta-signup', BetaSignupView.as_view(), name='beta-signup-alias'),
    path('api/beta-signup/', BetaSignupView.as_view(), name='beta-signup-alias-slash'),
    path('api/v1/auth/', include('apps.accounts.urls')),
    path('api/v1/profile/', include('apps.profiles.urls')),
    path('api/v1/garage/', include('apps.garage.urls')),
    path('api/v1/rides/', include('apps.rides.urls')),
    path('api/v1/community/', include('apps.community.urls')),
    path('api/v1/clubs/', include('apps.clubs.urls')),
    path('api/v1/achievements/', include('apps.achievements.urls')),
    path('api/v1/notifications/', include('apps.notifications.urls')),
    path('api/v1/support/', include('apps.support.urls')),
]

if settings.DEBUG:
    urlpatterns += static(settings.MEDIA_URL, document_root=settings.MEDIA_ROOT)
