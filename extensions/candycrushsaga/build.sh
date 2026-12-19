#!/usr/bin/env bash
set -euo pipefail

here=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
ndk=${ANDROID_NDK_HOME:-$HOME/Android/Sdk/ndk/27.3.13750724}
toolchain=$ndk/toolchains/llvm/prebuilt/linux-x86_64
include=$toolchain/sysroot/usr/include
resources=$here/../../patches/src/main/resources

for target in aarch64-linux-android24:arm64-v8a armv7a-linux-androideabi24:armeabi-v7a; do
    compiler=$toolchain/bin/${target%%:*}-clang++
    abi=${target##*:}
    test -x "$compiler"
    for game in candycrushsaga:0 candycrushsodasaga:1; do
        for library in boosters modifiers; do
            output=$resources/${game%%:*}/$abi/libccs$library.so
            mkdir -p "$(dirname "$output")"
            "$compiler" -std=c++17 -O2 -fPIC -shared -fvisibility=hidden -static-libstdc++ \
                -DCANDY_CRUSH_SODA=${game##*:} -I"$include" "$here/src/$library.cpp" -llog -ldl -o "$output"
        done
    done
done
