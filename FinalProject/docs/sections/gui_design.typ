#show image: it => box(stroke: 0.5pt + luma(180), it)

= GUI Design

The GUI design follows the flow of the "Create Course Run" use case scenario. Each screen corresponds to a group of steps from the basic flow. The interface is designed for the Course Manager role and demonstrates navigation across associations with target multiplicity "many" (Course → CourseRun, CourseRun → Enrollment).

== Course Dashboard (Step 1)

The entry point for the use case is the main dashboard. The Course Manager sees a list of all available courses in the catalog. Selecting a course populates the right panel with its details and exposes the _Create Run_ action.

#figure(
  image("../assets/gui/dashboard.png", width: 100%),
  caption: [Course dashboard — step 1.],
)

== Create Course Run — Basic Form (Steps 2–6)

After clicking _Create Run_, a form appears with default values pre-filled (group limit defaults to 20). The Course Manager provides the instructor, start date, weekly schedule, and group limit. The system validates that the start date lies in the future.

#figure(
  image("../assets/gui/create_run.png", width: 100%),
  caption: [Create Course Run form — steps 2–6.],
)

== Success Confirmation (Step 8)

Once all validations pass, the course run is created and the system displays a confirmation screen. Students can now enroll in the new run.

#figure(
  image("../assets/gui/success.png", width: 100%),
  caption: [Course run created successfully — step 8.],
)

== Room Selection for Live Course (Alternative Flow A7)

For Live course types, the form requires an additional room field. The system checks that the room exists and is available at the requested times. If either condition fails the field is highlighted and the CM is prompted to re-enter.

#figure(
  image("../assets/gui/pick_room.png", width: 100%),
  caption: [Room selection for a live course run — alternative flow A8.],
)


== Room Conflict (Alternative Flows A7e2 & A7e3)

If the requested room is already booked for another live run at the same time, the system highlights the conflict. The CM must return to the form and choose different times or a different room.

#figure(
  image("../assets/gui/room_conflict.png", width: 100%),
  caption: [Room conflict for the given time slot — alternative flow A8e3.],
)

== Instructor Schedule Conflict (Alternative Flow A8A)

If the chosen instructor already teaches a run with overlapping days and times, the system detects the conflict and displays the conflicting run's details alongside a list of other qualified instructors available at the requested time. The Course Manager selects a replacement from the list.

#figure(
  image("../assets/gui/instructor_conflict.png", width: 100%),
  caption: [Instructor schedule conflict with replacement list — alternative flow A7.],
)

== No Qualified Instructors Available (Alternative Flow A8B)

If no qualified instructor is free at the requested time, the system informs the Course Manager that no alternatives exist. The CM must adjust the schedule (days or times) and retry from step 7.

#figure(
  image("../assets/gui/no_instructors.png", width: 100%),
  caption: [No qualified instructors available at the given time — alternative flow A7b.],
)
