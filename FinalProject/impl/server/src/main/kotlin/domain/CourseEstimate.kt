package mas.finalproject.domain

import mas.finalproject.persistence.tables.Materials

data class CourseEstimate(
    val costliness: Double = 0.0,
    val moduleCount: Int = 0,
    val studyTime: Int = 0,
    val materialsLinks: List<String> = emptyList()
)