# Progress

## 2026-12-15

Branch `frate-rebuild`. The Expo app is untouched.

`client/core` holds the product rules and an in-memory repository seeded as Mina. `client/ui` is the Compose interface. `client/desktopApp` opens it in a 420×880 window.

Verified: `:core:jvmTest` (19 tests) and `:desktopApp:compileKotlin`. The window was not clicked through. There is no Android SDK here, so there is no device build.

The user assigned the UI and UX refinement to Claude. They also asked for a later pass that optimizes the code and the security, and for a real database. Both are recorded in DECISIONS.md and TODO.md.
