@echo off
setlocal
pushd "%~dp0"

echo ==========================================
echo   Notedpad - Build Debug APK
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

if /I "%~1"=="test" (
    echo Running unit tests + debug APK build...
    call "%~dp0gradlew.bat" :app:testDebugUnitTest :app:assembleDebug --console=plain --no-daemon
) else if /I "%~1"=="release" (
    echo Building non-debuggable AOT release APK ^(fast performance^)...
    call "%~dp0gradlew.bat" :app:assembleRelease --console=plain --no-daemon
) else (
    echo Building debug APK...
    call "%~dp0gradlew.bat" :app:assembleDebug --console=plain --no-daemon
)

set "EXIT_CODE=%ERRORLEVEL%"
echo.
if "%EXIT_CODE%"=="0" (
    if /I "%~1"=="release" (
        echo [SUCCESS] Release APKs ready in:
        echo   "%~dp0app\build\outputs\apk\release"
        dir /B "%~dp0app\build\outputs\apk\release\*.apk"
    ) else if exist "%~dp0app\build\outputs\apk\debug\*.apk" (
        echo [SUCCESS] Debug APKs ready in:
        echo   "%~dp0app\build\outputs\apk\debug"
        dir /B "%~dp0app\build\outputs\apk\debug\*.apk"
    ) else (
        echo [SUCCESS] Build completed.
    )
) else (
    echo [FAILED] Build failed with exit code %EXIT_CODE%.
)

popd
echo %cmdcmdline% | find /i "%~nx0" >nul
if not errorlevel 1 pause
exit /b %EXIT_CODE%
