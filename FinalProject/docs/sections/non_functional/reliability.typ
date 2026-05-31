== Reliability

=== Justification

EduNexus keeps track of longitudinal data, which includes things like catalogues of courses, scheduled course runs, course instructors, course enrollments, and students’ grades. Losing any of this data in between sessions would make the system inoperable in the academic environment. It is crucial for all state information to persist across system reboots and for the system never to become inconsistent while doing something violating constraints, such as enrolling students or scheduling course runs.

=== Requirements

- All domain data shall be persisted to a relational database and restored correctly on application startup.
- No data entered during a session shall be lost on normal application exit.
- The application shall handle an empty or missing database gracefully by initialising a fresh schema on first launch.
- Critical operations (enrollment, course run creation) must be atomic — they either complete fully or roll back entirely without leaving partial state.
