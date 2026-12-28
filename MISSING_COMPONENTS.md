# Missing components (requests from apps)

Gaps an app hit while building on PixaCompose, with the app-local stand-in it uses until the
library has them. Each entry gives a suggested shape that fits `CLAUDE.md` (Pixa prefix, slots
over parameters, no raw colours, built on `PixaSurface`) and the working stand-in to copy from,
so it can be tested against a real screen.

Nothing here is decided: apply "Add nothing until a real app needs it" to each entry.

## From Petrilo, new onboarding (2026-12-23)

The stand-ins are in the Petrilo repo, branch `claude/project-thread-m5z66j`, under
`shared/src/commonMain/kotlin/com/pixamob/petrilo/`.

| Gap | Status | Suggested shape | Stand-in |
|---|---|---|---|
| Pick a number by dragging a ruler under a fixed needle | **Built**: `PixaRulerPicker` (ROADMAP 5j) | | None |
| Step progress for a short flow | **Built**: `PixaStepProgress` (5k) | | None |
| Picture option tile with a cut-out rising above it | **Built**: `PixaPictureTile` (5k) | | None |
| Display text on one line that shrinks to the width | **Built**: `PixaDisplayText` (5k) | | None |
| An icon whose parts move once | **Built**: `PixaAnimatedIcon` keeps the time, the app draws (5k). A Lottie player would be its own module and a new library: the owner's call | | None |
| A button in another shape than `shapes.md` | **Built**: `PixaShapes.roles.button` for all, `PixaButton(shape, border)` for one (5k) | | None |
| A sheet with a close button, a fixed title and fixed actions | **Built**: `PixaSheet(header, closeLabel, footer, scrollable)` (5k) | | None; `AppSheet` only passes Petrilo's words |
| One corner for every field, and one for segmented tracks | **Built**: `PixaShapes.roles.field`, `segmented` and `segment`; `PixaDatePicker` no longer takes the button's shape | | None |
| One colour out of a few as round swatches | **Built**: `PixaSwatchPicker` | | None |
| A small picture with a caption in a grid, marked by its outline only | **Built**: `PixaPictureOption` | | None |
| A small two-way switch in a pill | **Built**: `PixaSegmentedControl` (5k) | | None |
| Hero panel with a hanging card | **Built**: `PixaHeroPanel` (5k) | | None |
| Avatar tabs on tiles, with a fixed "add" | **Built**: `PixaAvatarTabs` (5k) | | None |
| A round, larger checkbox in a given colour | **Built**: `PixaCheckbox(size, shape, color, contentColor)` | | None |
| Pictures over the whole screen, with zoom | **Built**: `PixaImageViewer`, `PixaZoomable` (media), `PixaFullScreen` | | None |
| How many of an item, with − and + keys and a remove key at the lowest | **Built**: `PixaQuantityPicker` | | None |
| Which part of a cropped picture shows | **Built**: `PixaImage(alignment)` | | None |
| Chips with a plain fill while unselected | **Built**: `PixaChip(unselectedColor)` | | None |
| Colour of what is inside a progress ring | **Built**: `PixaCircularProgress(contentColor)` | | None |
| A selected tile told apart by its outline alone | **Built**: `PixaActionTile(selectedColor)` | | None |
| Long tab labels on a narrow bar | **Built**: `PixaPillNavBar` leaves out a label that would be cut | | None |
| The dimmed area behind a sheet was an unnamed button to screen readers | **Fixed**: it answers touch only; the panel keeps its dismiss action | | None |

## From Petrilo and RepVolta, review of both apps (2026-12-23)

**Status: all built** (ROADMAP 5i). The apps still use their stand-ins until they switch.

| Gap | Built as | Stand-in to remove |
|---|---|---|
| Option cards, a row of them, a searchable select for one or several values | `PixaOptionTile`, `PixaOptionRow`, `PixaSearchSelect`, `PixaMultiSearchSelect` | Both: `ui/components/OptionTile.kt`, `ButtonGroup.kt`, `SearchPicker.kt`, `SelectField.kt` |
| Reduced motion | `PixaTheme.reducedMotion`, followed by `PixaTheme.motion` | Both: `ui/components/ReducedMotion*.kt` |
| Bold, italic, code and links in text | `PixaText(AnnotatedString)` | Petrilo: `BasicText` in `ui/blog/RichText.kt` |
| Table with a fixed first column | `PixaTable` | Petrilo: `ui/blog/TableView.kt` |
| Newest value on a bar chart | `PixaBarChart(labelLast)` | Petrilo: `latestGuide()` in `ui/log/LogCards.kt` |
| Number pad stepping from last time's value | `PixaNumberPad(start)`; Done fits `customKey` | RepVolta: `NumberPad` in `ui/workout/LiveWorkoutScreen.kt` |
| Larger stepper | `PixaStepper(size = PixaStepperSize.Lg)` | Petrilo: `ui/components/Stepper.kt` |
| Avatar ring gap | `PixaAvatar(ringGap)` | None |

## From Petrilo, UI refresh (2026-12-08)

