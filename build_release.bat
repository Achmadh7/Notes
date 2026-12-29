@echo off
setlocal
pushd "%~dp0"

echo ==========================================
echo   Notedpad - Build Release
echo ==========================================
echo.

if not exist "%JAVA_HOME%\bin\java.exe" (
    if exist "%LOCALAPPDATA%\Java\jdk-21\bin\java.exe" (
        set "JAVA_HOME=%LOCALAPPDATA%\Java\jdk-21"
    ) else if exist "C:\Program Files\Android\Android Studio\jbr\bin\java.exe" (
        set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
    )
)
if not exist "%ANDROID_HOME%\platform-tools" (
    if exist "%LOCALAPPDATA%\Android\Sdk" (
        set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
    )
)

if exist "%~dp0keystore.properties" (
    echo Signing : release key from keystore.properties
) else (
    echo [WARNING] keystore.properties not found. Release will be signed with the DEBUG key.
)
echo.

if /I "%~1"=="apk" (
    echo Building release APK only...
    set "TASKS=:app:assembleRelease"
) else if /I "%~1"=="aab" (
    echo Building release AAB only...
    set "TASKS=:app:bundleRelease"
) else (
    echo Running clean + unit tests + release APK + release AAB...
    set "TASKS=clean :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease"
)

call "%~dp0gradlew.bat" %TASKS% --console=plain --no-daemon
set "EXIT_CODE=%ERRORLEVEL%"
echo.

if not "%EXIT_CODE%"=="0" (
    echo [FAILED] Build failed with exit code %EXIT_CODE%.
    goto :end
)

if not exist "%~dp0release" mkdir "%~dp0release"
set "APK_ARM64=%~dp0app\build\outputs\apk\release\app-arm64-v8a-release.apk"
set "APK_ARMV7=%~dp0app\build\outputs\apk\release\app-armeabi-v7a-release.apk"
set "APK=%~dp0app\build\outputs\apk\release\app-release.apk"
set "AAB=%~dp0app\build\outputs\bundle\release\app-release.aab"
if /I not "%~1"=="aab" (
    if exist "%APK_ARM64%" copy /Y "%APK_ARM64%" "%~dp0release\Notedpad-arm64-v8a-release.apk" >nul
    if exist "%APK_ARMV7%" copy /Y "%APK_ARMV7%" "%~dp0release\Notedpad-armeabi-v7a-release.apk" >nul
    if exist "%APK%" copy /Y "%APK%" "%~dp0release\Notedpad-release.apk" >nul
)
if /I not "%~1"=="apk" if exist "%AAB%" copy /Y "%AAB%" "%~dp0release\Notedpad-release.aab" >nul

echo [SUCCESS] Release output in:
echo   "%~dp0release"
dir /B "%~dp0release"

:end
popd
echo %cmdcmdline% | find /i "%~nx0" >nul
if not errorlevel 1 pause
exit /b %EXIT_CODE%
