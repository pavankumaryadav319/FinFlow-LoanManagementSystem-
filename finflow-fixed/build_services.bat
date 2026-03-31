@echo off
set "JAVA_HOME=C:\Users\DELL\.jdks\ms-17.0.18"
set "MVN_PATH=C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.1.2\plugins\maven\lib\maven3\bin\mvn.cmd"
set "PATH=%JAVA_HOME%\bin;%PATH%"

cd /d "%~dp0"

echo --- BUILDING eureka-server ---
cd eureka-server
call "%MVN_PATH%" clean package -DskipTests
if errorlevel 1 goto error
cd ..

echo --- BUILDING auth-service ---
cd auth-service
call "%MVN_PATH%" clean package -DskipTests
if errorlevel 1 goto error
cd ..

echo --- BUILDING application-service ---
cd application-service
call "%MVN_PATH%" clean package -DskipTests
if errorlevel 1 goto error
cd ..

echo --- BUILDING document-service ---
cd document-service
call "%MVN_PATH%" clean package -DskipTests
if errorlevel 1 goto error
cd ..

echo --- BUILDING admin-service ---
cd admin-service
call "%MVN_PATH%" clean package -DskipTests
if errorlevel 1 goto error
cd ..

echo --- BUILDING gateway-service ---
cd gateway-service
call "%MVN_PATH%" clean package -DskipTests
if errorlevel 1 goto error
cd ..

echo --- ALL BUILDS COMPLETED SUCCESSFULLY ---
exit /b 0

:error
echo --- BUILD FAILED at service: %CD% ---
exit /b 1
