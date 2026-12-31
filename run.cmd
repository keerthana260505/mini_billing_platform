@echo off
rem Usage:  run mysql
setlocal
cd /d "%~dp0"

rem Compile every .java file and put the .class files in the out folder
javac -d out *.java
if errorlevel 1 exit /b 1

rem Start the app. The classpath is our classes (out) plus the drivers (lib)
java -cp "out;lib\*" BillingApp %*
