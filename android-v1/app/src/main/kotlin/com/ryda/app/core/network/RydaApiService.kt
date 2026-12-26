package com.ryda.app.core.network

import com.ryda.app.core.models.*
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

object LenientIdSerializer : KSerializer<String> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("LenientId", PrimitiveKind.STRING)
    override fun serialize(encoder: Encoder, value: String) = encoder.encodeString(value)
    override fun deserialize(decoder: Decoder): String {
        return try {
            val jsonDecoder = decoder as? JsonDecoder
            if (jsonDecoder != null) {
                val element = jsonDecoder.decodeJsonElement()
                if (element is JsonPrimitive) {
                    element.content
                } else {
                    element.toString()
                }
            } else {
                decoder.decodeString()
            }
        } catch (_: Exception) {
            ""
        }
    }
}

// ── Request/Response DTOs ─────────────────────────────────────────────────────

@Serializable
data class RegisterRequest(val username: String, val email: String = "", val password: String)

@Serializable
data class LoginRequest(val username: String, val password: String)

@Serializable
data class TokenResponse(
    val token: String? = null,
    @SerialName("user_id") val userId: Int = 0,
    val username: String? = null,
    val email: String? = null,
    @SerialName("email_verified") val emailVerified: Boolean = false,
    val message: String? = null
)

@Serializable
data class RideRequest(
    val id: String,           // client UUID
    val title: String,
    @SerialName("start_time") val startTime: String,
    @SerialName("end_time") val endTime: String? = null,
    @SerialName("motorcycle") val motorcycleId: String? = null,
    @SerialName("motorcycle_id") val motorcycleIdAlias: String? = null,
    @SerialName("is_private") val isPrivate: Boolean = true,
    @SerialName("total_distance_meters") val totalDistanceMeters: Double = 0.0,
    @SerialName("moving_time_seconds") val movingTimeSeconds: Long = 0L,
    @SerialName("elapsed_time_seconds") val elapsedTimeSeconds: Long = 0L,
    @SerialName("max_speed_kmh") val maxSpeedKmh: Double = 0.0,
    @SerialName("avg_speed_kmh") val avgSpeedKmh: Double = 0.0,
    @SerialName("elevation_gain_meters") val elevationGainMeters: Double = 0.0,
    @SerialName("elevation_loss_meters") val elevationLossMeters: Double = 0.0,
    @SerialName("club_ride_session") val clubRideSessionId: String? = null
)

@Serializable
data class RideResponse(
    val id: String = "",
    @SerialName("motorcycle") val motorcycleId: String? = null,
    @SerialName("motorcycle_name") val motorcycleName: String? = null,
    val title: String = "",
    val status: String = "COMPLETED",
    @SerialName("start_time") val startTime: String = "",
    @SerialName("end_time") val endTime: String? = null,
    @SerialName("total_distance_meters") val totalDistanceMeters: Double = 0.0,
    @SerialName("total_distance_km") val totalDistanceKm: Double = 0.0,
    @SerialName("moving_time_seconds") val movingTimeSeconds: Long = 0L,
    @SerialName("elapsed_time_seconds") val elapsedTimeSeconds: Long = 0L,
    @SerialName("max_speed_kmh") val maxSpeedKmh: Double = 0.0,
    @SerialName("avg_speed_kmh") val avgSpeedKmh: Double = 0.0,
    @SerialName("elevation_gain_meters") val elevationGainMeters: Double = 0.0,
    @SerialName("elevation_loss_meters") val elevationLossMeters: Double = 0.0,
    @SerialName("is_private") val isPrivate: Boolean = true,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("club_ride_session") val clubRideSessionId: String? = null,
    val points: List<GpsPointDto> = emptyList(),
    val message: String = ""
)

@Serializable
data class GpsPointDto(
    val latitude: Double,
    val longitude: Double,
    val altitude: Double = 0.0,
    @SerialName("speed_kmh") val speedKmh: Double = 0.0,
    val accuracy: Float = 0f,
    val timestamp: String,
    @SerialName("sequence_number") val sequenceNumber: Int
)

@Serializable
data class BatchPointsRequest(
    val points: List<GpsPointDto>,
    @SerialName("batch_id") val batchId: String,
    @SerialName("batch_index") val batchIndex: Int,
    @SerialName("sequence_start") val sequenceStart: Int,
    @SerialName("sequence_end") val sequenceEnd: Int
)

