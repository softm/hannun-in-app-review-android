# Project rules

- Android defaults: compileSdk 36, targetSdk 36 when an app module exists, minSdk 24.
- This repository produces an AAR library, not an APK or AAB.
- Keep the public package `softm.hannun.review` backward compatible within a major version.
- A release tag must pass unit tests, release AAR assembly, and Maven-local publication.
- Do not add app-specific UI, package names, signing keys, advertising identifiers, or credentials.
- Follow Google Play In-App Review guidance: no pre-rating question, no custom overlay, no claim that the review card was shown or submitted, and no excessive requests.

