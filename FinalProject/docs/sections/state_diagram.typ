#import "../template.typ": diagram

= State Diagram

#diagram("assets/state.pdf", caption: [State Diagram])

The state diagram models the lifecycle of a `CourseRun` object. A run is created by calling `runCourse()`, which immediately places it in the *Scheduled* state — the only state reachable from the initial pseudo-state. From this point the lifecycle can proceed along two paths.

The normal path advances the run through three sequential states. When the current date reaches `startedAt`, the trigger `when(now >= startedAt)` fires and `closeEnrollments()` moves the run to *Ongoing*, locking the participant list. The run remains ongoing until its end date is reached: provided `endedAt` is not null, the trigger `when(now >= endedAt)` fires and `endCourse()` transitions the run to *Completed*. A completed run can then be manually retired by calling `archiveRun()`, moving it to *Archived*.

The cancellation path is available from both *Scheduled* and *Ongoing*. Calling `cancel()` from either state routes through a merge junction and reaches *Cancelled*. This reflects the business rule that a run may be cancelled before it starts or while it is in progress, but not once it has already completed.

Both *Cancelled* and *Archived* are terminal states: they converge on a final pseudo-state and no further transitions are defined. The guard `[endedAt != null]` on the `endCourse()` transition enforces that open-ended runs (where no end date was set) cannot be completed automatically — they must have a concrete end date before the trigger can fire.
