@echo off
echo Cleaning previous compilation...
del *.class 2>nul

echo Compiling Premium Scientific Calculator...
javac -encoding UTF-8 ScientificCalculator.java

if %errorlevel% equ 0 (
    echo 🚀 Launching Premium Calculator...
    java -Dfile.encoding=UTF-8 ScientificCalculator
) else (
    echo ❌ Compilation failed!
)

echo.
echo Cleaning up class files...
del *.class 2>nul

pause