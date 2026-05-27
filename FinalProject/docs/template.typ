#let scenario-table(
  designation: "[UC-XX-XX]",
  name: "[Use Case Name]",
  priority: "[High/Medium/Low]",
  criticality: "[High/Medium/Low]",
  actor: "[Actor]",
  preconditions: [],
  description: [],
  trigger: [],
  main-flow: [],
  alt-flows: (),
) = {
  let section-header(label) = table.cell(
    colspan: 2,
    fill: luma(230),
    align: center,
  )[*#label*]

  let alt-rows = alt-flows.map(f => (strong(f.at(0)), f.at(1))).flatten()

  table(
    columns: (auto, 1fr),
    stroke: 0.5pt,
    inset: 5pt,
    [*Attribute*], [*Details / Specifications*],
    section-header("Core Logic"),
    [*Designation*], designation,
    [*Name*], name,
    [*Priority*], priority,
    [*Criticality*], criticality,
    [*Actor*], actor,
    [*Preconditions*], preconditions,
    [*Description*], description,
    [*Trigger Event*], trigger,
    [*Main Flow*], main-flow,
    section-header("Exception Handling"),
    ..alt-rows,
  )
}

#let project(
  title: "[PROJECT TITLE]",
  author: "[Author Name] (s-number)",
  faculty: "[Faculty Name]",
  course: "[Course name]",
  lecturer: "",
  body,
) = {
  set page(
    paper: "a4",
    margin: 2.5cm,
    footer: align(right, context counter(page).display()),
  )
  set text(font: "New Computer Modern", size: 12pt)
  set par(leading: 0.85em, first-line-indent: 1.25em, justify: true)
  set list(marker: ([—], [•]))
  set heading(numbering: "1.1.")

  show heading: it => {
    v(1em, weak: true)
    it
    v(0.5em, weak: true)
  }

  page(footer: none)[
    #set par(first-line-indent: 0pt)
    #align(center)[
      #image("assets/pjait_logo.png", width: 100%)
      #v(2cm)
      #text(size: 20pt, weight: "bold")[#title]
      #v(1cm)
      #course
      #v(1cm)
      #text(size: 13pt)[#author]
      #v(1cm)
      #text()[#faculty] \
      #v(0.1mm)
      #text(weight: "bold", size: 14pt)[Polish-Japanese Academy of Information Technology] \
      #if lecturer != "" [
        #v(0.5cm)
        Lecturer: \
        #lecturer
      ]
      #v(1fr)
    ]
  ]

  counter(page).update(1)

  body
}