The stand-ins are in the Petrilo repo (`PetriloApp-KMP`, branches `ui-refresh-step0` to
`ui-refresh-step5`). Paths are under `shared/src/commonMain/kotlin/com/pixamob/petrilo/`.

**Status (2026-12-13): all 20 built on branch `app-requests-petrilo`** (see ROADMAP 5h and
the showcase's `AccentsSection`). What was built, where it differs from the suggestion:

| # | Built as |
|---|---|
| 1 | `Color.pixaContentOn()`, `pixaContrastRatio(a, b)`, `PixaMinTextContrast` (theme) |
| 2 | `PixaChip(color)` |
| 3 | `PixaRatingPicker(selectedColor = { value -> })`, added next to `color` instead of replacing it |
| 4 | `iconSize` on `PixaIconTile` and `PixaActionTile`; the default stays half the edge |
| 5 | Icon tile glyphs lift 35% toward `foreground` on dark |
| 6 | New `PixaFitText`, used in the action tile's label slot (the slot stays a slot) |
| 7 | `PixaText(minLines)`; `PixaFitText` takes it too |
| 8 | `brush` on `PixaSurface` (static and `onClick`) and `PixaCard` |
| 9 | `PixaBadge(color)` and a `Soft` variant, rather than a new `PixaTag` |
| 10, 11 | `PixaProgress(color, overColor, segments, caption)` |
| 12 | `PixaCalendar(day = { PixaCalendarDay -> }, size, onMonthChange)`, `onSelect` nullable |
| 13 | `PixaWeekStrip(dots, fillSelected)`, and `PixaDayStrip` for the free-scrolling strip with today centred |
| 14 | `PixaChartPoint(x, y, size, color)`, `PixaScatterChart(color)` |
| 15 | `PixaLineChart(labelLast)`: a larger dot with the value at each series' end; not on bars |
| 16 | `color` on the one-series `PixaLineChart` and `PixaBarChart` |
| 17 | `PixaSwipeActions(start, end, group)`: swipe to reveal delete on the left and a positive action on the right |
| 18 | `PixaText(onTextLayout)`, so an app can tell when text overflows `maxLines`, and `PixaExpandableText(text, moreLabel, lessLabel, collapsedLines, style, color)` |
| 19 | `PixaPillNavBar(action, insets)` and `PixaPillNavItem(selectedColor, selectedContentColor)`; a long selected label gives way to the other icons; right-to-left covered by a snapshot and a test |
| 20 | `PixaTimelineRow(first, last, node, color) { }` |

### Core (`:pixacompose`)

| # | Gap | Suggested library shape | Petrilo stand-in | Used on | Notes |
|---|---|---|---|---|---|
| 1 | Content colour for a coloured fill, chosen by contrast | `Color.pixaContentOn(): Color`, light or dark content by WCAG ratio (4.5:1), the pair taken from the style | `contrastRatio()`, `onTint()` in `ui/components/Cards.kt` | Pet header, tint chips | No pet tint reaches 4.5:1 with white, so all headers use dark text |
| 2 | `PixaChip` in a given colour | `color` on `PixaChip` (selected fill; unselected = soft fill of it), content from #1. Same exception `PixaCard` and `PixaButton` have | `TintChip` in `ui/components/Cards.kt` | Log chart period chips | |
| 3 | Selected colour per value in `PixaRatingPicker` | `color: (Int) -> Color` instead of one `Color` | `RatingPicker` in `ui/components/Visuals.kt` | Mood sheet | Each mood face outlined in its own colour |
| 4 | Icon size in `PixaIconTile` | Bigger default glyph (app uses 62% of the edge, library 50%) or `iconSize` on `PixaIconTileSize` | `glyphSize` in `ui/components/Visuals.kt` | Every icon tile | |
| 5 | Icon tint on dark theme | `tintContent()` in `Tints.kt` lifts toward white on dark (app: 35%) as it darkens on light | `glyphTint()` in `ui/components/Cards.kt` | Every icon tile in dark | |
| 6 | `PixaActionTile` label that never splits a word | Label fits its longest word: shrink just enough (app: to fit, minus 5%), up to two lines | `TileLabel` in `ui/components/Visuals.kt` | Add grid ("Temperature", "Toilettage") | Uses `BoxWithConstraints`, so the tile row must not ask for intrinsic height (that crashed) |
| 7 | `PixaText(minLines)` | Pass through to `BasicText` | `TileLabel` measures and reserves the height | Reminder category row | Keeps fixed-width tiles in a scrolling row one height when some labels wrap |
| 8 | Flat one-hue gradient surface | `brush` on `PixaSurface` (or `PixaCard(brush)`), content from #1 | `GradientCard` in `ui/components/Cards.kt` | Pet header, Pro hero | The lighter or darker end sits under the text |
| 9 | Status tag, soft or solid | `PixaBadge` variant or `PixaTag(color, solid)`; text always says the status | `StatusChip` in `ui/components/Cards.kt` | Overdue card, reminder rows, value chips, vaccines "Due soon" | |
| 10 | Goal bar with caption and over-goal state | `PixaProgress` linear with a caption slot and an over state (fills, changes colour, caption says "320 over") | `GoalBar` in `ui/components/Cards.kt` | Long medication courses | |
| 11 | Segmented progress | `PixaProgress` with `segments: Int`, caption slot | `SegmentedBar` in `ui/components/Cards.kt` | Medication course ("Day 3 of 7") | Falls back to #10 past 14 segments |
| 12 | Calendar with a custom day cell | `PixaCalendar(day = { date -> ... })` slot (fill, content, outline per day), selection optional | `MoodCalendar` in `ui/insights/MoodCalendar.kt` | Mood calendar | Grid of `PixaSurface` cells; month header with chevrons |
| 13 | Day strip with coloured dots and a filled selected pill | On `PixaWeekStrip` (today it has one marked fill, a grown outlined selection, and swipes a week at a time): `dots: (LocalDate) -> List<Color>` (max 3), a filled selected pill, optional free scrolling over a date range | `DayStrip` in `ui/components/DayStrip.kt` | Reminders | Selected pill uses `foreground`/`background`, so it stands out in light and dark |

### Charts (`:pixacompose-charts`)

| # | Gap | Suggested shape | Petrilo stand-in | Used on | Notes |
|---|---|---|---|---|---|
| 14 | `PixaScatterChart` colour, and colour and size per dot | `color`, and `PixaChartPoint(x, y, size?, color?)` | None; a labelled "Severe" `PixaChartGuide.Band` in `TypeChart` (`ui/log/LogCards.kt`) | Symptom chart | Severity by size and colour isn't possible today; dots stay primary |
| 15 | Direct label at the newest point | `labelLast: Boolean` (or a point-annotation slot) on line and bar charts | `latestGuide()` in `ui/log/LogCards.kt`: a `PixaChartGuide.Line` at the latest value with its label | Weight, food, mood charts | Works, but draws a full-width line; a guide label can sit over a dot |
| 16 | Single-series overloads take no colour | `color` on `PixaLineChart(values)` and `PixaBarChart(values)` | Uses the series overload with one `PixaChartSeries(color = tint)` | Every log chart | Small convenience |
| 17 | Row swipe actions in place of inline delete and edit buttons | Reveal (not fire) one action per side: delete at the start, away from a right thumb; edit or done at the end; one open row per list; screen-reader actions | Trash icon buttons in each row | Reminders, history, attachments, sharing | `PixaSwipeRow` fires delete on the swipe and has no end action |
| 18 | Expandable text with a preview | `PixaExpandableText(text, collapsedLines = 2, moreLabel, lessLabel)`: shows the first lines with "More" only when the text overflows, expands and collapses with motion. `PixaAccordionItem` hides its content entirely under a heading, so it cannot show a preview | `ExpandableNote` in `ui/components/ExpandableNote.kt` (`PixaText(maxLines, onTextLayout)` + `animateContentSize` + a ghost text button) | Health history notes | Needed `PixaText(onTextLayout)` first, added |
| 19 | Floating pill bottom bar: a rounded capsule detached from the screen edge, icon-only tabs, the active one growing into a soft pill with icon and label, and an optional round primary button detached beside it | Extend `PixaPillNavBar`, which already has the floating capsule, the animated icon-to-label pill, selected state, labels for screen readers and theme tokens. Missing: (a) `action` slot for a button beside the capsule, the capsule then filling the rest of the width with its tabs spread; (b) `selectedColor` and `selectedContentColor` on `PixaPillNavItem` (the pill is always `primary`, so no soft white pill on a grey capsule); (c) a long label giving way to the other icons on narrow phones (it is measured without a limit); (d) an insets option (today the app adds `navigationBarsPadding()`); (e) an RTL snapshot (the layout mirrors by construction, but nothing tests it) | None yet; the app uses `PixaBottomBar` and a separate `PixaFab` in `App.kt` | Main shell (Home, Health, Records, Reminders, and the add button) | Reference: the owner's picture of a fitness app bar, a Home pill with its label, three icon tabs and a round + button |
| 20 | A timeline row for a lazy list: a line and a node per item, the line broken between groups such as months. `PixaTimeline` is a whole `Column` with done and current states | `PixaTimelineRow(first, last, node, color) { }` | `TimelineEntry` in `ui/log/HistoryList.kt` (a line drawn behind an `IconTile`) | Health log history and its "See all" sheet | Listed in Petrilo's own `MISSING_COMPONENTS.md` first |

### Probably app-only (the owner decides)

- Doodle icon set and the five duotone mood faces (`ui/components/DoodleIcons.kt`): app art,
  against the `PixaIcons` rule.
- Card fills by meaning (`SoftCard`, `AlertCard`, `InkCard`, `FillCard` in `ui/components/Cards.kt`):
  thin wrappers over `PixaCard(color, contentColor)` with Petrilo's own rules.
- `StatCard`: close to `PixaStatTile`; Petrilo may switch to it.
- Reminder rows by status (`ui/components/ReminderRow.kt`): built from `PixaListItem` and #9.
