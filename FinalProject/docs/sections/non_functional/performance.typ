== Performance

=== Justification

The EduNexus system consists of interaction with large amount of courses, course runs, students, and registrations. If a manager is browsing through the list of courses or adding a course run, then he needs to be able to easily switch between these objects without any latency whatsoever. Waiting for some data from the system or waiting for verification of the teacher’s schedule would break up the planning process and defeat the whole purpose of having a central management tool.

=== Requirements

- The system shall load any list of domain objects (courses, course runs, students, instructors) in under 3 seconds on standard hardware.
- Navigating between associated objects via GUI (e.g. selecting a course and viewing its scheduled runs) shall produce results in under 1 second.
