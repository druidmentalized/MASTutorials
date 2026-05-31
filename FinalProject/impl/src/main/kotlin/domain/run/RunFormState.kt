package mas.finalproject.domain.run

data class RunFormState(
    val instructorId: String = "",
    val startedAt: String = "",
    val endedAt: String = "",
    val startTime: String = "10:00",
    val endTime: String = "12:00",
    val days: List<String> = emptyList(),
    val maxPeople: String = "20",
    val room: String = ""
)
