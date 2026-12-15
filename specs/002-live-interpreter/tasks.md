# Tasks 002: Live interpreter

**Plan:** [plan.md](plan.md)

Start these after spec 001 Phase 2 works.

## Phase 1: Server basics

- [ ] **T101** Set up the Node.js API and PostgreSQL with the 4 tables — serves FR-1, FR-7
  Done when: the API runs locally, and the tables have no patient fields.
- [ ] **T102** Self-host LiveKit and create rooms with tokens — serves FR-4
  Done when: two test devices join a private room.
- [ ] **T103** `PUT /interpreters/me/status` — serves FR-3

## Phase 2: Making a call

- [ ] **T104** `POST /calls` and matching with push notifications — serves FR-2
  Done when: AC-2 and AC-3 pass with 3 test phones.
- [ ] **T105** `POST /calls/{id}/accept` and `/end`, with minutes logged — serves FR-2, FR-7
- [ ] **T106** Interpreter app: status switch, incoming call, call screen — serves US-2, US-3
- [ ] **T107** Tablet: WaitingScreen and CallScreen — serves US-1, FR-4
  Done when: AC-1 passes.

## Phase 3: Quality and safety

- [ ] **T108** Set video to favor frame rate — serves FR-5
  Done when: AC-4 passes on a 500 kbps connection.
- [ ] **T109** Tablet FallbackScreen (WhatsApp vídeo, Perguntas em vídeo) — serves FR-6
  Done when: AC-5 passes.
- [ ] **T110** Privacy check: no recording, no patient data — serves AC-6
  Done when: a code review and a server log review find none.

## Phase 4: Reporting and pilot

- [ ] **T111** Monthly minutes report as CSV — serves FR-8
  Done when: AC-7 passes.
- [ ] **T112** Test calls on 3G and 4G at each pilot facility — serves NFR-1
- [ ] **T113** Test with Deaf users and interpreters — serves constitution rule 8
