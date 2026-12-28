@echo off
chcp 65001 >nul
cd /d "%~dp0"
if not defined JAVA_HOME (
  echo Установи JDK 8 и задай JAVA_HOME на папку JDK.
  pause
  exit /b 1
)
"%JAVA_HOME%\bin\javac.exe" -version 2>&1 | findstr /C:"1.8." >nul
if errorlevel 1 (
  echo Для сборки требуется JDK 8.
  pause
  exit /b 1
)
call gradlew.bat --no-daemon build
if errorlevel 1 (
  echo Ошибка сборки. Скопируй вывод для диагностики.
) else (
  echo Готово: build\libs\DrinkCraft-1.12.2-0.7.1.jar
)
pause
