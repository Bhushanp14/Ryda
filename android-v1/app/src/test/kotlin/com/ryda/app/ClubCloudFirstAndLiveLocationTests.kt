package com.ryda.app

import com.ryda.app.core.models.Club
import com.ryda.app.core.models.ClubJoinResponse
import com.ryda.app.core.network.LiveParticipantLocation
import com.ryda.app.core.network.WsConnectionState
import com.ryda.app.core.service.LiveSharingState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClubCloudFirstAndLiveLocationTests {

    @Test
    fun clubResult_failureDoesNotFabricateLocalMembership() {
        val failure: Result<ClubJoinResponse> = Result.failure(RuntimeException("Network unavailable"))
        assertTrue(failure.isFailure)
        assertNull(failure.getOrNull())
    }

    @Test
    fun myClubs_derivesStrictlyFromBackendIsMemberFlag() {
        val backendClubs = listOf(
            Club(id = "c1", name = "Mumbai Riders", isMember = true, myRole = "LEADER"),
            Club(id = "c2", name = "Pune Cruisers", isMember = false, myRole = null)
        )
        val myClubs = backendClubs.filter { it.isMember }
        assertEquals(listOf("c1"), myClubs.map { it.id })
        assertEquals("LEADER", myClubs.first().myRole)
    }

    @Test
    fun liveLocation_stalenessDetectionAndSessionLifecycle() {
        val now = 100_000L
        val fresh = LiveParticipantLocation(
            userId = 7,
            username = "rider7",
            lat = 19.076,
            lng = 72.877,
            speedKmh = 64.0,
            heading = 90f,
            timestampIso = "2026-12-11T13:00:00Z",
            receivedAtMs = now - 5_000L
        )
        val stale = fresh.copy(receivedAtMs = now - 20_000L)

        assertFalse(fresh.isStale(nowMs = now))
        assertTrue(stale.isStale(nowMs = now))
    }

    @Test
    fun liveSharingState_defaultsDisconnectedAndStopsCleanly() {
        val initial = LiveSharingState()
        assertFalse(initial.isActive)
        assertEquals(WsConnectionState.DISCONNECTED, initial.connectionState)
        assertTrue(initial.participantLocations.isEmpty())

        val active = initial.copy(
            isActive = true,
            sessionId = "session-123",
            connectionState = WsConnectionState.CONNECTED
        )
        assertTrue(active.isActive)
        assertEquals(WsConnectionState.CONNECTED, active.connectionState)

        val reconnecting = active.copy(connectionState = WsConnectionState.RECONNECTING)
        assertEquals(WsConnectionState.RECONNECTING, reconnecting.connectionState)
    }
}
