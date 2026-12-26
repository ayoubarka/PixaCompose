# Roadmap

Decisions taken on 2026-11-12:

- **Distribution:** Maven library (`com.pixamob:pixacompose`). A copy-in registry may come later.
- **Headless base:** our own primitives on `compose.foundation`. No Material, no third-party UI libraries in the core module.
- **Targets:** Android and iOS for apps, plus desktop for the showcase and snapshot tests.
- **Repo:** same GitHub repo; 1.x moves to a `legacy` branch, `main` restarts as 2.0.
- **Two built-in styles:** Minimal (tools, health, finance) and Cartoon (games, playful apps). Any other look is an app's own `PixaStyle`, usually a `copy()` of Minimal with its colors, radii and fonts. Neon was removed after it proved a third look needs no component edits.
- **Bento is a layout, not a style:** cards of mixed sizes in rows and columns. There is no Bento style. (2026-12-05: Repnify needed tiles spanning rows, so `PixaBentoGrid` was added.)
- **Nothing is added until a real app needs it.** This applies to components, style knobs and optional modules alike.

## Architecture

1. **Tokens** (`theme/`): 17 semantic colors, 4 shapes, 7 text styles, 6 spacing steps, 3 motion roles.
2. **Decoration** (`theme/PixaStyle.kt`): border widths, control and container shadows (soft, hard), press effect, focus ring. Drawn in one place, `primitives/Surface.kt`.
3. **Components** (`components/`): small, slot-based, at most a `variant` and a `size`.
4. **Styles** (`styles/`): the only place raw color values are allowed.

The test for every change: a new style must never require editing a component.

## Phases

- [x] **0. Scaffold** - modules, version catalog, showcase on Android and desktop, snapshot test.
- [ ] **0b. Loose ends** - `iosApp` Xcode project (needs Xcode installed), CI workflow, `legacy` branch on GitHub.
- [x] **1. Foundation** - `PixaSurface`, `PixaText`, `PixaIcon` plus the built-in `PixaIcons`, `PixaButton`, `PixaCard`, the built-in styles, keyboard focus ring, motion and spacing tokens, separate control and container shadows, `withFontFamily`.
- [ ] **1b. Open questions from phase 1** - icon stroke weight as a style knob (Cartoon wants thicker icons), bundling a default font per style, how the focus ring should sit over a hard shadow.
- [x] **2. Core controls** - Input, Textarea, Checkbox, Switch, RadioButton, Badge, Separator, Avatar, Skeleton, Progress. `PixaSurface` gained toggleable and selectable variants.
- [ ] **2b. Open questions from phase 2** - minimum touch target for the 20dp checkbox and radio, a labelled row (`Field`/`Label`) so the text is tappable too, error state for inputs, whether small toggles should take the control shadow.
- [x] **3. Overlays** - Dialog, Sheet, Popover, Menu with MenuItem, Tooltip, Toast (state plus host). Built on two internal primitives: `Modal` (platform dialog window) and `AnchoredPopup` (platform popup with flip and edge clamping).
- [ ] **3b. Open questions from phase 3** - check every overlay on a real Android device and on iOS (scrim, insets, keyboard, shadow margin of popups), drag-to-dismiss for Sheet, style-controlled scrim color, swipe-to-dismiss and an action slot for Toast, keyboard arrow navigation in Menu.
- [x] **4. Navigation and composites** - Tabs with Tab, TopBar, BottomBar with BottomBarItem, AccordionItem, Slider, Select (a field that opens a Menu), Stepper.
- [ ] **4b. Open questions from phase 4** - sliding selection indicator for Tabs, keyboard and right-to-left support for Slider, step labels for Stepper, Select menu as wide as its field.
- [x] **4c. App basics** - `PixaCard` takes a `color` and `contentColor` for colored tiles, `PixaChip`, `PixaCircularProgress`. Neon and the glow shadow removed.
- [ ] **4d. Open questions from 4c** - `PixaCircularProgress` has no outline in Cartoon (it is drawn as arcs, not a `PixaSurface`).
- [ ] **5. Optional modules** - each one its own module, built one at a time and only when an app needs it. Third-party libraries are allowed here if they have no Material dependency and no look of their own.
  - [x] `pixacompose-image`: `PixaImage` on Coil 3.4.0, with placeholder and error slots. Coil is pinned there because newer releases need Compose 1.11+ and Kotlin 2.4. Not checked: Android and iOS network loading on a device, SVG and GIF (need extra Coil artifacts).
  - [x] `pixacompose-charts`: `PixaLineChart` and `PixaBarChart`, one series each, on Vico 2.4.3 (`com.patrykandpatrick.vico:multiplatform`, no Material). The wrapper is one file that only passes theme colors, fonts and shapes to Vico; the 1.x wrapper was 983 lines, do not repeat that. Since 2026-11-20, on Vico 3.3.1 (`compose`): several series, stacked and grouped bars, bars with lines on two axes, candlesticks, pie and donut, guide lines and bands, value labels, scroll and zoom, and `PixaChartLegend`, in one small file per chart. In Cartoon the guidelines take the ink border color and look heavy.
  - [x] `pixacompose-datetime`: `PixaCalendar` (one month, single date, disabled days, custom labels and first weekday) and `PixaDatePicker` (an outline `PixaButton` that opens the calendar in a `PixaPopover`, the shadcn anatomy). Uses `kotlinx-datetime` 0.7.1 for the maths only. Not done: range and multiple selection, month and year menus, time, typed input, presets, keyboard arrows, right-to-left, a sheet instead of a popover on phones.
  - [x] 2026-11-23: datetime merged into `:pixacompose` (package `components`), and `pixacompose-image` renamed `pixacompose-media` (package `media`) to hold other media types, such as GIF or video, when an app needs them.
  - `pixacompose-shapes`: the 1.x custom shape geometry.
