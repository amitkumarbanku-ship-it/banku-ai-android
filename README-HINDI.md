# BANKU AI — Android starter project

## Build
1. GitHub repository me is ZIP ko extract karke files upload/replace karein.
2. GitHub Actions tab kholen.
3. `BANKU AI Android APK Build` workflow run hone dein.
4. Green tick ke baad run ke Artifacts section se `BANKU-AI-APK` download karein.
5. APK install karke app kholen, permissions allow karein.

## Current implemented scope
- In-app foreground speech recognition loop (Hindi India locale).
- "Hey BANKU" phrase response while recognition service is actively listening.
- Saved contact name search (READ_CONTACTS permission).
- Confirmation before opening Samsung/system dialer with contact number.
- Launches selected installed apps.
- Device Admin phone lock after user activates the permission.
- Text-to-speech response.

## Important limitations — do not treat as production-complete
- This is NOT a dedicated acoustic wake-word engine. It uses Android speech recognition in a foreground microphone service; recognition/network availability, Android background-mic rules, battery optimization and OEM behavior can interrupt it. Start it while the app is visible. It is not guaranteed always-on.
- Incoming call voice answer/reject is NOT implemented in this starter. It needs a tested Accessibility Service and device/firmware-specific UI validation. Do not enable an untrusted accessibility service.
- General AI question answering is NOT connected. It needs a model/API endpoint; never put a private API key in a public APK/repository.
- Contact calling opens the dialer after spoken confirmation; it does not place the call automatically.
- Language recognition currently requests hi-IN; other Indian languages need a language picker and device recognizer support.
- Test on the actual Samsung device. A successful CI build does not prove runtime features work.
