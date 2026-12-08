# HerBrowser 1.8.3 — Android SDK workflow fix

The workflow now uses `android-actions/setup-android@v4` and installs
`platform-tools`, `platforms;android-34`, and `build-tools;34.0.0`
through the action's supported `packages` input.

The previous separate manual sdkmanager installation step was removed
to avoid duplicate SDK setup and PATH/SDK-root inconsistencies.

`gradle.properties` keeps AndroidX enabled:
- android.useAndroidX=true
- android.enableJetifier=true

This archive has not been run on the user's GitHub runner. If the SDK step
still fails, share the full log for that step, especially the first `Error:`
line.