@Serializable
data class BatchPointsResponse(
    val count: Int = 0,
    @SerialName("total_saved") val totalSaved: Int = 0,
    val message: String = "",
    @SerialName("batch_id") val batchId: String = ""
)

@Serializable
data class CompleteRideRequest(
    @SerialName("end_time") val endTime: String,
    @SerialName("total_distance_meters") val totalDistanceMeters: Double = 0.0,
    @SerialName("moving_time_seconds") val movingTimeSeconds: Long = 0L,
    @SerialName("elapsed_time_seconds") val elapsedTimeSeconds: Long = 0L,
    @SerialName("max_speed_kmh") val maxSpeedKmh: Double = 0.0,
    @SerialName("avg_speed_kmh") val avgSpeedKmh: Double = 0.0,
    @SerialName("elevation_gain_meters") val elevationGainMeters: Double = 0.0,
    @SerialName("elevation_loss_meters") val elevationLossMeters: Double = 0.0,
    @SerialName("expected_points_count") val expectedPointsCount: Int = 0,
    @SerialName("expected_batches_count") val expectedBatchesCount: Int = 0
)

@Serializable
data class MotorcycleRequest(
    val brand: String = "",
    val make: String = "",
    val model: String,
    val year: Int,
    val nickname: String? = null,
    @SerialName("engine_cc") val engineCc: Int = 0,
    @SerialName("is_primary") val isPrimary: Boolean = false
)

@Serializable
data class MotorcycleResponse(
    val id: String,
    val brand: String = "",
    val make: String = "",
    val model: String = "",
    val year: Int = 2024,
    val nickname: String? = null,
    @SerialName("engine_cc") val engineCc: Int = 0,
    @SerialName("is_primary") val isPrimary: Boolean = false
) {
    val displayBrand: String get() = brand.ifBlank { make }
}

@Serializable
data class MotorcycleStatsResponse(
    @SerialName("motorcycle_id") val motorcycleId: String,
    @SerialName("motorcycle_name") val motorcycleName: String,
    @SerialName("total_distance_km") val totalDistanceKm: Double,
    @SerialName("total_distance_meters") val totalDistanceMeters: Double,
    @SerialName("total_rides") val totalRides: Int,
    @SerialName("total_riding_time_seconds") val totalRidingTimeSeconds: Long,
    @SerialName("avg_distance_km") val avgDistanceKm: Double,
    @SerialName("longest_ride_km") val longestRideKm: Double,
    @SerialName("longest_ride_id") val longestRideId: String?,
    @SerialName("longest_ride_title") val longestRideTitle: String?,
    @SerialName("avg_speed_kmh") val avgSpeedKmh: Double,
    @SerialName("monthly_distance") val monthlyDistance: Map<String, Double> = emptyMap(),
    @SerialName("yearly_distance") val yearlyDistance: Map<String, Double> = emptyMap()
)

@Serializable
data class ProfileResponse(
    @Serializable(with = LenientIdSerializer::class) val id: String = "",
    val username: String = "",
    val email: String = "",
    @SerialName("display_name") val displayName: String = "",
    val bio: String = "",
    val city: String = "",
    @SerialName("avatar_url") val avatarUrl: String = "",
    @SerialName("date_joined") val dateJoined: String = "",
    @SerialName("is_profile_public") val isProfilePublic: Boolean = false,
    @SerialName("total_rides") val totalRides: Int = 0,
    @SerialName("total_distance_km") val totalDistanceKm: Double = 0.0,
    @SerialName("total_time_hours") val totalTimeHours: Double = 0.0,
    @SerialName("onboarding_completed") val onboardingCompleted: Boolean = false
)

@Serializable
data class ImageUploadResponse(
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val message: String? = null
)

@Serializable
data class ClubEligibilityResponse(
    val eligible: Boolean = false,
    @SerialName("completed_rides") val completedRides: Int = 0,
    @SerialName("public_posts") val publicPosts: Int = 0,
    @SerialName("needs_rides") val needsRides: Int = 0,
    @SerialName("needs_posts") val needsPosts: Int = 0
)

