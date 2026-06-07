# 💧 Water Tracker

> A simple Android app for tracking daily water consumption — built with Kotlin and a Gemini-powered assist layer.

Log what you drink, see your daily intake at a glance, and build a healthier hydration habit. A focused little utility app that does one thing well.

---

## ✨ Features

- 💧 **Log water intake** — quickly record each glass or bottle throughout the day
- 📊 **Daily totals** — see how much you've had against your goal
- 🤖 **Gemini-powered assist** — AI layer for smarter tracking and suggestions
- 📱 **Native Android** — built entirely in Kotlin

---

## 🛠️ Tech stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin (100%) |
| Build | Gradle (Kotlin DSL) |
| AI | Google Gemini API |
| Scaffold | Google AI Studio repository template |

---

## 🚀 Run locally

**Prerequisites:** [Android Studio](https://developer.android.com/studio)

1. Open **Android Studio**.
2. Select **Open** and choose the directory containing this project.
3. Let Android Studio resolve any incompatibilities as it imports the project.
4. Create a file named `.env` in the project root and set your Gemini API key (see [`.env.example`](./.env.example)):
   ```
   GEMINI_API_KEY=your_key_here
   ```
5. In the app's `build.gradle.kts`, remove this line:
   ```kotlin
   signingConfig = signingConfigs.getByName("debugConfig")
   ```
6. Run the app on an emulator or a physical device.

> 🔑 Get a Gemini API key from [Google AI Studio](https://ai.studio/).

---

## 📂 Project structure

```
Water-Tracker/
├── app/                  # Android app source (Kotlin)
├── gradle/               # Gradle wrapper & config
├── .env.example          # Template for your Gemini API key
├── build.gradle.kts      # App-level build config
├── settings.gradle.kts   # Project settings
└── metadata.json         # App metadata
```

---

## 🗺️ Roadmap ideas

- [ ] Customizable daily hydration goals
- [ ] Reminders / notifications to drink water
- [ ] Weekly and monthly intake history
- [ ] Unit toggle (ml / fl oz)

---

## 🤝 Contributing

Issues and pull requests are welcome. Keep changes focused and the build green.

---

*Built by [Diego Avella](https://github.com/mr-dap-lab) · scaffolded from the [Google AI Studio template](https://github.com/google-gemini/aistudio-repository-template).*
