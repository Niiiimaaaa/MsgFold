# MsgFold 5.1.0 — release

- Finalize RC14 audit corrections, bilingual guides, explicit output families and documented model attribution.
- Android versionCode 32; wire protocol, crypto, compression algorithms and model bytes unchanged from RC14.
- Preserve the private research history; public export excludes internal prompts and experimental logs.

## 5.1.0 RC14 (private audit remediation)
- Fix selected dropdown indicators, related settings conflicts, legacy retry visibility and SMS terminal-state/lifecycle handling.
- Add cancellation checks and independent boundary tests, extend desktop CI, refresh packaging notices and documentation.
- Preserve frozen models and wire IDs; public distribution remains blocked pending model-rights clarification and device/CI acceptance.

## 5.1.0 RC13 (private)

- Independent outgoing family restriction in shared optimizer, Android and desktop; new matrix tests.
- Theme-aware bordered Android selection menus and controls; preserve RC12 UI.
- Bilingual educational drafts and pre-release audit gate.

## 5.1.0 RC12
- Center labels independently of icons; restore RC9 adaptive panels, direct goal menu and accent-colored key check.
- Align empty message hints to the UI language and keep actual transport text LTR.
- Preserve separate compression, restore and encrypted compression icons; SMS send icons remain on the right.

## 5.1.0-RC11
- Fixed English UI so the two SMS send buttons keep their send icon on the correct visual side instead of mirroring to the left.
- Kept regular tool buttons direction-aware while making send actions use a consistent trailing icon position in both Persian and English.


## 5.1.0-RC10
- Restored visible action icons for paste, copy and clear controls and added distinct icons for compress vs restore flows.
- Show a combined compress+lock icon whenever encryption is enabled so the primary action reflects the current mode.
- Slightly increased button typography while trimming vertical padding for a denser but still touch-friendly layout.
- Reduced the goal selector to a single compact line and kept it expandable directly from the main screen.

## 5.1.0 RC9
- Measure the two text panels from their content and distribute spare viewport height equally to their editors.
- Compact visible button surfaces while retaining 48dp touch targets; group editing controls with the input heading when width permits and group output copy/send actions.
- Select and persist the compression objective directly from a dropdown on the main screen.
- Color only the saved-key checkmark with the active theme accent.
- Align the signed APK filename with the RC9 label. Keep the validated RC8 statistics implementation unchanged.

## 5.1.0 RC8
- Fixed clipped statistics values by allowing stat columns to measure their natural height instead of forcing match-parent height.
- Restored larger readable statistics fonts after resolving the layout measurement issue.
- Unified displayed version strings to RC8.

## 5.1.0 RC7
- Reduced dynamic statistics number size and title size to prevent clipping on small screens.
- Increased vertical breathing room in the compact statistics strip.
- Unified displayed version strings to RC7.

## 5.1.0 RC6
- Refined compact statistics strip to prevent clipped values on small screens and while typing.
- Reduced statistics font sizes and slightly increased vertical padding for clearer rendering.
- Unified displayed version strings to RC6.

## 5.1.0 RC5
- Compact shared statistic strips and larger usable text areas.
- Adaptive primary action row and streamlined typing mode.
- Fixed styled settings actions, transactional SMS preferences, and consistent About/RC artifact labels.
- Compact result summary with on-demand technical report and improved bidirectional presentation.

## 5.1.0 RC4
- Compact main screen layout to better fit smaller phones.
- Renamed long-text SMS action and reduced oversized buttons/stat cards.
- Moved statistic captions above values and removed the approximate marker from SMS count.
- Expanded usable space for original/compressed text boxes.
- Clarified advanced-setting description for technical details display.

## 5.1.0 RC3 (private; Android UI redesign, versionCode 21)

- Redesigned bilingual Android compression/restore screens: independent source/output text panels, input copy, paste, clear, output copy, three-column estimates, visible optimization goal, larger primary action and direct send controls.
- Full-page categorized settings, thin bordered sections, native vector icons, dark/light/system appearance, optional screenshot blocking (enabled by default).
- Shared-passphrase management consolidated; explicit loading of saved passphrase, copy, random generation, secure save and confirmed deletion.
- Card-based SMS preparation, exact confirmation and live send/delivery status with per-SMS rows; no new send mode, no automatic retry.
- Original package, signing certificate gate, permission allowlist, codec, cryptography, models, tariff logic, SMS planning/state and callback semantics preserved.
- Desktop source layout unchanged; shared UI labels updated for future desktop builds. Local Java core and Swing tests passed. Android compile and real-device UI checks pending.

## 5.1.0 RC2 (private; Android UX only, versionCode 20)

- Send buttons visible in compression mode without enabling SMS tools in settings.
- Direct/external sending chosen in the send dialog; permission requested at review, never at launch.
- Contact picker always accessible; SIM choice on demand; delivery report option visible.
- Advanced splitting and tariff editing collapsed by default; exact review and explicit confirmation retained.
- Desktop, shared core, wire formats, signing and permission allowlist unchanged.
- RC1 field report: one 15-part SMS operation sent and received between two MCI lines, with delivery shown in the app (user observation, not generalized carrier validation).

## 5.1.0 RC1 (private)

- Optional direct plain/encoded SMS, independent plaintext split, system picker and optional SIM selection.
- Strict pre-send exact-content check, independent permissions, per-part V3 estimates and no automatic retry.
- Equal-width statistics in both editors, Android and desktop.
- One APK, original package/signing identity; SDK 36 toolchain and exact permission allowlist.
- No changes to v5 wire protocol, crypto, legacy decoder or frozen models.
- Android build, on-device tests and model redistribution review remain pending.

## 5.0.0 RC1 (private)

