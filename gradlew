#!/usr/bin/env sh
set -eu
CDPATH= cd -- "$(dirname -- "$0")"
if [ -f gradle/wrapper/gradle-wrapper.jar ]; then
  exec java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain "$@"
fi
if command -v gradle >/dev/null 2>&1; then
  exec gradle "$@"
fi
echo 'Gradle is not installed and the official wrapper JAR is unavailable.' >&2
echo 'Install Gradle 8.13 or open the project with Android Studio and generate the wrapper.' >&2
exit 1
