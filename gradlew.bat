@ECHO OFF
IF EXIST "%~dp0gradle\wrapper\gradle-wrapper.jar" (
  java -classpath "%~dp0gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain %*
  EXIT /B %ERRORLEVEL%
)
where gradle >nul 2>nul
IF NOT ERRORLEVEL 1 (
  gradle %*
  EXIT /B %ERRORLEVEL%
)
ECHO Gradle 8.13 required; official Gradle wrapper JAR was not bundled.
EXIT /B 1
