package com.example.clockth.domain

object MissedAlarm {
    const val GRACE_MS: Long = 30L * 60 * 1000L

    fun shouldRingNow(pendingAtMillis: Long, nowMillis: Long): Boolean {
        val lateBy = nowMillis - pendingAtMillis
        return lateBy >= 0L && lateBy <= GRACE_MS
    }
}
