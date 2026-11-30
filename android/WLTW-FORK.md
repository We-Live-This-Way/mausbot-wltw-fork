# MausBot (WLTW) — We Live This Way fork of the OpenMausBot Android app

Based on the last public Android source in
[milind-soni/OpenMausBot](https://github.com/milind-soni/OpenMausBot)
(commit `900ec19a61`, the parent of upstream's "Cleanup (#2382)", which removed
`android/` from the public repo). Apache-2.0, like upstream. Not affiliated with
or endorsed by OpenMausBot. Phone layout only.

## What this fork changes

1. **Context meter.** A thin full-width strip directly above the message box in
   every chat: `8% · 81k/1049k` and a fill bar, orange from 75%, red from 90%.
   The figures are the computer's own report for the open thread
   (`/api/bots` and bot stream frames → `tasks[].usage.context.{tokens,window}`),
   the same numbers the desktop's "Context" meter uses. Nothing is estimated: a
   missing figure is a dash, and a reading older than a compaction is dropped.
   Logic: `core/.../ContextMeter.kt`; UI: `app/.../ui/ContextMeterStrip.kt`.
2. **Saved prompts in the / menu.** Typing `/` (or tapping the / button) lists
   your saved prompts under the commands; tapping one puts its text in the
   message box (it does not send). `+ New prompt…` adds one. Long-press a
   saved prompt (or tap the ⋮) to edit or delete it; delete asks first.
   You can also edit, reorder or delete them in Settings → Saved prompts.
   Stored only on the phone (the existing quick-replies store, renamed).
3. **No suggestion-chip row** above the message box.

Also: application ID `com.welivethisway.mausbot`, launcher name
"MausBot (WLTW)", version `1.1.1-wltw`, so it installs beside the official app.

## Build

```sh
cd android
./gradlew :core:test :app:testDebugUnitTest :app:assembleRelease
```

Signing material comes from `OPENMAUSBOT_KEYSTORE_*` (see README.md); the
fork's key is not in this repository.
