#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
KOTLIN_BIN="$(command -v kotlinc || true)"
if [ -z "$KOTLIN_BIN" ]; then
  echo 'Install Kotlin CLI or run the Gradle unit tests in Android Studio.' >&2
  exit 1
fi
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
kotlinc \
  core/domain/src/main/kotlin/com/youabsorb/mobile/domain/video/VideoRecognition.kt \
  core/domain/src/main/kotlin/com/youabsorb/mobile/domain/transcript/Transcript.kt \
  core/domain/src/main/kotlin/com/youabsorb/mobile/model/SafeAreaPolicy.kt \
  core/domain/src/main/kotlin/com/youabsorb/mobile/model/PlayerSafePlacement.kt \
  scripts/m1_domain_smoke.kt -include-runtime -d "$out/m1-smoke.jar"
java -jar "$out/m1-smoke.jar"
