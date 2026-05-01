@echo off
title Restaurant Management System - Builder
color 0A
echo.
echo ============================================
echo   Restaurant Management System - Build
echo ============================================
echo.

:: Check if lib folder has the JDBC driver
if not exist "lib\mysql-connector-j-8.0.33.jar" (
    echo [ERROR] MySQL JDBC driver not found in lib\
    echo.
    echo Please download it from:
    echo https://dev.mysql.com/downloads/connector/j/
    echo and place the .jar file in the lib\ folder.
    echo.
    pause
    exit /b 1
)

:: Create output directory
if not exist "out" mkdir out

echo [1/3] Compiling Java sources...
echo.

javac -encoding UTF-8 -cp "lib\mysql-connector-j-8.0.33.jar" -sourcepath src -d out ^
    src\Main.java ^
    src\db\DBConnection.java ^
    src\models\MenuItem.java ^
    src\models\Order.java ^
    src\models\OrderItem.java ^
    src\models\Table.java ^
    src\models\Staff.java ^
    src\dao\MenuDAO.java ^
    src\dao\OrderDAO.java ^
    src\dao\TableDAO.java ^
    src\dao\StaffDAO.java ^
    src\dao\BillingDAO.java ^
    src\ui\LoginFrame.java ^
    src\ui\MainDashboard.java ^
    src\ui\MenuPanel.java ^
    src\ui\OrderPanel.java ^
    src\ui\TablePanel.java ^
    src\ui\StaffPanel.java ^
    src\ui\BillingPanel.java ^
    src\ui\ReportsPanel.java

if %ERRORLEVEL% neq 0 (
    echo.
    echo [FAILED] Compilation errors above.
    pause
    exit /b 1
)

echo.
echo [2/3] Build successful!
echo.
echo [3/3] Launching application...
echo.

java -cp "out;lib\mysql-connector-j-8.0.33.jar" Main

pause
