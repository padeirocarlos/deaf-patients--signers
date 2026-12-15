# Spec 002: Live interpreter

**Status:** Draft
**Owner:** Technical lead
**Last updated:** 2026-12-15

## 1. Problem

Video cards cover simple questions only. A diagnosis, bad news, consent to treatment or a complicated story needs a human LSM interpreter. Mozambique has few interpreters, and they are rarely at the health centre.

## 2. Users

| User | What they need |
| --- | --- |
| Deaf patient | Talk in LSM with a real interpreter |
| Nurse | Start a call with one tap, and hear the interpreter in Portuguese |
| Interpreter | Receive calls on their phone, from home, and get paid for their minutes |
| Coordinator | See call numbers and interpreter minutes for payment and reports |

## 3. User stories

- **US-1:** As a nurse, I want to start a call with one tap, so that the patient talks to an interpreter quickly.
- **US-2:** As an interpreter, I want to mark myself available or busy, so that I only get calls when I can answer.
- **US-3:** As an interpreter, I want my phone to ring for a call, so that I can accept it.
- **US-4:** As a patient, I want to see the interpreter clearly and smoothly, so that I understand the signing.
- **US-5:** As a nurse, I want a backup when no interpreter answers, so that the patient is never left without help.
- **US-6:** As a coordinator, I want a monthly report of minutes per interpreter, so that I can pay them.

## 4. Acceptance criteria

- **AC-1 (US-1):** Given the tablet is online, when the nurse taps "Intérprete", then a waiting screen with a picture and video appears, and the app looks for an available interpreter.
- **AC-2 (US-2, US-3):** Given an interpreter is marked available, when a call starts, then their phone rings within 5 seconds.
- **AC-3 (US-3):** Given several interpreters are available, when one accepts, then the others stop ringing.
- **AC-4 (US-4):** Given a call is connected, then the video runs at 20 frames per second or more, at 360p or more, when the network allows.
- **AC-5 (US-5):** Given no interpreter accepts within 2 minutes, or the call drops, then the tablet shows two picture buttons: "WhatsApp vídeo" and "Perguntas em vídeo".
- **AC-6 (privacy):** Given any call, then no audio or video is recorded anywhere.
- **AC-7 (US-6):** Given a month has ended, when the coordinator opens the report, then it shows each interpreter's calls and minutes, and can be downloaded as a CSV file.

## 5. Requirements

| ID | The system must... |
| --- | --- |
| FR-1 | Let a registered tablet start a call request with its facility code only, and no patient data |
| FR-2 | Ring every available interpreter at the same time; connect the first to accept |
| FR-3 | Let interpreters set themselves available or busy in their app |
| FR-4 | Run a three-way video call: the tablet faces the patient, the nurse hears the interpreter's voice |
| FR-5 | Prefer smooth motion over sharp images when the network is weak |
| FR-6 | Fall back to WhatsApp or video cards when no one answers or the call fails |
| FR-7 | Log only: call start, end, facility code, interpreter ID |
| FR-8 | Give a monthly report of minutes per interpreter, downloadable as CSV |

## 6. Quality requirements

| ID | Requirement |
| --- | --- |
| NFR-1 | Works on a 3G or 4G mobile connection of at least 500 kbps |
| NFR-2 | Server hosted in Mozambique, in line with national data rules |
| NFR-3 | All traffic encrypted |
| NFR-4 | Interpreter app runs on a basic Android phone (Android 8 or newer) |

## 7. Constitution check

| Rule | How this feature respects it |
| --- | --- |
| 2. Sign language comes first | Real human LSM interpreters |
| 3. Design rules for low literacy | Waiting and fallback screens use pictures and video |
| 5. Privacy by default | No recording; no patient data in any request or log |
| 6. Safety | Hard conversations always go to a human |

## 8. Not in this feature

- Automatic payments to interpreters (the report is enough for now)
- Calls from the patient's own phone
- Booking interpreters in advance

## 9. How we measure success

- 90% of calls connected within 3 minutes during clinic hours
- Average call quality rated "good" by Deaf users in 8 of 10 calls
- No recordings or patient data found in any audit

## 10. Open questions

- [ ] Opening hours for interpreters: clinic hours only, or also evenings and weekends?
- [ ] How do we share interpreters with REMOTELINE, the existing service?
- [ ] Who pays interpreters after the pilot?
