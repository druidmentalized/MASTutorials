package models

import java.util.UUID

class Lecturer(id: UUID, name: String, val specialization: String) : User(id, name) {
    fun teach() {
        greet()
        println("I will teach you my favourite thing: $specialization!")
    }
}
