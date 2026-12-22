# HerBrowser 1.8.9 — Sky Glass update

This update keeps `versionName 1.8.9` and `versionCode 24`. It preserves the five navigation actions.

## Implemented
- Sky Glass blue/cyan theme preset is applied once on the next launch; subsequent user theme choices are preserved.
- Floating translucent navigation dock and matching address bar colors.
- Reusable dock/page/progress motion helpers in `AnimationManager.java`.
- Existing ripple touch feedback remains enabled and is used by navigation/menu controls.
- Lightweight host-based ad request filter in `AdBlockManager.java`, enabled by default and switchable from the page menu.
- Reader mode toggle in the page menu; it applies a readable page layout and can be turned off again.

## Existing features retained
Bookmarks, history, downloads, QR scanner, private tabs, parental controls, password storage and existing navigation/menu flows remain in the project. The existing download manager and QR implementation were retained rather than duplicated.

## Notes
The ad filter uses a compact built-in list of common advertising/analytics hosts. It is not a complete network-level ad blocker and may not remove first-party ads. Reader mode is a reversible layout mode, not a full article-extraction engine.
