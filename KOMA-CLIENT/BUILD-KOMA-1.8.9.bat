@echo off
setlocal EnableExtensions EnableDelayedExpansion
title KOMA CLIENT 1.8.9 - Automatic JAR Builder

echo ============================================================
echo   KOMA CLIENT v1.0.0 - Minecraft Forge 1.8.9 Auto-Builder
echo   Forge 11.15.1.2318  ^|  Java 8  ^|  Gradle 4.10.3
echo ============================================================
echo.

:: 1. Locate KOMA-CLIENT project folder (works inside OR above KOMA-CLIENT)
set "BASE_DIR=%~dp0"
if "%BASE_DIR:~-1%"=="\" set "BASE_DIR=%BASE_DIR:~0,-1%"

if exist "%BASE_DIR%\build.gradle" (
    set "PROJECT_DIR=%BASE_DIR%"
) else if exist "%BASE_DIR%\KOMA-CLIENT\build.gradle" (
    set "PROJECT_DIR=%BASE_DIR%\KOMA-CLIENT"
) else (
    echo [ERROR] Could not find build.gradle in this folder or KOMA-CLIENT\ subfolder!
    echo         Place BUILD-KOMA-1.8.9.bat inside your KOMA-CLIENT folder and run again.
    echo.
    pause
    exit /b 1
)

echo [INFO] Project folder: %PROJECT_DIR%
set "TOOLS_DIR=%PROJECT_DIR%\.koma-tools"
if not exist "%TOOLS_DIR%" mkdir "%TOOLS_DIR%"

:: 2. Find or install portable Java 8 (JDK 1.8 required for ForgeGradle 2.1)
set "FOUND_JDK8="

:: Check current JAVA_HOME first (must be a JDK with javac.exe)
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\javac.exe" (
        call :CHECK_JAVA8 "%JAVA_HOME%\bin\java.exe"
        if "!IS_JAVA8!"=="1" set "FOUND_JDK8=%JAVA_HOME%"
    )
)

:: Check PATH java (must have javac.exe in same bin folder)
if not defined FOUND_JDK8 (
    for /f "delims=" %%J in ('where javac 2^>nul') do (
        if not defined FOUND_JDK8 (
            for %%D in ("%%~dpJ..") do (
                call :CHECK_JAVA8 "%%~fD\bin\java.exe"
                if "!IS_JAVA8!"=="1" set "FOUND_JDK8=%%~fD"
            )
        )
    )
)

:: Check portable folder inside project
if not defined FOUND_JDK8 (
    if exist "%TOOLS_DIR%\jdk8" (
        for /d %%D in ("%TOOLS_DIR%\jdk8\*") do (
            if exist "%%D\bin\javac.exe" set "FOUND_JDK8=%%~fD"
        )
        if exist "%TOOLS_DIR%\jdk8\bin\javac.exe" set "FOUND_JDK8=%TOOLS_DIR%\jdk8"
    )
)

:: Check standard Windows JDK 8 install directories
if not defined FOUND_JDK8 (
    for %%R in (
        "C:\Program Files\Eclipse Adoptium\jdk-8*"
        "C:\Program Files\Java\jdk1.8*"
        "C:\Program Files\Zulu\zulu-8*"
        "C:\Program Files\Amazon Corretto\jdk8*"
        "C:\Program Files\AdoptOpenJDK\jdk-8*"
        "%LOCALAPPDATA%\Programs\Eclipse Adoptium\jdk-8*"
        "%USERPROFILE%\.jdks\*8*"
    ) do (
        for /d %%D in (%%R) do (
            if not defined FOUND_JDK8 (
                if exist "%%D\bin\javac.exe" (
                    call :CHECK_JAVA8 "%%D\bin\java.exe"
                    if "!IS_JAVA8!"=="1" set "FOUND_JDK8=%%~fD"
                )
            )
        )
    )
)

:: Download portable Temurin JDK 8 if none found (no admin needed!)
if not defined FOUND_JDK8 (
    echo [INFO] Java 8 JDK not found on system.
    echo [INFO] Downloading portable Amazon Corretto JDK 8 ^(x64^)...
    echo        This only happens once and does NOT modify your system Java.
    echo.
    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
        "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; " ^
        "$zip = '%TOOLS_DIR%\jdk8.zip'; " ^
        "$dest = '%TOOLS_DIR%\jdk8'; " ^
        "if (Test-Path $dest) { Remove-Item $dest -Recurse -Force }; " ^
        "Invoke-WebRequest -Uri 'https://corretto.aws/downloads/latest/amazon-corretto-8-x64-windows-jdk.zip' -OutFile $zip -UseBasicParsing; " ^
        "Expand-Archive -Path $zip -DestinationPath $dest -Force; " ^
        "Remove-Item $zip -Force"
    if errorlevel 1 (
        echo [ERROR] Failed to download portable JDK 8. Check your internet connection.
        echo         Or install manually: winget install Amazon.Corretto.8.JDK
        echo.
        pause
        exit /b 1
    )
    for /d %%D in ("%TOOLS_DIR%\jdk8\*") do (
        if exist "%%D\bin\javac.exe" set "FOUND_JDK8=%%~fD"
    )
)

if not defined FOUND_JDK8 (
    echo [ERROR] Could not locate a valid JDK 8 installation.
    pause
    exit /b 1
)

set "JAVA_HOME=%FOUND_JDK8%"
set "PATH=%JAVA_HOME%\bin;%PATH%"
echo [OK] Using Java 8: %JAVA_HOME%
"%JAVA_HOME%\bin\java.exe" -version
echo.

