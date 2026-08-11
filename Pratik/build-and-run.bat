@echo off
setlocal enabledelayedexpansion

set "ROOT=%~dp0"
set "TARGET_DIR=%ROOT%target"

where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven is not installed or not on PATH.
  exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
  echo Java is not installed or not on PATH.
  exit /b 1
)

echo Building project...
call mvn -f "%ROOT%pom.xml" clean package -DskipTests
if errorlevel 1 exit /b 1

set "JAR="
for /f "delims=" %%f in ('dir /b /a-d "%TARGET_DIR%\*.jar" ^| findstr /v /i "original"') do (
  set "JAR=%TARGET_DIR%\%%f"
)

if not defined JAR (
  echo No runnable jar found in %TARGET_DIR%.
  exit /b 1
)

echo Running !JAR! ...
java -jar "!JAR!"
