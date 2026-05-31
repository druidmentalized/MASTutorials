#import "template.typ": project

#show: project.with(
  title: "EduNexus",
  author: "Dmitriy Barmuta (s29871)",
  faculty: "Computer Science",
  course: "Modeling and Analysis of Systems (MAS)",
)

#outline(title: "Table of Contents", depth: 4, indent: auto)
#pagebreak()

#include "sections/user_requirements.typ"
#pagebreak(weak: true)

#include "sections/use_case_diagram.typ"
#pagebreak(weak: true)

#include "sections/non_functional/non_functional.typ"
#pagebreak(weak: true)

#include "sections/analytical_class_diagram.typ"
#pagebreak(weak: true)

#include "sections/design_class_diagram.typ"
#pagebreak(weak: true)

#include "sections/use_case_scenario.typ"
#pagebreak(weak: true)

#include "sections/activity_diagram.typ"
#pagebreak(weak: true)

#include "sections/state_diagram.typ"
#pagebreak(weak: true)

#include "sections/gui_design.typ"
#pagebreak(weak: true)

#include "sections/design_decisions.typ"
