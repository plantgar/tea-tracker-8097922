$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$sdkPath = $env:ANDROID_SDK_ROOT
if (-not $sdkPath) {
    $sdkPath = $env:ANDROID_HOME
}
if (-not $sdkPath -and $env:LOCALAPPDATA) {
    $candidate = Join-Path $env:LOCALAPPDATA "Android\Sdk"
    if (Test-Path $candidate) {
        $sdkPath = $candidate
    }
}
if (-not $sdkPath -or -not (Test-Path $sdkPath)) {
    throw "Android SDK not found. Install Android SDK (API 35) and set ANDROID_SDK_ROOT or ANDROID_HOME."
}

$env:ANDROID_SDK_ROOT = $sdkPath
$env:ANDROID_HOME = $sdkPath
$deliverables = Join-Path $repoRoot "deliverables"
New-Item -ItemType Directory -Force -Path $deliverables | Out-Null
$wrapper = Join-Path $repoRoot "gradlew.bat"
& $wrapper --stop | Out-Null
& $wrapper ":app:assembleDebug" ":app:testDebugUnitTest"
if ($LASTEXITCODE -ne 0) {
    throw "Gradle build or unit tests failed with exit code $LASTEXITCODE."
}

$apkSource = Join-Path $repoRoot "app\build\outputs\apk\debug\app-debug.apk"
Copy-Item $apkSource (Join-Path $deliverables "8097922_0922_Дневник.apk") -Force

& (Join-Path $PSScriptRoot "create-report-pdfs.ps1")

$codeZip = Join-Path $deliverables "8097922_0922_Дневник_Code.zip"
if (Test-Path $codeZip) {
    Remove-Item $codeZip -Force
}
$codeFiles = @(
    (Join-Path $repoRoot "app\src"),
    (Join-Path $repoRoot "app\build.gradle.kts"),
    (Join-Path $repoRoot "app\proguard-rules.pro"),
    (Join-Path $repoRoot "docs"),
    (Join-Path $repoRoot "gradle"),
    (Join-Path $repoRoot "scripts"),
    (Join-Path $repoRoot "settings.gradle.kts"),
    (Join-Path $repoRoot "build.gradle.kts"),
    (Join-Path $repoRoot "gradle.properties"),
    (Join-Path $repoRoot "gradlew"),
    (Join-Path $repoRoot "gradlew.bat"),
    (Join-Path $repoRoot ".gitignore"),
    (Join-Path $repoRoot "README.md")
)
Compress-Archive -Path $codeFiles -DestinationPath $codeZip -CompressionLevel Optimal

$screenshots = Join-Path $repoRoot "screenshots"
if (Test-Path $screenshots) {
    $screenshotZip = Join-Path $deliverables "8097922_0922_Дневник_Screenshots.zip"
    if (Test-Path $screenshotZip) {
        Remove-Item $screenshotZip -Force
    }
    Compress-Archive -Path (Join-Path $screenshots "*") -DestinationPath $screenshotZip -CompressionLevel Optimal
}

Write-Output "APK and source archive created in $deliverables."
if (-not (Test-Path $screenshots)) {
    Write-Output "Screenshots archive skipped: capture screenshots on a running device or emulator into $screenshots first."
}
Write-Output "Architecture and testing PDFs use a standard A4 layout; the assignment PDF with exact report rules was not available."
