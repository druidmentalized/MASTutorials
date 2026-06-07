package mas.finalproject.models.run

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class RunInput(
    val instructorId: Int,
    val startedAt: LocalDate,
    val endedAt: LocalDate?,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val days: List<DayOfWeek>,
    val maxPeople: Int,
    val room: String?,
    val formState: RunFormState
)
