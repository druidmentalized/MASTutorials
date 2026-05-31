== Portability

=== Justification

The EduNexus is designed and evaluated via computers running within varying operating systems. Any dependencies relating to specific paths, APIs, and tools that are dependent on the platform may make the process unnecessarily complicated.

=== Requirements

- The application must run without modification on the major desktop operating systems (Windows, macOS, Linux).
- The system must not depend on absolute file paths or platform-specific environment assumptions.
- The database file used for persistence must be stored in a location relative to the application and must be portable between machines without reconfiguration.
