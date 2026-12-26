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
- `gradlew.bat :app:connectedDebugAndroidTest` — успешно на временном AVD `TeaTrackerAPI37` (Android 37.2, Google APIs, x86_64): `OK (1 test)`. Room instrumented-тест проверяет insert, чтение и delete.
- UI smoke-test выполнен на том же эмуляторе; в `screenshots/` сохранены реальные снимки списка, редактора и статистики, включённые в Screenshots.zip.
- Предыдущая попытка установки на физическое устройство M2003J15SC завершилась `INSTALL_FAILED_USER_RESTRICTED: Install canceled by user`; установку на физическом устройстве не обходили. Временный эмулятор позволил выполнить тесты и снять экраны.
- PDF задания с правилами отчётов отсутствует в attachment workspace; Architecture.pdf и Testing.pdf подготовлены в стандартном A4-формате и содержат прямое примечание, что неизвестные правила задания проверить невозможно.

`scripts/build-deliverables.ps1` проверяет SDK, собирает APK, запускает unit-тесты, генерирует два PDF через локальный Microsoft Edge и создаёт APK, архив исходного кода и архив снимков из `screenshots/` в `deliverables/`.
