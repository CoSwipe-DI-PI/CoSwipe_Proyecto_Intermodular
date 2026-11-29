@echo off
setlocal
cd /d "%~dp0"
set "JAR=gradle\wrapper\gradle-wrapper.jar"
set "EXPECTED=81a82aaea5abcc8ff68b3dfcb58b3c3c429378efd98e7433460610fecd7ae45f"
powershell -NoProfile -Command "$ErrorActionPreference='Stop'; $p=$env:JAR; if (!(Test-Path $p)) { [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -UseBasicParsing 'https://raw.githubusercontent.com/gradle/gradle/v8.13.0/gradle/wrapper/gradle-wrapper.jar' -OutFile ($p+'.tmp'); Move-Item ($p+'.tmp') $p }; if ((Get-FileHash $p -Algorithm SHA256).Hash.ToLower() -ne $env:EXPECTED) { throw 'Gradle wrapper checksum mismatch' }"
if errorlevel 1 exit /b 1
set "JAVA_EXE=java.exe"
if defined JAVA_HOME set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
"%JAVA_EXE%" -classpath "%JAR%" org.gradle.wrapper.GradleWrapperMain %*
exit /b %ERRORLEVEL%
