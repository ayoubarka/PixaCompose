# Using PixaCompose in an app

PixaCompose is a Compose Multiplatform UI library (Android, iOS, desktop) built on
`compose.foundation` only. There is no Material in it. Every component is prefixed `Pixa`, and
its look comes from one `PixaStyle` object given to `PixaTheme`.

## Add it

Versions the library is built with: Kotlin 2.4.21, Compose Multiplatform 1.12.2, AGP 9.4.1,
Gradle 9.6.0, JDK 17, minSdk 24. An app may use newer Kotlin and Compose versions than these,
not older ones.

```kotlin
// shared/build.gradle.kts
commonMain.dependencies {
    implementation("com.pixamob:pixacompose:2.0.0-alpha03")           // core, always
    implementation("com.pixamob:pixacompose-media:2.0.0-alpha03")     // PixaImage (Coil)
    implementation("com.pixamob:pixacompose-charts:2.0.0-alpha03")    // charts (Vico 3.3.1)
}
```

To work against the library source instead of a released version, add this to the app's
`settings.gradle.kts`; Gradle then swaps the coordinates above for the local modules. This
only works when the app uses the same Kotlin, Compose and Android Gradle plugin versions as the
library, so prefer the released version:

```kotlin
includeBuild("../PixaCompose")
```

Do not add Material (`compose.material`, `material3`) to the app's UI. An Android app that
loads images from the network needs the `INTERNET` permission in its manifest.

## Theme

```kotlin
val base = PixaStyles.Minimal            // or PixaStyles.Cartoon
val appStyle = base.copy(
    lightColors = base.lightColors.copy(primary = Color(0xFF1F9D7A), primaryForeground = Color.White),
    darkColors = base.darkColors.copy(primary = Color(0xFF4FD1AE), primaryForeground = Color(0xFF05241C)),
    shapes = base.shapes.copy(md = RoundedCornerShape(16.dp), lg = RoundedCornerShape(24.dp)),
).withFontFamily(body = bodyFont, heading = headingFont)

PixaTheme(style = appStyle) { App() }   // darkTheme defaults to the system setting
```

Single kinds of component can leave the shape scale through `roles`; what is not set follows it:

```kotlin
shapes = base.shapes.copy(
    lg = RoundedCornerShape(16.dp),
    roles = PixaShapeRoles(
        button = CircleShape,                // PixaButton
        panel = RoundedCornerShape(24.dp),   // sheets, dialogs, PixaHeroPanel
        picture = RoundedCornerShape(20.dp), // PixaPictureTile
        tile = RoundedCornerShape(14.dp),    // day, action and avatar tiles
        icon = RoundedCornerShape(25),       // PixaIconTile, a share of its size
        field = RoundedCornerShape(12.dp),   // text, search, code, select, date and time fields
        segmented = RoundedCornerShape(12.dp), // the track of PixaSegmentedControl and PixaTabs
        segment = RoundedCornerShape(9.dp),  // the picked part inside that track
    ),
),
```

Read tokens through `PixaTheme`: `colors`, `typography`, `shapes`, `spacing`, `decoration`,
`motion`.

