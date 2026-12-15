# Constitution

These rules apply to every feature, screen, video and line of code. If a spec or a task breaks a rule, the rule wins: change the spec.

## 1. The patient never has to read or write

Many Deaf patients have low literacy in Portuguese, because school was not taught in their language. So:

- Everything the patient must understand is shown in **sign language video plus pictures**.
- Portuguese text on patient screens is a **subtitle only**. The screen must still work if the patient cannot read it.
- The patient never types letters. Numbers are entered on a big keypad, or by the nurse.

## 2. Sign language comes first

- Every patient video is signed in LSM by a **Deaf native signer**, not a hearing person reading a script.
- We translate the **meaning**, not word by word.
- No signing avatars or AI-generated signing until Deaf users test and approve them.

## 3. Design rules for low literacy

Patient screens follow all of these:

| Rule | Why |
| --- | --- |
| One question per screen | Less to remember, less confusion |
| Prefer 3 answer choices; never more than 6 | Easy to choose |
| Every answer has a picture, a color and a short word | Meaning never depends on reading |
| Fixed colors and places: green = Sim (yes), always on the left; red = Não (no), in the middle; gray = Não sei (don't know), on the right | People learn the pattern once |
| Touch targets at least 64 dp, font at least 20 sp, numbers at least 48 sp | Easy to see and tap, also for older patients |
| Video plays by itself; the Replay button is always in the same place | The patient can watch again without asking |
| No scrolling and no time limits | Nothing is hidden, nobody is rushed |
| Every tap shows a clear highlight and a short vibration | Deaf users cannot hear a click |
| Errors appear as a picture plus a video ("Peça ajuda ao enfermeiro"), never as codes | The patient always knows what to do |

Nurse screens use plain, short Portuguese. Labels have five words or fewer.

## 4. Video cards work with no internet

Everything in the video cards (videos, pictures, questions) is stored on the tablet. Internet is only needed for the live interpreter and for updates.

## 5. Privacy by default

- We never store the patient's name, ID number or face.
- Live calls are **never recorded**.
- Session answers live only in memory and are **deleted when the session ends**.
- We keep only anonymous counts: date, facility, number of cards used, call length.

## 6. Safety

- The app **supports** a conversation. It never makes a diagnosis.
- Some answers show a warning flag to the nurse, such as an unknown allergy. Flag rules are written by clinicians.
- Diagnosis, bad news, consent to treatment, mental health and violence always need a **live interpreter**, not cards.

## 7. Content is data, not code

Questions, answers, pictures, videos and flags live in `content/cards.json`. Adding a question never requires a code change.

## 8. Nothing ships without the community

A card or screen reaches patients only after:
1. a review by at least **3 Deaf signers** (via ASSUMO),
2. a **clinical check** by a nurse or doctor, and
3. a usability test with at least **5 Deaf users with low literacy**.

## 9. Simple, cheap and open

- Runs on a low-cost Android tablet (Android 8 or newer, 2 GB RAM).
- Open-source code and open tools where possible.
- Choose the simplest solution that works. Add complexity only when a real user needs it.

## 10. Specs first

No code without a spec. Every task links back to a requirement in a spec.

---

## Changes to this constitution

| Date | Change | Reason | Agreed by |
| --- | --- | --- | --- |
| 2026-12-15 | First version | Project start | Draft, waiting for ASSUMO and FAMOD review |
