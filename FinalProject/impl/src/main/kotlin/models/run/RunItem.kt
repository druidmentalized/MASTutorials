package mas.finalproject.models.run

import mas.finalproject.persistence.entities.CourseRun
import mas.finalproject.persistence.tables.courses.runs.RunStatus
import mas.finalproject.util.abbr
import mas.finalproject.util.fmt

data class RunItem(
    val id: Int,
    val dateRange: String,
    val status: RunStatus,
    val scheduleLabel: String
) {
    val badgeCss: String get() = when (status) {
        RunStatus.ONGOING    -> "bg-emerald-100 text-emerald-700"
        RunStatus.SCHEDULED  -> "bg-sky-100 text-sky-700"
        RunStatus.COMPLETED  -> "bg-slate-200 text-slate-600"
        RunStatus.CANCELLED  -> "bg-rose-100 text-rose-700"
        RunStatus.ARCHIVED   -> "bg-slate-100 text-slate-500"
    }
}

fun CourseRun.toItem(): RunItem {
    val dateRange = "${startedAt.fmt()} – ${endedAt?.fmt() ?: "?"}"
    val daysLine = days.joinToString(", ") { it.abbr() }
    val timeRange = "${startTime.fmt()}–${endTime.fmt()}"
    val scheduleLabel = "$daysLine · $timeRange · ${instructor.user.name}"

    return RunItem (
        id = id.value,
        dateRange = dateRange,
        status = status,
        scheduleLabel = scheduleLabel
    )
}

fun Iterable<CourseRun>.toItems() = map { it.toItem() }
