@echo off
REM ============================================================
REM  Genera el instalador de Miku Deluxe (MikuDeluxe-Setup-1.0.1.exe)
REM  Requisitos: Maven en el PATH, JDK 21 (con jpackage) e Inno Setup 6.
REM  Ejecutar desde la raiz del proyecto o haciendo doble clic.
REM ============================================================
setlocal
cd /d "%~dp0\.."

echo [1/4] Compilando el proyecto y copiando dependencias...
call mvn -q clean package dependency:copy-dependencies -DoutputDirectory=target\libs -DincludeScope=runtime
if errorlevel 1 goto error

echo [2/4] Preparando las carpetas de la aplicacion...
if exist target\pkg rmdir /s /q target\pkg
mkdir target\pkg\app
mkdir target\pkg\javafx
copy /y target\miku-deluxe-store-1.0.1.jar target\pkg\app\ >nul
copy /y target\libs\sqlite-jdbc-*.jar target\pkg\app\ >nul
copy /y target\libs\javafx-*.jar target\pkg\javafx\ >nul
if errorlevel 1 goto error

echo [3/4] Creando la aplicacion con Java incluido (jpackage)...
if exist target\installer-out rmdir /s /q target\installer-out
jpackage --type app-image --name MikuDeluxe --app-version 1.0.1 --vendor "IGN-R" ^
  --input target\pkg\app --main-jar miku-deluxe-store-1.0.1.jar ^
  --main-class io.miku01.deluxe.Launcher ^
  --module-path target\pkg\javafx --add-modules javafx.controls,javafx.fxml,java.sql ^
  --icon installer\App.ico --dest target\installer-out
if errorlevel 1 goto error

echo [4/4] Creando el instalador con Inno Setup...
set "ISCC=%ProgramFiles(x86)%\Inno Setup 6\ISCC.exe"
if not exist "%ISCC%" set "ISCC=%ProgramFiles%\Inno Setup 6\ISCC.exe"
if not exist "%ISCC%" (
  echo No se encontro Inno Setup 6. Instalalo desde https://jrsoftware.org/isinfo.php
  goto error
)
"%ISCC%" installer\MikuDeluxe.iss
if errorlevel 1 goto error

echo.
echo LISTO: target\setup\MikuDeluxe-Setup-1.0.1.exe
pause
exit /b 0

:error
echo.
echo ERROR: revisa los mensajes de arriba.
pause
exit /b 1
