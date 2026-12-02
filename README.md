# Learn With Hacker — Android source package

Class 10 Punjab Board learning app prototype/source project.

## Included in this revision
- Jetpack Compose Android app shell and original app logo.
- Five-subject textbook library navigation.
- AI Teacher page-first UI: select a subject, import its original PDF, render the selected PDF page, and navigate previous/next pages.
- Student-facing teaching method and language selector (Roman Urdu, Urdu, English).
- Supabase SQL schema for core app data, admin-managed promotions/announcements, settings and push-device registrations.
- Gemini Edge Function with page-grounded, step-by-step teaching instructions.
- Setup and implementation-boundary documentation in `docs/`.

## What this is not
This ZIP is **not a finished production app and not an APK**. Android compilation has not been run because the build environment used to prepare this package has no Gradle installation or Android SDK. The current Android app still needs Supabase Auth/API integration, PDF text/OCR transfer to Gemini, live answer rendering, full reader/bookmark implementation, practice/question bank, admin CRUD/image upload, FCM delivery, QA, signing and Play Store release.

The AI Teacher's PDF import and local page rendering are implemented, but the `Explain this page` action currently reports that backend integration is required. It does not fabricate an AI response or claim Gemini has read the page.

## Build prerequisites
- Android Studio or Android SDK + JDK 17
- Gradle wrapper / Gradle 8.x compatible with the Android Gradle Plugin version
- Supabase project and deployed migrations/Edge Function
- Gemini API key stored only as a Supabase Edge Function secret
- Firebase project for push notifications

## Package identity
- App: Learn With Hacker
- Application ID: `pk.learnwithhacker.app`
- Min Android: API 24
- Target SDK: 36

## Textbook PDFs
The five source PDFs are not embedded in this ZIP because their combined size is large. Students can import their original PDFs into the reader from their device. For hosted library delivery, upload the original files to a private Supabase Storage bucket and configure authenticated access. Confirm distribution rights before publicly redistributing textbook PDFs.
