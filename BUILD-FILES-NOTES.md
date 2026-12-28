# Примечания по сборке HerBrowser 1.9.0

- Android Gradle Plugin: 8.2.2.
- Gradle: 8.5.
- JDK: 17.
- `applicationId`: `com.herbrowser.app` (сохранён для обновления существующей установки).
- `versionName`: `1.9.0`; `versionCode`: `25`.
- `gradle assembleDebug` не требует ключ подписи.
- Для подписанного `assembleRelease` нужны `herbrowser.jks` и переменные `STORE_PASSWORD`, `KEY_PASSWORD`, `KEY_ALIAS`.
- Секреты и файл ключа не хранятся в исходном архиве.
- GitHub Actions устанавливает Gradle 8.5 и Android SDK 34; локальный `gradlew` в исходном архиве не содержит `gradle-wrapper.jar`, поэтому используйте установленный Gradle либо восстановите стандартный wrapper JAR.
