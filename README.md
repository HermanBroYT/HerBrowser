# HerBrowser 1.8.9

## Обновление 1.8.9

### Добавлено
- Восстановление недавно закрытых обычных вкладок (до 20 записей).
- Папки закладок: «Избранное», «Работа», «Учёба», «Развлечения» и «Другое».
- Лимит до 20 одновременно открытых вкладок.
- Включение встроенной защиты WebView Safe Browsing на Android 8.0 и новее, если она поддерживается устройством.
- Раздел центра безопасности с информацией о доступности защиты WebView.

### Улучшено
- Проверка сохранённых адресов при восстановлении вкладок.
- Недавно закрытые приватные вкладки не сохраняются в списке восстановления.
- Обработка некорректных временных меток истории.
- Обновлены сведения об изменениях перед установкой новой версии.

### Сохранено
- Закладки, история, пароли, загрузки и родительский контроль из версии 1.8.8.
- `applicationId`: `com.herbrowser.app`.
- Минимальная версия Android: 5.0 (API 21).
- Compile SDK / Target SDK: 34.
- Номер версии: **1.8.9** (`versionCode 24`).

## Важно
- Защита WebView Safe Browsing доступна начиная с Android 8.0 (API 26); на более старых версиях этот компонент недоступен.
- Список недавно закрытых вкладок хранится локально. Приватные вкладки в него не попадают.
- Для установки обновления поверх предыдущей версии требуется тот же ключ подписи. Файл `herbrowser.jks` и пароли в ZIP не включены; GitHub Actions ожидает соответствующие Secrets.
- APK не приложен: его нужно собрать через GitHub Actions после настройки Secrets подписи.

## Сборка
- Android Gradle Plugin: 8.2.2
- Gradle Wrapper: 8.5
- JDK: 17 для запуска Gradle
- Java source/target: 8
- Команда: `gradle assembleRelease`


## Дополнения текущей сборки 1.8.9
- Заставка из предоставленного видео после установки, обновления и очистки кэша.
- Возвращены/сохранены экраны «Добро пожаловать» и «Разрешения».
- Компактная круглая кнопка погоды со значком без температуры и подписи.


## Visual update 1.8.9
- Added a Navigation section to Settings for configuring existing navigation button actions.
- Refreshed the HerBrowser app icon with a festive purple H design.
- Retained the existing parental-control and security screens.
- Version remains 1.8.9 (versionCode 24).


## Visual polish
- Home-screen weather button now displays the text «Погода» instead of a cloud Unicode glyph.
- Its visual treatment is a rounded purple/blue gradient pill.
- Weather-provider click behavior and weather settings remain unchanged.
- Existing press feedback and screen transitions are retained.
- Version remains 1.8.9 / versionCode 24.
