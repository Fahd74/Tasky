@echo off
setlocal

:: === JavaFX SDK Path ===
set "JAVAFX_LIB=C:\Src\javafx-sdk-21.0.9\lib"

:: Project directories
set "PROJECT_DIR=%~dp0"
set "OUT_DIR=%PROJECT_DIR%out"
set "JSON_LIB=%PROJECT_DIR%Tasky\lib\json-20240303.jar"

:: Clean and create output directory
if exist "%OUT_DIR%" rd /s /q "%OUT_DIR%"
mkdir "%OUT_DIR%"

:: Collect all Java source files
if exist "%OUT_DIR%\sources.txt" del "%OUT_DIR%\sources.txt"
for /R "%PROJECT_DIR%Tasky" %%f in (*.java) do (
  echo %%f>>"%OUT_DIR%\sources.txt"
)

:: Compile with JSON library
echo Compiling...
javac --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml,javafx.graphics -cp "%JSON_LIB%" -d "%OUT_DIR%" @"%OUT_DIR%\sources.txt"
if ERRORLEVEL 1 (
  echo.
  echo Compilation failed.
  pause
  exit /b 1
)

:: Copy resources
echo Copying resources...
xcopy /E /I /Y "%PROJECT_DIR%Tasky\fxml" "%OUT_DIR%\Tasky\fxml\" >nul 2>&1
xcopy /E /I /Y "%PROJECT_DIR%Tasky\style" "%OUT_DIR%\Tasky\style\" >nul 2>&1

:: Run with JSON library
echo Running...
java --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml,javafx.graphics -cp "%OUT_DIR%;%JSON_LIB%" Tasky.Main

endlocal
