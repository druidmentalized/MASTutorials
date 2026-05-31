package mas.finalproject.domain.run

import mas.finalproject.persistence.tables.courses.runs.RunStatus

data class RunItem(
    val id: Int,
    val dateRange: String,
    val status: RunStatus,
    val scheduleLabel: String
)