- [x] **5b. Naming** - every public component, type and composition local is prefixed `Pixa`, files included.
- [x] **5c. Android device pass** (2026-11-12, Android 16 phone, 1080x2392) - every section renders in both styles and themes; dialog, sheet, popover, menu, toast, select and date picker open and close with Back; typing, slider drag and accordion work. Fixed in the app wrapper: `adjustResize` for the keyboard, status bar icons following the showcase theme. Found, not fixed: a focused input scrolls to the keyboard edge with its focus ring and shadow cut off. Not exercised: tooltip (needs hover), sheet drag, long text, RTL, TalkBack.
- [x] **5d. Touch feedback** - charts show a value marker on tap (tap again to hide); `PixaSlider` takes a `valueLabel` slot shown in a bubble above the thumb while touched. Snapshots in `showcase/build/snapshots/interaction/`. Checked on the Android phone on 2026-11-13; open point: whether the bubble sits high enough above a real finger.
- [x] **5e. App basics, second round** - `PixaListItem`, `PixaSpinner`, `PixaAlert`, `PixaField` (label, helper, error; inputs inside take the error look through `isError`), `PixaPageDots`, `PixaCodeInput`, and drag-to-dismiss on `PixaSheet`. Checked on the Android phone on 2026-11-13: sheet drag settles back and dismisses, code input types and deletes at the end (a caret bug found there was fixed). Sheet drag has no nested-scroll handling, so a scrolling list inside a sheet will fight it. Touch targets: Compose already extends the hit area of small clickable controls to 48dp, so no code was added; confirmed on the phone by tapping about 6dp outside a radio button.
- [x] **5f. 2.0.0-alpha03** (2026-11-26, for Petrilo 1.2) - no breaking API changes since alpha02.
  - Theme: `PixaColors.categories` with `category(index)`; `PixaDecoration.containerBorderWidth` (defaults to `borderWidth`, so existing styles look the same; `0.dp` with `containerShadow = PixaShadow.None` gives flat cards and action tiles); `PixaSpring.exitSpec()` so overlays leave without a bounce; `LocalPixaMinimumTouchTarget` (48dp) reserved around small tappable controls.
  - Components: `PixaTimeline`, `PixaAvatarRow`; `color` on `PixaCircularProgress`; `color`/`contentColor` on `PixaButton`; tappable `PixaAvatar` with `contentDescription`; `contentDescription` on `PixaCheckbox` and `PixaPageDots`; controls inside `PixaField` are named after its label (`LocalPixaFieldLabel`); toasts show above open modals.
  - RTL: chevrons mirror, `PixaTimeInput` and charts stay left to right.
  - Modules: `pixacompose-datetime` merged into core; `pixacompose-image` renamed `pixacompose-media`. Charts on Vico 3.3.1: several series, stacked bars, combo, scatter, candlestick, pie, guides, value labels, scroll and zoom, legend, `formatValue`, `interactive`. Kotlin 2.4.21, Compose 1.12.2, AGP 9.4.1.
  - Review notes, not fixed: `PixaTimeline` steps are now one screen-reader item each, but a done step has no spoken state (the check has no description, and the library has no strings to say "done"); `Tints.kt` darkens icon tile tints with `Color.Black`, a literal outside `styles/`; `PixaTimeline`'s current dot is filled with `background`, which shows as a different shade inside a card.
