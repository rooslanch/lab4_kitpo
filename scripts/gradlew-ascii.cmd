@echo off
rem ============================================================
rem  Запуск Gradle-задач lab4_kitpo из ASCII-путей.
rem
rem  Причина: тестовый воркер Gradle не стартует, если в его
rem  classpath есть не-ASCII путь (кириллица в пути проекта и в
rem  GRADLE_USER_HOME). Лечится ASCII-путями:
rem     C:\lab4_ascii  — РЕАЛЬНЫЙ каталог (копия рабочей копии, НЕ junction:
rem                     IDEA канонизирует junction обратно в кириллицу,
rem                     тесты из UI перестают запускаться, gutter'ы пропадают)
rem     C:\gradle-home -> C:\Users\Руслан\.gradle   (junction)
rem  Создать junction (один раз, PowerShell):
rem     New-Item -ItemType Junction -Path C:\gradle-home -Target C:\Users\Руслан\.gradle
rem
rem  Использование:  scripts\gradlew-ascii.cmd test
rem                  scripts\gradlew-ascii.cmd perfTest
rem ============================================================
setlocal
set GRADLE_USER_HOME=C:\gradle-home
cd /d C:\lab4_ascii || exit /b 1
call C:\lab4_ascii\gradlew.bat %*
endlocal
