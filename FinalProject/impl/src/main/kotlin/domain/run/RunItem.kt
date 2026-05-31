package mas.finalproject.domain.run

import mas.finalproject.persistence.tables.courses.runs.RunStatus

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
