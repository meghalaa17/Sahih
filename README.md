# Sahih: scam safety for Malaysian seniors (FYP prototype)

Android app (Kotlin, Jetpack Compose, Material 3, light theme) built to the D3
Requirements Specification (UR01-UR10). Bahasa Malaysia by default, English as
the second language, large text, read aloud.

## Open and run
1. Open the folder in Android Studio (a release that supports AGP 8.13), let Gradle sync.
2. Run on a device or emulator, Android 7.0 (API 24) or newer. Call Shield needs Android 10+.
3. CI: every push builds a debug APK and runs the unit tests (GitHub Actions,
   artifact `sahih-debug-apk`).

## Optional API keys (never commit them, SR11)
Add to `local.properties` (already in `.gitignore`):
```
SAFE_BROWSING_API_KEY=your-google-safe-browsing-key
LLM_API_KEY=your-claude-api-key
```
Without keys the app still works: the link check says "not set up" and "Explain more"
shows a clearly labelled demo explanation.

## Features and where they live
| Requirement | What | Code |
|---|---|---|
| UR02 | Home with 3 big buttons, today's alert card, tabs Home / Learn / Family | `ui/screens/HomeScreen.kt`, `ui/components/BottomBar.kt` |
| UR03 | Call Shield: screening service warns, never blocks; full-screen warning; "Someone is calling me" | `callshield/`, `CallWarningScreen.kt`, `CallingScreen.kt` |
| UR04 | Check something: paste, share sheet, photo (ML Kit OCR + confirm), hybrid check, result | `CheckScreen.kt`, `ResultScreen.kt`, `engine/`, `ai/` |
| UR05 | Stop and Think, opens automatically on High risk | `StopThinkScreen.kt` |
| UR06 | Ask my family: WhatsApp / SMS / call / share in 2 taps | `AskFamilyScreen.kt` |
| UR07 | I think I was scammed: bank, NSRC 997, family, details, summary, MCMC link | `ScammedScreen.kt` |
| UR08 | Scam alerts: Google News RSS, one card at a time, cached offline | `AlertsScreen.kt`, `data/NewsRepository.kt` |
| UR09 | Learn: 3 picture lessons + 3-question quizzes, completed marks | `LearnContent.kt`, `LearnScreens.kt` |
| UR01 | Helper setup: contacts (max 5, main contact, pick from phone), language, text size, bank hotline, Call Shield role, read aloud, AI consent | `HelperSetupScreen.kt`, `data/SettingsStore.kt` |
| UR10 | Read aloud (Android TTS), BM/English, Large / Extra large text | `ai/Speaker.kt`, `i18n/Strings.kt`, `ui/theme/` |

## Hybrid risk check (FR04.4-FR04.12)
`engine/HybridRiskChecker.kt` combines:
- **Rules** (`engine/RiskRules.kt`, `engine/LocalRiskEngine.kt`): BM + English keyword groups, risky link
  patterns, local risky-number dataset. >= 40 points High, >= 15 Be careful.
- **On-device model** (`ai/TfliteScamClassifier.kt`): adds up to 30 points. Until a trained
  model is added it uses `DemoScamClassifier`, labelled "demo" on the result screen.
- **Google Safe Browsing** (`ai/SafeBrowsingLinkChecker.kt`): a listed link forces High.
- **Language ID** (`ai/MlKitLanguageDetector.kt`).
- **Explain more** (`ai/LlmExplainer.kt`, `ai/ClaudeClient.java`): off by default, needs consent,
  sends only masked text (`engine/TextMasker.kt`), never changes the level.

## TODO before the final build
- Train the TFLite model and add `app/src/main/assets/scam_classifier.tflite` and `scam_vocab.txt`
  (contract in `TfliteScamClassifier.kt`, < 10 MB).
- Move Safe Browsing to the Update API / hash-prefix search (SR10). The prototype uses the v4 Lookup API.
- Put the LLM key behind a small backend instead of the APK (SR11).
- Replace the demo risky-number list in `RiskRules.kt` with your labelled dataset.
- Test Call Shield on 3 devices / Android versions (NFR11) and the 50 labelled messages (NFR08).

All numbers and domains in the demo lists are made up. Sahih never claims something is safe.
