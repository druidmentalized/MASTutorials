// Fills remaining vertical space on the current page.
// pos.y is from content-area top, so both margins are subtracted from page.height.
// Pass caption: [text] to wrap in a numbered figure; omit for no caption.
#let diagram(path, caption: none) = context {
  let pos = here().position()
  let cap-offset = if caption != none { 1.2cm } else { 0pt }
  let remaining = page.height - pos.y - 2 * page.margin - cap-offset
  figure(
    image(path, width: 100%, height: remaining, fit: "contain"),
    caption: caption,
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
    block(sticky: true, it)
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
