from rest_framework import generics, permissions, status
from rest_framework.response import Response
from .models import BetaFeedback
from .serializers import BetaFeedbackSerializer


class BetaFeedbackListCreateView(generics.ListCreateAPIView):
    serializer_class = BetaFeedbackSerializer
    permission_classes = [permissions.IsAuthenticatedOrReadOnly]

    def get_queryset(self):
        if self.request.user.is_staff:
            return BetaFeedback.objects.all()
        if self.request.user.is_authenticated:
            return BetaFeedback.objects.filter(user=self.request.user)
        return BetaFeedback.objects.none()

    def perform_create(self, serializer):
        user = self.request.user if self.request.user.is_authenticated else None
        serializer.save(user=user)
