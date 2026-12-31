/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.atvtools.misc.fix.signature

import app.morphe.patches.shared.misc.AbiTarget
import app.morphe.patches.shared.misc.NativeCheck

internal object AtvToolsSignatureCheckTarget {
    private const val ARM32_LIBRARY = "lib/armeabi-v7a/liba.so"
    private const val ARM64_LIBRARY = "lib/arm64-v8a/liba.so"
    private const val X86_64_LIBRARY = "lib/x86_64/liba.so"

    val ARM32 = AbiTarget(
        ARM32_LIBRARY,
        listOf(
            NativeCheck(
                "certificateCheck",
                "80 b5 f7 f2 c4 ed 80 bd",
                "00 20 70 47 00 bf 00 bf",
            ),
            NativeCheck(
                "loadTimeDexIntegrityCheck",
                "0b f0 94 fe",
                "af f3 00 80",
            ),
            NativeCheck(
                "runtimeIntegrityCheck",
                "f0 b5 03 af 2d e9 00 0f e3 b0",
                "70 47 03 af 2d e9 00 0f e3 b0",
            ),
        ),
    )

    val ARM64 = AbiTarget(
        ARM64_LIBRARY,
        listOf(
            NativeCheck(
                "certificateComparisonFirst",
                "bf 02 00 72 80 16 9c 9a 58 89 11 94 69 32 40 91",
                "bf 02 00 72 80 16 9c 9a 00 00 80 52 69 32 40 91",
            ),
            NativeCheck(
                "certificateComparisonSecond",
                "21 28 00 90 21 40 35 91 fa 03 00 aa 8e 74 11 94 a8 02 40 f9",
                "21 28 00 90 21 40 35 91 fa 03 00 aa 00 00 80 52 a8 02 40 f9",
            ),
            NativeCheck(
                "runtimeIntegrityCheck",
                "fd 7b bb a9 fc 0b 00 f9 f8 5f 02 a9 " +
                    "f6 57 03 a9 f4 4f 04 a9 fd 03 00 91 ff c3 09 d1",
                "c0 03 5f d6 fc 0b 00 f9 f8 5f 02 a9 " +
                    "f6 57 03 a9 f4 4f 04 a9 fd 03 00 91 ff c3 09 d1",
            ),
        ),
    )

    val ARM32_2_0_0 = AbiTarget(
        ARM32_LIBRARY,
        listOf(
            NativeCheck(
                "certificateComparison",
                "08 bf 50 1c a8 f0 ba e5",
                "08 bf 50 1c 00 20 00 bf",
            ),
            NativeCheck(
                "runtimeIntegrityCheck",
                "f0 b5 03 af 2d e9 00 0f db b0 d6 48",
                "70 47 03 af 2d e9 00 0f db b0 d6 48",
            ),
        ),
    )

    val ARM64_2_0_0 = AbiTarget(
        ARM64_LIBRARY,
        listOf(
            NativeCheck(
                "certificateComparison",
                "3f 03 00 71 80 16 95 9a 5d 3a 13 94",
                "3f 03 00 71 80 16 95 9a 00 00 80 52",
            ),
            NativeCheck(
                "runtimeIntegrityCheck",
                "fd 7b bb a9 fc 0b 00 f9 f8 5f 02 a9 f6 57 03 a9 " +
                    "f4 4f 04 a9 fd 03 00 91 ff c3 0c d1 09 2b 00 90",
                "c0 03 5f d6 fc 0b 00 f9 f8 5f 02 a9 f6 57 03 a9 " +
                    "f4 4f 04 a9 fd 03 00 91 ff c3 0c d1 09 2b 00 90",
            ),
        ),
    )

    val X86_64_2_0_0 = AbiTarget(
        X86_64_LIBRARY,
        listOf(
            NativeCheck(
                "certificateComparison",
                "48 0f 45 fb 48 8d 35 2b 83 62 00 e8 66 e0 57 00",
                "48 0f 45 fb 48 8d 35 2b 83 62 00 31 c0 0f 1f 00",
            ),
            NativeCheck(
                "runtimeIntegrityCheck",
                "48 81 ec f8 01 00 00 48 8d 05 b2 9a 62 00",
                "c3 81 ec f8 01 00 00 48 8d 05 b2 9a 62 00",
            ),
        ),
    )

    val targetsByVersionCode = mapOf(
        "49" to listOf(ARM32, ARM64),
        "66" to listOf(ARM32_2_0_0, ARM64_2_0_0, X86_64_2_0_0),
    )

    val targets = targetsByVersionCode.values.flatten()
}
