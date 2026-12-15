# Tasks 001: Video cards

**Plan:** [plan.md](plan.md)

## Progress (2026-12-15)

A first vertical slice is implemented in Kotlin + Jetpack Compose (native Android, per
`plan.md`): project scaffold, content loading, session state, the card screen, and the
yes/no answer screen. Boxes below are left **unticked on purpose**: the build machine
used had no JDK / Android SDK, so the Gradle build, the JVM unit tests and the on-tablet
checks have not yet been run. What *was* verified here: `content/cards.json` passes the
schema (`python content/check_cards.py`), and the `SessionState` navigation algorithm
(forward, back, `show_if` skip, clear) passes a logic simulation.

**Before ticking any box, a developer with the Android toolchain must run:**
`./gradlew test` (T002, T003, T006) and a smoke run on the target tablet (T001, T004, T005 —
AC-2, AC-3, AC-4). Videos are not recorded yet, so the card screen shows a placeholder
panel (not fake signing); the schema's "video file exists" check stays soft until
`content/videos/` is populated (see `content/recording-guide.md`).

## Phase 1: Content foundation

- [ ] **T001** Create the Android project with Kotlin and Compose, landscape only — serves NFR-2
  Done when: an empty app runs on the target tablet.
  _Implemented: Gradle project, `app` module, `MainActivity`, landscape-locked manifest,
  Compose theme. Awaiting a device smoke run._
- [ ] **T002** Add `cards.json` and the schema check as a build test — serves FR-1
  Done when: the build fails if a card breaks the schema or a video file is missing.
  _Implemented: `CardSchemaTest` (JVM) validates `content/cards.json` against the schema
  and checks ids/orders; the "video exists" check is soft until videos are recorded.
  `content/` is copied into assets by a Gradle task (one source of truth). Awaiting
  `./gradlew test`._
- [ ] **T003** Write `CardRepository` that loads cards in order — serves FR-1, FR-2
  Done when: a unit test gets all 30 cards in the right order.
  _Implemented: `CardRepository` + `CardRepositoryTest`. Awaiting `./gradlew test`._

## Phase 2: One card, end to end

- [ ] **T004** Build `CardScreen` with auto-play video and a fixed Replay button — serves FR-4
  Done when: AC-2 and AC-4 pass on the tablet.
  _Implemented: `CardScreen` + `SignVideo` (Media3 auto-play, Replay restarts from start,
  placeholder panel when no video). Awaiting a device smoke run for AC-2/AC-4._
- [ ] **T005** Build the `YesNo` answer screen with fixed colors and places — serves FR-3
  Done when: AC-3 passes, and the colors match constitution section 3.
  _Implemented: `YesNoAnswer` — Sim green (left), Não red (middle), Não sei gray (right)
  in fixed slots; tap gives highlight + short vibration, then advances. Awaiting a device
  smoke run for AC-3 (haptics need real hardware)._
- [ ] **T006** Build `SessionState` with next, back and in-memory answers — serves FR-2, FR-5, FR-11
  Done when: a unit test walks 5 cards forward and 2 back.
  _Implemented: `SessionState` (next/back, in-memory answers, `show_if` skip, `clear`) +
  `SessionStateTest`. Algorithm verified by simulation; awaiting `./gradlew test`._

## Phase 3: All answer types

_All screens below are implemented (2026-12-15). Answers are now a sealed `Answer` type
(`Chosen` / `Numeric` / `Timed` / `Photo`), and `CardScreen` draws the answer area from an
`AnswerSpec`. Follow-up/action logic is covered by `SessionStateTest` and a logic
simulation. Still awaiting `./gradlew test` and a device smoke run (camera, haptics, and
the body-map taps need real hardware). Boxes stay unticked until those run._

- [ ] **T007** `Choice` screen — serves FR-3
  _`ChoiceAnswer`: 2–6 picture buttons; single-select advances on tap, multi-select
  (card_19) toggles then confirms with a green "Pronto"._
- [ ] **T008** `Scale` screen with 6 faces — serves FR-3
  _`ScaleAnswer`: six faces (0–10) coloured green→red; tap buzzes and saves the number._
- [ ] **T009** `BodyMap` screen — serves FR-3
  _`BodyMapAnswer`: a drawn silhouette with labelled tappable parts; saves the part id._
- [ ] **T010** `Time` screen — serves FR-3
  _`TimeAnswer`: pick a unit by picture, then enter a number on the shared keypad._
