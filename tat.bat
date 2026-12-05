@echo off
setlocal EnableExtensions
title Tat QuanLyPhongTro (KN)

rem ============================================================
rem  TAT DU AN QUAN LY PHONG TRO
rem  - Mac dinh: chi tat Tomcat (MySQL van chay cho cac du an khac)
rem  - Tat ca:   tat.bat all  (tat them MySQL Laragon)
rem ============================================================

set "CATALINA_HOME=K:\Apps\apache-tomcat-10.1.62"
set "MYSQL_HOME=K:\Apps\Laragon\bin\mysql\mysql-8.4.3-winx64"

echo ============================================
echo   TAT WEBSITE QUAN LY PHONG TRO (KN)
echo ============================================
echo.

echo [1/2] Dang tat Tomcat...
netstat -ano | findstr /c:":8080" | findstr /c:"LISTENING" >nul
if errorlevel 1 goto tomcat_not_running

call "%CATALINA_HOME%\bin\shutdown.bat"
goto tomcat_done

:tomcat_not_running
echo       Tomcat khong chay.
:tomcat_done

echo.
if /i "%~1"=="all" goto stop_mysql

echo [2/2] MySQL: giu nguyen (Laragon van chay).
echo       Muon tat ca MySQL, chay: tat.bat all
goto end

:stop_mysql
echo [2/2] Dang tat MySQL...
netstat -ano | findstr /c:":3306" | findstr /c:"LISTENING" >nul
if errorlevel 1 goto mysql_not_running

"%MYSQL_HOME%\bin\mysqladmin.exe" -u root shutdown
echo       Da gui lenh tat MySQL (kiem tra lai bang Laragon).
goto end

:mysql_not_running
echo       MySQL khong chay.

:end
echo.
echo Hoan tat.
echo Cua so nay se tu dong sau vai giay...
ping -n 5 127.0.0.1 >nul
endlocal
