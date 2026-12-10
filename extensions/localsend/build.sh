#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"
workdir=$(mktemp -d)
trap 'rm -rf -- "$workdir"' EXIT
clang -target aarch64-linux-android26 -c open_file_dialog.S -o "$workdir/open_file_dialog.o"
ld.lld -m aarch64elf --image-base=0 -Ttext=0 --entry=open_file_dialog_hooks "$workdir/open_file_dialog.o" -o "$workdir/open_file_dialog.elf"
mkdir -p ../../patches/src/main/resources/localsend
llvm-objcopy -O binary --only-section=.text "$workdir/open_file_dialog.elf" ../../patches/src/main/resources/localsend/open_file_dialog.bin
chmod 644 ../../patches/src/main/resources/localsend/open_file_dialog.bin
