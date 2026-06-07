package mas.finalproject.util

import io.ktor.http.Parameters
import io.ktor.server.plugins.BadRequestException
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import mas.finalproject.models.run.RunFormState
import mas.finalproject.models.run.RunInput

// TODO: check
fun Parameters.requireInt(name: String): Int =
    get(name)?.toIntOrNull() ?: throw BadRequestException("Missing or invalid parameter: $name")

fun Parameters.requireString(name: String): String =
    get(name)?.takeIf { it.isNotBlank() } ?: throw BadRequestException("Missing parameter: $name")

fun Parameters.parseRunInput(): RunInput {
    val instructorId = requireInt("instructorId")
    val startedAt = get("startedAt")?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        ?: throw BadRequestException("Invalid startedAt")
    val endedAt = get("endedAt")?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) }
    val startTime = parseTime(get("startTime") ?: "10:00")
    val endTime = parseTime(get("endTime") ?: "12:00")
    val days = getAll("days")?.map { DayOfWeek.valueOf(it) } ?: emptyList()
    val maxPeople = get("maxPeople")?.toIntOrNull() ?: 20
    val room = get("room")

    return RunInput(
        instructorId = instructorId,
        startedAt = startedAt,
        endedAt = endedAt,
        startTime = startTime,
        endTime = endTime,
        days = days,
        maxPeople = maxPeople,
        room = room,
        formState = RunFormState(
            instructorId = instructorId.toString(),
            startedAt = get("startedAt") ?: "",
            endedAt = get("endedAt") ?: "",
            startTime = get("startTime") ?: "10:00",
            endTime = get("endTime") ?: "12:00",
            days = getAll("days") ?: emptyList(),
            maxPeople = maxPeople.toString(),
            room = room ?: ""
        )
    )
}
