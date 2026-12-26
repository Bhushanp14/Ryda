"""
Management command to recalculate Discover feed time-decay scores for posts
from the last 7 days and store them in Redis sorted sets (global + per-city).

Intended to run every 5 minutes via cron / systemd timer / Task Scheduler:
    */5 * * * * python manage.py refresh_discover_scores
"""
from django.core.management.base import BaseCommand
from apps.community.ranking import recalculate_discover_scores


class Command(BaseCommand):
    help = "Recalculate 7-day Discover feed scores in Redis sorted sets."

    def handle(self, *args, **options):
        count = recalculate_discover_scores()
        self.stdout.write(
            self.style.SUCCESS(f"Recalculated Discover scores for {count} post(s).")
        )
