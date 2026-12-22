package com.example.clockth.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MissedAlarmTest {
    @Test
    fun ringsInsideGraceAndSkipsAfterIt() {
        val pending = 1_000_000L
        assertTrue(MissedAlarm.shouldRingNow(pending, pending))
        assertTrue(MissedAlarm.shouldRingNow(pending, pending + MissedAlarm.GRACE_MS))
        assertFalse(MissedAlarm.shouldRingNow(pending, pending + MissedAlarm.GRACE_MS + 1))
        assertFalse(MissedAlarm.shouldRingNow(pending, pending - 1))
    }

    @Test
    fun ringTimeoutExpiresAtThirtyMinutes() {
        val started = 50L
        assertFalse(RingTimeout.expired(started, started + RingTimeout.DURATION_MS - 1))
        assertTrue(RingTimeout.expired(started, started + RingTimeout.DURATION_MS))
    }
}
