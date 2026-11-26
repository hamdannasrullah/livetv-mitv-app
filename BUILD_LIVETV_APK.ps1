# ============================================================
# BUILD_LIVETV_APK.ps1
# Script otomatis untuk setup Android SDK, build APK, 
# dan install ke MiTV via ADB
# ============================================================
# CARA PAKAI:
#   Klik kanan file ini → "Run with PowerShell"
#   ATAU buka PowerShell dan jalankan:
#   Set-ExecutionPolicy -Scope Process Bypass; .\BUILD_LIVETV_APK.ps1
# ============================================================

$ErrorActionPreference = "Stop"
$ProjectDir = "C:\Users\hamdan.nasrullah\.gemini\antigravity\scratch\LiveTVApp"
$SdkDir = "$env:LOCALAPPDATA\Android\Sdk"
$JdkDir = "C:\Program Files\Java\jdk-17"

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "   Live TV APK Builder for MiTV" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan

# ---- STEP 1: Check / Install Java 17 ----
Write-Host "`n[1/5] Memeriksa Java..." -ForegroundColor Yellow
$javaOK = $false
try {
    $v = & java -version 2>&1
    if ($v -match "17|21|11") { $javaOK = $true; Write-Host "   Java OK: $v" -ForegroundColor Green }
} catch {}

if (-not $javaOK) {
    Write-Host "   Java tidak ditemukan. Mengunduh JDK 17 via winget..." -ForegroundColor Yellow
    try {
        winget install --id Microsoft.OpenJDK.17 --silent --accept-package-agreements --accept-source-agreements
        $env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-17.0.0.35-hotspot"
        $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
        Write-Host "   Java berhasil diinstall" -ForegroundColor Green
    } catch {
        Write-Host "   Gagal install Java via winget. Coba manual: https://adoptium.net/temurin/releases/" -ForegroundColor Red
        Write-Host "   Download JDK 17 dan install, lalu jalankan script ini lagi." -ForegroundColor Red
        pause; exit 1
    }
}

# ---- STEP 2: Check / Install Android SDK ----
Write-Host "`n[2/5] Memeriksa Android SDK..." -ForegroundColor Yellow
$sdkOK = Test-Path "$SdkDir\platform-tools\adb.exe"

if (-not $sdkOK) {
    Write-Host "   Android SDK tidak ditemukan. Mengunduh Command Line Tools..." -ForegroundColor Yellow
    
    $cmdlineToolsUrl = "https://dl.google.com/android/repository/commandlinetools-win-10406996_latest.zip"
    $cmdlineZip = "$env:TEMP\cmdline-tools.zip"
    $sdkExtract = "$env:TEMP\android-sdk-setup"
    
    Write-Host "   Mengunduh SDK tools (~100MB)..." -ForegroundColor Yellow
    Invoke-WebRequest -Uri $cmdlineToolsUrl -OutFile $cmdlineZip -UseBasicParsing
    
    Write-Host "   Mengekstrak..." -ForegroundColor Yellow
    Expand-Archive -Path $cmdlineZip -DestinationPath $sdkExtract -Force
    
    New-Item -ItemType Directory -Force -Path "$SdkDir\cmdline-tools\latest" | Out-Null
    Copy-Item "$sdkExtract\cmdline-tools\*" "$SdkDir\cmdline-tools\latest" -Recurse -Force
    
    $sdkmanager = "$SdkDir\cmdline-tools\latest\bin\sdkmanager.bat"
    
    Write-Host "   Menerima lisensi SDK..." -ForegroundColor Yellow
    "y`ny`ny`ny`ny`ny`ny`n" | & $sdkmanager --sdk_root="$SdkDir" --licenses 2>&1 | Out-Null
    
    Write-Host "   Menginstall Build Tools dan Platform..." -ForegroundColor Yellow
    & $sdkmanager --sdk_root="$SdkDir" "platform-tools" "platforms;android-34" "build-tools;34.0.0" 2>&1 | Out-Null
    
    Write-Host "   Android SDK berhasil diinstall" -ForegroundColor Green
}

# Update local.properties
"sdk.dir=$($SdkDir -replace '\\','\\\\')" | Set-Content "$ProjectDir\local.properties"
Write-Host "   local.properties diperbarui" -ForegroundColor Green

# ---- STEP 3: Download Gradle Wrapper ----
Write-Host "`n[3/5] Menyiapkan Gradle..." -ForegroundColor Yellow
$gradleWrapperJar = "$ProjectDir\gradle\wrapper\gradle-wrapper.jar"
if (-not (Test-Path $gradleWrapperJar)) {
    $wrapperUrl = "https://raw.githubusercontent.com/gradle/gradle/v8.0.0/gradle/wrapper/gradle-wrapper.jar"
    try {
        Invoke-WebRequest -Uri $wrapperUrl -OutFile $gradleWrapperJar -UseBasicParsing
        Write-Host "   gradle-wrapper.jar diunduh" -ForegroundColor Green
    } catch {
        # Try alternative: install Gradle manually
        Write-Host "   Mengunduh Gradle 8.0..." -ForegroundColor Yellow
        $gradleZipUrl = "https://services.gradle.org/distributions/gradle-8.0-bin.zip"
        $gradleZip = "$env:TEMP\gradle-8.0-bin.zip"
        Invoke-WebRequest -Uri $gradleZipUrl -OutFile $gradleZip -UseBasicParsing
        Expand-Archive -Path $gradleZip -DestinationPath "C:\Gradle" -Force
        $env:PATH = "C:\Gradle\gradle-8.0\bin;$env:PATH"
        Write-Host "   Gradle 8.0 diinstall" -ForegroundColor Green
    }
}

