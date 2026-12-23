@echo off
chcp 936 >nul
setlocal
cd /d "%~dp0"
title 肇庆文旅网站 - Spring Boot 一键启动

if "%~1"=="--check" (
  echo CHECK_OK
  exit /b 0
)

echo ============================================================
echo   肇庆文旅 - 山水砚都  ^|  Spring Boot 3.4.5 一键启动
echo   课程：Web应用开发综合实践  ^|  何宇华 2520601502
echo ============================================================
echo.

echo [1/3] 检查 JDK 环境...
java -version >nul 2>&1
if errorlevel 1 (
  echo [错误] 未检测到 Java，请先安装 JDK 17 或以上版本，并配置 JAVA_HOME 与 PATH。
  echo         下载地址：https://adoptium.net/
  pause
  exit /b 1
)
for /f "tokens=3 delims=." %%a in ('java -version 2^>^&1 ^| findstr /i "version"') do set JV=%%a
set JV=%JV:"=%
echo       当前 Java 主版本：%JV%
if %JV% LSS 17 (
  echo [错误] 本项目基于 Spring Boot 3，要求 JDK 17 或以上版本，当前为 %JV%。
  pause
  exit /b 1
)

echo [2/3] 选择 Maven 启动方式...
if exist "%~dp0mvnw.cmd" (
  echo       使用项目自带 Maven Wrapper，无需单独安装 Maven
  set "MVN_CMD=mvnw.cmd"
) else (
  where mvn >nul 2>&1
  if errorlevel 1 (
    echo [错误] 未找到 Maven 且缺少 mvnw.cmd，请确保工程文件完整。
    pause
    exit /b 1
  )
  echo       使用系统已安装的 Maven
  set "MVN_CMD=mvn"
)

echo [3/3] 启动应用（首次运行需下载依赖，请耐心等待 1-3 分钟）...
echo       访问地址：http://localhost:8080/
echo       H2 控制台：http://localhost:8080/h2-console
echo       H2 参数：JDBC URL = jdbc:h2:mem:zhaoqingdb，用户 sa，密码为空
echo       停止服务：在本窗口按 Ctrl+C
echo.
call %MVN_CMD% -s "%~dp0.mvn\settings.xml" spring-boot:run
if errorlevel 1 (
  echo.
  echo [启动失败] 请检查上方错误信息，或确认 8080 端口未被其他程序占用。
  pause
)
endlocal
