from django.contrib import messages
from django.contrib.auth import authenticate, login, logout
from django.contrib.auth.models import User
from django.shortcuts import get_object_or_404, redirect, render
from django.utils import timezone
from django.views.decorators.http import require_http_methods

from apps.clubs.models import Club
from apps.rides.models import Ride
from apps.support.models import BetaFeedback

from .models import (
    AdminAlert,
    ModerationStatus,
    Post,
    PostReport,
    ReportStatus,
    RiderBlock,
)


def _is_admin(user):
    return bool(user and user.is_authenticated and user.is_active and (user.is_staff or user.is_superuser))


@require_http_methods(["GET", "POST"])
def ryda_admin_login(request):
    if _is_admin(request.user):
        return redirect('ryda-admin-dashboard')

    error = None
    if request.method == "POST":
        username = (request.POST.get("username") or "").strip()
        password = request.POST.get("password") or ""
        user = authenticate(request, username=username, password=password)
        if user is None:
            error = "Invalid username or password."
        elif not (user.is_staff or user.is_superuser):
            error = "Access denied. Admin privileges required."
        elif not user.is_active:
            error = "This admin account is disabled."
        else:
            login(request, user)
            next_url = request.GET.get("next") or request.POST.get("next") or "ryda-admin-dashboard"
            return redirect(next_url)

    return render(request, "ryda_admin/login.html", {"error": error})


@require_http_methods(["POST", "GET"])
def ryda_admin_logout(request):
    logout(request)
    return redirect("ryda-admin-login")


@require_http_methods(["GET", "POST"])
def ryda_admin_dashboard(request):
    if not _is_admin(request.user):
        return redirect(f"/ryda-admin/login/?next={request.path}")

    if request.method == "POST":
        action = request.POST.get("action", "")
        now = timezone.now()

        if action in ("approve", "remove", "delete"):
            post_id = request.POST.get("post_id")
            post = get_object_or_404(Post, id=post_id)

            if action == "approve":
                post.moderation_status = ModerationStatus.APPROVED
                post.save(update_fields=["moderation_status", "updated_at"])
                PostReport.objects.filter(post=post, status=ReportStatus.PENDING).update(
                    status=ReportStatus.APPROVED,
                    reviewed_by=request.user,
                    reviewed_at=now,
                )
                AdminAlert.objects.filter(post=post, is_resolved=False).update(
                    is_resolved=True,
                    resolved_by=request.user,
                    resolved_at=now,
                )
                messages.success(request, f"Post by @{post.author.username} approved and restored to Explore feed.")

            elif action == "remove":
                post.moderation_status = ModerationStatus.REMOVED
                post.save(update_fields=["moderation_status", "updated_at"])
                PostReport.objects.filter(post=post, status=ReportStatus.PENDING).update(
                    status=ReportStatus.REMOVED,
                    reviewed_by=request.user,
                    reviewed_at=now,
                )
                AdminAlert.objects.filter(post=post, is_resolved=False).update(
                    is_resolved=True,
                    resolved_by=request.user,
                    resolved_at=now,
                )
                messages.warning(request, f"Post by @{post.author.username} kept hidden (Removed).")

            elif action == "delete":
                author_name = post.author.username
                post.delete()
                messages.success(request, f"Post by @{author_name} permanently deleted.")

        elif action == "unblock":
            block_id = request.POST.get("block_id")
            block = get_object_or_404(RiderBlock, id=block_id)
            block.delete()
            messages.info(request, "Rider block removed.")

        elif action == "resolve_feedback":
            fb_id = request.POST.get("feedback_id")
            fb = get_object_or_404(BetaFeedback, id=fb_id)
            fb.is_resolved = True
            fb.save(update_fields=["is_resolved"])
            messages.success(request, f"Feedback '{fb.title}' marked resolved.")

        tab = request.POST.get("tab") or request.GET.get("tab") or "alerts"
        return redirect(f"/ryda-admin/?tab={tab}")

    active_tab = request.GET.get("tab", "alerts")

    pending_alerts = (
        AdminAlert.objects.filter(is_resolved=False)
        .select_related("post", "post__author", "post__club", "post__ride", "report", "report__reporter")
    )
    all_reports = (
        PostReport.objects.all()
        .select_related("post", "post__author", "post__club", "reporter", "reviewed_by")
    )
    hidden_posts = (
        Post.objects.filter(moderation_status=ModerationStatus.UNDER_REVIEW)
        .select_related("author", "club", "ride")
        .prefetch_related("reports", "reports__reporter")
    )
    rider_blocks = RiderBlock.objects.all().select_related("blocker", "blocked_user")
    open_feedbacks = BetaFeedback.objects.filter(is_resolved=False).select_related("user")

    stats = {
        "pending_alerts": pending_alerts.count(),
        "hidden_posts": hidden_posts.count(),
        "total_blocks": rider_blocks.count(),
        "open_feedbacks": open_feedbacks.count(),
        "total_users": User.objects.count(),
        "total_clubs": Club.objects.count(),
        "total_rides": Ride.objects.count(),
    }

    return render(
        request,
        "ryda_admin/dashboard.html",
        {
            "active_tab": active_tab,
            "stats": stats,
            "pending_alerts": pending_alerts,
            "hidden_posts": hidden_posts,
            "all_reports": all_reports[:100],
            "rider_blocks": rider_blocks[:100],
            "open_feedbacks": open_feedbacks[:50],
        },
    )
