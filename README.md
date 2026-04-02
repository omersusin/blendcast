**##🌤️ Caelora ##**

**AI-powered weather intelligence from multiple sources.**

Caelora fetches weather data from multiple providers, then uses AI to consolidate and analyze the information into a single, intelligent weather report.

## ✨ Features

- 🌐 **Multi-source weather data** — Open-Meteo, wttr.in, Yr.no + custom providers
- 🤖 **AI-powered analysis** — Consolidated reports via OpenRouter, Groq, or Gemini
- 🎨 **Dynamic UI** — Weather-reactive gradients with glassmorphism design
- 📍 **Global coverage** — GPS or city search via Open-Meteo geocoding
- 👥 **Community provider pool** — Share and discover weather sources
- 🌓 **Theme support** — Auto, Light, Dark

## 🏗️ Tech Stack

| Category | Technology |
|----------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose |
| Design | Material 3 |
| DI | Hilt |
| Database | Room |
| Preferences | DataStore |
| Network | OkHttp |
| Parsing | Kotlinx Serialization, Jsoup |
| Location | Play Services Location |

## 🚀 Setup

1. Clone the repo
2. Open in Android Studio or build via CLI
3. On first launch, configure:
   - AI provider (OpenRouter / Groq / Gemini) + API key
   - Location (GPS or search)

## 📦 Build

```bash
./gradlew assembleDebug
```

Or push to `main` branch — GitHub Actions will build automatically.

## 🌍 Weather Providers

### Default
- **Open-Meteo** — Free, no API key needed
- **wttr.in** — JSON endpoint, global
- **Yr.no** — MET Norway, free

### Custom
Add your own providers in Settings using URL templates:
- `{lat}` — Latitude
- `{lon}` — Longitude
- `{city}` — City name

## 🤖 Supported AI Providers

| Provider | Models |
|----------|--------|
| OpenRouter | Claude, GPT, Llama, Gemini and more |
| Groq | Llama 3.3 70B, Mixtral |
| Google Gemini | Gemini 2.0 Flash |

## 📄 License

MIT License

---

Built with ❤️ by [İlker Binzet](https://github.com/ilker-binzet)
