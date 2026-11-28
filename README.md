# D20 Oracle

A simple D20-based oracle for tabletop adventures.

D20 Oracle is an Android application that uses a virtual 20-sided die to generate answers to questions during tabletop role-playing games. Ask a question, roll the die, and let the Oracle decide your fate.

## Version

**Current Version:** 0.1  
**Status:** Initial Release

![D20 Oracle Interface](screenshots/d20-oracle-main.png)

## Features

- Random results from 1 to 20
- Eight possible outcome categories
- Critical Fail and Critical Hit results
- Last five rolls displayed in the results history
- Dark-themed user interface
- Credits screen with developer links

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
