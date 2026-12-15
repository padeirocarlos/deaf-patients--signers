# Plan 001: Video cards

**Spec:** [spec.md](spec.md)
**Status:** Draft

## 1. Approach in one paragraph

A native Android app reads the questions from `cards.json` and plays the videos stored on the tablet. Each answer type is one reusable screen. Session answers live in memory only. When the session ends, everything is cleared and one anonymous count is saved.

## 2. Technology

| Part | Choice | Why |
| --- | --- | --- |
| Language | Kotlin | Standard for Android, works well offline |
| Screens | Jetpack Compose | Simple, reusable screens |
| Video | AndroidX Media3 (ExoPlayer) | Fast, reliable playback of local files |
| Card file check | JSON Schema check in a build test | Bad content never reaches a tablet |
| Anonymous counts | Jetpack DataStore | Small, simple local storage |
| Kiosk mode | Android lock task mode | Tablet runs only this app |

## 3. Structure

```
app/
├── content/    CardRepository: reads cards.json, checks it, gives cards in order
├── session/    SessionState: current card, answers, flags (in memory only)
├── rules/      FlagRules: turns answers into flags, using each card's "flags"
├── ui/
│   ├── HomeScreen
│   ├── CardScreen        video on the left, answer area on the right
│   ├── answers/          one composable per answer type: YesNo, Choice, Time,
│   │                     Scale, BodyMap, NumberPad, Photo, Instruction
│   ├── SummaryScreen
│   └── EndScreen
└── stats/      SessionCounter: saves one anonymous count
```

To add an answer type later: write one new composable in `ui/answers/`, add the type to the schema, and write a spec first.

## 4. Data

- `content/cards.json`: the questions. Rules are in `content/card.schema.json`.
- Session answers: a map from card `id` to the answer, in memory only.
- Anonymous count: `{date, facility_code, cards_shown, minutes}`.

## 5. How requirements map to the design

| Requirement | Where it is handled |
| --- | --- |
| FR-1 | `CardRepository` plus a build test |
| FR-2, FR-5, FR-6, FR-7 | `SessionState` |
| FR-3 | `ui/answers/` |
| FR-4 | `CardScreen` with Media3 |
| FR-8, FR-9 | `SummaryScreen` and `FlagRules` |
| FR-10 | `ui/answers/Instruction` |
| FR-11 | `SessionState.clear()` on end and on app close |
| FR-12 | `SessionCounter` |

## 6. Testing

- **Automatic:** `cards.json` passes the schema; every video file exists; flag rules give the right flags; the session clears fully.
- **On a real tablet:** a full session in airplane mode on the cheapest target tablet.
- **With people:** 5 Deaf users with low literacy and 3 nurses, before each release (constitution rule 8).

## 7. Risks

| Risk | What we do about it |
| --- | --- |
| Videos too large | Export at 480p, H.264; check app size in a build test |
| Regional sign differences | Deaf review in more than one province |
| Nurse skips the summary | Urgent flags shown in red at the top |
