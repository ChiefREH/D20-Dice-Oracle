# D20 Oracle

A simple D20-based oracle for tabletop adventures.

D20 Oracle is an Android application that uses a virtual 20-sided die to generate answers to questions during tabletop role-playing games. Ask a question, roll the die, and let the Oracle decide your fate.

## Version

- Current Version: 0.2
- Status: Feature Update

<div style="text-align: center;">
<img src="screenshots/d20-oracle-main.png" alt="D20 Oracle Main" width="600">
</div>

- New color presets in Settings

<div style="text-align: center;">
<img src="screenshots/d20-oracle-settings.png" alt="D20 Oracle Settings" width="600">
</div>

## Features

- Random results from 1 to 20
- Eight possible outcome categories
- Critical Fail and Critical Hit results
- Last five rolls displayed in the results history
- Six selectable visual themes
- Persistent theme selection
- Settings screen for theme customization
- Credits screen with developer links

## Available Themes

- Midnight Dark
- Light
- Art Deco
- Navy & Gold
- Independence
- Halloween / Black Cat

## Oracle Results

| Roll | Outcome |
|---|---|
| 1 | Critical Fail |
| 2–4 | No, and... |
| 5–7 | No |
| 8–10 | No, but... |
| 11–13 | Yes, but... |
| 14–16 | Yes |
| 17–19 | Yes, and... |
| 20 | Critical Hit |

## Technology

- **Platform:** Android
- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Development Environment:** Android Studio
- **Testing:** Pixel 7a

## Project Structure

```text
D20-Dice-Oracle/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/d20oracle/
│           │   ├── MainActivity.kt
│           │   └── ui/theme/
│           ├── res/
│           └── AndroidManifest.xml
├── gradle/
├── .gitignore
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

## Developer

**Created by ChiefREH**

- GitHub: https://github.com/ChiefREH
- YouTube: https://www.youtube.com/@ChiefREH

Built with AI tools.

## License

D20 Oracle is released under the MIT License.

Copyright (c) 2026 ChiefREH

See the [LICENSE](LICENSE) file for details.

---

© 2026 ChiefREH
