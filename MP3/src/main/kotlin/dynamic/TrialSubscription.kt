package org.project.dynamic

import java.time.LocalDate

class TrialSubscription(
    val endDate: LocalDate = LocalDate.now().plusDays(14),
    privileges: List<String>? = null
) : Subscription(privileges) {
    fun toPremium(purchaseStreak: Int?): PremiumSubscription =
        purchaseStreak?.let { PremiumSubscription(it) } ?: PremiumSubscription()
}
