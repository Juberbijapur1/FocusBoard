# FocusBoard 🎯⏱🔥

A native Android app to **manage your work and stay focused on your goals** — one dark, focused board for everything: pending tasks, goals with milestones, daily habits, and a Pomodoro focus timer. 100% offline: all data is stored locally on your phone in a Room database. No account, no network, no tracking.

---

## What's inside

| Tab | What it does |
| --- | --- |
| **Home** | Your personal board: Top 3 starred priorities, pending work grouped into **Overdue / Today / Upcoming**, goal progress bars, habit quick-check chips, and today's focus minutes. A floating **+** adds tasks from anywhere. |
| **Tasks** | Full task list with priorities (High / Medium / Low), categories (Work / Personal / Study / Health / Other), optional due dates and notes. Star a task to pin it into the Top 3 on the Home board. Filter chips: All / Starred / Today / Overdue / Done, plus "Clear completed". |
| **Goals** | Goals broken into **milestones** with a progress ring and bar (e.g. *Read 12 books this year* → Books 1–3 ✅, Books 4–6 ✅ …). When the last milestone is checked, the goal completes itself. Completed goals are kept in a collapsible section. |
| **Focus** | Pomodoro timer (25/5 default, also 15/45/50 focus + 5/10/15 break). Big countdown ring, pause / reset / skip, auto-switch to break, and every completed session is logged with its time. The timer keeps running while you browse other tabs. |
| **Habits** | Daily habits with 🔥 streak counts and last-7-day check dots. Tap a dot to fix a missed day. Milestone streaks (3/7/14/21/30/50/100/200/365 days) trigger a celebration. |
| **Weekly review** (📊 icon on Home) | Last 7 days at a glance: tasks-done and focus-minutes bar charts, habit consistency grid, active-goal progress and averages. |

**Motivation built in**

- 🎉 **"Top 3 cleared!"** celebration when every starred task is done (once per day).
- 🔥 **Streak milestone** celebrations for habits.
- 🍅 **Focus session complete** celebration with an automatic break.

**Look & feel**: dark "focus mode" theme (near-black navy) with neon-green accents, rounded cards, custom adaptive launcher icon.

---

## Tech stack

- **Kotlin** 2.0.21 + **Jetpack Compose** (Material 3, BOM 2024.09.03)
- **Room** 2.6.1 (SQLite, offline storage) with KSP
- **Navigation Compose** 2.8.2 (5 tabs + goal detail + weekly review)
- Android Gradle Plugin 8.5.2, Gradle 8.7, minSdk 26 (Android 8.0+), targetSdk 34

No external chart libraries, no Firebase, no permissions requested — charts are drawn with plain Compose, and the database never leaves the device.

---

## Project structure

```
app/src/main/java/com/focusboard/app/
├── MainActivity.kt              # single-activity entry point
├── FocusBoardApp.kt             # Application class (Room singleton)
├── data/                        # Room entities, DAOs, database
│   ├── TaskEntity.kt
│   ├── GoalEntities.kt          # goals + milestones (+ relation)
│   ├── HabitEntities.kt         # habits + daily checks (+ relation)
│   ├── FocusSessionEntity.kt
│   ├── Daos.kt                  # TaskDao / GoalDao / HabitDao / FocusDao
│   └── FocusBoardDatabase.kt
├── util/                        # dates, streaks, formatting, sample data
├── viewmodel/                   # one ViewModel per screen
└── ui/
    ├── FocusBoardApp.kt         # nav graph + bottom bar
    ├── theme/                   # dark palette, typography
    ├── components/              # shared cards, rows, dialogs, date picker
    └── screens/                 # Home, Tasks, Goals, GoalDetail, Focus, Habits, Review
```

---

## Build & run

### Easiest: Android Studio

1. Install **Android Studio** (any recent version — Koala / Ladybug or newer). It bundles JDK 17 and the Android SDK.
2. Unzip this project, then in Android Studio choose **File → Open** and select the `FocusBoard` folder (the one containing `settings.gradle.kts`).
3. Let Gradle sync finish (first sync downloads dependencies — needs internet, a few minutes).
4. Plug in your phone (enable **USB debugging** in Developer Options) or start an emulator, then press **Run ▶**.

### Command line

```bash
cd FocusBoard
./gradlew assembleDebug          # builds app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # builds + installs on a connected device
```

(On Windows use `gradlew.bat`.) If `gradle` complains about a missing SDK, create a `local.properties` file in the project root containing `sdk.dir=/path/to/Android/Sdk` — Android Studio normally creates this automatically.

### Release APK

In Android Studio: **Build → Generate Signed App Bundle / APK → APK**, create a keystore once, and you get an installable release APK. Or:

```bash
./gradlew assembleRelease        # unsigned; sign with your keystore to distribute
```

### Install an APK on your phone

Copy the APK to the phone, tap it, and allow "Install unknown apps" for your file manager when prompted.

---

## First launch tips

- The board starts empty — add a task, or tap **"Try sample data"** on the welcome card to see the board fully populated (5 tasks, 3 goals with milestones, 2 habits with streaks).
- **Star** up to 3 tasks to build your Top 3; the board celebrates when you clear them.
- The Pomodoro timer keeps counting while you visit other tabs — the completed session is saved automatically.

## Troubleshooting

| Problem | Fix |
| --- | --- |
| "SDK location not found" | Create `local.properties` with `sdk.dir=/path/to/Android/Sdk`, or open via Android Studio. |
| Gradle sync fails offline | First sync needs internet to download Gradle 8.7 + dependencies. |
| "Unsupported class file major version" | Use JDK 17 (Android Studio's embedded JDK is fine). |
| Build cache weirdness | `./gradlew clean` then rebuild. |
| Lost data after reinstalling | Data lives in the app's private storage; uninstalling removes it (allowBackup is on, so device backups restore it). |

## Customizing

- **Colors**: `ui/theme/Color.kt` — change `NeonGreen`, backgrounds, category colors.
- **Timer presets**: `viewmodel/FocusViewModel.kt` — `focusOptions` / `breakOptions`.
- **Streak milestones**: `util/Streaks.kt` — `MILESTONES`.
- **Categories**: `util/Enums.kt` + `categoryColor()` in `ui/theme/Theme.kt`.
- **Version bumps**: library versions are pinned in `gradle/libs`-style inside the root `build.gradle.kts` and `app/build.gradle.kts`.
