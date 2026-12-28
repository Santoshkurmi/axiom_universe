#!/usr/bin/env bash
# Build the bindings generator on the host and the game library for each Android ABI.
set -euo pipefail
cd "$(dirname "$0")/.."
export CARGO_BUILD_JOBS="${CARGO_BUILD_JOBS:-1}"
export CARGO_TARGET_DIR="${CARGO_TARGET_DIR:-$PWD/target}"
out="$PWD/android/app/build/generated/wake"
ndk="${ANDROID_NDK_HOME:-${ANDROID_HOME:?set ANDROID_HOME}/ndk/27.2.12479018}"
case "$(uname -s)" in
    Linux) host=linux-x86_64 ;;
    Darwin) host=darwin-x86_64 ;;
    *) echo 'Use Linux or macOS with an Android NDK' >&2; exit 1 ;;
esac
bin="$ndk/toolchains/llvm/prebuilt/$host/bin"
export CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER="$bin/aarch64-linux-android26-clang"
export CARGO_TARGET_X86_64_LINUX_ANDROID_LINKER="$bin/x86_64-linux-android26-clang"
export CARGO_TARGET_AARCH64_LINUX_ANDROID_RUSTFLAGS="-C link-arg=-Wl,-z,max-page-size=16384"
export CARGO_TARGET_X86_64_LINUX_ANDROID_RUSTFLAGS="$CARGO_TARGET_AARCH64_LINUX_ANDROID_RUSTFLAGS"
cargo build --locked -p axiom-android --features bindings --bin generate-kotlin
mkdir -p "$out/kotlin"
for target in aarch64-linux-android x86_64-linux-android; do
    case "$target" in
        aarch64-*) abi=arm64-v8a ;;
        x86_64-*) abi=x86_64 ;;
    esac
    cargo build --locked -p axiom-android --lib --target "$target"
    mkdir -p "$out/jniLibs/$abi"
    cp "$CARGO_TARGET_DIR/$target/debug/libaxiom_android.so" "$out/jniLibs/$abi/"
done
"$CARGO_TARGET_DIR/debug/generate-kotlin" generate --metadata-no-deps --no-format \
    --language kotlin --out-dir "$out/kotlin" "$out/jniLibs/arm64-v8a/libaxiom_android.so"
