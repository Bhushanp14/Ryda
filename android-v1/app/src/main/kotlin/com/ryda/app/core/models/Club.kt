package com.ryda.app.core.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RidingEvent(
    val id: String,
    @SerialName("club_id") val clubId: String = "",
    @SerialName("club_name") val clubName: String = "",
    val title: String,
    val description: String = "",
    @SerialName("meeting_point") val meetingPoint: String = "",
    val destination: String = "",
    @SerialName("start_time") val startTime: String = "",
    @SerialName("rider_limit") val riderLimit: Int = 35,
    val pace: String = "Intermediate",
    @SerialName("distance_km") val distanceKm: Double = 100.0,
    @SerialName("is_official") val isOfficial: Boolean = true,
    @SerialName("confirmed_count") val confirmedCount: Int = 0,
    @SerialName("interested_count") val interestedCount: Int = 0,
    @SerialName("my_rsvp") val myRsvp: String? = null
)

@Serializable
data class Club(
    val id: String,
    val name: String,
    val slug: String = "",
    val description: String = "",
    val city: String = "Mumbai",
    @SerialName("banner_url") val bannerUrl: String = "",
    @SerialName("logo_url") val logoUrl: String = "",
    @SerialName("is_verified") val isVerified: Boolean = true,
    val policy: String = "OPEN",
    @SerialName("total_mileage_km") val totalMileageKm: Double = 0.0,
    @SerialName("members_count") val membersCount: Int = 0,
    @SerialName("is_member") val isMember: Boolean = false,
    @SerialName("my_role") val myRole: String? = null,
    @SerialName("upcoming_events") val upcomingEvents: List<RidingEvent> = emptyList()
)

@Serializable
data class ClubMemberItem(
    val id: String,
    @SerialName("user_id") val userId: Int,
    val username: String,
    @SerialName("display_name") val displayName: String = "",
    @SerialName("avatar_url") val avatarUrl: String = "",
    val city: String = "",
    val role: String = "MEMBER",
    @SerialName("joined_at") val joinedAt: String = ""
)

@Serializable
data class ClubJoinResponse(
    @SerialName("club_id") val clubId: String,
    @SerialName("is_member") val isMember: Boolean,
    @SerialName("members_count") val membersCount: Int
)

@Serializable
data class ClubInviteAcceptResponse(
    @SerialName("club_id") val clubId: String = "",
    @SerialName("club_name") val clubName: String = "",
    @SerialName("is_member") val isMember: Boolean = true,
    val message: String = ""
)

@Serializable
data class EventRsvpResponse(
    @SerialName("event_id") val eventId: String,
    @SerialName("my_rsvp") val myRsvp: String?,
    @SerialName("confirmed_count") val confirmedCount: Int,
    @SerialName("interested_count") val interestedCount: Int
)
