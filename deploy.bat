@echo off
setlocal EnableExtensions EnableDelayedExpansion
title Deploy QuanLyPhongTro len Tomcat (KN)

rem ============================================================
rem  DEPLOY: build WAR -> copy vao Tomcat -> cho Tomcat nap lai
rem  ----------------------------------------------------------
rem  Cach dung: double-click file nay moi khi sua code.
rem  - Khong can che do live, khong can restart Tomcat thu cong.
rem  - Tomcat tu phat hien WAR moi va deploy lai (khoang 10 giay).
rem ============================================================

set "JAVA_HOME=K:\Apps\jdk-17"
set "MVN=K:\Apps\apache-maven-3.9.16\bin\mvn.cmd"
set "CATALINA_HOME=K:\Apps\apache-tomcat-10.1.62"
set "APP_URL=http://localhost:8080/QuanLyPhongTro/"
set "READY_URL=%APP_URL%login"
set "WAR_SRC=%~dp0target\QuanLyPhongTro.war"
set "WAR_DST=%CATALINA_HOME%\webapps\QuanLyPhongTro.war"

echo ============================================
echo   DEPLOY QUAN LY PHONG TRO (KN)
echo ============================================
echo.

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [LOI] Khong tim thay JDK tai %JAVA_HOME%
    goto dung_loi
)
if not exist "%MVN%" (
    echo [LOI] Khong tim thay Maven tai %MVN%
    goto dung_loi
)
if not exist "%CATALINA_HOME%\bin\startup.bat" (
    echo [LOI] Khong tim thay Tomcat tai %CATALINA_HOME%
    goto dung_loi
)

netstat -ano | findstr /c:":3306" | findstr /c:"LISTENING" >nul
if errorlevel 1 (
    echo [CANH BAO] MySQL chua chay - cac trang can du lieu se loi.
    echo             Chay khoi-dong.bat de bat MySQL truoc khi dung web.
    echo.
)

rem ---------- 1. Build WAR ----------
echo [1/3] Build WAR - mvn clean package ...
call "%MVN%" -q clean package
if errorlevel 1 (
    echo.
    echo [LOI] Build that bai - xem thong bao loi phia tren.
    goto dung_loi
)
if not exist "%WAR_SRC%" (
    echo [LOI] Khong thay file WAR sau khi build:
    echo       %WAR_SRC%
    goto dung_loi
)
for %%A in ("%WAR_SRC%") do echo       OK - WAR %%~zA bytes

rem ---------- 2. Copy WAR sang Tomcat ----------
echo [2/3] Copy WAR sang %CATALINA_HOME%\webapps ...
copy /y "%WAR_SRC%" "%WAR_DST%" >nul
if errorlevel 1 (
    echo [LOI] Khong copy duoc WAR. Kiem tra quyen ghi file hoac file dang bi khoa.
    goto dung_loi
)
echo       Da copy xong.

rem ---------- 3. Bat Tomcat neu can, roi cho deploy ----------
echo [3/3] Cho Tomcat nap lai ung dung ...
netstat -ano | findstr /c:":8080" | findstr /c:"LISTENING" >nul
if not errorlevel 1 goto tomcat_running

echo       Tomcat chua chay - dang khoi dong...
call "%CATALINA_HOME%\bin\startup.bat"
set /a tries=0
:wait_port
ping -n 2 127.0.0.1 >nul
netstat -ano | findstr /c:":8080" | findstr /c:"LISTENING" >nul
if not errorlevel 1 goto tomcat_running
set /a tries+=1
if !tries! lss 25 goto wait_port
echo [CANH BAO] Tomcat chua mo cong 8080 sau ~50 giay.
goto dung_loi
:tomcat_running

rem Goi /login (khong can CSDL) cho den khi tra 200, toi da ~30 giay
set /a tries=0
:wait_app
curl -s -I --max-time 5 "%READY_URL%" | findstr /c:"HTTP/1.1 200" >nul
if not errorlevel 1 goto app_ready
set /a tries+=1
if !tries! lss 15 goto wait_app
echo [CANH BAO] Ung dung chua san sang sau ~30 giay.
goto dung_loi
:app_ready
echo       Ung dung da san sang - HTTP 200.

echo.
echo Hoan tat. Dang mo trinh duyet: %APP_URL%
start "" "%APP_URL%"
echo Cua so nay se tu dong sau vai giay...
ping -n 5 127.0.0.1 >nul
endlocal
exit /b

:dung_loi
echo.
echo [GOI Y] Xem log loi tai: %CATALINA_HOME%\logs
echo         (catalina.<ngay>.log va localhost.<ngay>.log)
pause
endlocal
exit /b
