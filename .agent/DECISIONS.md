# Decisions

## 2026-12-15 — Rebuild beside the Expo app

The Expo SDK 38 client downloads every user and compares passwords on the phone, hardcodes Mina's predecessor (`Ashkan`, user id 2), and writes random scores on upload. Navigation 4 and 5, Native Base 2, and the `tar` / `cross-spawn` / `image-size` / `js-yaml` alerts are all inside that install tree. Patching it does not produce the product.

Choice: new client on branch `frate-rebuild`. The Expo tree stays on the branch as the screen reference and is not modified.

Rejected: npm overrides on the lockfile. They cannot replace `tar` 4 inside `fsevents`, and they do not fix auth or ratings.

## 2026-12-15 — Compose, Android first, desktop run for now

Android-first with a later iOS build is Kotlin and Compose Multiplatform. On Android the UI is Jetpack Compose. iOS takes the same UI after a platform pass (type, safe area, scrolling, haptics).

This machine has JDK 21 and JDK 25 and no Android SDK. Compose Multiplatform 1.13 wants compileSdk 37.1, which is not installed. The UI lives in `client/ui` common code with a JVM target, and `client/desktopApp` opens it in a phone-shaped window. Adding `androidTarget()` is a build-file change once the SDK is present. No iOS target: there is no macOS toolchain here.

Rejected for this pass: Expo SDK 59. It is the right stack if the team stays in JavaScript. It is a weaker Android renderer than Compose, and the finish bar was the reason to leave it.

## 2026-12-15 — Repository interface stands in for `/v1`

No Postgres and no object storage in this pass. `FrateRepository` is the contract a later HTTP service must satisfy:

| Method | Later route | Rule |
|---|---|---|
| `feed` | `GET /v1/feed` | Your posts and posts by people you follow. |
| `post` | `GET /v1/posts/{id}` | One card, already shaped. |
| `profile` | `GET /v1/users/{id}` | Person and their posts. No follower count. |
| `search` | `GET /v1/users?q=` | Prefix, empty query returns nothing. |
| `setFollowing` | `PUT` / `DELETE /v1/users/{id}/follow` | Cannot follow yourself. |
| `rate` | `PUT /v1/posts/{id}/rating` | One row per user per post. Upsert. Authors do not rate their own post. |
| `comment` | `POST /v1/posts/{id}/comments` | Optional axis. Viewers can write only after they have rated. |
| `publish` | `POST /v1/posts` | Image id, caption, category, optional focus axis, optional exposure, optional prompt. |
| `skillTrend` | `GET /v1/me/trend` | Private. Revealed posts only, last 20. |
| `prompt` | `GET /v1/prompts/current` | The week. |

The phone sends four numbers from 0 to 5. It never sends an average. Averages, low, and high are computed in `present`.

Group scores are visible when the post has at least 5 distinct raters and the viewer is the author or has rated. Under that, a rater sees only their own scores. Notes follow the same gate, except the author always sees and writes them.

## 2026-12-15 — Claude refines the UI

The user assigned the next UI and UX pass to Claude. Claude should refine `client/ui` until the app feels like an Apple device: hierarchy, spacing, type, motion, and the rating gesture. The product rules in this file stay. San Francisco stays on Apple platforms. Android does not get an iOS control skin.

## 2026-12-15 — Optimize, then a database

The user asked for a full pass after the UI work: optimize the code, the security, and the rest of the system, and build a database.

The database is Postgres behind `FrateRepository`. It stores users, sessions, posts, ratings, comments, follows, and prompts. Images stay in object storage. The in-memory fixture remains test data.

Security stays with the server. Passwords are never sent back to the phone. Every write checks the session. Averages are computed in the database layer, not accepted from the client. The old Expo client, which downloads every user and compares passwords on the device, is not a pattern to copy.

## 2026-12-15 — Finish system

Paper, ink, one accent (`#B8431F` light, `#E26A45` dark). Photographs and studies use their own color. San Francisco is not bundled; it is an Apple platform font. The desktop and Android UI use the sans serif the platform already has, with a fixed scale. No Material components, so the controls do not bring a second visual language. Ripples are off. A rating drag that is clearly vertical does not take the gesture away from scrolling. Haptics fire through `LocalHapticFeedback` (a no-op on this desktop).

## 2026-12-15 — Upload does not create a revision

The detail screen compares a revision when both posts are visible. The upload screen does not yet attach `revisionOf`. Seed data covers the comparison.

## 2026-12-15 — Exposure is typed, not read from the file

The upload screen accepts focal length, aperture, shutter, and ISO as text when the category is Photography. Parsing EXIF bytes is later.
