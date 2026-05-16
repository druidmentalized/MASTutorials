package models

import java.util.UUID

open class User(val id: UUID, val name: String) {
    fun greet() = println("Hello, my name is $name!")
}
