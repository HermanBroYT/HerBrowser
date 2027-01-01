# Примечания по сборке HerBrowser 1.9.1

- Android Gradle Plugin: 8.2.2.
- Gradle: 8.5.
- JDK: 17.
- `applicationId`: `com.herbrowser.app`.
- `versionName`: `1.9.1`; `versionCode`: `26`.
- HTML-ресурсы: `app/src/main/assets/html/`.
- Локальная сборка: `gradle assembleDebug`.
- Release: `gradle assembleRelease` при наличии исходного keystore и секретов подписи.
- Ключ подписи и пароли не включены в исходный архив.
