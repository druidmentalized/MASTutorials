package org.project.abstractclass

class SMSNotification(val phoneNumber: String, message: String) : Notification(message) {
    override fun send(): String = "Sending SMS with contents {$message} to $phoneNumber"

}
