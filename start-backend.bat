@echo off
title Banking Management System - Backend Server
color 0A
echo ============================================================
echo   Banking Management System - Spring Boot Backend
echo   Version: 1.0.0
echo ============================================================
echo.
echo [INFO] Checking Java installation...
java -version
if errorlevel 1 (
    echo [ERROR] Java not found! Please install Java 17.
    pause
    exit /b 1
)
echo.
echo [INFO] Starting Banking Management System Backend...
echo [INFO] Server will start on: http://localhost:8080
echo [INFO] Admin Login: username=admin, password=admin123
echo [INFO] Press CTRL+C to stop the server
echo.
echo ============================================================

java -jar target\BankingManagementSystem-1.0.0.jar

echo.
echo [INFO] Server stopped.
pause
