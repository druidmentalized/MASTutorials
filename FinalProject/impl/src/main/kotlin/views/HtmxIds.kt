package mas.finalproject.views

object HtmxIds {
    const val COURSES_PANEL = "courses-panel"
    const val COURSES_LIST = "courses-list"
    const val RUNS_PANEL = "runs-panel"
    const val ENROLLMENTS_PANEL = "enrollments-panel"
}

fun String.asHxTarget(): String = "#$this"
