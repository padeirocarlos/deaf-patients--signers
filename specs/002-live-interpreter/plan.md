# Plan 002: Live interpreter

**Spec:** [spec.md](spec.md)
**Status:** Draft

## 1. Approach in one paragraph

A small server keeps a list of available interpreters. When a tablet asks for an interpreter, the server rings all available interpreters' phones. The first to accept joins a private video room with the tablet. When the call ends, the server logs only the minutes. Nothing is recorded.

## 2. Technology

| Part | Choice | Why |
| --- | --- | --- |
| Video calls | LiveKit, self-hosted (open source); Jitsi is the backup choice | Built-in relay for mobile networks; Android SDK; we control the server |
| Server API | Node.js with TypeScript | Simple, many developers know it |
| Database | PostgreSQL | Reliable, free |
| Ringing the phone | Firebase Cloud Messaging (push notifications) | Works on basic Android phones |
| Interpreter app | Kotlin and Compose, same style as the tablet app | One skill set for the whole team |
| Hosting | A server in Mozambique | National data rules |

## 3. Structure

```
server/
├── api/          REST endpoints (below)
├── matching/     rings available interpreters, connects the first to accept
├── rooms/        creates private LiveKit rooms and access tokens
└── reports/      monthly minutes per interpreter, as CSV

tablet app       adds: CallScreen, WaitingScreen, FallbackScreen
interpreter app  Available / Busy switch, incoming call screen, call screen
```

## 4. Data

No patient data is stored. Only these tables:

| Table | Fields |
| --- | --- |
| `facility` | id, name, code |
| `device` | id, facility_id, registered_at |
| `interpreter` | id, name, phone, status (available or busy) |
| `call` | id, device_id, interpreter_id, started_at, ended_at, end_reason |

### API

| Method and path | What it does |
| --- | --- |
| `POST /calls` | Tablet asks for an interpreter; returns a call ID |
| `POST /calls/{id}/accept` | Interpreter accepts; returns a room token |
| `POST /calls/{id}/end` | Either side ends the call; logs minutes |
| `PUT /interpreters/me/status` | Interpreter sets available or busy |
| `GET /reports/minutes?month=YYYY-MM` | Coordinator downloads the CSV |

## 5. How requirements map to the design

| Requirement | Where it is handled |
| --- | --- |
| FR-1 | `POST /calls`, device registration |
| FR-2 | `matching/` and push notifications |
| FR-3 | `PUT /interpreters/me/status` |
| FR-4, FR-5 | LiveKit room set to favor frame rate (360p at 25 fps) |
| FR-6 | Tablet `FallbackScreen` after 2 minutes or a dropped call |
| FR-7 | `call` table only |
| FR-8 | `reports/` |

## 6. Testing

- **Automatic:** matching (first accept wins, others stop ringing); no patient fields in any request; report totals.
- **Network:** calls on real 3G and 4G at each pilot facility.
- **With people:** Deaf users rate video smoothness; interpreters test the phone app.

## 7. Risks

| Risk | What we do about it |
| --- | --- |
| Weak network at a facility | Favor frame rate; fallback screen; test before installing |
| Too few interpreters | Partner with REMOTELINE and ASSUMO; show opening hours on the tablet |
| Push notifications delayed | Ring again after 20 seconds; show the waiting time to the nurse |
