# Сборка и тестирование

## Команды

Проверенная среда: JDK 21, Android SDK с API 35, Gradle Wrapper 8.11.1. Для работы с API 26 требуется Android 8.0 или новее.

```text
gradlew.bat :app:assembleDebug
gradlew.bat :app:testDebugUnitTest
gradlew.bat :app:connectedDebugAndroidTest
```

Unit-тесты проверяют расчёт агрегированной статистики, пустое состояние и преобразование/сохранение через Repository. `TeaDatabaseTest` — instrumented-тест Room insert/delete на устройстве или эмуляторе.
Gradle Wrapper JAR и скрипты включены в репозиторий; на первом запуске wrapper скачивает закреплённый дистрибутив Gradle 8.11.1.

## Результат проверки

- `gradlew.bat :app:assembleDebug` — успешно; APK проверен `apksigner`, пакет `com.plantgar.teatracker`, `minSdk 26`, `targetSdk 35`.
- `gradlew.bat :app:testDebugUnitTest` — успешно.
- `gradlew.bat :app:connectedDebugAndroidTest` — сборка instrumented APK прошла, но тесты не стартовали: устройство M2003J15SC отклонило установку с `INSTALL_FAILED_USER_RESTRICTED: Install canceled by user` (0 тестов). Настроенного Android Virtual Device нет. Тест Room insert/delete оставлен в `app/src/androidTest`.
- Архив снимков не сформирован, поскольку приложение нельзя было установить на доступное устройство. PDF задания с правилами отчётов отсутствует в attachment workspace; архитектурный и тестовый PDF не генерировались, чтобы не предполагать неизвестный формат.

`scripts/build-deliverables.ps1` проверяет SDK, собирает APK и запускает unit-тесты, после чего создаёт APK и архив исходного кода в `deliverables/`. Для снимков добавьте файлы в каталог `screenshots/` и запустите скрипт повторно после разрешённой установки приложения.
