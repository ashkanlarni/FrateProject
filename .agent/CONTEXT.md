# Frate

Craft-critique app for photographs, art, and design. A person posts one image and asks to be scored on four axes that belong to the category. Raters do not see the group until they have scored it themselves, and the group stays hidden until five people have scored it.

The signed-in user for the prototype is Mina. Android is the product target. iOS is the second build of the same UI. This branch runs that UI on the desktop JVM because this machine has no Android SDK.

## What the user asked for

- Read the old Expo app, then replace it rather than keep patching it.
- Android first, iOS second. Modern, modular APIs. The server owns passwords, averages, and who may write.
- UI finish held to an Apple standard: few type sizes, one accent, the photograph carries the color, motion that shows where something went. A custom Compose system, not stock Material, and not an iOS skin on Android.
- Claude refines the UI and UX until it feels like an Apple device. That pass is Claude's. See DECISIONS.md.
- After that, optimize the code, the security, and the rest of the system, and replace the in-memory data with a real database.
- Product refinements, accepted for this rebuild:
  - Scores stay hidden until the viewer submits their own four scores.
  - No public average until 5 ratings.
  - Show the spread (low and high), and show the viewer's own score next to the group.
  - Categories are Photography, Art, and Design. No Lifestyle. No Overall axis.
  - Photography: Framing, Lighting, Color, Story.
  - Art: Composition, Technique, Originality, Mood.
  - Design: Form, Balance, Detail, Function.
  - A comment can be tagged to one axis, and only after the viewer has rated (the author can always write).
  - The author can mark one axis they want feedback on.
  - The author's dashboard has a private trend of their revealed posts. No public leaderboard.
  - A post can be a revision of an earlier post, compared only when both are visible.
  - Photography can carry an exposure line (focal length, aperture, shutter, ISO).
  - A weekly prompt gives the feed a shared subject.
- Left out: leaderboards, stories, direct messages, follower counts.
- The old Heroku API and the Expo 38 tree are not the foundation. Notes from that review live in DECISIONS.md.

## Where things are

- `client/core` — rules and the in-memory repository. This is the API the UI is allowed to call.
- `client/ui` — Compose UI shared by every target.
- `client/desktopApp` — window used to run and judge the UI on this machine.
- `app/`, `App.js` — the 2020 Expo client. Reference only. Do not extend it.
