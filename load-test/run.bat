@echo off
setlocal
cd /d "%~dp0"
if not defined JMETER_HOME set "JMETER_HOME=%~dp0..\..\apache-jmeter-5.6.3"
if not exist "%JMETER_HOME%\bin\jmeter.bat" (
  echo JMeter not found: "%JMETER_HOME%"
  exit /b 1
)
if not defined HEAP set "HEAP=-Xms1g -Xmx3g -XX:MaxMetaspaceSize=256m"
set "RIDERS=%~1"
if not defined RIDERS set "RIDERS=100"
if not exist results mkdir results
set "RAMP=%~2"
if not defined RAMP set /a RAMP=RIDERS/200+5
for /f %%t in ('powershell -NoProfile -Command "Get-Date -Format yyyyMMdd-HHmmss"') do set "OUT=results\%%t-%RIDERS%"
mkdir "%OUT%"
call "%JMETER_HOME%\bin\jmeter.bat" -n -t rider-load.jmx -Jriders=%RIDERS% -Jramp=%RAMP% -l "%OUT%\result.jtl" -j "%OUT%\jmeter.log" -e -o "%OUT%\report"
echo Report: "%~dp0%OUT%\report\index.html"
