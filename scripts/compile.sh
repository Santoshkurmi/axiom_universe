#!/usr/bin/env bash
# Production code and test source compilation only. No test tasks, emulator or DB.
set -euo pipefail
cd "$(dirname "$0")/.."
export CARGO_BUILD_JOBS=1
cargo build --locked --workspace
cargo check --locked --workspace --all-targets
# Finish cross-compilation before starting a Gradle JVM on small PCs.
scripts/android-native.sh
cd android
./gradlew --no-daemon --max-workers=1 \
    '-Dorg.gradle.jvmargs=-Xmx384m -XX:MaxMetaspaceSize=320m -XX:+UseSerialGC -XX:ActiveProcessorCount=1 -Dfile.encoding=UTF-8' \
    :app:compileDebugKotlin :app:compileDebugUnitTestKotlin :app:compileDebugAndroidTestKotlin
