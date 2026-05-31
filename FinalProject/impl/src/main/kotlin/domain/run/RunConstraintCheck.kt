package mas.finalproject.domain.run

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import mas.finalproject.domain.instructor.InstructorItem

sealed class RunConstraintCheck {
    object NoDaysSelected : RunConstraintCheck()
    data class NoFreeInstructors(val days: List<DayOfWeek>, val startTime: LocalTime, val endTime: LocalTime) : RunConstraintCheck()
    data class InstructorConflict(val conflictingName: String, val freeAlternatives: List<InstructorItem>) : RunConstraintCheck()
    object NeedsRoomSelection : RunConstraintCheck()
    object Ready : RunConstraintCheck()
}
