# HerBrowser 1.8.3 — исправление сборки

Исправлено:
- В `gradle.properties` включены `android.useAndroidX=true` и `android.enableJetifier=true`.
- Упрощена настройка Android SDK в GitHub Actions: используется `android-actions/setup-android@v3`, затем устанавливаются Android 34, Build Tools 34.0.0 и Platform Tools.
- Добавлена предварительная проверка наличия AndroidX-настройки перед сборкой.
- Сохранены версия приложения 1.8.3, меню редактора/переводчика и пользовательская обложка H.

Сборка запускается через GitHub Actions (`workflow_dispatch` или push). APK публикуется как артефакт; для создания GitHub Release нужно отправить тег вида `v1.8.3`.

Важно: архив подготовлен с исправлениями конфигурации, но сборка на GitHub Actions должна быть запущена в вашем репозитории для окончательной проверки.


## Fix: missing launcher icon resource

The launcher image is included in both `res/drawable/` and `res/drawable-nodpi/` as `herbrowser_cover.png`. The CI workflow now checks that both files exist and that the manifest points to the resource before starting Gradle.
