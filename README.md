# Dot AI

Android share-to-brief companion. Share a public article link to Dot AI and receive a concise AI brief.

## Current build
The Android app sends the shared URL to a backend endpoint configured in the app. The backend fetches readable page text and calls the OpenAI Responses API. The OpenAI API key is kept server-side and must never be placed in the APK.

## Backend setup (Cloudflare Workers)
1. Create a Worker in the Cloudflare dashboard.
2. Paste the contents of `backend/worker.js` into the Worker editor and deploy.
3. In Worker Settings → Variables and Secrets, add a secret named `OPENAI_API_KEY` containing an OpenAI API key with API billing enabled.
4. Optionally add a text variable `OPENAI_MODEL` (default is `gpt-5-mini`).
5. Copy the Worker HTTPS URL (for example, `https://your-worker.your-subdomain.workers.dev`).

The ChatGPT subscription does not include OpenAI API usage; API billing is separate. Do not share the secret key in chat or put it in Android source code.

## Android app setup
1. Install the latest debug APK.
2. Open Dot AI and paste the Worker HTTPS URL into “AI service URL”.
3. Tap “Save AI service URL”.
4. In a browser, open a public article, tap Share → Dot AI.
5. The app should display the brief.

## Limitations
- This is an early test build, not a production release.
- Some publisher sites block automated extraction, require login, or render article text only with JavaScript. Those pages may fail.
- The current extractor is deliberately simple; it works best on public HTML articles.
- The backend rejects obvious local/private host forms and validates redirects, but a production service should add stronger DNS/IP egress controls, rate limiting, abuse protection, and privacy controls before public deployment.
- AI-generated briefs can omit details or make mistakes. Check the original article for important decisions.

## Privacy
Only URLs explicitly shared by the user are processed. The backend sends extracted article text to the configured OpenAI API. The request sets `store: false`; hosting and API providers may still process requests under their applicable terms.
