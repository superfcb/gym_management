@echo off
chcp 65001 >nul
cd /d "%~dp0"

rem 优先使用项目内便携环境（tools\jdk-17、apache-maven、mysql）
if exist "tools\env.bat" call "tools\env.bat"

rem 如果 MySQL 还没启动，尝试启动（端口 3306 已在监听时脚本会直接跳过）
if exist "tools\start-mysql.bat" call "tools\start-mysql.bat"
if errorlevel 1 (
    echo [错误] MySQL 启动失败，请查看 tools\mysql-data\error.log
    pause
    exit /b 1
)
rem start-mysql.bat 会切换工作目录，这里切回项目根目录
cd /d "%~dp0"

where mvn >nul 2>nul
if errorlevel 1 (
    echo [错误] 未检测到 Maven，请先安装 Maven 并加入 PATH，
    echo        或在 IntelliJ IDEA / Eclipse 中导入本 Maven 项目后运行 com.gym.Main。
    pause
    exit /b 1
)

echo [1/2] 正在编译打包...
call mvn -q "-Dmaven.repo.local=%CD%\tools\m2-repository" clean package
if errorlevel 1 (
    echo [错误] Maven 构建失败，请查看上方日志。
    pause
    exit /b 1
)

echo [2/2] 正在启动健身房信息管理系统...
java -jar "target\gym-management-system-jar-with-dependencies.jar"
pause
