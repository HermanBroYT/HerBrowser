# Исправленные файлы сборки HerBrowser 1.8.6

В архив включены проектные Gradle-файлы и обновлённый GitHub Actions workflow.

## Важно о Gradle Wrapper

В исходном проекте отсутствуют `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar` и `gradle/wrapper/gradle-wrapper.properties`.
GitHub Actions в этом проекте устанавливает Gradle 8.5 через `gradle/actions/setup-gradle@v4` и вызывает команду `gradle`, поэтому Wrapper не обязателен для текущего CI.
Не добавляйте фиктивный `gradle-wrapper.jar`: это бинарный JAR, который должен быть создан штатной командой `gradle wrapper`.

## Подпись APK

- `SIGNING_KEY_BASE64`: Base64 содержимое постоянного keystore.
- `STORE_PASSWORD`: пароль keystore (если отличается от пароля ключа).
- `KEY_PASSWORD`: пароль ключа; если `STORE_PASSWORD` не задан, используется и для keystore.
- `KEY_ALIAS`: alias ключа; по умолчанию `herbrowser`.

Если постоянный ключ не предоставлен, CI собирает APK с временным debug-ключом. Такой APK нельзя установить поверх версии, подписанной другим ключом.

## Что ещё нужно для диагностики

Конфигурационные файлы не доказывают причину предыдущего `BUILD FAILED`. Если обновлённый workflow завершится ошибкой, пришлите полный лог шага `Build release APK`, начиная с первой строки `* What went wrong:`.
