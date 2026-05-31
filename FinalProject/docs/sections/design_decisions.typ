= Discussion of Design Decisions and Results of Dynamic Analysis

== Class Extents Implementation

The Extent of each class is handled by *Exposed ORM* framework. Each class has a companion object, which extends `IntEntityClass<T>(Table)`. This is the automatic Extent of that particular class. When the program is started, `configureExposed()` function will call `SchemaUtils.create(...)` passing all the Table objects, thus creating any necessary tables without deleting any of the data from them. Later on, all the instances of entities stored in tables can be accessed using the companion without the need of collecting them manually. All the instances stored in one particular table are retrieved using `EntityClass.all()` and its subsets can be retrieved using `find{condition}`.

== Inheritance Implementation

=== Multi-Aspect Inheritance (Course)

The analytical class diagram shows `Course {abstract}` with two independent `{disjoint, complete}` inheritance hierarchies along separate dimensions: `place` (Online / Live) and `availability` (Free / Paid). Kotlin does not support multiple inheritance of classes, so each dimension required a separate implementation decision.

*Place dimension — kept as a class hierarchy.* `Course` is declared `abstract`. `LiveCourse` and `OnlineCourse` extend it, each adding their dimension-specific attribute (`address` and `platformUrl` respectively). All three map to the single `Courses` table (single-table inheritance) with a `place : CoursePlace` enum discriminator column. The `{disjoint, complete}` constraint is enforced structurally: `Course.createInstance()` routes instantiation through a `when` on the `place` column, and only the two concrete subclasses can ever be returned. Querying a specific subtype (e.g. `LiveCourse.all()`) appends `WHERE place = 'LIVE'` automatically via an overridden `searchQuery`.

*Availability dimension — collapsed to an enum.* Retaining `FreeCourse` and `PaidCourse` as a second class hierarchy would produce four concrete leaf types (OnlineFree, OnlinePaid, LiveFree, LivePaid) with no behaviour differences between them. Instead, `availability : CourseAvailability` (FREE / PAID) is stored as an enum column on `Course`, alongside the conditionally nullable fields `sponsoredBy[0..1]` and `pricing[0..1]`. The `{disjoint, complete}` semantics are enforced in `Course.validate()`: a FREE course must have a non-blank `sponsoredBy` and null `pricing`; a PAID course must have `pricing > 0` and null `sponsoredBy`. The design class diagram shows this decision as `<<Enum>> CourseAvailability` linked to `Course`.

=== Overlapping Inheritance (User / Student / Instructor)

The analytical diagram specifies `{overlapping, complete}` inheritance from `User` to `Student` and `Instructor` — a user must hold at least one role, and may hold both simultaneously. Kotlin's single-inheritance model cannot express this directly, so the roles are implemented as separate entities in separate tables: `Users`, `Students` (with a unique FK → `users`), and `Instructors` (with a unique FK → `users`). Navigation from `User` uses `optionalBackReferencedOn` for both: `val student by Student optionalBackReferencedOn Students.userId` and `val instructor by Instructor optionalBackReferencedOn Instructors.userId`. Both are nullable on the Kotlin side, reflecting that a given user record may or may not have a linked student or instructor row.

== Association Implementation

=== Attribute Validations

Validation is enforced by a `validate()` method called from overridden `companion.new()` factory methods in `Course`, `CourseRun`, and `Enrollment`. This ensures no instance can be persisted without passing all business-rule checks. Kotlin's `require()`, `check()`, and `checkNotNull()` are used throughout — they throw `IllegalArgumentException` or `IllegalStateException` with a descriptive message on failure.

Key constraints enforced:

- *`Course`*: title length must not exceed `MAX_TITLE_LENGTH` (100, a system-wide constant); FREE courses must have a non-blank `sponsoredBy` and null `pricing`; PAID courses must have `pricing > 0` and null `sponsoredBy`; the `preceding` chain is traversed to ensure no cycle exists (a course cannot precede itself directly or transitively).

- *`CourseRun`*: `days` must be non-empty; `maxPeople` must be positive; the assigned instructor must appear in `course.qualifiedInstructors`; the instructor must not have any existing run whose days and time window overlap with the new run; only live courses may have a room assigned; live courses must have a room; the room must not be taken by another live run on overlapping days and times.

- *`Enrollment`*: the course run must not be at capacity; today's date must be on or before `courseRun.startedAt`; the student must not already be enrolled in this run.

=== Optional Attributes

Optional attributes from both diagrams are implemented as nullable columns in Exposed, surfacing as `T?` Kotlin types. The notable optional attributes are: `learningGoal[0..1]` on `Student`; `endedAt[0..1]` and `room[0..1]` on `CourseRun`; `sponsoredBy[0..1]` and `pricing[0..1]` on `Course` (conditional on availability); `platformUrl` on `OnlineCourse`; `address` on `LiveCourse`; and `precedingId` on `Course` (the self-referential optional association).