:: 3. Find or download portable Gradle 4.10.3 (ForgeGradle 2.1 compatible)
set "GRADLE_CMD="
set "GRADLE_DIR=%TOOLS_DIR%\gradle-4.10.3"

if exist "%PROJECT_DIR%\gradlew.bat" (
    if exist "%PROJECT_DIR%\gradle\wrapper\gradle-wrapper.jar" (
        set "GRADLE_CMD=%PROJECT_DIR%\gradlew.bat"
    )
)

if not defined GRADLE_CMD (
    if exist "%GRADLE_DIR%\bin\gradle.bat" (
        set "GRADLE_CMD=%GRADLE_DIR%\bin\gradle.bat"
    )
)

if not defined GRADLE_CMD (
    echo [INFO] Downloading portable Gradle 4.10.3...
    echo        ^(Required for Minecraft 1.8.9 ForgeGradle 2.1^)
    echo.
    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
        "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; " ^
        "$zip = '%TOOLS_DIR%\gradle-4.10.3-bin.zip'; " ^
        "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-4.10.3-bin.zip' -OutFile $zip -UseBasicParsing; " ^
        "Expand-Archive -Path $zip -DestinationPath '%TOOLS_DIR%' -Force; " ^
        "Remove-Item $zip -Force"
    if errorlevel 1 (
        echo [ERROR] Failed to download Gradle 4.10.3. Check your internet connection.
        echo.
        pause
        exit /b 1
    )
    set "GRADLE_CMD=%GRADLE_DIR%\bin\gradle.bat"
)

if not exist "%GRADLE_CMD%" (
    echo [ERROR] Gradle executable not found at: %GRADLE_CMD%
    pause
    exit /b 1
)

echo [OK] Using Gradle: %GRADLE_CMD%
echo.

:: 4. Optional quick check for defunct jcenter() and Forge 1.8.9 coordinate inside build.gradle
findstr /I /C:"jcenter()" "%PROJECT_DIR%\build.gradle" >nul 2>&1
if not errorlevel 1 (
    echo [INFO] Patching legacy jcenter^(^) to mavenCentral^(^) in build.gradle...
    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
        "$p = '%PROJECT_DIR%\build.gradle'; " ^
        "$c = Get-Content $p -Raw; " ^
        "$c = $c -replace 'jcenter\(\)', 'mavenCentral()'; " ^
        "Set-Content -Path $p -Value $c -Encoding UTF8"
)
findstr /C:"1.8.9-11.15.1.2318-1.8.9" "%PROJECT_DIR%\build.gradle" >nul 2>&1
if errorlevel 1 (
    findstr /C:"1.8.9-11.15.1.2318" "%PROJECT_DIR%\build.gradle" >nul 2>&1
    if not errorlevel 1 (
        echo [INFO] Fixing Forge 1.8.9 coordinate to 1.8.9-11.15.1.2318-1.8.9 in build.gradle...
        powershell -NoProfile -ExecutionPolicy Bypass -Command ^
            "$p = '%PROJECT_DIR%\build.gradle'; " ^
            "$c = Get-Content $p -Raw; " ^
            "$c = $c -replace '1\.8\.9-11\.15\.1\.2318(?!-1\.8\.9)', '1.8.9-11.15.1.2318-1.8.9'; " ^
            "Set-Content -Path $p -Value $c -Encoding UTF8"
    )
)

:: 5. Build the Forge 1.8.9 mod JAR
echo ============================================================
echo   Starting Forge 1.8.9 Gradle build...
echo   ^(First run downloads Minecraft 1.8.9 ^& Forge mappings - please wait^)
echo ============================================================
echo.

pushd "%PROJECT_DIR%"
call "%GRADLE_CMD%" clean build --no-daemon --stacktrace
set "BUILD_EXIT=%ERRORLEVEL%"
popd

echo.
if not "%BUILD_EXIT%"=="0" (
    echo ============================================================
    echo [ERROR] Build FAILED with exit code %BUILD_EXIT%.
    echo         Scroll up to inspect the exact Java/Gradle error.
    echo ============================================================
    echo.
    pause
    exit /b %BUILD_EXIT%
)

:: 6. Verify output JAR & display SHA-256 checksum
set "LIBS_DIR=%PROJECT_DIR%\build\libs"
set "FOUND_JAR="
for %%F in ("%LIBS_DIR%\KOMA-CLIENT-*.jar") do (
    echo %%~nxF | findstr /I /C:"sources" /C:"dev" >nul
    if errorlevel 1 set "FOUND_JAR=%%~fF"
)

echo ============================================================
echo   BUILD SUCCEEDED!
echo ============================================================
if defined FOUND_JAR (
    echo   Output JAR: %FOUND_JAR%
    echo.
    echo   SHA-256 Checksum:
    certutil -hashfile "%FOUND_JAR%" SHA256
    echo.
    echo   Next Step:
    echo   Copy the JAR into: %%APPDATA%%\.minecraft\mods
    echo   Launch Minecraft Forge 1.8.9 ^(11.15.1.2318^)
    echo   Press Right Shift in-game to open KOMA ClickGUI!
    echo.
    if exist "%LIBS_DIR%" explorer "%LIBS_DIR%"
) else (
    echo [WARN] Build finished, check output folder: %LIBS_DIR%
    if exist "%LIBS_DIR%" explorer "%LIBS_DIR%"
)

echo ============================================================
pause
exit /b 0

:CHECK_JAVA8
set "IS_JAVA8=0"
for /f "tokens=*" %%V in ('"%~1" -version 2^>^&1') do (
    echo %%V | findstr /C:"1.8." >nul 2>&1
    if not errorlevel 1 set "IS_JAVA8=1"
)
goto :eof
