"""
Discover Feed Time-Decay Ranking & Redis Sorted Set Cache.

Formula (v1):
    base_score = (1 + likes + 2 * comments) / (age_in_hours + 2) ** 1.5
    city_boost = 1.3 if post_author_city == rider_city else 1.0
    score = base_score * city_boost

Ranked window: posts from the last 7 days, recalculated every 5 minutes
(via `python manage.py refresh_discover_scores` or Celery beat) and stored
in Redis sorted sets (one global set + one set per normalized city).
Falls back to an in-process sorted set mirror when REDIS_URL is unset.
"""
import time
from datetime import timedelta
from typing import Iterable, List, Optional

from django.conf import settings
from django.db.models import Count, Q
from django.utils import timezone

from .models import ModerationStatus, Post

RANK_WINDOW_DAYS = 7
CITY_BOOST_FACTOR = 1.3
REFRESH_STALE_SECONDS = 300  # 5 minutes
REDIS_TTL_SECONDS = 600      # 10 minutes safety TTL

GLOBAL_SET_KEY = "discover:feed:global"
CITY_SET_PREFIX = "discover:feed:city:"
LAST_REFRESH_KEY = "discover:feed:last_refreshed"

# In-process fallback when REDIS_URL is not configured or unreachable:
# { key: [(post_id_str, score), ...] sorted descending by score }
_LOCAL_ZSETS = {}
_LOCAL_LAST_REFRESH = 0.0


def normalize_city(city: Optional[str]) -> str:
    if not city:
        return ""
    return city.strip().lower()


def compute_time_decay_score(
    likes_count: int,
    comments_count: int,
    age_hours: float,
    same_city: bool = False,
) -> float:
    safe_age = max(0.0, float(age_hours))
    base = (1.0 + float(likes_count) + 2.0 * float(comments_count)) / ((safe_age + 2.0) ** 1.5)
    return base * (CITY_BOOST_FACTOR if same_city else 1.0)


def _get_redis_client():
    redis_url = getattr(settings, "REDIS_URL", "")
    if not redis_url:
        return None
    try:
        import redis
        client = redis.from_url(redis_url, decode_responses=True)
        client.ping()
        return client
    except Exception:
        return None


def recalculate_discover_scores(now=None) -> int:
    """
    Recalculate time-decay scores for all eligible posts from the last 7 days
    and write them to:
      - `discover:feed:global`
      - `discover:feed:city:<normalized_city>` for each city present
    Returns the number of posts scored.
    """
    global _LOCAL_LAST_REFRESH

    now = now or timezone.now()
    cutoff = now - timedelta(days=RANK_WINDOW_DAYS)

    posts = (
        Post.objects.filter(
            moderation_status=ModerationStatus.APPROVED,
            created_at__gte=cutoff,
        )
        .filter(Q(club__isnull=True) | Q(club__policy="OPEN"))
        .select_related("author__rider_profile")
        .annotate(
            likes_total=Count("likes", distinct=True),
            comments_total=Count("comments", distinct=True),
        )
    )

    post_rows = []
    cities = set()
    for p in posts:
        age_hours = max(0.0, (now - p.created_at).total_seconds() / 3600.0)
        try:
            author_city = normalize_city(p.author.rider_profile.city)
        except Exception:
            author_city = ""
        if author_city:
            cities.add(author_city)
        post_rows.append((str(p.id), p.likes_total, p.comments_total, age_hours, author_city))

    global_mapping = {}
    city_mappings = {c: {} for c in cities}

    for pid, likes_total, comments_total, age_hours, author_city in post_rows:
        base_score = compute_time_decay_score(likes_total, comments_total, age_hours, same_city=False)
        global_mapping[pid] = base_score
        for c in cities:
            city_mappings[c][pid] = base_score * CITY_BOOST_FACTOR if author_city == c else base_score

    # Update in-process mirror (always kept warm as fallback)
    _LOCAL_ZSETS.clear()
    _LOCAL_ZSETS[GLOBAL_SET_KEY] = sorted(global_mapping.items(), key=lambda kv: kv[1], reverse=True)
    for c, mapping in city_mappings.items():
        _LOCAL_ZSETS[f"{CITY_SET_PREFIX}{c}"] = sorted(mapping.items(), key=lambda kv: kv[1], reverse=True)
    _LOCAL_LAST_REFRESH = time.time()

    # Write to Redis sorted sets if REDIS_URL is configured
    client = _get_redis_client()
    if client is not None:
        try:
            pipe = client.pipeline()
            pipe.delete(GLOBAL_SET_KEY)
            if global_mapping:
                pipe.zadd(GLOBAL_SET_KEY, global_mapping)
                pipe.expire(GLOBAL_SET_KEY, REDIS_TTL_SECONDS)

            # Remove stale city keys from previous runs
            for old_key in client.scan_iter(f"{CITY_SET_PREFIX}*"):
                pipe.delete(old_key)

            for c, mapping in city_mappings.items():
                key = f"{CITY_SET_PREFIX}{c}"
                if mapping:
                    pipe.zadd(key, mapping)
                    pipe.expire(key, REDIS_TTL_SECONDS)

            pipe.set(LAST_REFRESH_KEY, str(time.time()), ex=REDIS_TTL_SECONDS)
            pipe.execute()
        except Exception:
            pass
        finally:
            try:
                client.close()
            except Exception:
                pass

    return len(post_rows)


