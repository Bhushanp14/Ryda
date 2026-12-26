from datetime import timedelta
from django.test import TestCase
from django.contrib.auth.models import User
from django.utils import timezone
from rest_framework.test import APIClient
from rest_framework import status
from apps.community.models import (
    EngagementEventType,
    HiddenPost,
    Post,
    PostEngagementLog,
    PostLike,
    RiderFollow,
)
from apps.community.ranking import (
    compute_time_decay_score,
    enforce_max_consecutive_author,
    recalculate_discover_scores,
)
from apps.profiles.models import RiderProfile

class CommunityApiTests(TestCase):
    def setUp(self):
        self.client = APIClient()
        self.user1 = User.objects.create_user(username='rider1', email='r1@test.com', password='Password123!')
        self.user2 = User.objects.create_user(username='rider2', email='r2@test.com', password='Password123!')
        self.post1 = Post.objects.create(author=self.user2, caption='Ghat blast test')
        self.client.force_authenticate(user=self.user1)

    def test_feed_listing(self):
        # Following tab returns empty when user follows nobody
        res_empty = self.client.get('/api/v1/community/feed/?tab=following')
        self.assertEqual(res_empty.status_code, status.HTTP_200_OK)
        self.assertEqual(len(res_empty.data), 0)

        # Discover tab returns all posts
        res_discover = self.client.get('/api/v1/community/feed/?tab=discover')
        self.assertEqual(res_discover.status_code, status.HTTP_200_OK)
        self.assertGreaterEqual(len(res_discover.data), 1)

        # Following tab returns followed user's post once followed
        RiderFollow.objects.create(follower=self.user1, following=self.user2)
        res_following = self.client.get('/api/v1/community/feed/?tab=following')
        self.assertEqual(res_following.status_code, status.HTTP_200_OK)
        self.assertEqual(len(res_following.data), 1)

    def test_like_toggle(self):
        # Like
        res1 = self.client.post(f'/api/v1/community/posts/{self.post1.id}/like/')
        self.assertEqual(res1.status_code, status.HTTP_200_OK)
        self.assertTrue(res1.data['is_liked'])
        self.assertEqual(res1.data['likes_count'], 1)

        # Unlike
        res2 = self.client.post(f'/api/v1/community/posts/{self.post1.id}/like/')
        self.assertEqual(res2.status_code, status.HTTP_200_OK)
        self.assertFalse(res2.data['is_liked'])
        self.assertEqual(res2.data['likes_count'], 0)

    def test_follow_toggle(self):
        res1 = self.client.post(f'/api/v1/community/riders/{self.user2.id}/follow/')
        self.assertEqual(res1.status_code, status.HTTP_200_OK)
        self.assertTrue(res1.data['is_following'])

        res2 = self.client.post(f'/api/v1/community/riders/{self.user2.id}/follow/')
        self.assertEqual(res2.status_code, status.HTTP_200_OK)
        self.assertFalse(res2.data['is_following'])

    def test_discover_time_decay_city_boost_older_fallback_and_diversity(self):
        RiderProfile.objects.create(user=self.user1, display_name='Rider 1', city='Mumbai')
        RiderProfile.objects.create(user=self.user2, display_name='Rider 2', city='Mumbai')
        user3 = User.objects.create_user(username='rider3', email='r3@test.com', password='Password123!')
        RiderProfile.objects.create(user=user3, display_name='Rider 3', city='Pune')
        user4 = User.objects.create_user(username='rider4', email='r4@test.com', password='Password123!')
        RiderProfile.objects.create(user=user4, display_name='Rider 4', city='Delhi')

        # Formula verification
        s_plain = compute_time_decay_score(likes_count=2, comments_count=1, age_hours=0.0, same_city=False)
        s_city = compute_time_decay_score(likes_count=2, comments_count=1, age_hours=0.0, same_city=True)
        self.assertAlmostEqual(s_plain, (1 + 2 + 2 * 1) / (2.0 ** 1.5), places=6)
        self.assertAlmostEqual(s_city, s_plain * 1.3, places=6)

        # Older posts (>7 days) by user4 should come after 7-day posts, newest-first
        old_newer = Post.objects.create(author=user4, caption='Old newer')
        old_older = Post.objects.create(author=user4, caption='Old older')
        Post.objects.filter(id=old_newer.id).update(created_at=timezone.now() - timedelta(days=10))
        Post.objects.filter(id=old_older.id).update(created_at=timezone.now() - timedelta(days=20))

        # Fresh 7-day posts: 1 in Mumbai (user2), 2 in Pune (user3)
        p_mumbai = self.post1
        p_pune_1 = Post.objects.create(author=user3, caption='Pune 1')
        p_pune_2 = Post.objects.create(author=user3, caption='Pune 2')

        recalculate_discover_scores()
        res = self.client.get('/api/v1/community/feed/?tab=discover')
        self.assertEqual(res.status_code, status.HTTP_200_OK)
        ids = [item['id'] for item in res.data]

        # Mumbai post boosted 1.3x should rank before equal-engagement Pune posts for Mumbai rider1
        self.assertEqual(ids[0], str(p_mumbai.id))

        # Older posts (>7 days) come after ranked 7-day posts, newest-first
        idx_old_newer = ids.index(str(old_newer.id))
        idx_old_older = ids.index(str(old_older.id))
        self.assertLess(idx_old_newer, idx_old_older)
        self.assertGreater(idx_old_newer, ids.index(str(p_pune_1.id)))
        self.assertGreater(idx_old_newer, ids.index(str(p_pune_2.id)))

        # Verify max 2 consecutive posts per rider on a streak of 4 posts by user3 + 1 by user4
        p_pune_3 = Post.objects.create(author=user3, caption='Pune 3')
        p_pune_4 = Post.objects.create(author=user3, caption='Pune 4')
        Post.objects.filter(id=p_pune_3.id).update(created_at=timezone.now() - timedelta(minutes=1))
        Post.objects.filter(id=p_pune_4.id).update(created_at=timezone.now() - timedelta(minutes=2))
        recalculate_discover_scores()
        res2 = self.client.get('/api/v1/community/feed/?tab=discover')
        authors = [item['author_id'] for item in res2.data]
        for i in range(len(authors) - 2):
            self.assertFalse(
                authors[i] == authors[i + 1] == authors[i + 2],
                f"Found 3 consecutive posts by author {authors[i]} in {authors}",
            )

    def test_engagement_logging_and_hide(self):
        # View log
        res_v = self.client.post('/api/v1/community/posts/views/', {'post_ids': [str(self.post1.id)], 'tab': 'discover'}, format='json')
        self.assertEqual(res_v.status_code, status.HTTP_200_OK)
        self.assertEqual(res_v.data['logged'], 1)

        # Like, comment, share logs
        self.client.post(f'/api/v1/community/posts/{self.post1.id}/like/')
        self.client.post(f'/api/v1/community/posts/{self.post1.id}/comments/', {'text': 'Nice ride!'}, format='json')
        self.client.post(f'/api/v1/community/posts/{self.post1.id}/share/', {'channel': 'whatsapp'}, format='json')

        # Hide post + log
        res_h = self.client.post(f'/api/v1/community/posts/{self.post1.id}/hide/')
        self.assertEqual(res_h.status_code, status.HTTP_200_OK)
        self.assertTrue(HiddenPost.objects.filter(user=self.user1, post=self.post1).exists())

        # Hidden post is excluded from Discover
        res_feed = self.client.get('/api/v1/community/feed/?tab=discover')
        self.assertNotIn(str(self.post1.id), [p['id'] for p in res_feed.data])

        logged_types = set(
            PostEngagementLog.objects.filter(user=self.user1, post=self.post1).values_list('event_type', flat=True)
        )
        self.assertEqual(
            logged_types,
            {
                EngagementEventType.VIEW,
                EngagementEventType.LIKE,
                EngagementEventType.COMMENT,
                EngagementEventType.SHARE,
                EngagementEventType.HIDE,
            },
        )