- Colors: `background`, `foreground`, `card`, `cardForeground`, `primary`, `primaryForeground`,
  `secondary`, `secondaryForeground`, `muted`, `mutedForeground`, `accent`, `accentForeground`,
  `destructive`, `destructiveForeground`, `success`, `successForeground`, `border`, `input`, `ring`,
  and `categories`: distinct hues for telling things apart (a pet's ring, a log type). Read one
  with `colors.category(index)`, which wraps around and falls back to `primary` when the list
  is empty.
  An app that builds its own `PixaColors` (not with `copy`) must set `success` and
  `successForeground` too.
- Typography: `h1`, `h2`, `h3`, `body`, `bodySmall`, `label`, `caption`.
- Shapes: `sm`, `md`, `lg`, `full`.
- Spacing: `xs` 4, `sm` 8, `md` 12, `lg` 16, `xl` 24, `xxl` 32.
- Decoration: `borderWidth`, `filledBorderWidth`, `containerBorderWidth`, `controlShadow`,
  `containerShadow`, `press`, `focusRing`. `containerBorderWidth` is the outline of resting
  containers (`PixaCard`, `PixaActionTile`) and defaults to `borderWidth`, so a style that does
  not set it looks as before. Inputs, outlined buttons and overlays keep `borderWidth`.

Flat cards, set apart by their fill alone:

```kotlin
val flat = base.copy(
    decoration = base.decoration.copy(containerShadow = PixaShadow.None, containerBorderWidth = 0.dp),
)
```

Content on an app's own colour: `color.pixaContentOn()` gives the theme's light or dark content
colour for text and icons on that fill, light when it reaches 4.5:1 (`PixaMinTextContrast`),
dark otherwise. `pixaContrastRatio(a, b)` gives the WCAG ratio between two colours.

```kotlin
PixaCard(color = petColor, contentColor = petColor.pixaContentOn()) { PixaText(pet.name) }
```

Less movement: `PixaTheme` follows the system's Reduce Motion (iOS) or removed animations
(Android). `PixaTheme.motion` then arrives at once, skeletons hold still and a loading button
is faded with its whole edge lit; spinners keep turning. Read `PixaTheme.reducedMotion` for the app's own
animations, or pass `PixaTheme(reducedMotion = ...)` to decide yourself.

Touch targets: tappable controls smaller than 48dp reserve 48dp around themselves. Provide
`LocalPixaMinimumTouchTarget` with another value (or `0.dp`) to change that for a subtree.

Fonts loaded from Compose resources are composable, so build the `FontFamily` inside the
composition and `remember` the style.

## Components

Signatures are shortened: every component also takes `modifier`, and interactive ones `enabled`.
Trailing lambdas are content slots.

### Basics (`primitives`)

| Component | Use |
|---|---|
| `PixaText(text, style, color, textAlign, maxLines, overflow, minLines)` | All text. `text` is a `String`, or an `AnnotatedString` for bold, italic, code and links inside a line (style links with `TextLinkStyles`: underlined, coloured only if the colour reads as text). Takes the surrounding content color by default. `minLines` keeps that many lines of height, so texts in a row line up. |
| `PixaIcon(imageVector or painter, contentDescription, tint, size)` | Icons. `PixaIcons` has only Check, Close, Plus, Minus and three chevrons; bring the app's own icon set. |
| `PixaSurface(...)` | Fill, border, shadow, press feedback. Four forms: static, `onClick`, `checked`/`onCheckedChange`, `selected`/`onClick` (which takes `ripple`). Build custom tappable things on this. The `onClick` form takes `loadingColor` for a busy control: faded, shimmering, a light around its edge, no clicks. The static and `onClick` forms take `brush`, painted over `color` (a flat one-hue gradient). |

### Actions and display (`components`)

| Component | Use |
|---|---|
| `PixaButton(onClick, variant, size, loading, color, contentColor) { }` | Variants: Primary, Secondary, Outline, Ghost, Destructive. Sizes: Sm, Md, Lg. Put an icon in the content for an icon button; its corners are `PixaShapes.roles.button`, so pass `shape = PixaTheme.shapes.full` for a round one. `loading = true` fades the button, runs a shimmer over it and a light around its edge, and takes no taps; the label stays. `color`/`contentColor` override the fill for brand buttons. |
| `PixaCard(color, contentColor, contentPadding, brush) { }` | Container. Pass a color for colored tiles, and `brush` for a gradient (set `contentColor`, e.g. `pixaContentOn()`); a bento layout is cards in rows and columns. Its outline follows `decoration.containerBorderWidth` (see Theme for flat cards). |
| `PixaListItem(onClick, leading, trailing, supporting) { headline }` | One row of a list or settings screen. |
| `PixaBadge(variant, color) { }` | Small status label. Variants: Primary, Secondary, Outline, Destructive, Soft (faint fill, text in the colour). `color` gives Primary and Soft an app accent; the text should still say the status. |
| `PixaChip(selected, onClick, color, unselectedColor) { }` | Filter or date-strip pill. `color` makes a category chip: filled when selected (content by `pixaContentOn`), a soft fill of it when not. `unselectedColor` gives the unselected ones a plain fill with the card outline instead. |
| `PixaAvatar(size, color, contentColor, ringColor, ringWidth, ringGap, selected, onClick, contentDescription) { }` | Round frame for initials, an icon or `PixaImage`. Sizes: Sm, Md, Lg, Xl; `Modifier.size` overrides the edge. `ringColor` draws a ring with a gap (`ringGap`, 2 dp; 0 sits tight); `selected = false` thins it to a hairline. `onClick` makes it tappable. |
| `PixaAvatarRow(items, selected, onSelect, onAdd, addLabel, avatarSize, label = { item -> }) { item, current -> avatar }` | Scrolling row of avatars with a label under each, the selected one ringed, and an optional "add" entry at the end. |
| `PixaIconTile(color, size, iconSize) { icon }` | Icon on a soft square of its own color, for categories and list rows. Sizes: Sm, Md, Lg, Xl; `iconSize` overrides the icon (half the edge by default). On a dark theme the icon is lifted toward the foreground so dark accents read. |
| `PixaActionTile(onClick, color, selected, iconSize, label = { }) { icon }` | Tappable icon tile with a label under it: quick actions, or a type picker with `selected` (`selectedColor = card` keeps the fill and marks it by the outline). Use `PixaFitText` as the label when it may meet a long word. |
| `PixaFitText(text, style, maxLines, minLines)` | A short label that wraps between words and shrinks to fit its longest word instead of splitting it ("Temperature", "Toilettage"). Measures its space, so not inside an intrinsic-size row. |
| `PixaFab(onClick, size) { icon }` | Round floating button for the screen's main action; place it with `Modifier.align`. Sizes: Md, Lg. |
| `PixaEmptyState(picture, message, action) { title }` | Picture, title, message and one action, centered. No background; wrap it in a `PixaCard` to frame it. |
| `PixaAlert(variant, icon, title) { }` | Inline message. Variants: Default, Destructive. |
| `PixaSeparator(orientation)` | Divider line. |
| `PixaSkeleton(shape)` | Loading placeholder; size it with the modifier. |
| `PixaSpinner(size, strokeWidth, color)` | Loading of unknown length; works inside a button. |
| `PixaProgress(value, color, overColor, segments, caption)` / `PixaCircularProgress(value, size, strokeWidth, color, trackColor, contentColor) { }` | Known progress, 0..1. The bar takes `color`, `overColor` (a value past 1 fills the bar and caption in it: over a goal), `segments` (separate steps, such as a course's days) and a `caption` slot that says the progress in words. The ring has a center slot; `color` tints it (primary by default), e.g. `colors.category(i)`. |
| `PixaPageDots(count, current, contentDescription)` | Pager indicator. |
| `PixaWeekStrip(days, today, marked, selected, onSelect, labels, onPrevious, onNext, dots, fillSelected)` | A week of day pills. `dots = { day -> colors }` puts up to three dots under a date (that day's reminders); `fillSelected` fills the selected day with the foreground colour instead of outlining it. |
| `PixaSwipeActions(start, end, group, key, color, shape, actionWidth, minHeight, style, showLabels) { }` | A list row that slides to reveal actions on each side: `start` (a list; swipe toward the end, so on the left in LTR, for delete, destructive colour by default) and `end` (a list; swipe toward the start, for edit or done, primary by default). `style` is `Ghost` (icon and label in the action's colour on the row's fill, the default) or `Filled`. A swipe only reveals; tapping an action runs it and closes the row. Rows are at least `minHeight` (64 dp) with content centred; every action `actionWidth` (56 dp: a 48 dp button and spacing); actions show their icon only, the label going to screen readers, unless `showLabels`. Rows sharing a `rememberPixaSwipeGroup()` open one at a time; put `Modifier.pixaSwipeGroup(group)` on the list so a scroll or an outside tap closes it. Every action is a screen-reader custom action. Unlike `PixaSwipeRow`, nothing fires on the swipe alone. |
| `PixaPillNavBar(color, contentColor, insets, ripple, action) { PixaPillNavItem(selected, onClick, selectedColor, selectedContentColor, label) { icon } }` | Floating capsule; the selected item grows into a pill with its label, or keeps to its icon where the label would be cut. With an `action` (usually a `PixaFab`) it fills its width: the capsule beside the button, items spread. `color = muted` with `selectedColor = card` gives a quiet grey capsule with a white pill. Place it over the content, pass `insets = WindowInsets.navigationBars` to sit above the system bar, and end scrolling content with room for it. Touches on the bar, gaps included, never reach what is behind. Items ripple from the touch unless `ripple = false`. The selected item changes colour in the next frame; if a tab's screen is heavy to build, hold the bar's selection in its own state and switch the screen one frame later (`LaunchedEffect(tab) { withFrameNanos { }; shown = tab }`), or the bar waits for it. `PixaBottomBar` is the docked bar with all labels showing. |
| `PixaDayStrip(selected, onSelect, today, daysBefore, daysAfter, color, tileColor, selectedColor, labels, dots, description)` | Day tiles that scroll freely around `today`, which opens centred on screen; a tapped or newly `selected` day glides to the centre, and clearing `selected` brings today back. The selected tile sits on `selectedColor` (a soft fill of `color`) with text and outline in `color`, today is outlined in `color`, others sit on `tileColor` (the card colour) with the container outline; up to three `dots` per day; the ends fade. For a day filter such as a reminders list. |
| `PixaStepper(steps, current, size)` | Numbered steps of a flow. Sizes: Md (28 dp circles), Lg (38 dp). |
| `PixaTable(columns, rows, header = { column -> }, isSection, firstColumnShare, firstColumnMax, minColumnWidth) { row, column -> }` | A table whose first column stays while the others scroll sideways together; nothing scrolls when they fit. `isSection` rows are a full-width band naming the rows under them. Put it in a `PixaCard(contentPadding = PaddingValues(0.dp))`. All rows are composed at once: for comparisons, not long data. |
| `PixaTimeline(steps, current, indicator) { index -> }` | Vertical stepper: a dot and line per step with content beside it. Steps before `current` are done, `current` is outlined, later ones muted; pass `current = steps` when all are done. `indicator` replaces the check/number in a dot. |
| `PixaHeroPanel(height, color, header, card, cardOverlap) { word, picture }` | The large coloured panel a page opens with. `content` is drawn back to front and cut at the rounded edge, `header` lies over it, `card` hangs over the lower edge and takes the height it needs. |
| `PixaDisplayText(text, maxSize, minSize, alignment, tracking, contentDescription)` | One very large word or number on one line that shrinks to the width. It ignores the reader's font size, so say the same nearby in normal text, or give a `contentDescription`. |
| `PixaAnimatedIcon(playKey, size, color, durationMillis, delayMillis) { progress, color -> }` | An icon the app draws, played once when it appears or `playKey` changes, still with reduced motion. |
| `PixaTimelineRow(first, last, node, color) { }` | One row of a timeline for a list, lazy or not: a node (usually a small `PixaIconTile`) on a line that joins the rows above and below, content beside it. Set `first` and `last` per group to break the line between months. No spacing between rows; `Modifier.heightIn(min = 64.dp)` for an even height. `PixaTimeline` is the stepper with done and current steps. |
| `PixaExpandableText(text, moreLabel, lessLabel, collapsedLines, style, color)` | A text cut to `collapsedLines` (2) with a More button only when it does not fit; tapping opens it in full and Less folds it back. For notes in a list. |
| `PixaAccordionItem(expanded, onExpandedChange, title) { }` | Collapsible section. |

### Forms

| Component | Use |
|---|---|
| `PixaInput(value, onValueChange, placeholder, leading, trailing, isError, keyboardOptions, ...)` | Single-line field. |
| `PixaTextarea(value, onValueChange, placeholder, minLines, maxLines, isError)` | Multi-line field, always 3 lines tall unless `minLines` and `maxLines` say otherwise; more text scrolls inside. |
| `PixaField(label, helper, error) { }` | Label, helper and error around a control; inputs inside turn red when `error` is set and are named after `label` for screen readers. An app's own control can read `LocalPixaFieldLabel`. |
| `PixaCodeInput(value, onValueChange, length)` | Verification code boxes, digits only. |
| `PixaCheckbox(checked, onCheckedChange, contentDescription, size, shape, color, contentColor)` / `PixaSwitch(checked, onCheckedChange)` / `PixaRadioButton(selected, onClick)` | Toggles. The checkbox takes a `size` and `shape`, such as `shapes.full` for the round tick of a to-do list. They have no label; put a `PixaText` next to them. |
| `PixaSlider(value, onValueChange, valueRange, valueLabel)` | `valueLabel` shows a bubble above the thumb while touched. |
| `PixaRulerPicker(value, onValueChange, valueRange, step, ticksPerLabel, label, valueText)` | A number picked by dragging a ruler under a fixed needle, with fling: a weight, a height, a dose. It calls back only when the step changes, so the first call means the user chose. Show the value above it yourself. |
| `PixaPictureTile(selected, onClick, color, height, rise, picture = { }) { label }` | One choice as a picture on its own coloured tile, for a short visual question. A cut-out may stand above the tile by `rise`. Outline, tick and a small step closer when selected. |
| `PixaPictureOption(selected, onClick, picture = { }) { label }` | One of many small pictures with a short caption, for a grid three to five across. The outline alone marks the selected one, so nothing covers the picture. |
| `PixaSwatchPicker(options, selected, onSelect, color = { }, label = { })` | One colour out of a few, as round swatches that wrap; a ring marks the selected one. `label` names the colour for screen readers. |
| `PixaSegmentedControl(options, selected, onSelect) { option -> }` | Two to four values in one capsule with a sliding thumb: a unit, a filter. Wraps its content; `Modifier.fillMaxWidth()` stretches it. `PixaTabs` switches pages. |
| `PixaQuantityPicker(value, onValueChange, min, max, onRemove, removeIcon, labels)` | A small whole number between a − and a + key, for how many to buy. With `onRemove` the − key becomes a remove key at `min`. |
| `PixaRatingPicker(value, onValueChange, max, color, selectedColor) { value -> }` | Row of square buttons for 1..`max`. Numbers by default; pass `{ PixaRatingFace(it) }` for faces. `selectedColor = { value -> }` gives each value its own selected colour (a mood scale). |
| `PixaSelect(expanded, onExpandedChange, value = { }) { PixaMenuItem... }` | Field that opens a menu. |
| `PixaOptionTile(selected, onClick, stacked, role, picture = { }) { label }` | One choice as a card: a small picture beside the label (above it when `stacked`), an outline and a tick when selected. `PixaActionTile` starts something; this holds a value. |
| `PixaOptionRow(options, selected, onSelect, picture = { option -> }) { option -> label }` | Two to four equal option tiles, one picked: units, a pet's sex. Not with `PixaFitText` labels. |
| `PixaSearchSelect(options, selected, onSelect, expanded, onExpandedChange, title, label = { "name" }, rank, pinned, columns, labels, picture)` | Field that opens a sheet with a search field over a grid of option tiles, for a long list. Alphabetical by `label`; search ignores case and accents. `rank` puts options first (-1) or last (1); `pinned` ones ("Other") stay whatever is typed. `picture` gets null for the empty field. |
| `PixaMultiSearchSelect(options, selected: Set, onToggle, ...)` | The same for several values: the sheet stays open until Done, and chosen values show as chips under the field that a tap removes. |
| `PixaPlaceFields(value: PixaPlace, onValueChange, places, errors, labels)` | Country, state, city and postal code that fill each other in: a city brings its state, a postal code all three. `places` is a `PixaPlaces`: `rememberPixaUsPlaces()` from the optional `pixacompose-places` (show `PixaPlacesCredit` with the app's licences), or your own list. |

### Navigation

| Component | Use |
|---|---|
| `PixaAvatarTabs(items, selected, onSelect, key, onAdd, addLabel, badges, label) { item, current -> avatar }` | One tab per profile or workspace: an avatar over its name on a tile. "Add" stays fixed at the start while the tabs scroll beside it; the current one is brought into view. All colours are parameters, so it sits on a coloured panel too. |
| `PixaStepProgress(steps, current, color, thickness, contentDescription)` | A short flow's progress as equal thin bars in one colour. `PixaStepper` is the numbered form. |
| `PixaTopBar(navigation, actions, size, showDivider) { title }` | Screen header. Sizes: Md (56dp), Lg (72dp). `showDivider = false` drops the line under it. |
| `PixaAvatarSwitcher(items, selected, onSelect, expanded, onExpandedChange, showLabel, onAdd, addLabel, label = { }) { item, current -> avatar }` | Pill with the current avatar, its label and a chevron; opens a menu with a check on the current item and an optional "add" row. Wraps its content unless the modifier gives a width (`fillMaxWidth()`, `width(240.dp)`); `showLabel = false` keeps only avatar and chevron. |
| `PixaBottomBar(ripple) { PixaBottomBarItem(selected, onClick, label) { icon } }` | Bottom tabs. Items ripple from the touch unless `ripple = false`. |
| `PixaTabs { PixaTab(selected, onClick) { } }` | Segmented switch inside a screen. |

There is no navigation library inside PixaCompose; the app chooses its own.

### Overlays

All take `visible` and `onDismissRequest` and stay composed so they can animate out.

| Component | Use |
|---|---|
| `PixaDialog(visible, onDismissRequest) { }` | Centered modal. |
| `PixaSheet(visible, onDismissRequest, header, closeLabel, footer, scrollable) { }` | Bottom sheet; drag down to dismiss. `header` and `footer` stay in place while `scrollable` content scrolls between them; `closeLabel` adds a close button beside the header. Rides up with the keyboard and keeps its content above the gesture bar, so forms work inside it; do not add `imePadding()`. A scrolling list inside conflicts with the drag. |
| `PixaPopover(visible, onDismissRequest, side) { }` | Panel anchored to the layout it is declared in. |
| `PixaMenu(visible, onDismissRequest) { PixaMenuItem(onClick) { } }` | Anchored action list. |
| `PixaTooltip(tooltip = { }) { content }` | Hover on desktop, long press on touch. |
| `rememberPixaToastState()`, `state.show(title, description, variant)`, `PixaToastHost(state, position, offset)` | Toasts. Variants: Default, Success, Destructive. The newest is in front with up to two behind it; more wait their turn. A bar shows the time left; touching the stack (or hovering) fans it out and stops the countdown until the touch ends. `durationMillis` sets the time, `Long.MAX_VALUE` keeps a toast. Put one host at the root of the app, above the content, aligned to match `position` (Top or Bottom); `offset` keeps them clear of a top bar. |

### Optional modules

| Component | Module | Use |
|---|---|---|
| `PixaImage(model, contentDescription, shape, contentScale, alignment, placeholder, error)` | `pixacompose-media` | URL, file or bytes. It has no size of its own; give it one. `alignment` picks the part a crop keeps. |
| `PixaLineChart(values, labels, smooth, fittedYAxis, drawIn, color, labelLast)` / `PixaBarChart(values, labels, barWidth, color, labelLast)` | `pixacompose-charts` | One series, in `color` (primary by default). `labelLast` (line, also on the series form) marks each series' newest value with a larger dot and writes it there; on bars it writes the newest bar's value over it, the total when stacked (not for side-by-side bars of several series). Touch or slide a finger across to show the value nearest it; the value stays after release, and a tap on the same point hides it. A sideways slide, or a slide after a long press, keeps a scrolling screen still; a drag that starts vertically scrolls it. `fittedYAxis` fits the axis to the values instead of starting at 0; `drawIn` draws the line in from the left. |
| `PixaLineChart(series, …)` / `PixaBarChart(series, stacked, …)` | `pixacompose-charts` | Several `PixaChartSeries` (name, color, `dashed`), colored by the style's category hues unless set. Bars sit side by side or `stacked`. Both, and the one-series forms, take `showValues`, `guides` (`PixaChartGuide.Line` for a goal, `.Band` for a range) and `visiblePoints` (scroll and pinch through longer data); the line also takes `area` and `showPoints`. |
| `PixaScatterChart(points, labels, fittedYAxis, dotSize, color, guides, visiblePoints)` | `pixacompose-charts` | `PixaChartPoint(x, y, size, color)` dots; several may share an x (readings logged a few times a day). A point's own `size` and `color` carry a second cue, such as larger, redder dots for severe symptoms. |
| `PixaComboChart(bars, lines, separateAxes)` | `pixacompose-charts` | Bars and lines over the same x positions; `separateAxes` measures the lines on their own, fitted axis at the end. |
| `PixaCandlestickChart(candles)` | `pixacompose-charts` | `PixaCandle(open, close, low, high)` per period; rises in the success color, falls in the destructive one. |
| `PixaPieChart(values, colors, donut, showValues) { center }` | `pixacompose-charts` | Slices in category hues; a donut draws `center` in its hole. Vico marks pies experimental. |
| (all charts) | `pixacompose-charts` | `formatValue` turns a number into the text shown on the axis, value labels and marker (plain number with up to two decimals by default). Line and bar charts take `interactive = false` to drop the touch marker, for a small chart inside a tappable card. Charts are always drawn left to right, also in RTL layouts. |
| `PixaChartLegend(series)` / `PixaChartLegend(names, colors)` | `pixacompose-charts` | A dot and a name per series or slice, wrapping; place it next to the chart. |
| `PixaCalendar(selected, onSelect, today, firstDayOfWeek, isEnabled, labels, size, years, onMonthChange, day)` | `pixacompose` | One month, single date. Uses `kotlinx.datetime.LocalDate`. `onSelect = null` only shows days. `day = { d: PixaCalendarDay -> }` draws each cell (a face on a coloured square for a mood month). `size`: Md, Lg. `years = 1990..2030` turns the title into a button for picking the month and year directly. `onMonthChange` returns false to stay on the month (e.g. to show a paywall). |
| `PixaDatePicker(value, onValueChange, expanded, onExpandedChange, placeholder, years, format, ...)` | `pixacompose` | Field that opens the calendar. A tap on its title picks the month and year; `years` limits the list (a birthday: `today.year - 100..today.year`), by default 100 back and 20 ahead. |
| `PixaTimeInput(value, onValueChange, use24Hour, isError, labels)` | `pixacompose` | Hour and minute segments, plus AM/PM when `use24Hour = false`. Uses `kotlinx.datetime.LocalTime`; gives null while a segment is empty. Typing moves to the next segment; arrow keys step a segment. |

## Rules for app code

- Use `Pixa*` components and `PixaTheme` tokens for everything visible. No Material components,
  no hardcoded colors or text sizes in screens; brand colors live in the app's one `PixaStyle`.
- Layout is plain Compose: `Row`, `Column`, `Box`, `LazyColumn`, `Scaffold`-like structure by hand.
- Compose a screen from existing components before writing a new one. If something app-specific
  is needed, build it in the app on top of `PixaSurface`, `PixaText` and the tokens.

## When a component is missing

Do not work around it silently and do not pull in Material for it. Say so:

1. Name what is missing and the screen that needs it.
2. Build a small app-local version on `PixaSurface` and the tokens so work continues.
3. Add a line to `MISSING_COMPONENTS.md` at the root of the app: the component, the screen, and
   the app-local file standing in for it.

That list is what decides which components are added to the library next.

## Known limits

- Verified on desktop and one Android phone. iOS is compiled in CI but has not been run on a device.
- Not in the library: range dates, a time picker with a dial or wheel, pull to refresh, pager,
  drawer, search bar, snackbar actions. Right-to-left is handled for chevrons and the time input,
  and charts stay left to right; other components have not been checked in RTL.
