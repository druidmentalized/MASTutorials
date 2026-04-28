package org.project.abstractclass

abstract class Notification(val message: String) {
    abstract fun send(): String
}
