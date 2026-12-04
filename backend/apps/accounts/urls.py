from django.urls import path
from .views import RegisterView, LoginView, LogoutView, DeleteAccountView, GoogleAuthView, GoogleLinkAccountView

urlpatterns = [
    path('register/', RegisterView.as_view(), name='register'),
    path('login/', LoginView.as_view(), name='login'),
    path('google/', GoogleAuthView.as_view(), name='auth-google'),
    path('google/link/', GoogleLinkAccountView.as_view(), name='auth-google-link'),
    path('logout/', LogoutView.as_view(), name='logout'),
    path('delete-account/', DeleteAccountView.as_view(), name='delete-account'),
]
