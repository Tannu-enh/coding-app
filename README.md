# Coding App

A beginner-friendly coding app for Android. No folders, no setup, no commands.

![Icon](icon-512.png)

## Features
- Projects listed one by one — tap **+ New project**, start writing in one tap
- Templates: Blank page, Button counter, Catch the star, Colour changer
- Simple editor with a symbol bar for phone keyboards, auto-save on device
- Big **Play** button — live preview with console output
- **Upload a code file** (.html/.txt/.js/.css, up to 15 MB) — no copy-paste
- **Ask AI** button — copies your code with a beginner help prompt and opens Gemini
- Rename, duplicate, delete projects

Projects are saved on your device (IndexedDB). No account, no API key, free.

## Install
Download `coding-app-v1.0.apk` from Releases and install it. Android will ask once to allow installs from your browser/files app, since this is outside the Play Store.

## Build from source
Requires JDK 17 and Android build-tools 34 + platform 34 (see `tools/` layout in build.sh), then:

```bash
./build.sh
```

The web app lives in `www/index.html`; the Android WebView wrapper is in `android/`.

Package: `com.evoker.codingapp` · Version 1.0 · Min Android 7.0 (API 24)
