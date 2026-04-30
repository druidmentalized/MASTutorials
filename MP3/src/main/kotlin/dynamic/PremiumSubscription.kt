package org.project.dynamic

import org.project.dynamic.TrialSubscription

class PremiumSubscription(
    val purchaseStreak: Int = 0,
    privileges: List<String>? = null
) : Subscription(privileges) {
    override fun describe(): String = "This subscription is really great and was bought $purchaseStreak consecutive time(-s)!"

    constructor(subscription: Subscription) : this(privileges = subscription.privileges)
    constructor(subscription: Subscription, purchaseStreak: Int) : this(purchaseStreak, subscription.privileges)
}
