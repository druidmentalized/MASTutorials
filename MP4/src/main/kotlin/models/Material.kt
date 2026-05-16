package models

import java.util.UUID

data class Material(val id: UUID, val url: String) {
    fun study() = println("Studying material at: $url")
}
