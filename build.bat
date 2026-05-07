@echo off
echo Descargando dependencias ZXing...

REM Crear directorio lib si no existe
if not exist "lib" mkdir lib

REM Descargar ZXing core
echo Descargando ZXing Core...
powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/google/zxing/core/3.5.2/core-3.5.2.jar' -OutFile 'lib\core-3.5.2.jar'"

REM Descargar ZXing javase
echo Descargando ZXing JavaSE...
powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/google/zxing/javase/3.5.2/javase-3.5.2.jar' -OutFile 'lib\javase-3.5.2.jar'"

echo Compilando el proyecto...

REM Crear directorio classes si no existe
if not exist "classes" mkdir classes

REM Compilar el código
javac -d classes -cp "lib\core-3.5.2.jar;lib\javase-3.5.2.jar" src\main\java\com\ejemplo\App.java

if %ERRORLEVEL% EQU 0 (
    echo Compilacion exitosa!
    echo Para ejecutar: run.bat "ruta\imagen.png"
) else (
    echo Error en la compilacion
    pause
)
