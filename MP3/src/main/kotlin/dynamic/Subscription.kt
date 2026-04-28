package org.project.dynamic

abstract class Subscription(privileges: List<String>?) {
    private val _privileges = mutableListOf<String>()
    val privileges: List<String> get() = _privileges

    init {
        privileges?.let { _privileges.addAll(it) }
    }


}
