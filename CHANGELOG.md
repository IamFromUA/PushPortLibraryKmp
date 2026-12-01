# Changelog

## 0.2.0

- Read up to five optional named string parameters from the active application profile.

## 0.1.1 — 2026-11-25

- Read the active application profile at startup with a bounded wait and cached fallback.

## 0.0.2 — 2026-10-14

- Durable batched notification diagnostics with stable event IDs, bounded outbox and retry acknowledgement.
- Consent gating, foreground sessions/usage, direct and estimated influenced returns.
- Confirmed user profiles, verified External ID login/logout, tags, explicit contact/location data and custom events.
- Automatic project image limits (5 MiB by default); safe text fallback when image processing fails.
- Backward-compatible installation identity and native SDK/bridge methods.
- Android adapter now consumes Android SDK 0.0.5; Apple/Web hosts use 0.0.2. Native engines collect metrics; KMP creates no second installation.


## 0.0.1 — 2026-09-13

- Shared API, Android/iOS/Kotlin-JS native adapters, ABI bridge and independent publication metadata.
- Immutable application binding, independent permission/subscription state and locale synchronization.
- Documentation, examples, Apache-2.0 notices, verification workflow and publication guide.

Initial public release. Published on Maven Central with all platform targets; Apple linking is verified on macOS. See the versioned verification guide for the checks and device/provider limits.
