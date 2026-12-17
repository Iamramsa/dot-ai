# Dot AI — Android starter

A lightweight Android companion with a draggable floating dot for quick webpage briefs.

## MVP scope
- Draggable Android floating overlay.
- User-triggered attempt to detect a visible URL through an optional Accessibility Service.
- Android Share sheet fallback for apps that do not expose their URL.
- Briefing screen scaffold.

## Current status
This is an early development scaffold, not a finished app. Webpage extraction and AI summarisation are not connected yet. A successful APK build confirms the Android project compiles; it does not mean AI briefs are live.

## Build
GitHub Actions builds a debug APK on every push to the main branch. Open the Actions tab, select the latest Build Dot AI APK run, and download the dot-ai-debug-apk artifact.

## Privacy
Accessibility access is optional and powerful. The service is designed to inspect visible UI only after the user taps the floating dot. It does not continuously log or transmit screen contents. Android may not expose URLs in every app; use Share → Dot AI as the fallback.
