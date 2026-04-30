package org.project.dynamic

import java.time.LocalDate

class TrialSubscription(
    val endDate: LocalDate = LocalDate.now().plusDays(14),
    privileges: List<String>? = null
) : Subscription(privileges) {
    override fun describe(): String = "This subscription gives only limited access and would unfortunately end at $endDate."

    constructor(subscription: Subscription) : this(privileges = subscription.privileges)
    constructor(subscription: Subscription, endDate: LocalDate) : this(endDate, subscription.privileges)
}
