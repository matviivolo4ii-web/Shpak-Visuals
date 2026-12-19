@echo off
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle was not found. Install Gradle 8.11.1 and Java 21, then run this file again.
  exit /b 1
)
gradle build