# Create gradlew.bat
$gradlewBat = "$ProjectDir\gradlew.bat"
if (-not (Test-Path $gradlewBat)) {
@'
@rem Gradle wrapper script for Windows
@if "%DEBUG%"=="" @echo off
@rem Set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" setlocal

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.

set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

set DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"

if defined JAVA_HOME goto findJavaFromJavaHome

set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
if "%ERRORLEVEL%"=="0" goto execute

echo.
echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
exit /b 1

:findJavaFromJavaHome
set JAVA_HOME=%JAVA_HOME:"=%
set JAVA_EXE=%JAVA_HOME%/bin/java.exe

if exist "%JAVA_EXE%" goto execute

echo.
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
exit /b 1

:execute
set CLASSPATH=%APP_HOME%\gradle\wrapper\gradle-wrapper.jar

%JAVA_EXE% %DEFAULT_JVM_OPTS% %JAVA_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=%APP_BASE_NAME%" -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*

:end
if "%ERRORLEVEL%"=="0" goto mainEnd
exit 1
:mainEnd
if "%OS%"=="Windows_NT" endlocal
'@ | Set-Content $gradlewBat
}

# ---- STEP 4: Build APK ----
Write-Host "`n[4/5] Membangun APK Debug..." -ForegroundColor Yellow
Write-Host "   Proses ini memerlukan 5-15 menit (download dependencies pertama kali)" -ForegroundColor Gray

$env:ANDROID_HOME = $SdkDir
$env:ANDROID_SDK_ROOT = $SdkDir

Push-Location $ProjectDir
try {
    if (Test-Path $gradleWrapperJar) {
        # Use gradlew
        $result = & cmd /c "gradlew.bat assembleDebug 2>&1"
    } else {
        # Use system gradle
        $result = & gradle assembleDebug 2>&1
    }
    
    if ($LASTEXITCODE -eq 0) {
        $apkPath = "$ProjectDir\app\build\outputs\apk\debug\app-debug.apk"
        if (Test-Path $apkPath) {
            Write-Host "   APK BERHASIL DIBUAT!" -ForegroundColor Green
            Write-Host "   Lokasi: $apkPath" -ForegroundColor Cyan
        }
    } else {
        Write-Host "   Build gagal. Output:" -ForegroundColor Red
        Write-Host $result
        Pop-Location
        pause; exit 1
    }
} catch {
    Write-Host "   Error: $_" -ForegroundColor Red
    Pop-Location
    pause; exit 1
}
Pop-Location

# ---- STEP 5: Install ke MiTV via ADB ----
Write-Host "`n[5/5] Install ke MiTV..." -ForegroundColor Yellow
$adb = "$SdkDir\platform-tools\adb.exe"
$apkPath = "$ProjectDir\app\build\outputs\apk\debug\app-debug.apk"

Write-Host "   Mencari IP MiTV di jaringan lokal..." -ForegroundColor Yellow
Write-Host ""
Write-Host "   LANGKAH MANUAL YANG DIPERLUKAN:" -ForegroundColor Cyan
Write-Host "   1. Di MiTV: Pengaturan → Info perangkat → Status jaringan" -ForegroundColor White
Write-Host "      Catat IP Address MiTV (contoh: 192.168.1.100)" -ForegroundColor Gray
Write-Host "   2. Di MiTV: Pengaturan → Preferensi perangkat → Tentang → Android TV OS" -ForegroundColor White
Write-Host "      Aktifkan 'Developer Options' (tekan Build Number 7 kali)" -ForegroundColor Gray
Write-Host "   3. Di MiTV: Developer Options → ADB Debugging = ON" -ForegroundColor White
Write-Host "      Network debugging = ON" -ForegroundColor Gray
Write-Host ""

$miTvIP = Read-Host "   Masukkan IP Address MiTV"

if ($miTvIP -match '^\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}$') {
    Write-Host "   Menghubungkan ke MiTV $miTvIP`:5555..." -ForegroundColor Yellow
    & $adb connect "${miTvIP}:5555"
    
    Start-Sleep -Seconds 2
    
    Write-Host "   Menginstall APK..." -ForegroundColor Yellow
    & $adb -s "${miTvIP}:5555" install -r $apkPath
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "============================================" -ForegroundColor Green
        Write-Host "   INSTALASI BERHASIL!" -ForegroundColor Green
        Write-Host "   Aplikasi 'Live TV' sudah ada di MiTV!" -ForegroundColor Green
        Write-Host "============================================" -ForegroundColor Green
        Write-Host ""
        Write-Host "   Buka aplikasi dari menu utama MiTV" -ForegroundColor Cyan
    } else {
        Write-Host "   Gagal install. Pastikan ADB debugging aktif di MiTV" -ForegroundColor Red
    }
} else {
    Write-Host "   IP tidak valid. Install manual:" -ForegroundColor Yellow
    Write-Host "   adb connect <IP_MITV>:5555" -ForegroundColor Cyan
    Write-Host "   adb install -r $apkPath" -ForegroundColor Cyan
}

Write-Host ""
pause
