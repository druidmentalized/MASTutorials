package mas.finalproject.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.html.*
import io.ktor.server.response.respondText
import io.ktor.server.routing.*
import kotlinx.html.*
import mas.finalproject.service.getCourse
import mas.finalproject.service.getRunsForCourse
import mas.finalproject.service.listCourses
import mas.finalproject.views.coursesList
import mas.finalproject.views.enrollmentsList
import mas.finalproject.views.layout
import mas.finalproject.views.runsList

fun Routing.courseRoutes() {
    route("/courses") {
        get {
            val courses = listCourses()
            val first = courses.firstOrNull()
            val runs = if (first != null) getRunsForCourse(first.id) else emptyList()

            call.respondHtml {
                layout {
                    main("max-w-[1200px] mx-auto px-6 py-8 grid grid-cols-12 gap-6") {
                        section("col-span-3") {
                            coursesList(courses, first?.id)
                        }
                        section("col-span-5") {
                            id = "runs-panel"
                            if (first != null) runsList(first.title, first.id, runs)
                        }
                        aside("col-span-4") {
                            id = "enrollments-panel"
                            enrollmentsList(emptyList())
                        }
                    }
                }
            }
        }

        route("/hx") {
            get("/{courseId}/runs") {
                val courseId = call.parameters["courseId"]?.toIntOrNull()
                    ?: return@get call.respondText("Bad request", status = HttpStatusCode.BadRequest)
                val courses = listCourses()
                val info = getCourse(courseId)
                val runs = getRunsForCourse(courseId)

                call.respondHtmlFragment {
                    section("col-span-5") {
                        this.id = "runs-panel"
                        runsList(info.title, courseId, runs)
                    }
                    coursesList(courses, courseId, oob = true)
                }
            }
        }
    }
}