- [ ] **5g. Repnify components** (2026-12-05, from Repnify's `MISSING_COMPONENTS.md`)
  - Layout: `PixaBentoGrid` (columns, column and row spans, rows as tall as their tallest tile), `PixaStatTile` (label, value, unit, icon and caption slots; `Md`/`Lg`), `onClick` on `PixaCard` instead of a separate tile component.
  - Data display: `trackColor` and `roundCaps` on `PixaCircularProgress`, `PixaRings` (rings inside each other, a tinted track each), `PixaWeekStrip` (marked, today, selected, swipe between weeks with screen-reader actions; `PixaDateLabels` gained `previousWeek`/`nextWeek`), `PixaSparkline` and `PixaMiniBars` (no axes, for inside a tile). `PixaMuscleMap` was left out: an anatomical figure is app content, not a style-neutral component.
  - The rest: `PixaPillNavBar` with `PixaPillNavItem` (floating capsule, the selected item grows into a labelled pill; takes `color`/`contentColor` like `PixaCard`), `PixaSearchField`, `PixaNumberPad` (digits, decimal, delete, step keys, Next and a custom key, with `PixaNumberPadLabels`), `PixaSwipeRow` (swipe to delete with a screen-reader action, success fill when done), and `PixaImageCard` in `pixacompose-media` (photo, scrim, placeholder and overlay slots). `PixaIcons` gained `Search` and `Backspace` for them. No `PixaSegmentedControl`: `PixaTabs` already is one. No `pixacompose-icons` module: icons stay with the app.
  - Not checked on a device: swipe gestures (row, week strip) next to a scrolling list, the number pad above the navigation bar, the pill label reveal with TalkBack and VoiceOver.
- [x] **5h. Petrilo components** (2026-12-08, from `MISSING_COMPONENTS.md`, branch `app-requests-petrilo`)
  - Theme: `Color.pixaContentOn()`, `pixaContrastRatio`, `PixaMinTextContrast`; icon tile glyphs lift toward the foreground on dark (as they darken on light).
  - Components: `color` on `PixaChip` and `PixaBadge` (new `Soft` variant); `selectedColor` per value on `PixaRatingPicker`; `iconSize` on `PixaIconTile` and `PixaActionTile`; `minLines` on `PixaText`; `PixaFitText`; `brush` on `PixaSurface` (static, `onClick`) and `PixaCard`; `color`, `overColor`, `segments` and `caption` on `PixaProgress`; `day` slot, `size`, `onMonthChange` and a nullable `onSelect` on `PixaCalendar`; `dots` and `fillSelected` on `PixaWeekStrip`.
  - Charts: `size` and `color` per `PixaChartPoint` and `color` on `PixaScatterChart`; `labelLast` on `PixaLineChart`; `color` on the one-series line and bar charts.
  - Every default keeps the old look, except dark-theme icon tiles (lifted on purpose). Showcase: `AccentsSection`; snapshots `sections/accents-*` and `sections/charts-*`.
  - Added after: `PixaPillNavBar(action, insets)` (full-width capsule beside a button, such as a `PixaFab`) and `PixaPillNavItem(selectedColor, selectedContentColor)`.
  - Added after: `PixaDayStrip`, a free-scrolling day strip that keeps today (or the chosen day) centred.
  - Added after: `PixaSwipeActions` with `PixaSwipeAction` and `PixaSwipeGroup`: a row that swipes to reveal destructive actions at the start (left in LTR, away from a right thumb) and positive ones at the end, ghost by default, rows at least 64 dp; a swipe only reveals, a tap runs; one row open per group; custom screen-reader actions.
  - Added after: `PixaExpandableText`, a preview of a long text with More and Less only when it overflows.
  - Added after: `PixaTimelineRow`, one timeline row for a lazy list, its line broken between groups.
  - Added after: an optional `ripple`, on by default, on `PixaPillNavBar` and `PixaBottomBar` (off by default on the `selected` form of `PixaSurface`); it is drawn by the library, on top of the style's press effect. The pill bar's selected colours switch at once, only the label animates.
  - Added after: `years` on `PixaCalendar` and `PixaDatePicker`: the title opens the years beside the twelve months; on by default in the picker. `PixaDateLabels` gained `chooseMonth`.
- [x] **5i. Shared by Petrilo and RepVolta** (2026-12-23, from a review of both apps, which carried copies of the first two)
  - Pickers: `PixaOptionTile`, `PixaOptionRow`, `PixaSearchSelect`, `PixaMultiSearchSelect` with `PixaSearchSelectLabels`. `rank` replaces the apps' `first`, `last` and `leading`; `pinned` keeps "Other" in the results.
  - Reduced motion: `PixaTheme(reducedMotion)` follows the system and `PixaTheme.reducedMotion` reads it; `PixaTheme.motion` turns instant, so no component changed except the looping ones and `PixaDayStrip`.
  - Reading: `PixaText(AnnotatedString)`, `PixaTable`.
  - Options: `labelLast` on `PixaBarChart` (one series or stacked), `start` on `PixaNumberPad`, `size` on `PixaStepper`, `ringGap` on `PixaAvatar`. The tap marker no longer lists the `labelLast` point twice.
  - Showcase: `PickersSection`, `ArticleSection`; open sheets in `overlays/*-searchselect-*`.
  - Waiting for a second use: radar chart, score dots, contents bar, bars that hide on scroll, drag to reorder.
  - Not checked on a device: the system setting switching reduced motion, the search sheet above the keyboard, sideways scroll of the table inside a scrolling page.
- [x] **5j. Ruler** (2026-12-23, for Petrilo's onboarding)
  - `PixaRulerPicker`: a ruler dragged under a fixed needle, for a weight or a height. Snaps to whole steps, flings, mirrors in right-to-left, is a slider to a screen reader and takes the arrow keys. Draws only the ticks in view. Showcase: `RulerSection`.
  - Not checked on a device: the fling's feel, TalkBack and VoiceOver.
- [x] **5k. Pages with a hero panel** (2026-12-23, for Petrilo's main screens)
  - New: `PixaHeroPanel`, `PixaDisplayText`, `PixaAvatarTabs`, `PixaPictureTile`, `PixaSegmentedControl`, `PixaStepProgress`, `PixaAnimatedIcon`.
  - `PixaShapes.roles` (`PixaShapeRoles`): button, panel, picture, tile, icon, field, segmented and segment shapes apart from the scale; unset ones follow it, so existing styles look the same.
  - `PixaSheet(header, closeLabel, footer, scrollable)`: a title with a close button and the actions stay in place, only the fields scroll. Not checked: a list inside still does not hand a downward drag to the sheet.
  - Options: `shape`, `border` and the `Xl` size on `PixaButton`; `selectedContentColor` on `PixaDayStrip`.
  - Showcase: `HeroSection`; taps, mirroring and reduced motion in `ChoiceTest`.
- [x] **5l. Stacked toasts** (2026-12-24, asked for by the owner, after shadcn's toast)
  - `PixaToastHost` draws a stack: the newest in front, two more behind it, the rest waiting with their countdown stopped instead of being dropped. Each toast has a bar with the time left. Touching or hovering the stack fans it out and stops every countdown. No API change.
  - Toasts now take touches: a tap on one no longer reaches what is behind it, such as a sheet's backdrop.
  - Snapshots: `overlays/*-toast*`; behaviour in `ToastTest`. Not checked on a device: holding the stack with a finger, and the countdown after the app returns from the background.
- [x] **5m. Place fields** (2026-12-26, asked for by the owner, for Petrilo's store)
  - `PixaPlaceFields` with `PixaPlace`, `PixaPlaces`, `PixaPlaceLabels` and `PixaPlaceErrors`: country, state, city and postal code, linked. A code of another city is pointed out with a button that takes that city; it never changes the city alone. What the list misses can be kept.
  - New optional module `pixacompose-places`: the 50 US states and Washington DC from GeoNames (owner's choice), no library. Not in it: army post offices and Puerto Rico.
  - Showcase: `PlacesSection`; the city sheet in `interaction/*-city-sheet`. Not checked on a device: autofill of the postal code, and the city sheet above the keyboard. iOS compiles only.
- [ ] **6. Polish** - pixel-diff snapshot tests, docs site, 2.0.0 release.

Waiting for an app to ask: translucent fills on `PixaSurface` (gradients came with 5h).

## Carried over from 1.x

Port when the phase needs them: `ColorUtils`, the animation presets idea, `WindowSizeClass`,
`CustomShapes` geometry, the showcase component registry.

Deliberately not ported: `HierarchicalSize` and the 8-tier `SizeVariant`, the 79-token palette,
per-component color and size data classes, `custom*` parameters, card presets.