- Automatic legacy raw-key decoder, versioned framing, 128-bit GCM tag and hidden inner codec ID.
- Full Auto, Custom Auto and Full Manual, four objectives and five independently selectable transports.
- Persian/English main interface and settings, explicit estimated costs and optional details.
- 285 fixtures generated from 18 historical source archives; regression suite and Swing checks passed locally.
- APK/Windows native build, Android provider/device verification, model redistribution and final review remain pending. See V5-PREVIEW.md.

## 4.1.0 Research Preview (private)

- Four-layer optimizer and empirical per-segment Tariff V3; integer prices, local settings, Auto.
- Opt-in Ultra and constrained enumerative Hybrid; CRC32 transport guard, separate receiver compatibility.
- Structural R1 and BPE beam R2 research-only; not frozen or enabled.
- Existing trained model hashes and crypto parameters unchanged.
- Full JVM suite and focused tests passed; carrier/Android/Windows release gates pending.

## 4.0.0 (private preview, not released)

- Two frozen, real-corpus sparse statistical compression models; IDs 40–41.
- Four compatibility profiles; retain all RC2 fixes and old decoder methods.
- Exact per-alphabet candidate selection. Base255 remains research-only.
- See V4-PREVIEW.md for evidence and pending gates.

# Changelog

## 3.1.1 (review candidate)

- Select shortest wire output independently per alphabet from all 40 existing candidates; estimate both in one pass.
- Reject noncanonical order-1 arithmetic streams (not a general integrity check).
- Optimize Compact alphabet lookup and duplicate scan; preserve bytes.
- Clear rejected-work passphrase and hide delete action when no saved key exists.
- Unset signing password after signing; include desktop and audit regression tests in CI.
- Preserve older wire methods on equal English lengths; optimize the legacy Base64 API.
- Debounce large Android SMS estimates off the UI thread; retain live state across orientation changes.
- Cancel desktop worker on close and guard against late UI results; remove temporary signing key immediately.
- No new wire IDs, model tables, KDF parameters, signing keys or Android permissions.

## 3.1.0 (release candidate)

- Add eight bounded adaptive paths (40 total), including exact bilingual word tokenization and alternative integer context mixing.
- Compare estimated Persian and English SMS counts from the same packed payload, without encrypting twice.
- Add outgoing compatibility profile for v3.0.x; preserve v2.0–v2.1 mode.
- Preserve empty-counter and keyboard-focus fixes.
- Respect GSM extension and UTF-16 surrogate segment boundaries in desktop estimates.
- Preserve signing identity, Keystore, encryption parameters and prior wire decoders.
- Add 142-fixture regression benchmark and new format tests. Real-corpus and device testing remain pending.

## 3.0.1 (release candidate)

- Hide empty input and output counters on Android and desktop without collapsing their reserved layout rows.
- Keep real text counts and SMS estimates visible.
- Preserve all v3.0.0 codecs, encryption and message formats.
- Add desktop empty-counter regression checks.

## 3.0.0 (release candidate)

- Add four context-mixture compression candidates (32 total).
- Add adaptive Persian Base42/Base32 output; preserve GSM-85.
- Preserve v2.0–v2.1 compatibility mode and all previously supported input frames.
- Keep existing Android signing identity, Keystore and encryption parameters.
- Add a reproducible 102-fixture benchmark and external-corpus research tooling.
- Correct shared GSM-7 segment estimates; add v3 tests to Android CI.
- Real corpus training and device/carrier release gates remain pending.

## 2.2.0 (research preview)

- Add four language-biased PPM candidates (28 total).
- Retain all prior codec IDs and add distinct IDs 24–27.
- Add outgoing compatibility mode to Android and desktop About dialogs.
- Keep encryption, Keystore, application ID and signing identity unchanged.
- Add 20 new synthetic holdout fixtures and 640 direct model tests.
- See RESEARCH.md for measured gains and limitations.

## 2.1.0

- New MsgFold identity and launcher artwork for Android and desktop.
- Rename release artifacts and Windows executable.
- Keep Android application ID, signing certificate, saved-passphrase identifiers and wire format unchanged.
- Retain the MIT license and include it in desktop distributions.
- No compression, encryption or permission changes.

## 2.0.3

- Add discreet About and long-press creator credit: Nima.
- Add offline desktop Swing application using the identical Android codec.
- Add Java JAR and Windows portable packaging workflow.
- Preserve keyboard-focus layout, wire format, compression, encryption, key storage and Android permissions.

## 2.0.2

- Automatic typing focus mode while the software keyboard is visible in the main input.
- Temporarily hide nonessential controls and output; retain Paste, Clear, counter and Done typing.
- Restore the previous encode/decode layout when the keyboard closes.
- Keep the existing editor, text, compression settings and saved passphrases.
- No changes to compression, encryption, key storage, wire format or permissions.

## 2.0.1

- Compact responsive main screen; input and output share available height.
- Long text scrolls inside its own panel; short windows and open keyboards retain outer scrolling as a fallback.
- Scrollable password dialog, compact spacing and 48 dp action buttons.
- No changes to compression, encryption, key storage, wire format or permissions.
- Add separate manual signed release build workflow.

## 2.0.0

- 24 adaptive lossless compression paths (16 existing + 8 PPM context models).
- Select PersianBase32 or English GSM-85 output.
- Optional AES-256-GCM protection, with 96-bit tag and 16-byte salt; same compression engine in both modes.
- Manual or random passphrases; optional Keystore-protected local storage, no Android permissions.
- Automatic format detection, SMS estimates and warnings when payload expands.
- Legacy plain decoding and older v2 draft protected decoding.
- Automated core tests and four-mode benchmark comparisons.

Both endpoints must update to use new formats. This version has no independent security audit. Actual APK permissions, installation and carrier transport must be verified before public release.
