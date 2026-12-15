# Ponte de Sinais (Sign Bridge)

A tablet app that helps Deaf patients and nurses in Mozambique understand each other.

- **Video cards** (works offline): a Deaf signer asks a health question on video in Mozambican Sign Language (LSM). The patient answers by touching pictures. The nurse reads the answers in Portuguese.
- **Live interpreter** (needs internet): a video call to a remote LSM interpreter.

## How we work: specs first

We write down **what** to build before we write code. This keeps the project simple and safe, and lets new people (or AI assistants) join quickly.

```
1. Constitution  →  2. Spec  →  3. Plan  →  4. Tasks  →  5. Build  →  6. Check
   (our rules)       (what)      (how)       (steps)      (code)      (tests + Deaf users)
```

| Step | File | Question it answers | Who writes it |
| --- | --- | --- | --- |
| 1 | `constitution.md` | What rules can never be broken? | Whole team, with ASSUMO and FAMOD |
| 2 | `specs/NNN-name/spec.md` | What do users need, and how do we know it works? | Product lead |
| 3 | `specs/NNN-name/plan.md` | Which technology and structure do we use? | Technical lead |
| 4 | `specs/NNN-name/tasks.md` | What are the small steps, in order? | Technical lead |
| 5 | code | Build one task at a time | Developers |
| 6 | tests | Does it meet the spec and the constitution? | Developers, Deaf testers, nurses |

## Folder map

```
ponte-de-sinais/
├── README.md                  ← you are here
├── constitution.md            ← rules that never change
├── specs/
│   ├── 000-template/          ← copy this to start a new feature
│   ├── 001-video-cards/       ← offline questions in sign language
│   └── 002-live-interpreter/  ← video call to an interpreter
├── content/
│   ├── cards.json             ← the questions (data, not code)
│   ├── card.schema.json       ← rules that cards.json must follow
│   ├── check_cards.py         ← run this after every change to cards.json
│   └── recording-guide.md     ← how to film the sign-language videos
└── .claude/skills/ponte-de-sinais/SKILL.md   ← instructions for AI coding assistants
```

## Common jobs

**Add a new feature**
1. Copy `specs/000-template/` to `specs/003-short-name/`.
2. Fill in `spec.md`. Get it reviewed.
3. Fill in `plan.md`, then `tasks.md`.
4. Build one task at a time.

**Add or change a question (card)**
1. Add or edit the card in `content/cards.json`. No code change is needed.
2. Run `python content/check_cards.py` (needs `pip install jsonschema`) and fix any problem it lists.
3. Record the video as `content/recording-guide.md` says.
4. Get a Deaf review and a clinical check before it goes in the app.

**Change a rule in the constitution**
Only with team agreement, including ASSUMO and FAMOD. Write the date and the reason at the bottom of `constitution.md`.

## Words we use

| Word | Meaning |
| --- | --- |
| LSM | Língua de Sinais de Moçambique (Mozambican Sign Language) |
| Deaf | A person who uses sign language as their main language |
| Card | One question or instruction: a video, plus how the patient answers |
| Session | One patient visit, from "Novo paciente" to "Terminar e apagar" |
| Flag | A warning shown to the nurse, such as "check allergy before prescribing" |
| ASSUMO | Associação dos Surdos de Moçambique (Deaf association) |
| FAMOD | Forum of Mozambican associations of persons with disabilities |
