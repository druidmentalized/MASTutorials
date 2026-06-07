package mas.finalproject.models.run

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import mas.finalproject.models.instructor.InstructorItem

sealed class RunConstraintCheck {
    data object DatesConflict : RunConstraintCheck()
    data object NoDaysSelected : RunConstraintCheck()
    data class NoFreeInstructors(val days: List<DayOfWeek>, val startTime: LocalTime, val endTime: LocalTime) : RunConstraintCheck()
    data class InstructorConflict(val freeAlternatives: List<InstructorItem>) : RunConstraintCheck()
    data object NeedsRoomSelection : RunConstraintCheck()
    data object Ready : RunConstraintCheck()
}
