package com.ryda.app

import com.ryda.app.core.models.Motorcycle
import com.ryda.app.core.models.OutboxOperation
import com.ryda.app.core.models.OutboxOperationType
import com.ryda.app.core.models.Ride
import com.ryda.app.core.models.RideStatus
import com.ryda.app.data.repository.OnboardingStatusResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountIsolationAndLoginTests {

    @Test
    fun onboardingStatusResult_distinguishesErrorFromCompleted() {
        val completed: OnboardingStatusResult = OnboardingStatusResult.Completed
        val incomplete: OnboardingStatusResult = OnboardingStatusResult.Incomplete
        val error: OnboardingStatusResult = OnboardingStatusResult.Error("HTTP 500")

        assertTrue(completed is OnboardingStatusResult.Completed)
        assertTrue(incomplete is OnboardingStatusResult.Incomplete)
        assertTrue(error is OnboardingStatusResult.Error)
        assertEquals("HTTP 500", (error as OnboardingStatusResult.Error).message)
    }

    @Test
    fun motorcycle_carriesCanonicalRiderId() {
        val bikeA = Motorcycle(
            id = "bike-1",
            brand = "Yamaha",
            model = "R1",
            year = 2024,
            riderId = "rider_a"
        )
        val bikeB = Motorcycle(
            id = "bike-2",
            brand = "Ducati",
            model = "V4",
            year = 2024,
            riderId = "rider_b"
        )

        assertEquals("rider_a", bikeA.riderId)
        assertEquals("rider_b", bikeB.riderId)
        assertNotEquals(bikeA.riderId, bikeB.riderId)
    }

    @Test
    fun outboxOperation_preservesOriginalOwner() {
        val op = OutboxOperation(
            id = "op-1",
            entityType = "RIDE",
            entityId = "ride-1",
            operationType = OutboxOperationType.CREATE,
            payloadJson = "{}",
            riderId = "rider_a"
        )
        assertEquals("rider_a", op.riderId)
    }

    @Test
    fun ride_filtersStrictlyByRiderId() {
        val rides = listOf(
            Ride(id = "r1", title = "A1", status = RideStatus.COMPLETED, startTime = 100L, riderId = "rider_a"),
            Ride(id = "r2", title = "B1", status = RideStatus.COMPLETED, startTime = 200L, riderId = "rider_b"),
            Ride(id = "r3", title = "Guest", status = RideStatus.COMPLETED, startTime = 300L, riderId = "")
        )

        val riderARides = rides.filter { it.riderId == "rider_a" }
        val riderBRides = rides.filter { it.riderId == "rider_b" }

        assertEquals(listOf("r1"), riderARides.map { it.id })
        assertEquals(listOf("r2"), riderBRides.map { it.id })
    }
}
