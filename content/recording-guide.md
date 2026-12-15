# Recording guide for sign-language videos

Every card in `cards.json` needs one video. Follow these steps for each card.

## 1. Before recording

- [ ] The Portuguese text is checked by a nurse or doctor.
- [ ] A workshop with Deaf native signers (via ASSUMO) and an interpreter agreed on the LSM translation. Translate the **meaning**, not word by word.
- [ ] The signer has signed a consent form for use of their image, and is paid.

## 2. Set up

| Item | Rule |
| --- | --- |
| Signer | A Deaf native signer |
| Background | Plain, one color, contrasting with the signer's skin |
| Clothes | Plain, solid color; no stripes or patterns; no watch or jewelry |
| Light | Face and hands bright, no strong shadows (two lights in front, one each side) |
| Frame | From just above the head to the waist, with room for the elbows |
| Camera | A good smartphone on a tripod, at eye level |

## 3. Recording

- Record at 1080p, 30 frames per second.
- One card per clip. Start and end with hands down for one second.
- Record each card at least twice. Keep the clearer take.

## 4. Export for the app

| Setting | Value |
| --- | --- |
| Size | 480p (854 × 480) |
| Frame rate | 25 or 30 frames per second (never below 20) |
| Format | MP4, H.264, no sound track |
| Length | 4 to 10 seconds |
| File name | The card's `video` field, such as `videos/card_09.mp4` |

Subtitles are **not** burned into the video: the app shows `text_pt` under it.

## 5. Review

1. At least 3 Deaf signers watch the clip. Each answers: "What is the question?"
2. If fewer than 3 understand it the first time, record it again.
3. A nurse checks that the meaning still matches the Portuguese.
4. Update the card's `status` in `cards.json`: `recorded` → `deaf_review_done` → `clinically_checked` → `in_app`.
