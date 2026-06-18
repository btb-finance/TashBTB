# Tash BTB 🃏

A native Android **card-games app** ("tash" = playing cards) built for **pass-and-play**:
gather friends around one phone, invite each other into a match, and pass the device on
your turn. A privacy "pass the phone" screen keeps every player's hand hidden between turns.

Four games are included:

| Game | Type | Highlights |
|------|------|-----------|
| **Callbreak** | 4 players, trick-taking | Spades always trump, bid 1–13, must cut when void, 5 rounds |
| **Spades** | 4 players, partnerships | Bidding incl. **Nil**, spades-not-led-until-broken, bags & 100-point bag penalty |
| **Hearts** | 4 players, trick-avoidance | Avoid hearts (1 pt) and Q♠ (13), 2♣ leads, **shoot the moon**, play to 100 |
| **Bluff** | 4 players, bluffing | Claim cards of the called rank, call each other's bluffs, first to empty their hand wins |

## Tech stack

- **Kotlin 2.0.21** + **Jetpack Compose** (Material 3)
- Single-activity, **Navigation Compose**
- **ViewModel**-driven game state (no backend — fully offline)
- Min SDK 24 · Target/Compile SDK 35 · AGP 8.7.3 · Gradle 8.9

## Project layout

```
app/src/main/java/com/btb/tash/
├── MainActivity.kt
├── engine/                 # Pure game logic (unit-tested, framework-free)
│   ├── Card.kt             #   Suit / Rank / Card / deck
│   └── TrickRules.kt       #   deal, trick winner, legal follow/cut moves
├── model/                  # GameType catalogue, MatchConfig
└── ui/
    ├── theme/              # Felt-green + gold Material 3 theme
    ├── components/         # Reusable card views, hand row, trick area, pass-the-phone screen
    ├── home/               # Game picker
    ├── setup/              # "Invite players" name entry
    ├── AppViewModel.kt     # Carries the chosen game + players into a match
    ├── TashApp.kt          # NavHost
    └── game/
        ├── trick/          # Shared BaseTrickGame engine + TrickGameScreen
        ├── callbreak/      # CallbreakViewModel + screen wiring
        ├── spades/
        ├── hearts/
        └── bluff/          # Standalone Bluff ViewModel + screen
```

The three trick-taking games share one `BaseTrickGame` state machine (handoff → bid → play →
trick result → round result → game over); each game only supplies its trump rule, bidding,
lead restrictions and scoring.

## Build & run

You need **Android Studio** (Ladybug or newer) or the Android SDK + command-line tools.

```bash
# In Android Studio: just open the project folder and press Run.

# Or from the command line, after pointing to your SDK:
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
./gradlew assembleDebug      # build the debug APK
./gradlew installDebug       # install on a connected device/emulator
./gradlew test               # run the engine unit tests
```

> The first build downloads the Android Gradle Plugin and Compose libraries from
> Google's Maven repository, so an internet connection is required for the initial sync.

## How a match works

1. Pick a game on the home screen.
2. Enter the four players' names ("invite" them) and tap **Deal the cards**.
3. The app shows a **"Pass the phone to <name>"** screen before each turn — hand the device
   over, the player taps *I'm ready*, sees only their own hand, makes their move, and passes on.
4. Scores are tallied after every round, with a final winner screen at the end of the match.

## Roadmap ideas

- Online invites (friend codes / room links) via a real-time backend
- AI opponents so you can play solo
- Card-passing phase for Hearts, configurable round counts, and Teen Patti

## License

Provided as-is for the project owner to extend.
