package com.example.clockth.domain

object RingTimeout {
    const val DURATION_MS: Long = 30L * 60 * 1000L

    fun expired(startedAtElapsed: Long, nowElapsed: Long): Boolean {
        return nowElapsed - startedAtElapsed >= DURATION_MS
    }
}
