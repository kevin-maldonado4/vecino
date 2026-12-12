@echo off
rem Compila Vecino (codigo fuente y pruebas) en la carpeta bin. Requiere JDK 21 o superior.
rem Se usan rutas relativas y -sourcepath porque la carpeta del proyecto contiene espacios.
setlocal
cd /d "%~dp0"
if exist bin rmdir /s /q bin
javac -encoding UTF-8 -d bin -sourcepath "src;test" src\co\vecino\App.java test\co\vecino\PruebasVecino.java
if errorlevel 1 (
  echo.
  echo Error de compilacion. Verifica que tienes instalado el JDK 21: java -version
  exit /b 1
)
echo Compilacion correcta.
endlocal
