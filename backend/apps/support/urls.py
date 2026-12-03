from django.urls import path
from .views import BetaFeedbackListCreateView

urlpatterns = [
    path('', BetaFeedbackListCreateView.as_view(), name='feedback-list-create'),
]
