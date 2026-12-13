@echo off
chcp 65001 >nul
if not exist build\classes mkdir build\classes
javac -encoding UTF-8 --release 17 -d build\classes src\modelo\*.java src\vista\*.java src\app\Main.java
if %errorlevel% neq 0 (
    echo Error al compilar el proyecto.
    pause
    exit /b %errorlevel%
)
java -cp build\classes app.Main
