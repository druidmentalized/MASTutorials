== Maintainability

=== Justification

The EduNexus system is a system that has to continuously deliver certain results as lack of proper service may lead to unwanted suspensions of training. Some of the business rules included in the domain model include the detection of conflicts between teachers, dates associated with the enrollment process, prerequisites, and grade calculation, and these rules will continue to be valid even after updates have been implemented into the system. The lack of structure within the code makes it difficult to change just one business rule without interfering with another one.

=== Requirements

- The codebase must follow established coding conventions and style guidelines for the chosen programming language.
- Each class or module must have clearly defined responsibilities; business logic must be separated from persistence and GUI layers.