=== Multi-Value Attributes

Exposed ORM does not natively support list-typed columns. Multi-value attributes are therefore stored as comma-separated `varchar` strings and exposed as typed lists via custom Kotlin getters and setters:

- `Enrollment.grades` and `examGrades` are backed by `gradesRaw` and `examGradesRaw` (`String` columns). The getter splits on `","` and maps each token to `Int`; the setter validates that every value is in the range 1–5 before joining back to a string.

- `CourseRun.days : List<DayOfWeek>` is backed by `daysRaw : String`. The getter splits and maps each token to `DayOfWeek.valueOf(it)`.

This decision is made explicit in the design class diagram, which shows both the raw storage attribute and the derived list alongside the derivation formula (e.g. `/grades = gradesRaw -> split(",") -> map(String::toInt)`).

=== Derived Attributes

Derived attributes are implemented as Kotlin computed `val` properties with no backing storage column (prefixed `/` on the design diagram):

- `Enrollment.finalGrade : Double` — computes the average of all regular grades, then averages that result with each exam grade with equal weight.
- `Enrollment.passed : Boolean` — `finalGrade >= PASSING_GRADE`, where `PASSING_GRADE = 3` is a companion constant.
- `Enrollment.grades` and `examGrades` — also treated as derived, deserialized on each access from their raw string backing fields.
- `CourseRun.days : List<DayOfWeek>` — derived from `daysRaw` on each access.
- `Student.calculateGPA()` — average of `finalGrade` across all completed enrollments; returns `0.0` for a student with no completed runs.
- `CourseRun.calculateSuccessRate()` — proportion of enrollments where `passed == true`; returns `0.0` for a run with no enrollments.

=== General Association Implementation

*One-to-many* associations are implemented using Exposed's `referrersOn` operator: `Course → Module`, `Student → Enrollment`, `CourseRun → Enrollment`, and `Instructor → CourseRun`. The "many" side holds the FK column; the "one" side navigates back via `referrersOn`.

*Many-to-many* associations use junction tables and Exposed's `via` operator: `Course ↔ Tag` (via `CoursesTags`), `Module ↔ Material` (via `ModulesMaterials`), and `Instructor ↔ Course` qualifications (via `Qualifications`).

*Self-referential* association: `Course.preceding` is an optional self-reference (`optionalReferencedOn Courses.precedingId`); the inverse `Course.followUps` uses `optionalReferrersOn`. The DB column uses `onDelete = SET_NULL` so that deleting a preceding course does not cascade-delete its follow-ups.

=== Qualified Association

The `Module → Material` association is qualified by `materialUrl`, as shown on both the analytical and design class diagrams. The qualifier is implemented in `Module.byMaterialUrl(url: String): Material?`, which searches the module's `materials` collection for the entry whose `url` matches the qualifier value. The junction table `ModulesMaterials` stores (moduleId, materialId) pairs; qualifier-based lookup is resolved in memory after the collection is loaded by Exposed.

=== Composition Association

`Course → Module` is a composition (filled diamond). Modules have no identity or meaning outside their course and cannot be transferred to another. This is enforced at the database level: `Modules.courseId` uses `onDelete = ReferenceOption.CASCADE`, so deleting a `Course` row automatically deletes all its `Module` rows without any application-level intervention.

=== Aggregation Association

`Module → Material` is an aggregation (open diamond). Materials can be referenced by multiple modules simultaneously and exist independently of any single module. The junction table `ModulesMaterials` reflects this asymmetry: `moduleId` uses `onDelete = CASCADE` (removing a module removes the link), but `materialId` uses `onDelete = RESTRICT` (a material cannot be deleted while any module still references it). This preserves shared materials when individual modules are removed.

=== Association with Attributes (Enrollment)

`Enrollment` is the association class between `Student` and `CourseRun`. It carries the attributes that belong to the relationship itself: `gradesRaw`, `examGradesRaw`, and the derived `finalGrade` and `passed`. A composite unique index on `(courseRunId, studentId)` in the `Enrollments` table prevents duplicate enrollments at the database level. The application-level check in `Enrollment.validate()` fires first and provides a descriptive error message, while the DB constraint acts as a final safety net.

== Results of Dynamic Analysis

_[This sub-section will be completed once the Use Case Scenario (Section 6), Activity Diagram (Section 7), and State Diagram (Section 8) are finalised. The changes to the design class diagram that arose from dynamic analysis — including the `status : RunStatus` attribute on `CourseRun` and the `RunStatus` enum (`SCHEDULED`, `ONGOING`, `COMPLETED`, `CANCELLED`, `ARCHIVED`) — will be documented here with explicit references to the diagrams that motivated each addition.]_
