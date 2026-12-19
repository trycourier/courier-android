#!/usr/bin/env bash
# ENV variables — same layout as courier-ios/env_setup.sh
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT"

# The example app has its own template, with no API key in it
APP_FILE=app/src/main/java/com/courier/example/Env.kt
APP_SAMPLE=app/EnvSample.kt

# The instrumented tests import com.courier.app.Env, the same file CI writes
TEST_FILE=android/src/androidTest/java/com/courier/app/Env.kt
TEST_SAMPLE=EnvSample.kt

if [[ ! -e $APP_FILE ]]; then
  cp "$APP_SAMPLE" "$APP_FILE"
fi

if [[ ! -e $TEST_FILE ]]; then
  mkdir -p "$(dirname "$TEST_FILE")"
  sed 's/PACKAGE_NAME/com.courier.app/g' "$TEST_SAMPLE" > "$TEST_FILE"
fi

echo "🙌 Env files created"
