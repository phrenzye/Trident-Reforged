@echo off
setlocal
cd /d "%~dp0"

echo ==========================================
echo   Trident Reforged - build helper
echo ==========================================
echo.

where java >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Java was not found in PATH.
  echo Install or configure Java 25, then try again.
  pause
  exit /b 1
)

for /f "tokens=*" %%J in ('java -version 2^>^&1 ^| findstr /i "version"') do echo %%J
echo.

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build.ps1"
set BUILD_EXIT=%ERRORLEVEL%

echo.
if not "%BUILD_EXIT%"=="0" (
  echo [FAILED] Build did not complete. Copy the error text and send it to ChatGPT.
) else (
  echo [SUCCESS] Check the build\libs folder for the mod JAR.
)
echo.
pause
exit /b %BUILD_EXIT%