- [ ] **T011** `NumberPad` screen — serves FR-3
  _`NumberPad`: big 0–9 keypad with backspace and confirm; patient never types letters._
- [ ] **T012** `Photo` screen, photo kept in memory only — serves FR-3, FR-11
  _`PhotoAnswer`: camera-app thumbnail held in memory only (never written to disk)._
- [ ] **T013** Follow-ups and actions — serves FR-6, FR-7
  _`SessionState` opens a card's follow-up when its trigger answer is chosen (card_14 →
  body map, card_17 → photo) and arms `start_live_call` actions (card_02, card_30, handed
  off to spec 002 when built). Covered by `SessionStateTest`._
  Done when (T007 to T013): each type works with a real card from `cards.json`.

## Phase 4: Nurse side

_Implemented (2026-12-15). `FlagRules`, `buildSummary` and `SessionCounter` are pure
Kotlin with JVM tests (`FlagRulesTest`, `SummaryTest`, `SessionCounterTest`) — logic also
verified against the real cards by simulation. The session now ends through the summary:
a card's nurse button is **"Terminar"** (→ summary); the summary's **"Terminar e apagar"**
records the count and wipes memory. Boxes stay unticked until `./gradlew test` and a
device run. Two deviations for the team to confirm (see notes below)._

- [ ] **T014** `FlagRules` from the cards' `flags` — serves FR-9
  Done when: AC-6 and AC-7 pass in unit tests.
  _`FlagRules.evaluate` raises flags from answers, urgent first. `FlagRulesTest` covers
  AC-6 (allergy card_18 sim/nao_sei → warning) and AC-7 (breathing card_13 sim → urgent)._
- [ ] **T015** `SummaryScreen` — serves FR-8, FR-9
  Done when: AC-5 passes.
  _`buildSummary` makes labelled rows in card order (follow-ups included); `SummaryScreen`
  shows them on one scrollable nurse screen with urgent (red) flags at the top and
  warnings (yellow) below. Awaiting a device check for AC-5._
- [ ] **T016** `Instruction` screen with numbers set by the nurse — serves FR-10
  Done when: AC-8 passes.
  _Implemented with Phase 3: `InstructionAnswer` lets the nurse set each number on the
  keypad; the patient then sees it in large type — blanks (`__`) filled inline (card_27,
  card_28) or shown as a big standalone number (card_26). Awaiting a device check for AC-8._
- [ ] **T017** "Terminar e apagar" and `SessionCounter` — serves FR-11, FR-12
  Done when: AC-9 passes, and memory holds no answers afterwards.
  _`SessionCounter` saves one anonymous record per session (date, facility, cards shown,
  minutes) and nothing else; `SessionCounterTest` checks it holds no patient data. The
  summary's "Terminar e apagar" records the count then calls `session.clear()`._

**Notes / decisions for the team to confirm**

1. **Storage (T017):** `plan.md` names Jetpack DataStore. Anonymous counts are append-only
   records, which a tiny JSON-lines file (`filesDir/session_counts.jsonl`) stores more
   simply (constitution rule 9). If the team prefers DataStore, update the plan or the code.
2. **AC-9 wording (T017):** the erase action lives on the summary ("Terminar e apagar");
   cards show "Terminar", which goes to the summary first. This gives the nurse the review
   (US-5) before answers are wiped and avoids accidental data loss. If AC-9 must be literal
   (an immediate "Terminar e apagar" on every card), add that erase to the card screen.
3. **Facility code (T017):** placeholder `"DEMO"` until the health directorate sets the
   format (spec Open question).

## Phase 5: Ready for a pilot

- [ ] **T018** Home screen and kiosk mode — serves US-1, NFR-5
  _Implemented: `KioskController` + `KioskAdminReceiver` use Android lock task mode (no
  extra library, rule 9). The app auto-locks on `onResume` **only when it is the device
  owner**, so ordinary devices and tests are unaffected. Staff leave kiosk by long-pressing
  the home title and confirming. All framework calls — verify on a tablet, not in a unit
  test. **Provision a facility tablet once** (freshly reset, no Google account):_
  `adb shell dpm set-device-owner org.pontedesinais/.kiosk.KioskAdminReceiver`
  _A later hardening could gate the exit behind a staff PIN._
- [ ] **T019** Full session in airplane mode — serves NFR-1
  Done when: AC-11 passes on the cheapest target tablet.
- [ ] **T020** Usability test with 5 Deaf users and 3 nurses — serves constitution rule 8
  Done when: results are written in `specs/001-video-cards/test-results.md` and fixes are listed as new tasks.