@Serializable
data class ClubLeaderboardEntry(
    val rank: Int = 1,
    @SerialName("user_id") val userId: Int = 0,
    val username: String = "",
    @SerialName("display_name") val displayName: String = "",
    @SerialName("avatar_url") val avatarUrl: String = "",
    val role: String = "MEMBER",
    @SerialName("distance_km") val distanceKm: Double = 0.0
)

@Serializable
data class ClubLeaderboardResponse(
    @SerialName("club_id") val clubId: String = "",
    @SerialName("club_name") val clubName: String = "",
    val period: String = "monthly",
    val leaderboard: List<ClubLeaderboardEntry> = emptyList()
)

@Serializable
data class GoogleAuthRequest(
    @SerialName("id_token") val idToken: String
)

@Serializable
data class BetaFeedbackRequest(
    @SerialName("feedback_type") val feedbackType: String = "REVIEW",
    val severity: String = "MEDIUM",
    val title: String,
    val description: String,
    val rating: Int = 5,
    @SerialName("device_info") val deviceInfo: String = "",
    @SerialName("app_version") val appVersion: String = "1.0-beta",
    @SerialName("image_url") val imageUrl: String = ""
)

@Serializable
data class BetaFeedbackResponse(
    val id: String,
    val username: String? = null,
    @SerialName("feedback_type") val feedbackType: String = "REVIEW",
    val title: String,
    val description: String,
    val rating: Int = 5,
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class OnboardingRequest(
    @SerialName("display_name") val displayName: String,
    val bio: String = "",
    val city: String = "",
    @SerialName("age_eligibility_confirmed") val ageEligibilityConfirmed: Boolean,
    @SerialName("terms_accepted_version") val termsAcceptedVersion: String = "1.0",
    @SerialName("privacy_acknowledged_version") val privacyAcknowledgedVersion: String = "1.0",
    @SerialName("marketing_consent_opt_in") val marketingConsentOptIn: Boolean = false
)

@Serializable
data class SosAckUserDto(
    @SerialName("user_id") val userId: Int,
    val username: String = "",
    @SerialName("display_name") val displayName: String = ""
)

@Serializable
data class SosEventDto(
    val id: String,
    @SerialName("session_id") val sessionId: String = "",
    @SerialName("user_id") val userId: Int = 0,
    val username: String = "",
    @SerialName("display_name") val displayName: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val accuracy: Float = 0f,
    val status: String = "ACTIVE",
    val timestamp: String = "",
    @SerialName("acknowledged_by") val acknowledgedBy: List<SosAckUserDto> = emptyList()
)

@Serializable
data class SosCreateRequest(
    @SerialName("event_id") val eventId: String? = null,
    val lat: Double,
    val lng: Double,
    val accuracy: Float = 0f
)

@Serializable
data class PostViewsRequest(
    @SerialName("post_ids") val postIds: List<String>,
    val tab: String = "discover"
)

@Serializable
data class OnboardingResponse(
    val message: String = "",
    @SerialName("onboarding_completed") val onboardingCompleted: Boolean = false,
    val profile: ProfileResponse? = null
)

// ── Retrofit interface ────────────────────────────────────────────────────────

interface RydaApiService {

    // Auth
    @POST("auth/register/")
    suspend fun register(@Body body: RegisterRequest): Response<TokenResponse>

    @POST("auth/login/")
    suspend fun login(@Body body: LoginRequest): Response<TokenResponse>

    @POST("auth/google/")
    suspend fun googleAuth(@Body body: GoogleAuthRequest): Response<TokenResponse>

    @GET("profile/onboarding/")
    suspend fun getOnboardingStatus(): Response<OnboardingResponse>

    @POST("profile/onboarding/")
    suspend fun submitOnboarding(@Body body: OnboardingRequest): Response<OnboardingResponse>

    @POST("support/")
    suspend fun submitBetaFeedback(@Body body: BetaFeedbackRequest): Response<BetaFeedbackResponse>

    @POST("auth/logout/")
    suspend fun logout(): Response<Unit>

    @DELETE("auth/delete-account/")
    suspend fun deleteAccount(): Response<Unit>

    @POST("auth/password-reset/request/")
    suspend fun requestPasswordReset(@Body body: Map<String, String>): Response<Map<String, String>>

    @POST("auth/password-reset/confirm/")
    suspend fun confirmPasswordReset(@Body body: Map<String, String>): Response<Map<String, String>>

    @POST("auth/verify-email/")
    suspend fun verifyEmail(@Body body: Map<String, String>): Response<Map<String, String>>

    @POST("auth/resend-verification/")
    suspend fun resendVerificationEmail(@Body body: Map<String, String>): Response<Map<String, String>>

    @GET("auth/verification-status/")
    suspend fun getVerificationStatus(
        @retrofit2.http.Query("email") email: String = "",
        @retrofit2.http.Query("username") username: String = ""
    ): Response<Map<String, Boolean>>

    // Profile
    @GET("profile/me/")
    suspend fun getProfile(): Response<ProfileResponse>

    @PATCH("profile/me/")
    suspend fun patchProfile(@Body body: Map<String, String>): Response<ProfileResponse>

    @GET("profile/export/")
    suspend fun exportData(): Response<okhttp3.ResponseBody>

    @Multipart
    @POST("profile/avatar/")
    suspend fun uploadProfileAvatar(
        @Part avatar: MultipartBody.Part
    ): Response<ImageUploadResponse>

    // Garage
    @GET("garage/motorcycles/")
    suspend fun getMotorcycles(): Response<List<MotorcycleResponse>>

    @GET("garage/motorcycles/{id}/stats/")
    suspend fun getMotorcycleStats(@Path("id") id: String): Response<MotorcycleStatsResponse>

    @POST("garage/motorcycles/")
    suspend fun createMotorcycle(@Body body: MotorcycleRequest): Response<MotorcycleResponse>

    @PATCH("garage/motorcycles/{id}/")
    suspend fun patchMotorcycle(@Path("id") id: String, @Body body: MotorcycleRequest): Response<MotorcycleResponse>

    @DELETE("garage/motorcycles/{id}/")
    suspend fun deleteMotorcycle(@Path("id") id: String): Response<Unit>

    // Rides
    @POST("rides/")
    suspend fun createRide(@Body body: RideRequest): Response<RideResponse>

    @GET("rides/")
    suspend fun listRides(): Response<List<RideResponse>>

    @GET("rides/{id}/")
    suspend fun getRide(@Path("id") id: String): Response<RideResponse>

    @PATCH("rides/{id}/")
    suspend fun patchRide(@Path("id") id: String, @Body body: Map<String, String>): Response<RideResponse>

    @POST("rides/{id}/points/batch/")
    suspend fun uploadPoints(@Path("id") id: String, @Body body: BatchPointsRequest): Response<BatchPointsResponse>

    @POST("rides/{id}/complete/")
    suspend fun completeRide(@Path("id") id: String, @Body body: CompleteRideRequest): Response<RideResponse>

    @GET("rides/{id}/summary/")
    suspend fun getRideSummary(@Path("id") id: String): Response<RideResponse>

    @Multipart
    @POST("rides/{id}/photo/")
    suspend fun uploadRidePhoto(
        @Path("id") id: String,
        @Part photo: MultipartBody.Part
    ): Response<ImageUploadResponse>

    @POST("rides/{id}/photo/")
    suspend fun updateRidePhotoUrl(
        @Path("id") id: String,
        @Body body: Map<String, String>
    ): Response<ImageUploadResponse>

    // ── Phase 5: Community Foundation ──────────────────────────────────────────
    @GET("community/feed/")
    suspend fun getCommunityFeed(
        @Query("tab") tab: String = "following",
        @Query("club_id") clubId: String? = null
    ): Response<List<CommunityPost>>

    @POST("community/feed/")
    suspend fun createCommunityPost(@Body body: PostCreateRequest): Response<CommunityPost>

    @POST("community/posts/{id}/like/")
    suspend fun togglePostLike(@Path("id") id: String): Response<LikeResponse>

    @GET("community/posts/{id}/comments/")
    suspend fun getPostComments(@Path("id") id: String): Response<List<PostComment>>

    @POST("community/posts/{id}/comments/")
    suspend fun addPostComment(@Path("id") id: String, @Body body: Map<String, String>): Response<PostComment>

    @POST("community/riders/{id}/follow/")
    suspend fun toggleRiderFollow(@Path("id") id: Int): Response<FollowResponse>

    @DELETE("community/posts/{id}/")
    suspend fun deleteCommunityPost(@Path("id") id: String): Response<Map<String, String>>

    @POST("community/posts/views/")
    suspend fun logPostViews(@Body body: PostViewsRequest): Response<Map<String, Int>>

    @POST("community/posts/{id}/share/")
    suspend fun logPostShare(
        @Path("id") id: String,
        @Body body: Map<String, String> = mapOf("channel" to "android_share")
    ): Response<Map<String, String>>

    @POST("community/posts/{id}/hide/")
    suspend fun hideCommunityPost(@Path("id") id: String): Response<Map<String, String>>

    @POST("community/posts/{id}/report/")
    suspend fun reportCommunityPost(@Path("id") id: String, @Body body: Map<String, String>): Response<Map<String, String>>

    @POST("community/riders/{id}/block/")
    suspend fun blockRider(@Path("id") id: Int): Response<Map<String, String>>

    // ── Phase 6: Clubs & Organised Events ──────────────────────────────────────
    @GET("clubs/eligibility/")
    suspend fun getClubEligibility(): Response<ClubEligibilityResponse>

    @GET("clubs/")
    suspend fun getClubs(@Query("city") city: String? = null): Response<List<Club>>

    @GET("clubs/{club_id}/leaderboard/")
    suspend fun getClubLeaderboard(@Path("club_id") clubId: String, @Query("period") period: String = "monthly"): Response<ClubLeaderboardResponse>

    @POST("clubs/")
    suspend fun createClub(@Body body: Map<String, String>): Response<Club>

    @GET("clubs/{id}/")
    suspend fun getClubDetail(@Path("id") id: String): Response<Club>

    @PATCH("clubs/{id}/")
    suspend fun updateClubDetails(@Path("id") id: String, @Body body: Map<String, String>): Response<Club>

    @DELETE("clubs/{id}/")
    suspend fun deleteClub(@Path("id") id: String): Response<Map<String, String>>

    @GET("clubs/{club_id}/members/")
    suspend fun getClubMembers(@Path("club_id") clubId: String): Response<List<ClubMemberItem>>

    @PATCH("clubs/{club_id}/members/{user_id}/")
    suspend fun updateClubMemberRole(
        @Path("club_id") clubId: String,
        @Path("user_id") userId: Int,
        @Body body: Map<String, String>
    ): Response<ClubMemberItem>

    @DELETE("clubs/{club_id}/members/{user_id}/")
    suspend fun removeClubMember(
        @Path("club_id") clubId: String,
        @Path("user_id") userId: Int
    ): Response<Map<String, String>>

    @POST("clubs/{club_id}/transfer-leadership/")
    suspend fun transferClubLeadership(
        @Path("club_id") clubId: String,
        @Body body: Map<String, Int>
    ): Response<Map<String, String>>

    @POST("clubs/{id}/join/")
    suspend fun toggleClubMembership(@Path("id") id: String): Response<ClubJoinResponse>

    @POST("clubs/{id}/invite/")
    suspend fun createClubInvite(@Path("id") id: String): Response<Map<String, String>>

    @POST("clubs/{id}/invite/revoke/")
    suspend fun revokeClubInvite(@Path("id") id: String): Response<Map<String, String>>

    @GET("clubs/invite/{token}/")
    suspend fun validateClubInvite(@Path("token") token: String): Response<Map<String, String>>

    @POST("clubs/invite/{token}/accept/")
    suspend fun acceptClubInvite(@Path("token") token: String): Response<ClubInviteAcceptResponse>

    @GET("clubs/{id}/events/")
    suspend fun getClubEvents(@Path("id") id: String): Response<List<RidingEvent>>

    @GET("clubs/events/")
    suspend fun getExploreEvents(): Response<List<RidingEvent>>

    @POST("clubs/events/{id}/rsvp/")
    suspend fun setEventRsvp(@Path("id") id: String, @Body body: Map<String, String>): Response<EventRsvpResponse>

    // ── Club Ride Sessions ────────────────────────────────────────────────────
    @POST("clubs/routes/compute/")
    suspend fun computeClubRideRoutes(
        @Body body: ComputeRouteRequest
    ): Response<ComputeRouteResponse>

    @GET("clubs/{clubId}/rides/")
    suspend fun getClubRides(
        @Path("clubId") clubId: String,
        @Query("status") status: String? = null,
        @Query("section") section: String? = null
    ): Response<List<ClubRideSession>>

    @POST("clubs/{clubId}/rides/")
    suspend fun createClubRide(
        @Path("clubId") clubId: String,
        @Body body: CreateClubRideRequest
    ): Response<ClubRideSession>

    @GET("clubs/{clubId}/rides/{sessionId}/")
    suspend fun getClubRideDetail(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String
    ): Response<ClubRideSession>

    @POST("clubs/{clubId}/rides/{sessionId}/join/")
    suspend fun joinClubRide(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String
    ): Response<ClubRideJoinResponse>

    @POST("clubs/{clubId}/rides/{sessionId}/leave/")
    suspend fun leaveClubRide(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String
    ): Response<ClubRideJoinResponse>

    @POST("clubs/{clubId}/rides/{sessionId}/ready/")
    suspend fun markClubRideReady(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String
    ): Response<ClubRideReadyResponse>

    @GET("clubs/{clubId}/rides/{sessionId}/participants/")
    suspend fun getClubRideParticipants(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String
    ): Response<List<ClubRideParticipant>>

    @POST("clubs/{clubId}/rides/{sessionId}/verify/{userId}/")
    suspend fun verifyClubRideParticipant(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String,
        @Path("userId") userId: Int
    ): Response<ClubRideVerifyResponse>

    @POST("clubs/{clubId}/rides/{sessionId}/absent/{userId}/")
    suspend fun markClubRideParticipantAbsent(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String,
        @Path("userId") userId: Int
    ): Response<ClubRideAbsentResponse>

    @POST("clubs/{clubId}/rides/{sessionId}/start/")
    suspend fun startClubRide(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String
    ): Response<ClubRideStartResponse>

    @POST("clubs/{clubId}/rides/{sessionId}/cancel/")
    suspend fun cancelClubRide(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String
    ): Response<ClubRideStatusResponse>

    @POST("clubs/{clubId}/rides/{sessionId}/complete/")
    suspend fun completeClubRide(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String
    ): Response<ClubRideStatusResponse>

    @POST("clubs/{clubId}/rides/{sessionId}/pause/")
    suspend fun pauseClubRide(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String
    ): Response<ClubRideStatusResponse>

    @POST("clubs/{clubId}/rides/{sessionId}/resume/")
    suspend fun resumeClubRide(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String
    ): Response<ClubRideStatusResponse>

    @GET("clubs/{clubId}/rides/{sessionId}/participants/locations/")
    suspend fun getClubRideParticipantLocations(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String
    ): Response<ClubRideParticipantLocationsResponse>

    @POST("clubs/{clubId}/rides/{sessionId}/participants/locations/")
    suspend fun postClubRideLocation(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String,
        @Body body: ClubRideLocationUpdateRequest
    ): Response<Map<String, String>>

    @GET("clubs/{clubId}/rides/{sessionId}/sos/")
    suspend fun getClubRideSosEvents(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String
    ): Response<List<SosEventDto>>

    @POST("clubs/{clubId}/rides/{sessionId}/sos/")
    suspend fun triggerClubRideSos(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String,
        @Body body: SosCreateRequest
    ): Response<SosEventDto>

    @POST("clubs/{clubId}/rides/{sessionId}/sos/{sosId}/acknowledge/")
    suspend fun acknowledgeClubRideSos(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String,
        @Path("sosId") sosId: String
    ): Response<SosEventDto>

    @POST("clubs/{clubId}/rides/{sessionId}/sos/{sosId}/resolve/")
    suspend fun resolveClubRideSos(
        @Path("clubId") clubId: String,
        @Path("sessionId") sessionId: String,
        @Path("sosId") sosId: String,
        @Body body: Map<String, Boolean>
    ): Response<SosEventDto>

    // ── Phase 7: Achievements & Notifications ──────────────────────────────────
    @GET("achievements/")
    suspend fun getAchievements(): Response<AchievementsResponse>

    @GET("notifications/")
    suspend fun getNotifications(): Response<NotificationsResponse>

    @POST("notifications/mark-all-read/")
    suspend fun markAllNotificationsRead(): Response<Map<String, String>>

    @POST("notifications/{id}/read/")
    suspend fun markNotificationRead(@Path("id") id: String): Response<Map<String, String>>
}
