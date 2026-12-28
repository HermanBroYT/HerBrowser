# HerBrowser 1.9.0 — HTML/CSS/JS pages

Added responsive Sky Glass 2.0 web assets under `app/src/main/assets/herbrowser/`:

- `pages/about.html` — About page, version 1.9.0 and online/offline state.
- `pages/rules.html` — usage and safety rules.
- `pages/wallpapers.html` — online wallpaper gallery.
- `pages/qr-scanner.html` — browser-based QR interface using the WebView BarcodeDetector API where supported.
- `css/sky-glass.css` — shared glass UI, responsive layout and motion.
- `js/page.js` — loading, connectivity check, technical-delay state and refresh behavior.
- `js/qr.js` — camera permission request, QR detection and result copy.

Important integration note: these are packaged HTML assets. Existing native Android screens and QR camera implementation remain in place; this archive does not yet route native menu actions to these HTML assets. The HTML QR scanner requires WebView camera permission delegation and `BarcodeDetector` support; the native QR scanner remains the reliable fallback. Wallpaper images are remote and require internet access.
