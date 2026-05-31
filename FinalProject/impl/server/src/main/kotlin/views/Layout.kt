package mas.finalproject.views

import kotlinx.html.*

fun HTML.layout(pageTitle: String = "Course Manager", content: BODY.() -> Unit) {
    head {
        meta(charset = "UTF-8")
        meta(name = "viewport", content = "width=device-width, initial-scale=1.0")
        title { +pageTitle }
        script(src = "https://cdn.tailwindcss.com") {}
        script(src = "https://unpkg.com/htmx.org@2.0.8") {}
    }
    body(classes = "bg-gray-50 min-h-screen font-sans") {
        content()
    }
}
