#import "../template.typ": diagram

= Discussion of Design Decisions and Results of Dynamic Analysis

== Class Extents Implementation

The Extent of each class is handled by *Exposed ORM* framework. Each class has a companion object, which extends `IntEntityClass<T>(Table)`. This is the automatic Extent of that particular class. When the program is started, `configureExposed()` function will call `SchemaUtils.create(...)` passing all the Table objects, thus creating any necessary tables without deleting any of the data from them. Later on, all the instances of entities stored in tables can be accessed using the companion without the need of collecting them manually. All the instances stored in one particular table are retrieved using `EntityClass.all()` and its subsets can be retrieved using `find{condition}`.

== Inheritance Implementation

=== Multi-Aspect Inheritance (Course)

In the class diagram, `Course {abstract}` inherits from two `{disjoint, complete}` hierarchies along two different dimensions: `place` (Online / Live), and `availability` (Free / Paid). Multiple inheritance of classes is not supported by Kotlin, thus, different solution needed for each of the dimensions.

*Place Dimension - class hierarchy is preserved.* `Course` is marked as `abstract`, `LiveCourse` and `OnlineCourse` inherit from it, each introducing one of its own attributes (`address` and `platformUrl` correspondingly). They all belong to `Courses` table (single-table inheritance strategy) which includes an enumeration column `place : CoursePlace`. The `{disjoint, complete}` constraint is enforced by implementation. The constructor `Course.createInstance()` instantiates one of two subclasses based on the value of `place` column using `when` keyword. Also, the search for a particular subclass (e.g. `LiveCourse.all()`) is implemented in a way that adds `WHERE place = 'LIVE'` automatically via overriding `searchQuery`.

*Availability Dimension - reduced to enum.* Creating four subtypes of `Course` (OnlineFree, OnlinePaid, LiveFree, LivePaid) with two hierarchies would result in no difference in behavior between those subclasses. Thus, `availability : CourseAvailability` enumeration column was introduced into `Course` entity which takes values `FREE` or `PAID`, along with `sponsoredBy[0..1]` and `pricing[0..1]` optional attributes. Again, the `{disjoint, complete}` relationship is ensured by implementation. In `Course.validate()` method, `FREE` course requires a non-empty `sponsoredBy` and `pricing == null`, while `PAID` course needs `pricing > 0` and `sponsoredBy == null`.

=== Overlapping Inheritance (User / Student / Instructor)

The diagram states the following type of inheritance between User and its subclasses Student and Instructor, `{overlapping, complete}` — a user should have at least one role and can be a Student and Instructor at once. Since Kotlin is single-inheritance language, there was an option of using several separate entities as different tables with unique foreign keys pointing to users. These entities include Users table and two more tables — Students (having unique FK → users) and Instructors (also having unique FK → users). Accessing navigation from User class is performed using `optionalBackReferencedOn` for both cases as follows: `val student by Student optionalBackReferencedOn Students.userId` and `val instructor by Instructor optionalBackReferencedOn Instructors.userId`.

== Association Implementation

=== Attribute Validations

The validation process is executed through the `validate()` function that is invoked from overridden companion `new()` factory functions in the classes `Course`, `CourseRun`, and `Enrollment`. All entities will be required to pass the validation check before being stored in the database. Kotlin functions such as `require()`, `check()`, and `checkNotNull()` are extensively utilized, throwing `IllegalArgumentException` or `IllegalStateException` if the condition fails.

*Business rules enforced:*

- *`Course`*: The title of a Course should be limited to less than `MAX_TITLE_LENGTH` (100 characters, which is a constant for the whole system); FREE courses should provide a non-empty field `sponsoredBy` and a `pricing` equal to null; PAID courses should have a positive value in `pricing` field and a null field `sponsoredBy`; The `preceding` chain should be followed without loops (each Course cannot precede itself either directly or transitively).

- *`CourseRun`*: The list `days` should not be empty; `maxPeople` cannot be zero; an assigned teacher should belong to `course.qualifiedInstructors`; The same teacher shouldn't be involved in any other runs during `days` and `time` intervals; Only runs with live courses should have `room` assigned; The room should be available during specified days and time windows and can belong to a maximum of one run.

- *`Enrollment`*: The number of enrolled participants cannot reach `course.maxPeople`; Current day should fall on or after `courseRun.startedAt`; Student cannot be enrolled in the same course run.

=== Optional Attributes

Optional attributes taken from both diagramms are realized using nullable fields in Exposed framework and represented using `T?` Kotlin notation. The following attributes should be considered optional: `learningGoal[0..1]` for `Student`, `endedAt[0..1]` and `room[0..1]` for `CourseRun`, `sponsoredBy[0..1]` and `pricing[0..1]` for `Course` provided they are available, `platformUrl` for `OnlineCourse`,`address` on `LiveCourse`; and `precedingId` on `Course` (the self-referential optional association).

=== Multi-Value Attributes

ORM for Exposed does not include native support for list-valued columns. Thus, list-valued attributes are represented using commas-separated `varchar` values which are mapped to lists in Kotlin with the help of the respective getters and setters defined:

- For `Enrollment.grades` and `examGrades` columns are represented by `gradesRaw` and `examGradesRaw` columns respectively. Getter uses `split(",")` followed by the mapping to `Int`, while setter checks whether all values fall into the interval 1..5 before creating a new `String` value.

