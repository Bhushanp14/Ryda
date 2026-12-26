from django.urls import path
from .views import (
    PostFeedView,
    PostDetailView,
    PostLikeToggleView,
    PostCommentsView,
    PostReportView,
    PostShareLogView,
    PostHideView,
    PostViewLogView,
    RiderFollowToggleView,
    RiderBlockView,
)

urlpatterns = [
    path('feed/', PostFeedView.as_view(), name='community-feed'),
    path('posts/', PostFeedView.as_view(), name='community-posts-create'),
    path('posts/views/', PostViewLogView.as_view(), name='community-posts-views'),
    path('posts/<uuid:post_id>/', PostDetailView.as_view(), name='community-post-detail'),
    path('posts/<uuid:post_id>/like/', PostLikeToggleView.as_view(), name='community-post-like'),
    path('posts/<uuid:post_id>/comments/', PostCommentsView.as_view(), name='community-post-comments'),
    path('posts/<uuid:post_id>/report/', PostReportView.as_view(), name='community-post-report'),
    path('posts/<uuid:post_id>/share/', PostShareLogView.as_view(), name='community-post-share'),
    path('posts/<uuid:post_id>/hide/', PostHideView.as_view(), name='community-post-hide'),
    path('riders/<int:user_id>/follow/', RiderFollowToggleView.as_view(), name='community-rider-follow'),
    path('riders/<int:user_id>/block/', RiderBlockView.as_view(), name='community-rider-block'),
]
