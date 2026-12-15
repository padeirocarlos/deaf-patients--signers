# Spec 001: Video cards

**Status:** Draft
**Owner:** Technical lead
**Last updated:** 2026-12-15

## 1. Problem

A Deaf patient arrives at a health centre. The nurse does not know sign language, and no interpreter is there. The patient cannot explain their symptoms, and many cannot read or write Portuguese well enough to use paper.

## 2. Users

| User | What they need |
| --- | --- |
| Deaf patient | Understand the nurse's questions in LSM, and answer without reading or writing |
| Nurse | Get the key facts quickly, in Portuguese, and give simple instructions back |

## 3. User stories

- **US-1:** As a nurse, I want to start a session with one tap, so that I can begin quickly.
- **US-2:** As a patient, I want to see each question signed in LSM, so that I understand it.
- **US-3:** As a patient, I want to answer by touching pictures, so that I don't have to read or write.
- **US-4:** As a patient, I want to replay a video, so that I can watch again if I missed something.
- **US-5:** As a nurse, I want a summary of all answers in Portuguese, so that I can make my assessment.
- **US-6:** As a nurse, I want warnings for risky answers, so that I don't miss something important.
- **US-7:** As a nurse, I want to show instructions in LSM with numbers I choose, so that the patient knows what to do next.
- **US-8:** As a nurse, I want all answers deleted when we finish, so that the patient's privacy is protected.
- **US-9:** As a nurse, I want to switch to a live interpreter at any time, so that hard conversations get a human.

## 4. Acceptance criteria

- **AC-1 (US-1):** Given the home screen, when the nurse taps "Perguntas em vídeo", then the first card plays within 1 second.
- **AC-2 (US-2):** Given a question card, when it opens, then its LSM video plays by itself with a Portuguese subtitle under it.
- **AC-3 (US-3):** Given a yes/no card, when the patient taps an answer, then the answer is highlighted, the tablet vibrates briefly, and the next card opens.
- **AC-4 (US-4):** Given any card, when the patient taps Replay, then the video plays again from the start.
- **AC-5 (US-5):** Given the last question is answered, when the summary opens, then it shows every answer as a short Portuguese label, in card order, on one screen.
- **AC-6 (US-6):** Given the patient answered "Sim" or "Não sei" to the allergy card, when the summary opens, then a yellow warning says to confirm the allergy before prescribing.
- **AC-7 (US-6):** Given the patient answered "Sim" to breathing difficulty, when the summary opens, then a red urgent flag is shown at the top.
- **AC-8 (US-7):** Given an instruction card with a number, when the nurse sets the number, then the patient sees it in large type next to the LSM video.
- **AC-9 (US-8):** Given any screen, when the nurse taps "Terminar e apagar", then all answers are removed from memory, and only an anonymous count is saved.
- **AC-10 (US-9):** Given any card, when the nurse taps "Intérprete", then the live interpreter feature opens (spec 002).
- **AC-11 (all):** Given the tablet is in airplane mode, when a full session is run, then every card, video and summary works.

## 5. Requirements

| ID | The app must... |
| --- | --- |
| FR-1 | Load all cards from `content/cards.json` at start, and refuse to start if the file breaks `content/card.schema.json` |
| FR-2 | Show cards in their `order`, skipping cards whose `show_if` condition is not met |
| FR-3 | Draw the answer screen from the card's `type` (see section 7) |
| FR-4 | Play each card's video automatically, with a Replay button in a fixed place |
| FR-5 | Let the patient go back one card |
| FR-6 | Open the card's `follow_up` screen when its trigger answer is chosen (for example "Sim" to bleeding opens the body map) |
| FR-7 | Run the card's `action` when its trigger answer is chosen (for example "Sim" to "Quer um intérprete?" starts a live call) |
| FR-8 | Build the summary from `summary_label_pt` and the chosen answers |
| FR-9 | Show flags from each card's `flags`, urgent flags first |
| FR-10 | Let the nurse set numbers on instruction cards that contain `__` |
| FR-11 | Keep session answers in memory only, and clear them when the session ends or the app closes |
| FR-12 | Save one anonymous count per session: date, facility code, cards shown, minutes used |

## 6. Quality requirements

| ID | Requirement |
| --- | --- |
| NFR-1 | Works fully offline |
| NFR-2 | Runs on Android 8 or newer, 2 GB RAM, 10-inch screen, in landscape |
| NFR-3 | A card's video starts in under 1 second |
| NFR-4 | Installed size under 200 MB, including all videos |
| NFR-5 | Locked to this app (kiosk mode) on facility tablets |
| NFR-6 | Follows every design rule in constitution section 3 |

## 7. Answer types

| Type | What the patient sees | Saved as |
| --- | --- | --- |
| `yes_no` | 2 or 3 big buttons: Sim, Não, Não sei | the option `id` |
| `choice` | 2 to 6 picture buttons (several allowed if `multiple: true`) | option `id`s |
| `time` | Units (hours, days, weeks, months) with pictures, then a number | number and unit |
| `scale` | 6 faces for 0, 2, 4, 6, 8 and 10 | the number |
| `body_map` | A body drawing; tap a part | the part `id` |
| `number` | Big number keypad | the number |
| `photo` | Camera button | a photo kept in memory only |
| `instruction` | Video plus large numbers; no answer needed | nothing |

New types need a new spec.

## 8. Constitution check

| Rule | How this feature respects it |
| --- | --- |
| 1. The patient never has to read or write | Pictures and video only; numbers by keypad |
| 3. Design rules for low literacy | Fixed colors and places, one question per screen |
| 4. Works offline | All content is on the tablet |
| 5. Privacy by default | Answers in memory only, deleted at the end |
| 6. Safety | Flags written by clinicians; hard topics go to a live interpreter |
| 7. Content is data | All cards in `cards.json` |

## 9. Not in this feature

- Live video calls (spec 002)
- Saving patient records, or linking to health information systems
- Languages other than Portuguese for nurse screens

## 10. How we measure success

- 80% of test sessions completed without help from the research team
- Average session under 5 minutes
- At least 8 of 10 Deaf testers understand each card the first time
- Nurses rate the summary "useful" in at least 8 of 10 sessions

## 11. Open questions

- [ ] Should the pregnancy cards (20, 21) show for everyone, or only when the nurse chooses?
- [ ] Which facility code format will the health directorate use?
- [ ] Do we need a second sign-language variant for northern provinces?
