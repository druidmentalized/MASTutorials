package mas.finalproject.domain.course

data class CourseEstimate(
    val costliness: Double = 0.0,
    val modulesCount: Int = 0,
    val studyTime: Int = 0,
    val materialsLinks: List<String> = emptyList()
)