package com.example.data

import kotlinx.coroutines.delay

object AdStub {
    /**
     * Stub for simulated rewarded ad watch.
     * // TODO: integrate real AdMob rewarded ad SDK here
     */
    suspend fun showRewardedAdForHeart(onReward: () -> Unit) {
        delay(1000L) // Simulate ad playback delay
        onReward()
    }
}
