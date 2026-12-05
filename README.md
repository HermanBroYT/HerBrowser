# HerBrowser 1.7.3

Android WebView browser. Minimum Android 5.0 (API 21).

## Build APK in GitHub Actions
1. Create a GitHub repository and upload the **contents** of this folder (including the hidden `.github` folder) to its root.
2. Open the **Actions** tab and enable workflows if GitHub asks.
3. Run **Android CI** with **Run workflow**, or push a commit.
4. Open the completed workflow run and download the `HerBrowser-1.7.3-apk` artifact.
5. To publish an update release for the in-app updater, create and push a tag such as `v1.7.3`.

The workflow builds directly from the repository. Do not upload this ZIP into the repository and do not put the project inside an extra folder.

## Version 1.7.3 changes
- GitHub Actions builds the repository directly and uploads the release APK as an artifact.
- History entries show the visit time beside the URL.
- Parental control includes a switch to prohibit private tabs.
- PIN deletion can be scheduled for 24 hours and cancelled before expiry.
- The parental-control screen clears its PIN when a saved birth date indicates age 18 or older.
- QR scanner, bookmarks, downloads, password storage and existing browser features from 1.7.2 are retained.

## Important
- GitHub Actions cannot create an APK until the project is pushed to GitHub and the workflow runs.
- For installable updates over an existing app, configure GitHub Actions secrets `KEYSTORE_BASE64` (the Base64-encoded `herbrowser.jks`) and `KEY_PASSWORD`; the keystore alias must be `herbrowser`. Keep the same signing key for every release. Never commit keystore files or passwords. Without these secrets, the workflow creates a debug-signed APK for testing; it may not install as an update over a differently signed build.
- The 18+ behavior relies on the birth date entered in parental-control settings; it is not an independent age-verification system.
