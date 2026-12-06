# Saans

A breathing and meditation app for Android, built for Ray-Ban Meta Gen 2 glasses paired to a Pixel 8a.

Breathing cues move around your head as spatial (HRTF) sound and play through the glasses' open-ear speakers. Generated ambience (tanpura, pad, kalimba, flute, bowl, rain, ocean, wind) plays underneath, and spoken cues guide each phase.

## Screens
- **Home**: weekly mindful minutes, mood strip, saved routines
- **Custom timer**: in / hold / out / hold, length, sound path (Square, Rise, Tide, Still), or a meditation timer with interval bells
- **Sound studio**: mix the instruments, place each sound around your head, pick a raga or scale
- **Session**: a dial shows where the sound is; the blob breathes with you and looks toward it
- **Done**: time, cycles, streak, mood check-in

## How it's built
- `app/src/main/assets/www/index.html`: the UI and Web Audio engine, run in a WebView
- `native.js`: routes speech and keep-awake to Android
- `MainActivity.kt`: WebView host, Android text-to-speech, back button, a check for connected glasses
- `SessionService.kt`: foreground media service, so a session keeps playing with the phone locked

## Build and install
```
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
Requires JDK 17 and Android SDK 34. Minimum Android 12 (API 31).
