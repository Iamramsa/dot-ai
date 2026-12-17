# Dot AI

A free Android share-to-brief companion.

## How it works
1. Share a public article link to Dot AI, or paste it into the app.
2. Dot AI downloads and extracts readable article text on your phone.
3. Dot AI prepares a structured briefing prompt and opens Android's share sheet.
4. Choose your existing ChatGPT app and tap Send.

## Cost
No OpenAI API key, paid backend, separate subscription, or hosting is required. ChatGPT handles the final summary using the user's existing ChatGPT access and applicable usage limits. The user must review and tap Send; the app does not automatically receive ChatGPT's answer back.

## Limitations
- Article extraction is performed on-device using a simple HTML reader.
- Some publishers block automated access, require login, or render article content with JavaScript; those pages may not extract.
- Long articles are clipped before sharing.
- This is an early debug build, not a production release.
- AI summaries can omit details or make mistakes; check the original article for important decisions.

## Privacy
The app fetches the URL the user explicitly shares and prepares text for the Android share sheet. The extracted article text is passed to another app only when the user selects a share target. No app-owned AI backend or API key is used in this free flow.
