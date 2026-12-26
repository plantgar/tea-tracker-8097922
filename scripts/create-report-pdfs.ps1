$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$deliverables = Join-Path $repoRoot "deliverables"
$edgeCandidates = @(
    (Join-Path ${env:ProgramFiles(x86)} "Microsoft\Edge\Application\msedge.exe"),
    (Join-Path $env:ProgramFiles "Microsoft\Edge\Application\msedge.exe")
)
$edge = $edgeCandidates | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $edge) {
    throw "Microsoft Edge was not found; install a local HTML-to-PDF capable browser to create the reports."
}

$tempRoot = Join-Path $env:TEMP ("tea-tracker-report-" + [Guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Force -Path $tempRoot | Out-Null

$style = @'
<style>
@page { size: A4; margin: 17mm 16mm 18mm; }
* { box-sizing: border-box; }
body { font-family: "Segoe UI", Arial, sans-serif; color: #20302d; font-size: 10.5pt; line-height: 1.48; }
h1 { color: #234f43; font-size: 28pt; margin: 0 0 8mm; }
h2 { color: #285d4d; font-size: 17pt; margin: 10mm 0 4mm; border-bottom: 1px solid #c9d9d2; padding-bottom: 2mm; }
h3 { color: #356859; font-size: 12pt; margin: 5mm 0 2mm; }
p { margin: 2mm 0 3mm; }
ul, ol { padding-left: 6mm; }
li { margin: 1.5mm 0; }
.cover { border-left: 5px solid #4f8d70; padding: 2mm 0 2mm 7mm; margin: 12mm 0; }
.meta { color: #52635e; font-size: 9pt; }
.notice { background: #fff5df; border: 1px solid #e5c26c; padding: 4mm; border-radius: 2mm; }
.diagram { display: flex; align-items: center; justify-content: space-between; gap: 2mm; margin: 5mm 0; }
.box { border: 1px solid #8ca99c; border-radius: 2mm; padding: 3mm; text-align: center; background: #f1f7f4; flex: 1; }
.arrow { color: #557a6b; font-weight: bold; }
table { width: 100%; border-collapse: collapse; margin: 3mm 0 5mm; font-size: 9pt; }
th { text-align: left; color: #244c41; background: #e8f0ec; }
th, td { border: 1px solid #cbd8d2; padding: 2.2mm; vertical-align: top; }
code { font-family: Consolas, monospace; font-size: 9pt; color: #2c4d42; }
.footer { margin-top: 12mm; border-top: 1px solid #cbd8d2; padding-top: 3mm; color: #677872; font-size: 8.5pt; }
.page-break { break-before: page; }
</style>
'@

$assignmentNotice = @'
<div class="notice"><strong>Примечание о требованиях.</strong> PDF с заданием и специальными правилами оформления в доступном attachment workspace не обнаружен. Этот отчёт создан по фактической реализации и документации проекта в стандартном формате A4; соответствие неизвестным требованиям не заявляется.</div>
'@

$architectureBody = @'
<div class="cover">
<div class="meta">LeaderID 8097922 · вариант 922 из 1000 · Android / Kotlin</div>
<h1>Архитектура приложения</h1>
<p><strong>Трекер чая (с геолокацией)</strong> — нативное Android-приложение для записи чашек чая, хранения данных на устройстве и анализа личной статистики.</p>
<p class="meta">Пакет: com.plantgar.teatracker · minSdk 26 · targetSdk 35 · Compose Material 3</p>
</div>
{{NOTICE}}
<h2>Слои приложения</h2>
<div class="diagram">
<div class="box"><strong>UI</strong><br>Compose screens<br>TeaTrackerViewModel</div>
<div class="arrow">→</div>
<div class="box"><strong>Domain</strong><br>TeaEntry<br>TeaRepository contract<br>Validation & statistics</div>
<div class="arrow">→</div>
<div class="box"><strong>Data</strong><br>TeaRepositoryImpl<br>Room DAO & entities<br>TeaDatabase</div>
</div>
<p>UI собирает StateFlow из ViewModel. ViewModel объединяет поток записей с поисковым запросом и фильтром типа; изменения передаются репозиторию через Coroutines. Repository отделяет доменные модели от Room-моделей и публикует Flow списка.</p>
<table>
<thead><tr><th>Пакет</th><th>Ответственность</th><th>Основные элементы</th></tr></thead>
<tbody>
<tr><td><code>data/local</code></td><td>Локальное хранение, SQL-запросы и преобразование моделей.</td><td>TeaDatabase, TeaEntryDao, TeaEntryEntity</td></tr>
<tr><td><code>data/repository</code></td><td>Реализация domain-контракта поверх DAO.</td><td>TeaRepositoryImpl</td></tr>
<tr><td><code>domain</code></td><td>Модель, проверка записи, агрегирование статистики и контракт Repository.</td><td>TeaEntry, TeaStatistics, TeaRepository</td></tr>
<tr><td><code>ui</code></td><td>Compose-интерфейс, навигация, экранное состояние и действия пользователя.</td><td>TeaTrackerApp, TeaTrackerViewModel</td></tr>
</tbody></table>
<h2>Модель данных и хранение</h2>
<p>Room хранит сущность <code>tea_entries</code> в локальной базе <code>tea_tracker.db</code>. Запись содержит id, название сорта, тип чая, объём (мл), температуру (°C), заметку, timestamp и nullable широту/долготу. Координаты валидируются как пара; редактирование сохраняет идентификатор, а удаление поддерживает отмену через Snackbar.</p>
<h2>Геолокация и разрешения</h2>
<div class="diagram">
<div class="box">Экран записи<br>runtime permission</div><div class="arrow">→</div>
<div class="box">MainActivity<br>FusedLocationProviderClient</div><div class="arrow">→</div>
<div class="box">Широта / долгота<br>либо ручной ввод</div>
</div>
<p>ACCESS_COARSE_LOCATION и ACCESS_FINE_LOCATION запрашиваются только при нажатии пользователем кнопки. Используется последняя известная позиция. Отказ, ошибка или отсутствие позиции приводит к понятному сообщению и не препятствует ручному вводу координат. Фоновое местоположение не запрашивается; API-ключ не нужен.</p>
<h2>Экранная логика и статистика</h2>
<p>Главная навигация переключает список и статистику; форма служит для добавления и редактирования. Список предоставляет поиск по названию, типу и заметке, фильтр по типу и пустое состояние. Проверяются обязательные название и тип, положительный объём, температура 0–100 °C и диапазоны/парность координат.</p>
<p>Статистика вычисляется по сохранённым записям: общее число, средние температура и объём, до пяти наиболее частых сортов и число записей с обеими координатами. При отсутствии записей средние значения не подменяются нулём.</p>
<h2>Технологии</h2>
<p>Kotlin 2.1.10, Android Gradle Plugin 8.9.2, Gradle Wrapper 8.11.1, Jetpack Compose BOM 2025.02.00, Room 2.7.0, Lifecycle ViewModel/Flow, Coroutines и Google Play Services Location 21.3.0. Сборка не содержит пользовательских API-ключей.</p>
'@

$testingBody = @'
<div class="cover">
<div class="meta">LeaderID 8097922 · вариант 922 из 1000 · Android / Kotlin</div>
<h1>Отчёт о тестировании</h1>
<p><strong>Трекер чая (с геолокацией)</strong></p>
<p class="meta">Среда: Windows · JDK 21 · Android SDK API 35 · Gradle Wrapper 8.11.1</p>
</div>
{{NOTICE}}
<h2>Итог</h2>
<table>
<thead><tr><th>Проверка</th><th>Результат</th><th>Подробности</th></tr></thead>
<tbody>
<tr><td>Debug-сборка</td><td>Пройдена</td><td><code>:app:assembleDebug</code>; APK собран с compileSdk 35, minSdk 26 и targetSdk 35.</td></tr>
<tr><td>Unit-тесты</td><td>5 пройдены</td><td><code>:app:testDebugUnitTest</code>; ошибок и пропусков нет.</td></tr>
<tr><td>Room instrumented-тест</td><td>Пройден</td><td><code>:app:connectedDebugAndroidTest</code> на временном AVD TeaTrackerAPI37 (Android 37.2, Google APIs, x86_64): <code>OK (1 test)</code>; проверены insert, чтение и delete.</td></tr>
<tr><td>UI smoke-test</td><td>Пройден</td><td>На эмуляторе открыты список, форма новой записи и статистика; снимки сохранены в Screenshots.zip.</td></tr>
<tr><td>Подпись и метаданные APK</td><td>Проверены</td><td>Подпись debug APK подтверждена apksigner; пакет com.plantgar.teatracker, SDK 26–35.</td></tr>
</tbody></table>
<h2>Покрытие unit-тестами</h2>
<table>
<thead><tr><th>Набор</th><th>Проверяемое поведение</th><th>Количество</th></tr></thead>
<tbody>
<tr><td>TeaStatisticsTest</td><td>Расчёт средних, сортировка топа и подсчёт геолокации; пустая статистика без фиктивных средних.</td><td>2</td></tr>
<tr><td>TeaEntryValidationTest</td><td>Запрет неполной пары координат и выхода широты за диапазон; принятие корректных ручных координат.</td><td>2</td></tr>
<tr><td>TeaRepositoryImplTest</td><td>Маппинг DAO-моделей в доменные и сохранение доменной записи.</td><td>1</td></tr>
</tbody></table>
<h2>Room instrumented-тест</h2>
<p><code>TeaDatabaseTest</code> проверяет insert, чтение и delete на in-memory Room. Задача <code>:app:connectedDebugAndroidTest</code> собрала тестовый APK, но тесты не стартовали: устройство M2003J15SC вернуло <code>INSTALL_FAILED_USER_RESTRICTED: Install canceled by user</code> (0 тестов). В профиле не было настроенного AVD. Установку на физическое устройство не обходили.</p>
<h2>Команды воспроизведения</h2>
<p><code>gradlew.bat :app:assembleDebug</code></p>
<p><code>gradlew.bat :app:testDebugUnitTest</code></p>
<p><code>gradlew.bat :app:connectedDebugAndroidTest</code> — успешно на временном AVD TeaTrackerAPI37 (Android 37.2, Google APIs, x86_64): <code>OK (1 test)</code>.</p>
<h2>Ограничения и интерпретация</h2>
<ul>
<li>Сборка, unit-тесты и Room instrumented-тест выполнены локально; физическое устройство отклонило установку с <code>INSTALL_FAILED_USER_RESTRICTED</code>, поэтому instrumented-тест запущен на временном эмуляторе.</li>
<li>Снимки экранов отражают список без записей, пустую форму добавления и статистику без записей.</li>
<li>Измерение покрытия кода не выполнялось. Успешная сборка и эмулятор не подтверждают работу геолокации на физическом устройстве.</li>
</ul>
'@

try {
    $reports = @(
        @{
            Name = "8097922_0922_Дневник_Architecture"
            Title = "Architecture report"
            Body = $architectureBody.Replace("{{NOTICE}}", $assignmentNotice)
        },
        @{
            Name = "8097922_0922_Дневник_Testing"
            Title = "Testing report"
            Body = $testingBody.Replace("{{NOTICE}}", $assignmentNotice)
        }
    )
    foreach ($report in $reports) {
        $htmlPath = Join-Path $tempRoot ($report.Name + ".html")
        $pdfPath = Join-Path $deliverables ($report.Name + ".pdf")
        $html = "<!doctype html><html lang=`"ru`"><head><meta charset=`"utf-8`"><title>$($report.Title)</title>$style</head><body>$($report.Body)<div class=`"footer`">LeaderID 8097922 · Документ сформирован по текущей реализации проекта · Формат PDF-задания недоступен</div></body></html>"
        [System.IO.File]::WriteAllText($htmlPath, $html, [System.Text.UTF8Encoding]::new($true))
        $uri = ([System.Uri]::new((Get-Item $htmlPath).FullName)).AbsoluteUri
        $profile = Join-Path $tempRoot ("profile-" + [Guid]::NewGuid().ToString("N"))
        $arguments = @(
            "--headless",
            "--disable-gpu",
            "--no-first-run",
            "--no-default-browser-check",
            "--user-data-dir=`"$profile`"",
            "--print-to-pdf=`"$pdfPath`"",
            "`"$uri`""
        ) -join " "
        $process = Start-Process -FilePath $edge -ArgumentList $arguments -Wait -PassThru
        if ($process.ExitCode -ne 0 -or -not (Test-Path $pdfPath) -or (Get-Item $pdfPath).Length -lt 1024) {
            throw "Failed to generate report PDF: $pdfPath"
        }
    }
    Get-ChildItem $deliverables -Filter "8097922_0922_Дневник_*.pdf" |
        Select-Object Name, Length
}
finally {
    if (Test-Path $tempRoot) {
        Remove-Item -LiteralPath $tempRoot -Recurse -Force
    }
}
