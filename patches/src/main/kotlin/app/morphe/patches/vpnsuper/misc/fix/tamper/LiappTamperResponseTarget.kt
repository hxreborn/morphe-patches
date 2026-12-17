/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.vpnsuper.misc.fix.tamper

import app.morphe.patches.shared.misc.AbiTarget
import app.morphe.patches.shared.misc.NativeCheck

internal object LiappTamperResponseTarget {
    private const val ARM64_LIBRARY = "lib/arm64-v8a/libxxezvw.so"

    private fun arm64(libraryVersion: NativeCheck, assetDigestSeed: NativeCheck) = AbiTarget(
        ARM64_LIBRARY,
        listOf(
            libraryVersion,
            NativeCheck(
                "killProcessRoutine",
                "ff 83 01 d1 f3 53 00 a9 54 03 00 d0 fe 13 00 f9 f5 5b 01 a9 f5 03 00 2a",
                "e0 03 1f 2a c0 03 5f d6 54 03 00 d0 fe 13 00 f9 f5 5b 01 a9 f5 03 00 2a",
            ),
            NativeCheck(
                "killSyscall",
                "e2 03 00 2a e3 03 01 2a e0 03 02 aa e1 03 03 aa 28 10 80 d2 01 00 00 d4 c0 03 5f d6",
                "3f 24 00 71 80 00 00 54 28 10 80 d2 01 00 00 d4 c0 03 5f d6 e0 03 1f 2a c0 03 5f d6",
            ),
            NativeCheck(
                "crashRoutine",
                "ff c3 01 d1 c1 03 00 b0 f5 5b 01 a9 d5 03 00 90 fe 1b 00 f9 f7 63 02 a9 f7 03 00 2a",
                "e0 03 1f 2a c0 03 5f d6 f5 5b 01 a9 d5 03 00 90 fe 1b 00 f9 f7 63 02 a9 f7 03 00 2a",
            ),
            assetDigestSeed,
            NativeCheck(
                "assetDigestFold",
                "43 10 40 b9 01 38 4d b9 42 18 40 b9 61 00 01 4a 21 00 02 4a 01 38 0d b9",
                "43 10 40 b9 01 38 4d b9 42 18 40 b9 61 00 01 4a 21 00 02 4a 1f 20 03 d5",
            ),
        ),
    )

    private const val ASSET_DIGEST_SEED_PATTERN = "02 4c 4d b9 01 48 4d b9 41 00 01 4a 01 38 0d b9"

    private fun libraryVersion(name: String, hex: String) = NativeCheck(name, hex, hex)

    val ARM64_2_36_0 = arm64(
        libraryVersion("libraryVersion2.36.0", "dd b1 dc b3 d6 ad d9 b4 db b0 00"),
        NativeCheck(
            "assetDigestSeed",
            ASSET_DIGEST_SEED_PATTERN,
            "61 46 96 52 e1 fa b0 72 1f 20 03 d5 01 38 0d b9",
        ),
    )

    val ARM64_2_38_0 = arm64(
        libraryVersion("libraryVersion2.38.0", "dd b1 d8 ac dc b3 da ac dc a8 00"),
        NativeCheck(
            "assetDigestSeed",
            ASSET_DIGEST_SEED_PATTERN,
            "81 ff 9e 52 41 c7 b8 72 1f 20 03 d5 01 38 0d b9",
        ),
    )

    val ARM32 = AbiTarget(
        "lib/armeabi-v7a/libxxezvw.so",
        listOf(
            NativeCheck(
                "killProcessRoutine",
                "7c 22 9f e5 fa 0f 50 e3 f0 41 2d e9 28 d0 4d e2",
                "00 00 a0 e3 1e ff 2f e1 f0 41 2d e9 28 d0 4d e2",
            ),
            NativeCheck(
                "crashRoutineAndSigkillFilter",
                "f0 4f 2d e9 44 d0 4d e2 8c 53 9f e5 00 80 a0 e1 88 23 9f e5 " +
                    "33 40 a0 e3 05 50 9f e7 02 20 8f e0 00 30 95 e5",
                "00 00 a0 e3 1e ff 2f e1 09 00 51 e3 00 00 a0 03 1e ff 2f 01 " +
                    "04 c0 9f e5 0c c0 8f e0 00 f0 9c e5 a0 3e 09 00",
            ),
            NativeCheck(
                "killPltStub",
                "00 c6 8f e2 9d ca 8c e2 9c fb bc e5",
                "39 27 00 ea 9d ca 8c e2 9c fb bc e5",
            ),
        ),
    )

    val targets = listOf(ARM64_2_36_0, ARM64_2_38_0, ARM32)
}
