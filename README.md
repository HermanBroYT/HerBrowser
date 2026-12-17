# HerBrowser 1.8.5 — Windows edition

Отдельный проект Windows-версии HerBrowser 1.8.5 для Windows 10 и Windows 11 (x64). Это самостоятельное приложение, не APK.

## Сборка установщика

1. Загрузите содержимое этого проекта в отдельный GitHub-репозиторий.
2. Откройте **Actions** → **Build HerBrowser for Windows** → **Run workflow**.
3. После успешной сборки скачайте artifact `HerBrowser-1.8.5-Windows-Installer`.
4. Внутри будет `HerBrowser-1.8.5-Setup.exe`.

Локальная сборка требует .NET 8 SDK и Inno Setup. Сборка GitHub Actions выполняется на Windows x64.

## Текущий статус

В этой начальной Windows-сборке есть окно браузера на Microsoft Edge WebView2, адресная строка, переход назад/вперёд и нижняя панель навигации по центру. Меню пока содержит демонстрационные пункты. Закладки, история, пароли, родительский контроль, полноценные настройки и синхронизация с Android-версией ещё не реализованы.

Для запуска нужен Microsoft Edge WebView2 Runtime (обычно уже установлен вместе с Microsoft Edge; если отсутствует, Windows предложит установить Runtime).