- For `CourseRun.days : List<DayOfWeek>` column is represented by `daysRaw : String` field. Getter also splits tokens and converts them to `DayOfWeek` using `valueOf`.

It is clear from the design class diagram in which case we have an attribute backed by some another field and what formula connects them together (e.g. `/grades = gradesRaw -> split(",") -> map(String::toInt)`).

== Derived attributes
Derived attributes are represented through Kotlin computed `val` property without backing storage column (with `/` prefix in the design diagram):

- `Enrollment.finalGrade : Double` - calculates the average of all regular grades and then finds the mean between that sum and each exam grade.
- `Enrollment.passed : Boolean` - `finalGrade >= PASSING_GRADE`, where `PASSING_GRADE = 3` is a companion constant.
- `Enrollment.grades` and `examGrades` - also marked as derived; upon each access deserialize from the respective string backing field.
- `CourseRun.days : List<DayOfWeek>` - also derived from `daysRaw` upon access.
- `Student.calculateGPA()` - average of `finalGrade` of all completed enrollments; `0.0` in case the student did not complete any course run.
- `CourseRun.calculateSuccessRate()` - ratio of enrollments for which `passed == true`; `0.0` if there were no enrollments.

=== General Association Implementation

-One-to-many associations implemented with Exposed's `referrersOn` operator for: `Course → Module`, `Student → Enrollment`, `CourseRun → Enrollment`, `Instructor → CourseRun`. The "many" side keeps the foreign key column while the "one" side uses `referrersOn` to navigate.

-Many-to-many associations with Exposed's `via` operator for: `Course ↔ Tag` (junction table `CoursesTags`), `Module ↔ Material` (junction table `ModulesMaterials`), `Instructor ↔ Course` qualifications (junction table `Qualifications`).

-Self-referencing association - `Course.preceding` is an optional self-reference (`optionalReferencedOn Courses.precedingId`). Its inverse - `Course.followUps` - uses `optionalReferrersOn`. The DB column is configured as `onDelete = SET_NULL`, so that deleting the "previously-taken" course does not delete all subsequent courses.

=== Qualified Association

The `Module → Material` association is qualified with `materialUrl`, indicated in the analytical and design class diagrams. The qualifier `materialUrl` implemented in `Module.byMaterialUrl(url: String): Material?` which searches the module's `materials` collection and finds the element with the same `url`. The junction table `ModulesMaterials` consists of pairs (moduleId, materialId); the qualifier-based lookup is done in memory after `materials` collection is fetched via Exposed.

=== Composition Association

`Course → Module` is a composition. Modules do not exist or are meaningful on their own but only within a course. This relation is enforced at the database level, via setting `Modules.courseId` as `onDelete = ReferenceOption.CASCADE`: removing `Course` row causes automatic removal of all related `Module` rows without application intervention.

=== Aggregation Association

`Module → Material` is an aggregation. Materials can be simultaneously referenced by several modules. At the same time, single material can exist without any modules. Junction table `ModulesMaterials` represents such a dependency by `moduleId` as `onDelete = CASCADE`: removal of the module leads to removal of the association with the material. In contrast, `materialId` is set as `onDelete = RESTRICT`: you cannot remove a material while it is referenced by other modules.

=== Association with Attributes (Enrollment)

`Enrollment` serves as the association class between `Student` and `CourseRun`. It has the attributes associated with the relation (`gradesRaw`, `examGradesRaw`, and calculated attributes `finalGrade` and `passed`). Composite unique index `(courseRunId, studentId)` on the table `Enrollments` prevents duplicate enrollments in the database. The first-level validation `Enrollment.validate()` will trigger before, providing an understandable error message while acting as a safeguard measure.

== Results of Dynamic Analysis

Dynamic analysis of the use case *Create Course Run* and the state diagram helped to discover two omissions in the static model and introduce two more classes into the design class diagram.

*`RunStatus` enum — due to the State Diagram.* Five different states can be assumed by a `CourseRun` according to the state diagram: `SCHEDULED`, `ONGOING`, `COMPLETED`, `CANCELLED`, and `ARCHIVED`. There was no indication of such states in the analytical diagram. Therefore, `<<Enum>> RunStatus` class was added that would enable the definition of the run state as a separate first-class value.

*`status : RunStatus` attribute on `CourseRun` — due to the State Diagram.* With the introduction of the above enum type, a specific state should have been recorded somewhere in the `CourseRun` class. That was done via adding a property `status : RunStatus` to the latter class which is stored in an enumeration column of the `CoursesRuns` database table. The value of this property is initially set to `SCHEDULED` by the constructor `runCourse()` method, which corresponds to the first transition on the state diagram.

*State transition methods on `CourseRun` — due to the State Diagram.* As follows from the diagram, there should be five methods defined for `CourseRun`: `runCourse()`, `closeEnrollments()`, `cancel()`, `endCourse()`, and `archiveRun()`. These five methods were added to the class. The guard condition `[endedAt != null]` in the last transition can be achieved through checking the `optional` attribute `endedAt[0..1]` of the `CourseRun`.

*Constraint check logic proven by the Use Case Scenario.* Following the execution of the happy path, as well as the two alternative paths (the case of conflicting instructor's schedule and the case of the absence of free instructors), one concludes that the associations `Course -> qualifiedInstructors -> Instructor` and `Instructor -> coursesRuns -> CourseRun` described in the analytical diagram, are fully sufficient to check the constraints. Thus, no changes to the analytical model had to be made.
