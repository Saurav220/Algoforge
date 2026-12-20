# AlgoForge progress

## 0.2.0 • First playable Android build
- Local Android project, launcher artwork, editable name, Home, Learn, Arena, Library and Profile.
- Four starter lessons, 18 checked questions, hints, explanations, retries, XP, resumable progress, study day count and missed questions.
- Generated Pointer Pilot rounds and scheduled FSRS recall after each lesson.
- JDK 17, SDK 37, Android 15 Pixel 5 emulator named AlgoForge35. See docs/TESTING.md for the isolated interpreter result.
- Local debug APK in dist. No signing or publishing for production.

## Next work
1. Stabilise persistent question IDs before editing existing tasks. Add portable backup and restore with preview, migration and invalid-data tests.
2. Expand Array Fundamentals with insertion and deletion animations, copy versus reference, slicing and operating costs. Add the guided discovery path, including the stuck button.
3. Continue through the 36-lesson plan in docs/CONTENT_AUTHORING.md. Add independent recognition drills, mastery evidence and meaningful adaptive review.
4. Resolve Python isolation before implementing free-form execution. Then add progressive code exercises, a judge and a mini-boss.
5. Develop quests, streaks, analytics, optional reminders, companion reactions and the remaining array modules. Web follows the Android experience.

This is a starter build. XP is awarded once per lesson. Days count lesson completion dates. It does not yet award mastery, offer a code editor, sync devices or restore backups.

## Verified on 0.2.0
Five unit tests passed. The emulator completed tools/smoke.py, including a forced restart, missed answer, 45 XP, one rated card, notebook and theme changes. A manually solved Arena round counted one victory. Reinstalling the packaged debug APK retained 45 XP and four due cards. APK v2 signature verified. No physical device was used.
