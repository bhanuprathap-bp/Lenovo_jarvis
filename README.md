# Mini JARVIS — Android 8 starter

This is a starter prototype for the Lenovo XT1902-3 (Android 8+, API 26+).

## What works in this first prototype
- Microphone button with Android SpeechRecognizer
- Spoken responses with Android TextToSpeech
- Basic local commands: greeting, time, date, open YouTube, open Settings
- English/Tamil recognition locale toggle
- No AI API key required

## Important limitations
- This is not yet a fully trained AI assistant.
- Speech recognition availability and offline recognition depend on the speech service installed on the phone.
- Tamil TTS depends on a Tamil voice being installed in Android Text-to-Speech settings.
- Online AI, persistent memory, wake word, and advanced offline model are future phases.
- The app uses a debug build for initial testing, not a production-signed release.

## Build without installing Android Studio on your office laptop
1. On your phone, open https://github.com and sign in or create an account.
2. Create a new **public** repository named `MiniJARVIS` (or use a private repository if you prefer).
3. Upload the contents of this ZIP to the repository root, preserving folder structure. GitHub's mobile website may be easier in desktop mode; alternatively use the GitHub mobile app's repository file upload features if available.
4. Open the repository's **Actions** tab.
5. Select **Build Mini JARVIS APK** and tap **Run workflow**. A push to `main` also starts a build automatically.
6. Wait for the workflow to finish successfully.
7. Open the completed workflow run and download the artifact named `Mini-JARVIS-debug-apk`.
8. Extract the downloaded artifact ZIP and install `app-debug.apk` on your Lenovo. If Android asks, allow installation from that browser/file manager for this one installation source.

## Privacy and safety
- The app requests microphone permission only when you tap the microphone.
- Speech recognition may send audio to the configured recognition provider. Review the speech service's privacy settings.
- Do not put passwords or API keys into source code or a public repository.
- 
