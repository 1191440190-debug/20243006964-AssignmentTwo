# COMPX202 / Y05853 — Assignment Two: Whack-a-Mole

An Android (Java) recreation of the classic **Whack-a-Mole** arcade game, built to match the
assignment specification, XML layout diagrams and UML class/state diagrams.

- **Student ID:** 20243006964
- **Course:** COMPX202 / Y05853 — Assignment Two

## Screenshots

| MainActivity | GameActivity |
|---|---|
| ![Main screen](screenshots/main.png) | ![Game screen](screenshots/game.png) |

| PlayerActivity | LeaderboardActivity |
|---|---|
| ![Player screen](screenshots/player.png) | ![Leaderboard screen](screenshots/leaderboard.png) |

## Gameplay

1. Tap **Play Game** on the main screen.
2. A mole appears in one of the nine holes every second for 30 seconds.
3. Tap a visible mole before it disappears to score one point.
4. When the countdown reaches zero, the score is shown on the **PlayerActivity** screen.
5. Enter a name, choose an avatar colour and tap **Submit**.
6. The top five scores are shown on the **LeaderboardActivity** screen, ordered from
   highest to lowest score. The leaderboard is kept in memory for the life of the app.

## Features

- **Four activities** — `MainActivity`, `GameActivity`, `PlayerActivity`, `LeaderboardActivity` —
  with layouts matching the XML layout diagrams in the brief.
- **Game logic** (`GameLogic`, `Mole`) — a `Handler`-driven mole loop, a 30 second
  `CountDownTimer`, score tracking and automatic transition to the player screen when time is up.
- **Singleton leaderboard** (`Leaderboard`) — keeps the top five `Player` records sorted by score.
- **Navigation** — `GameActivity`, `PlayerActivity` and `LeaderboardActivity` use
  `android:noHistory="true"`, so the Back button always returns to `MainActivity` as shown in
  the UML state diagram.
- **Input validation** — the player must enter a name and choose an avatar colour before submitting.

## Project structure

```
app/src/main/
├── AndroidManifest.xml
├── java/nz/ac/waikato/whackamole/
│   ├── MainActivity.java          # Entry screen (Play Game / Leaderboard)
│   ├── GameActivity.java          # Gameplay screen; wires the views to GameLogic
│   ├── PlayerActivity.java        # Name + avatar colour entry; submits the score
│   ├── LeaderboardActivity.java   # Displays the top five scores
│   ├── GameLogic.java             # Timer, mole loop, scoring rules
│   ├── Mole.java                  # One mole hole (index, ImageView, visibility)
│   ├── Player.java                # One completed game (name, avatar, score)
│   └── Leaderboard.java           # Singleton holding up to five players
└── res/
    ├── layout/                    # activity_main / activity_game / activity_player / activity_leaderboard
    ├── drawable/                  # Game images supplied in the resources pack
    └── values/                    # Colors (purple #6750A4), strings, Material 3 theme
app/src/test/java/nz/ac/waikato/whackamole/
└── LeaderboardTest.java           # JUnit tests for ordering / size limit / singleton
```

## Class overview (UML class diagram)

| Class | Responsibility |
|---|---|
| `MainActivity` | `onCreate`, `onClickPlay`, `onClickLeaderboard` |
| `GameActivity` | Holds a `GameLogic`; starts the game in `onCreate`, stops it in `onDestroy` |
| `GameLogic` | `startGame`, `startTimer`, `startMoleLoop`, `stopMoleLoop`, `showMole`, `hideMole`, `updateScoreText` |
| `Mole` | `getIndex`, `getImageView`, `isVisible`, `setVisible` |
| `PlayerActivity` | Shows the final score; `onclickSubmit` validates input and updates the `Leaderboard` |
| `Leaderboard` | Singleton (`getInstance`), `updateLeaderboard`, `getLeaderboard` |
| `Player` | `getPlayerName`, `getPlayerAvatar`, `getPlayerScore` |
| `LeaderboardActivity` | Fills the five leaderboard rows from `Leaderboard.getLeaderboard()` |

## Building and running

Requirements: Android Studio (or JDK 17+ and the Android SDK with platform 36), Android SDK 36.1.

```bash
# Build the debug APK
./gradlew assembleDebug

# Run the unit tests
./gradlew testDebugUnitTest
```

Or open the project folder in Android Studio and press **Run** on a Pixel 6 emulator
(minSdk 24, targetSdk 36).

## Notes

- `MOLE_DISPLAY_TIME` (1 s) and `GAME_DURATION` (30 s) are defined as constants at the top of
  `GameLogic`. A new mole is always placed in a different hole from the previous one.
- The `android:onClick` handlers (`onClickPlay`, `onClickLeaderboard`, `onclickSubmit`) take a
  single `View` parameter, which is required by Android for XML-declared click handlers.
- The name-entry block in `activity_player.xml` uses `layout_weight="2"` (instead of 1) so the
  `EditText` and the "Avatar Colour" label are both fully visible on a Pixel 6 sized screen.