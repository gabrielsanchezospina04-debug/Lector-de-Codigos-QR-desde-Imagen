@echo off
if "%~1"=="" (
    echo Uso: run.bat "ruta\imagen.png"
    echo Ejemplo: run.bat "C:\imagenes\codigoqr.png"
    pause
    exit /b 1
)

echo Ejecutando decodificador QR con imagen: %1
java -cp "classes;lib\core-3.5.2.jar;lib\javase-3.5.2.jar" com.ejemplo.App "%1"
