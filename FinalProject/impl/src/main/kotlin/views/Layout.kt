package mas.finalproject.views

import kotlinx.html.*

fun HTML.layout(pageTitle: String = "EduNexus", content: BODY.() -> Unit) {
    head {
        meta(charset = "UTF-8")
        meta(name = "viewport", content = "width=device-width, initial-scale=1.0")
        title { +pageTitle }
        script(src = "https://cdn.tailwindcss.com") {}
        script(src = "https://unpkg.com/htmx.org@2.0.8") {}
    }
    body("bg-gray-50 min-h-screen font-sans") {
        header("bg-violet-100 border-b border-violet-200") {
            div("max-w-[1200px] mx-auto px-6 py-4 flex items-center justify-between") {
                div("font-semibold text-violet-900") { +"EduNexus" }
                div("text-sm text-violet-800") { +"CourseManager" }
            }
        }

        content()
    }
}
