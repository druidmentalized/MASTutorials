package org.project.dynamic

class PremiumSubscription(
    val purchaseStreak: Int = 0,
    privileges: List<String>? = null
) : Subscription(privileges) {
    override fun describe(): String = "This subscription is really great and was bought $purchaseStreak consecutive time(-s)!"
}
