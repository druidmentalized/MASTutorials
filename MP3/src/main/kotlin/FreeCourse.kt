package org.project

class FreeCourse(val sponsoredBy: String) : Availability {
    override fun generateCertificate(title: String) = "Demo limited certificate for course $title completion."
}
