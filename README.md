# Saans

A breathing and meditation app for Android, built for Ray-Ban Meta Gen 2 glasses paired to a Pixel 8a.

Breathing cues move around your head as spatial (HRTF) sound and play through the glasses' open-ear speakers. Generated ambience (tanpura, pad, kalimba, flute, bowl, rain, ocean, wind) plays underneath, and spoken cues guide each phase.

## Screenshots

| Home | Custom timer | Your practice |
|:---:|:---:|:---:|
| <img src="docs/screenshots/01-home.jpg" width="250" alt="Home: weekly mindful minutes, mood strip, breath, timer, meditate and sound studio cards"> | <img src="docs/screenshots/02-custom-timer.jpg" width="250" alt="Custom timer: min:sec scroll wheels and animated sound path cards"> | <img src="docs/screenshots/08-your-practice.jpg" width="250" alt="Your practice: heatmap, streak, sessions, usual time, weekly goal"> |

**Breathing sessions.** Each path is drawn in 3D on a sphere around you, seen from the angle that shows its shape best.

| Square: from above | Rise: from the side | Tide: from behind you |
|:---:|:---:|:---:|
| <img src="docs/screenshots/03-session-square.jpg" width="250" alt="Square session: the sound traces a square around your head"> | <img src="docs/screenshots/04-session-rise.jpg" width="250" alt="Rise session: the sound climbs over your head and drifts away behind"> | <img src="docs/screenshots/05-session-tide.jpg" width="250" alt="Tide session: two sounds open out to both ears"> |

**Sound studio.** Mix the instruments, then place each one on a 3D sphere around your head.

| Your space (3D) | Mixer |
|:---:|:---:|
| <img src="docs/screenshots/06-your-space-3d.jpg" width="250" alt="Your space: sounds as glowing points rippling on a 3D sphere around your head"> | <img src="docs/screenshots/07-sound-studio.jpg" width="250" alt="Sound studio mixer: drag points to set each instrument's volume"> |

<sub>Screenshots use demo practice data.</sub>

## Screens
- **Home**: weekly mindful minutes, mood strip, saved routines
- **Custom timer**: in / hold / out / hold, length on min:sec scroll wheels, and four animated sound path cards (Square, Rise, Tide, Still); or a meditation timer with interval bells
- **Session**: the path drawn on a 3D sphere around you, coloured by phase, with rings rippling out from the moving sound. Drag to look around, double-tap to reset. The blob in the middle is you: it breathes and follows the sound
- **Sound studio**: shape the mix, then drag each sound anywhere on a 3D sphere around your head (height, distance, orbit or sway), and pick a raga or scale
- **Your practice**: an 18-week heatmap, streak, sessions, usual time, a weekly goal and every session by month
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
