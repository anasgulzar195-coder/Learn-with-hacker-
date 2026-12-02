# AI Teacher — page-first learning flow

## Student experience
1. Student opens AI Teacher and chooses one of the five subjects.
2. Student imports the original subject PDF from the device (the PDF is copied into the app's private `files/books` directory).
3. The app renders the selected original PDF page using Android `PdfRenderer`, with previous/next page navigation.
4. Student asks a question about the visible page and chooses Roman Urdu, Urdu, or English.
5. The intended live tutor response teaches in this order: identify the page concept, explain in simple words, define difficult terms, give a familiar example, work through each step, recap, and ask one check-for-understanding question.

## Important implementation boundary
- Local PDF import and page rendering are implemented in the current source revision.
- The current Android screen does **not yet transmit the rendered page image or extracted page text** to Gemini. It also does not yet call the Edge Function or authenticate the student. Therefore the “Explain this page” button currently displays a setup status, not a fabricated AI answer.
- The Edge Function accepts `contextText` and uses a stricter page-grounded teaching prompt. A verified PDF text/OCR pipeline, authenticated Supabase session, Android API client, and response UI still need to be connected.
- Until that pipeline is complete, the app must not claim that Gemini has read or understood the visible PDF page.

## Required next engineering tasks
1. Configure Supabase URL and anon key in the Android build (anon key only; never service-role key).
2. Implement Supabase Auth and persist the student session securely.
3. Extract text for the current PDF page, or render and securely transmit a page image for OCR/vision processing.
4. Send `{ subject, chapter, page, contextText, question, language }` to the authenticated `ai-tutor` Edge Function.
5. Display the teacher response beside/below the same page, preserve page citations, support follow-up turns, and add error/quota states.
6. Add voice input/output and test Urdu/Roman Urdu rendering.
7. Test with all five original books and check page-to-answer alignment manually.

## Textbook assets
The source ZIP does not bundle the five large PDF files. Place the owner's original PDFs in `content/books/` for repository/server ingestion, and keep user-uploaded copyright permissions in mind before distributing books publicly. In the current Android reader, students can select their PDFs from their device.
