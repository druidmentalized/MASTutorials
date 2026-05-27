#import "../template.typ": scenario-table

= Use Case Scenario

The following scenario describes the most complex (non-trivial) use case selected for detailed analysis. This use case references other use cases and represents a core workflow of the system.

#figure(
  scenario-table(
    designation: "[UC-XX-XX]",
    name: "[Non-Trivial Use Case Name]",
    priority: "[High/Medium/Low]",
    criticality: "[High/Medium/Low]",
    actor: "[Actor]",
    preconditions: [_[Describe preconditions: what state the system and actor must be in before this use case can begin.]_],
    description: [_[Brief description of what this use case accomplishes and why it is non-trivial (i.e., it includes or extends another use case).]_],
    trigger: [_[Describe what event or action triggers this use case.]_],
    main-flow: [
      1. _[Step 1 — describe system or actor action.]_ \
      2. _[Step 2.]_ \
      3. _[Step 3.]_ \
      4. _[Step 4.]_ \
      5. _[Step 5 — describe conclusion and system confirmation.]_
    ],
    alt-flows: (
      ("[Exception Label 1]", [_[Step Xa — describe the alternative or exception flow and how the system handles it.]_]),
      ("[Exception Label 2]", [_[Step Xb — describe the alternative or exception flow and how the system handles it.]_]),
    ),
  ),
  caption: [Use Case Specification: [UC-XX-XX] — [Use Case Name]. Source: Own work.],
  kind: table,
)
