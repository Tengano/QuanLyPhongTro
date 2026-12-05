@echo off
setlocal EnableExtensions EnableDelayedExpansion
title Khoi dong QuanLyPhongTro (KN)

rem ============================================================
rem  KHOI DONG DU AN QUAN LY PHONG TRO
rem  - Bat MySQL (Laragon) neu chua chay
rem  - Bat Tomcat 10.1 neu chua chay
rem  - Mo trinh duyet tai http://localhost:8080/QuanLyPhongTro/
rem  Chi can double-click file nay sau khi khoi dong lai may.
rem ============================================================

set "JAVA_HOME=K:\Apps\jdk-17"
set "CATALINA_HOME=K:\Apps\apache-tomcat-10.1.62"
set "MYSQL_HOME=K:\Apps\Laragon\bin\mysql\mysql-8.4.3-winx64"
set "APP_URL=http://localhost:8080/QuanLyPhongTro/"

echo ============================================
echo   KHOI DONG WEBSITE QUAN LY PHONG TRO (KN)
echo ============================================
echo.

rem ---------- 1. MySQL ----------
echo [1/3] Kiem tra MySQL (cong 3306)...
netstat -ano | findstr /c:":3306" | findstr /c:"LISTENING" >nul
if not errorlevel 1 goto mysql_running

echo       MySQL chua chay - dang khoi dong...
start "MySQL Laragon" /min "%MYSQL_HOME%\bin\mysqld.exe" --defaults-file=%MYSQL_HOME%\my.ini
set /a tries=0
:wait_mysql
ping -n 2 127.0.0.1 >nul
netstat -ano | findstr /c:":3306" | findstr /c:"LISTENING" >nul
if not errorlevel 1 goto mysql_ready
set /a tries+=1
if !tries! lss 15 goto wait_mysql
echo       [CANH BAO] MySQL chua san sang sau ~30 giay.
goto mysql_end
:mysql_ready
echo       MySQL da san sang.
goto mysql_end
:mysql_running
echo       MySQL dang chay san.
:mysql_end

rem ---------- 2. Tomcat ----------
echo.
echo [2/3] Kiem tra Tomcat (cong 8080)...
netstat -ano | findstr /c:":8080" | findstr /c:"LISTENING" >nul
if not errorlevel 1 goto tomcat_running

echo       Tomcat chua chay - dang khoi dong...
call "%CATALINA_HOME%\bin\startup.bat"
set /a tries=0
:wait_tomcat
ping -n 2 127.0.0.1 >nul
netstat -ano | findstr /c:":8080" | findstr /c:"LISTENING" >nul
if not errorlevel 1 goto tomcat_ready
set /a tries+=1
if !tries! lss 20 goto wait_tomcat
echo       [CANH BAO] Tomcat chua san sang sau ~40 giay.
goto tomcat_end
:tomcat_ready
echo       Tomcat da san sang.
goto tomcat_end
:tomcat_running
echo       Tomcat dang chay san.
:tomcat_end

rem ---------- 3. Trinh duyet ----------
echo.
echo [3/3] Mo trinh duyet...
ping -n 4 127.0.0.1 >nul
start "" "%APP_URL%"

echo.
echo Hoan tat. Ung dung dang chay tai:
echo   %APP_URL%
echo Tai khoan thu: admin/123456 (quan tri) hoac tenant1/123456 (nguoi thue)
echo De tat: chay file tat.bat
echo.
echo Cua so nay se tu dong sau vai giay...
ping -n 6 127.0.0.1 >nul
endlocal
