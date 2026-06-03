@echo off
setlocal

set "ROOT_DIR=%~dp0"
set "JAR_FILE=%ROOT_DIR%ruoyi-admin\target\ruoyi-admin.jar"

if not defined APP_PORT set "APP_PORT=18080"
if not defined SERVER_PUBLIC_IP set "SERVER_PUBLIC_IP=127.0.0.1"
if not defined DB_PORT set "DB_PORT=3306"
if not defined DB_NAME set "DB_NAME=snowlit_dev"
if not defined DB_USERNAME set "DB_USERNAME=root"

where java >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java was not found in PATH.
    echo Install JDK 17+ or add java.exe to PATH, then run this script again.
    pause
    exit /b 1
)

if not exist "%JAR_FILE%" (
    echo [ERROR] Jar file not found:
    echo %JAR_FILE%
    echo Build it first:
    echo mvn -pl ruoyi-admin -am -DskipTests package
    pause
    exit /b 1
)

if not defined DB_PASSWORD (
    echo [ERROR] DB_PASSWORD is not set.
    echo Set DB_PASSWORD in your terminal before running this script.
    pause
    exit /b 1
)

if not defined SNOWLIT_ADMIN_PASSWORD (
    echo [WARN] SNOWLIT_ADMIN_PASSWORD is not set.
    echo [WARN] If admin_user is empty, the first admin account will not be seeded.
)

echo Starting Snowlit Admin...
echo URL: http://localhost:%APP_PORT%/admin/login
echo Database: %DB_USERNAME%@%SERVER_PUBLIC_IP%:%DB_PORT%/%DB_NAME%
echo Press Ctrl+C to stop.
echo.

java ^
  -Dfile.encoding=UTF-8 ^
  -Duser.timezone=Asia/Shanghai ^
  -Xms512m ^
  -Xmx1024m ^
  -jar "%JAR_FILE%" ^
  --server.port=%APP_PORT%

set "EXIT_CODE=%ERRORLEVEL%"
echo.
echo Snowlit Admin stopped with exit code %EXIT_CODE%.
pause
exit /b %EXIT_CODE%
