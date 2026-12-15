# Learnings

## 2026-12-15

- The Expo lockfile is npm v1. `tar` 4.4.13 is bundled inside optional `fsevents`. `cross-spawn` is 6.0.5 and 5.1.0. `image-size` is 0.6.3 via Metro. `js-yaml` is 3.13.1. None of these run when someone uses the phone app.
- JDK 25 and JDK 21 are installed. `ANDROID_HOME` is empty. Compose Multiplatform 1.13.0 (1 Dec 2026) is the current UI kit and wants Kotlin 2.4.20 and Android compileSdk 37.1.
- The OpenJDK packages on this machine are JREs: `/usr/lib/jvm/java-25-openjdk` has no `javac`. Gradle only compiled after `JAVA_HOME` pointed at a JDK 21. Do not commit that path.
- Compose 1.13 still accepts the value-callback `BasicTextField`, and warns that `TextFieldState` is the replacement. The fields stay controlled by the screen, so the warning remains.

