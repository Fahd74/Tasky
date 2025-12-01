@echo off
setlocal

:: === عدّل هنا لو مسار الـ JavaFX SDK مختلف ===
set "JAVAFX_LIB=C:\Src\javafx-sdk-21.0.9\lib"

:: مجلد المشروع (يفترض إن السكربت موجود في جذر المشروع)
set "PROJECT_DIR=%~dp0"
set "OUT_DIR=%PROJECT_DIR%out"

:: انشئ مجلد خروج جديد
if exist "%OUT_DIR%" rd /s /q "%OUT_DIR%"
mkdir "%OUT_DIR%"

:: اجمع كل ملفات المصدر في ملف sources.txt
if exist "%OUT_DIR%\sources.txt" del "%OUT_DIR%\sources.txt"
for /R "%PROJECT_DIR%" %%f in (*.java) do (
  echo %%f>>"%OUT_DIR%\sources.txt"
)

:: Compile
echo Compiling...
javac --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml,javafx.graphics -d "%OUT_DIR%" @"%OUT_DIR%\sources.txt"
if ERRORLEVEL 1 (
  echo.
  echo Compilation failed.
  pause
  exit /b 1
)

:: Copy resources (FXML, CSS, and other non-Java files)
echo Copying resources...
xcopy /E /I /Y "%PROJECT_DIR%fxml" "%OUT_DIR%\Tasky\fxml\" >nul 2>&1
xcopy /E /I /Y "%PROJECT_DIR%style" "%OUT_DIR%\Tasky\style\" >nul 2>&1

:: Run
echo Running...
java --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml,javafx.graphics -cp "%OUT_DIR%" Tasky.Main

endlocal
