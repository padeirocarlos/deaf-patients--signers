---
name: ponte-de-sinais
description: How to work on Ponte de Sinais (Sign Bridge), the tablet app that helps Deaf patients and nurses in Mozambique communicate through sign-language video cards and live interpreters. Use this skill for any work in this project, such as writing or changing specs, plans, tasks or code, adding or editing question cards in cards.json, designing patient or nurse screens, recording-guide changes, or planning a new feature, even when the request does not name the skill.
---

# Working on Ponte de Sinais

Ponte de Sinais helps a Deaf patient and a nurse understand each other at a health centre in Mozambique. Many patients have low literacy, so the app speaks to them in Mozambican Sign Language (LSM) video and pictures, never in text alone.

This project uses **specification-driven development**: we agree on *what* to build in writing before anyone writes code. That keeps a small team aligned and keeps vulnerable users safe.

## Read first, every time

1. `constitution.md`: the rules that win over everything else.
2. The spec folder for the feature you are touching: `specs/NNN-name/spec.md`, `plan.md` and `tasks.md`.

If the request conflicts with the constitution, stop and say which rule it breaks. Suggest a change that respects it.

## Pick the job

### A. A new feature or a big change

1. Copy `specs/000-template/` to the next free number, such as `specs/003-short-name/`.
2. Write `spec.md` only: problem, users, user stories (US-n), acceptance criteria in Given/When/Then (AC-n), requirements (FR-n), quality requirements (NFR-n), constitution check.
3. **Stop and ask the human to approve the spec.** The people on this project know the users far better than any assistant can.
4. After approval, write `plan.md`, then `tasks.md`. Every task names the requirement it serves.

### B. Build a task

1. Pick one unticked task in `tasks.md`. Do only that task.
2. Write the code and its test. The test checks the task's "Done when" and its acceptance criteria.
3. Mention the requirement ID (such as FR-3) in the commit message.
4. Tick the box in `tasks.md`.
5. If the spec is unclear or wrong, do not guess. Add the question to the spec's "Open questions" and ask.

### C. Add or change a question card

1. Edit `content/cards.json` only. Questions are data, so no code change should be needed. If one is, that is a new feature (job A).
2. Run `python content/check_cards.py` and fix every problem it lists.
3. New or changed cards get `"status": "script_draft"`. Never move a card to `deaf_review_done`, `clinically_checked` or `in_app` yourself: those mean real people have reviewed it.
4. Never invent or change a medical flag (`flags`) without saying clearly that a clinician must check it.
5. Remind the human that the video must be recorded as in `content/recording-guide.md`.

### D. Design or change a patient screen

Check every item below. Each comes from constitution section 3, because many patients cannot read Portuguese:

- [ ] Works if the patient cannot read a single word
- [ ] One question per screen, no scrolling, no time limit
- [ ] 3 answer choices preferred, 6 at most
- [ ] Every answer has a picture, a color and a short word
- [ ] Fixed colors and places: Sim green on the left, Não red in the middle, Não sei gray on the right
- [ ] Touch targets 64 dp or more, text 20 sp or more, numbers 48 sp or more
- [ ] Video plays by itself; Replay is always in the same place
- [ ] Every tap gives a highlight and a short vibration (Deaf users can't hear a click)
- [ ] Errors are a picture plus a video asking the patient to get the nurse, never a code or text alone
- [ ] The patient never types letters

Nurse screens: plain Portuguese, labels of five words or fewer.

## Never do these

- Store a patient's name, ID or face, or keep answers after the session ends.
- Record a live call, or send patient data to the server.
- Use a signing avatar or AI-generated signing instead of a Deaf signer's video.
- Add a library, service or screen that a user did not need. Simple and cheap wins (constitution rule 9).
- Write code with no spec behind it.

## Done means

- The task's "Done when" is true, and its tests pass.
- `python content/check_cards.py` passes if content changed.
- The constitution check in the spec still holds.
- Anything that reaches patients is marked for review by Deaf users and a clinician before release.

## Where things are

| Path | What it is |
| --- | --- |
| `README.md` | Overview, folder map, glossary |
| `constitution.md` | Rules that never change |
| `specs/000-template/` | Copy this for a new feature |
| `specs/001-video-cards/` | Offline sign-language question cards |
| `specs/002-live-interpreter/` | Video calls to remote interpreters |
| `content/cards.json` | All questions, answers and flags |
| `content/card.schema.json` | Rules for cards.json |
| `content/check_cards.py` | Checks cards.json |
| `content/recording-guide.md` | How to film the videos |

## How to write specs and docs here

The team includes people for whom English is a second language. Write short sentences in plain words. One idea per bullet. Use tables for lists of things with the same fields. Give every story, criterion, requirement and task an ID so they can be linked.
