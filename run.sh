#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"

echo "============================================================"
echo "  肇庆文旅 · 山水砚都 | Spring Boot 3.4.5 一键启动"
echo "  课程：Web应用开发综合实践 | 何宇华 2520601502"
echo "============================================================"

if ! java -version >/dev/null 2>&1; then
  echo "[错误] 未检测到 JDK，请先安装 JDK 17 或以上版本。"
  exit 1
fi

if [ -x "./mvnw" ]; then
  echo "使用项目自带 Maven Wrapper（无需单独安装 Maven）"
  chmod +x ./mvnw
  ./mvnw -s ".mvn/settings.xml" spring-boot:run
else
  echo "使用系统 Maven"
  mvn -s ".mvn/settings.xml" spring-boot:run
fi
