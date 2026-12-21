# HerBrowser 1.8.9 — design and code organization update

This update keeps `versionName 1.8.9` and `versionCode 24` unchanged.

## Included
- Added `BrowserSecurity` for shared URL-host parsing and WebView Safe Browsing setup.
- Added `ParentalControl` for reusable blocked-host and private-tab policy checks. Existing PIN and parental-control screens remain in place.
- Added `ThemeManager` with Lavender Glass, Minimal White, Dark Neon and Sky Glass presets, integrated into Appearance settings.
- Added `TabManager` for the shared 20-tab limit and safe restored-tab selection.
- Updated the bottom navigation surface to a translucent glass-style panel while retaining all five controls: Back, Forward, Search, Tabs and Menu.

## Notes
- Existing browser screens and data storage were retained; this is not a replacement browser implementation.
- The release APK was not built in this environment. The repository workflow builds the signed release only when the required GitHub signing secrets are configured.