def _ensure_fresh_scores():
    """
    Ensure sorted sets exist and were refreshed within the last 5 minutes.
    """
    client = _get_redis_client()
    if client is not None:
        try:
            raw_ts = client.get(LAST_REFRESH_KEY)
            if raw_ts is not None and (time.time() - float(raw_ts)) < REFRESH_STALE_SECONDS:
                return
        except Exception:
            pass
        finally:
            try:
                client.close()
            except Exception:
                pass

    if (time.time() - _LOCAL_LAST_REFRESH) >= REFRESH_STALE_SECONDS or GLOBAL_SET_KEY not in _LOCAL_ZSETS:
        recalculate_discover_scores()


def get_ranked_discover_post_ids(city: Optional[str] = None, limit: int = 200) -> List[str]:
    """
    Return ordered post UUID strings from the city-specific sorted set if available,
    otherwise from the global sorted set.
    """
    _ensure_fresh_scores()
    norm_city = normalize_city(city)
    target_key = f"{CITY_SET_PREFIX}{norm_city}" if norm_city else GLOBAL_SET_KEY

    client = _get_redis_client()
    if client is not None:
        try:
            ids = client.zrevrange(target_key, 0, limit - 1)
            if not ids and norm_city:
                ids = client.zrevrange(GLOBAL_SET_KEY, 0, limit - 1)
            if ids:
                return list(ids)
        except Exception:
            pass
        finally:
            try:
                client.close()
            except Exception:
                pass

    entries = _LOCAL_ZSETS.get(target_key)
    if entries is None and norm_city:
        entries = _LOCAL_ZSETS.get(GLOBAL_SET_KEY)
    return [pid for pid, _ in (entries or [])[:limit]]


def enforce_max_consecutive_author(posts: Iterable[Post], max_consecutive: int = 2) -> List[Post]:
    """
    Reorder/filter a post sequence so that no more than `max_consecutive` posts
    from the same rider appear in a row, while preserving relative rank order.
    """
    result: List[Post] = []
    deferred: List[Post] = []

    def can_append(candidate: Post) -> bool:
        if len(result) < max_consecutive:
            return True
        return any(p.author_id != candidate.author_id for p in result[-max_consecutive:])

    for post in posts:
        # First drain any deferred posts that are now eligible
        progress = True
        while progress and deferred:
            progress = False
            for idx, d in enumerate(deferred):
                if can_append(d):
                    result.append(deferred.pop(idx))
                    progress = True
                    break

        if can_append(post):
            result.append(post)
        else:
            deferred.append(post)

    # Final pass over deferred posts to place any that can still fit
    progress = True
    while progress and deferred:
        progress = False
        for idx, d in enumerate(deferred):
            if can_append(d):
                result.append(deferred.pop(idx))
                progress = True
                break

    return result
