package org.project.dynamic

import java.time.LocalDate

class PremiumSubscription(
    val purchaseStreak: Int = 0,
    privileges: List<String>? = null
) : Subscription(privileges) {
    fun toTrial(endDate: LocalDate?) =
        endDate?.let { TrialSubscription(it) } ?: TrialSubscription()
}
