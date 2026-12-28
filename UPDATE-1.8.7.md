# HerBrowser 1.8.7

- Увеличены элементы нижней панели навигации.
- Долгое нажатие на «Вперёд» или «Поиск» открывает настройку действия.
- Дата рождения ребёнка необязательна; возрастные профили работают только при заполненной дате.
- Добавлен родительский запрет запуска APK-установщика из браузера.
- Добавлено предупреждение перед запуском APK с пояснением, что браузер не заменяет антивирус.
- Проверка обновлений использует опубликованные GitHub Releases и системный установщик Android.

## Stage 4 — English interface

When English (United States) is selected, the app now translates a broad set of common interface labels, settings, navigation actions, security and parental-control labels, download/update prompts, password screens, and common dialogs. Translation is applied centrally to text views, hints, toast messages, and common dialog text. Any remaining hard-coded Russian copy should be added to the central `tr()` dictionary as the screens are reviewed.
