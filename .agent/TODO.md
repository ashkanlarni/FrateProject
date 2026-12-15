# TODO

## This branch

- [x] Domain rules: blind scores, threshold of 5, spread, upsert, no self-rating, notes after rating, private trend
- [x] Fixture repository Mina can actually use
- [x] Compose UI: feed, post and rating, notes, revision compare, upload, search, follow, profile, private trend, light and dark
- [x] `client/gradlew :core:jvmTest` passes
- [x] `client/gradlew :desktopApp:compileKotlin` passes

## Next, not this branch

- [ ] Claude: refine the UI and UX in `client/ui` until it feels like an Apple device. Hierarchy, spacing, type, motion, and the rating gesture. Keep the product rules. Do not skin Android with iOS controls.
- [ ] Install Android SDK 37.1 and add `androidTarget()`. Run the same UI on a device. Photo picker uses the Android picker. Confirm the rating drag against the system back gesture and a tall phone.
- [ ] iOS target, then a pass for safe area, the system typeface, scrolling, and haptics. Layout and the rating gesture stay.
- [ ] Optimize the client and the service: code, image loading, queries, and security. Passwords stay on the server. Every write checks the session. The client never sends an average.
- [ ] Build a Postgres database behind `FrateRepository`. Persist users, sessions, posts, ratings, comments, follows, and prompts. Images go to object storage. Keep the in-memory fixture for tests.
- [ ] HTTP `/v1` in front of that database. Server-side session. The feed returns a resized image URL.
- [ ] Read exposure from the file when the user does not type it.
- [ ] Let upload mark a post as a revision of one of yours.
- [ ] Delete the Expo client once a screen has been replaced on a device and checked.

## Out of scope

- Leaderboards, stories, direct messages, follower counts
- Patching Expo 38 dependency alerts
- GraphQL, Redux, a second navigation library
