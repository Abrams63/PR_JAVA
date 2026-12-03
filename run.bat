@echo off
chcp 65001 > nul
cd /d "%~dp0"
call mvn -q -DskipTests package || (pause & exit /b 1)
java -p order-app\target\modules --add-modules org.yaml.snakeyaml -m order.app/dut.java.pr4.app.Main
pause
