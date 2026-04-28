package org.project.abstractclass

class EmailNotification(val emailAddress: String, message: String) : Notification(message) {
    override fun send(): String = "Sending email with contents {$message} to $emailAddress"
}
