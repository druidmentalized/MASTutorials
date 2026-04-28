package org.project.dynamic

import java.time.LocalDate

abstract class Subscription(privileges: List<String>?) {
    private val _privileges = mutableListOf<String>()
    val privileges: List<String> get() = _privileges

    init {
        privileges?.let { _privileges.addAll(it) }
    }

    abstract fun describe(): String
}

fun Subscription.toPremium(purchaseStreak: Int? = null): PremiumSubscription =
    purchaseStreak?.let { PremiumSubscription(it, this.privileges) } ?: PremiumSubscription(privileges = this.privileges)

fun Subscription.toTrial(endDate: LocalDate? = null): TrialSubscription =
    endDate?.let { TrialSubscription(it, this.privileges) } ?: TrialSubscription(privileges = this.privileges)
