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

Actors:
- Course Manager (CM)

Purpose and context:
- A new course round can start with with a clearly defined qualified available instructor and students.

Assumptions:
- All system parts are configured and function as planned.
- The user has enough rights to perform all actions.
- The system works correctly and is able to detect availability overlaps for both rooms of live courses and instructors.

Pre-conditions:
- The course has at least one qualified instructor
- Start date is in the future

Trigger:
- Course Manager clicks Create Course Run button.
Basic Flow of Events:
1 - System displays a list of courses available courses.
2 - CM picks a course from the list.
3 - System displays details of the selected course.
4 - CM clicks "Create Run" button.
5 - System displays a form with default values in some fields.
6 - CM fills data about new run.
7 - System checks whether instructor can conduct classes at set times.
8 - System notifies assigned instructor about new course run.
Alternative Flows of Events:
A6 - CM overrides default values
6A1 - CM changes the st

A7 - Instructor has a schedule conflict
7A1 - System detects assigned instructor already
teaches a run with overlapping days/times
7A2 - System displays the conflicting run details
(course name, days, times)
7A3 - System displays list of other qualified
instructors available at the requested time
7A4 - CM selects a replacement instructor from the list
7A5 - System validates the new instructor has no conflict
7A6 - Return to step 8

A7b - No qualified instructors are available at given time
7B1 - System informs CM no alternatives exist
7B2 - CM adjusts the schedule (days/times)
7B3 - Return to step 7
6A2 - System validates that start date is in the future.
6A3 - Return to step 7.

A8 - Live course requires additional data
8A1 - CM inputs additional data about room.

8A1 - System checks whether room set and exists.
8A2 - System checks whether room is available at set times.
8A3 - Return to step 8.

A8e2 - Room is not set or does not exist for live course
8A2a1 - Return to step 5 with highlighted room field.

A8e3 - Room is not available for the live course for given time
ost-conditions:
Basic:  New course run created, students can enroll in case they want to.
A6: Custom conditions for the course created.
A8: Course Run is hydrated with additional data.
