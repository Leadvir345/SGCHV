@echo off
setlocal
rem =====================================================================
rem  SGCHV - Compila el proyecto y lo ejecuta en Tomcat 11 (sin IntelliJ)
rem
rem  Uso:  ejecutar.cmd                          (usa CATALINA_HOME o C:\apache-tomcat-11.0.24)
rem        ejecutar.cmd "D:\ruta\a\apache-tomcat-11.x"
rem
rem  No modifica tu instalacion de Tomcat: crea una copia de trabajo en target\tomcat
rem =====================================================================
cd /d "%~dp0"

if not "%~1"=="" set "CATALINA_HOME=%~1"
if "%CATALINA_HOME%"=="" set "CATALINA_HOME=C:\apache-tomcat-11.0.24"

if not exist "%CATALINA_HOME%\bin\catalina.bat" (
    echo No encontre Tomcat en "%CATALINA_HOME%".
    echo Indica la ruta asi:  ejecutar.cmd "C:\ruta\a\apache-tomcat-11.x"
    exit /b 1
)

echo [1/3] Compilando con Maven...
call "%~dp0mvnw.cmd" -q clean package -DskipTests
if errorlevel 1 (
    echo La compilacion fallo. Revisa los mensajes de arriba.
    exit /b 1
)

echo [2/3] Preparando una copia de Tomcat solo para este proyecto (target\tomcat)...
set "CATALINA_BASE=%~dp0target\tomcat"
mkdir "%CATALINA_BASE%\logs" "%CATALINA_BASE%\temp" "%CATALINA_BASE%\webapps" "%CATALINA_BASE%\work" 2>nul
xcopy /E /I /Y /Q "%CATALINA_HOME%\conf" "%CATALINA_BASE%\conf" >nul
copy /Y "%~dp0target\sgchv.war" "%CATALINA_BASE%\webapps\sgchv.war" >nul

echo [3/3] Iniciando Tomcat...
echo.
echo     Abre en tu navegador:  http://localhost:8080/sgchv/
echo     Para detenerlo presiona Ctrl+C en esta ventana.
echo.
call "%CATALINA_HOME%\bin\catalina.bat" run
