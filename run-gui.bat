@echo off
setlocal
cd /d "%~dp0"
title Medicine Inventory and Dispensing System (GUI)

rem ---- Find a Java compiler: PATH, then JAVA_HOME, then JDKs downloaded by IntelliJ ----
set "JAVAC=javac"
set "JAVA=java"
where javac >nul 2>nul
if not errorlevel 1 goto compile

if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" (
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
    set "JAVA=%JAVA_HOME%\bin\java.exe"
    goto compile
)
for /d %%D in ("%USERPROFILE%\.jdks\*") do (
    if exist "%%D\bin\javac.exe" (
        set "JAVAC=%%D\bin\javac.exe"
        set "JAVA=%%D\bin\java.exe"
    )
)
if exist "%JAVAC%" goto compile

echo Java (JDK) was not found. Install a JDK, or open the project in IntelliJ IDEA and run medsys.gui.GuiMain.
pause
exit /b 1

:compile
echo Compiling...
if exist out rmdir /s /q out
"%JAVAC%" -encoding UTF-8 -d out -sourcepath src src\medsys\gui\GuiMain.java
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)
echo.
"%JAVA%" -cp out medsys.gui.GuiMain
pause
