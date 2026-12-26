"""
Optional Celery task for 5-minute periodic recalculation of Discover feed scores.
If Celery is installed and configured, schedule `refresh_discover_scores_task`
every 300 seconds in CELERY_BEAT_SCHEDULE.
"""
from .ranking import recalculate_discover_scores

try:
    from celery import shared_task

    @shared_task(name="community.refresh_discover_scores")
    def refresh_discover_scores_task():
        return recalculate_discover_scores()
except ImportError:
    def refresh_discover_scores_task():
        return recalculate_discover_scores()
