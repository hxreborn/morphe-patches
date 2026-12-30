/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.networkflow.misc.fix.signature

import app.morphe.patches.shared.misc.AbiTarget
import app.morphe.patches.shared.misc.NativeCheck

internal const val ENGINE_LIBRARY_PATH = "lib/arm64-v8a/libengine.so"

private const val MOVZ_W0 = 0x52800000
private const val MOVZ_IMMEDIATE_SHIFT = 5
private const val RETURN = "c0 03 5f d6"

internal object NetworkFlowNativeCheckTarget {
    val targetsByVersionCode =
        listOf(118, 119).associateWith(::targetBefore120) + listOf(120).associateWith(::targetSince120)

    private fun targetBefore120(versionCode: Int) = AbiTarget(
        ENGINE_LIBRARY_PATH,
        listOf(
            NativeCheck(
                "selfHashVerdict",
                "68 02 00 b4 08 01 00 90",
                "13 00 00 14 08 01 00 90",
            ),
            NativeCheck(
                "signingBlockCertificate",
                "ff 83 02 d1 fd 7b 04 a9 fc 6f 05 a9 fa 67 06 a9 f8 5f 07 a9 " +
                    "f6 57 08 a9 f4 4f 09 a9 fd 03 01 91 55 d0 3b d5",
                "00 00 80 52 c0 03 5f d6 fc 6f 05 a9 fa 67 06 a9 f8 5f 07 a9 " +
                    "f6 57 08 a9 f4 4f 09 a9 fd 03 01 91 55 d0 3b d5",
            ),
            NativeCheck(
                "trafficStatsSelfHashVerdict",
                "68 00 00 b4 80 6e 8c 52",
                "03 00 00 14 80 6e 8c 52",
            ),
            NativeCheck(
                "versionSelfHashVerdict",
                "d3 00 00 34 60 6e 8c 52",
                "06 00 00 14 60 6e 8c 52",
            ),
            versionCodeCheck("08 01 00 90 09 e2 84 52", versionCode),
        ),
    )

    private fun targetSince120(versionCode: Int) = AbiTarget(
        ENGINE_LIBRARY_PATH,
        listOf(
            NativeCheck(
                "selfHashVerdict",
                "68 02 00 b4 28 01 00 90",
                "13 00 00 14 28 01 00 90",
            ),
            NativeCheck(
                "signingBlockCertificate",
                "ff 43 01 d1 fd 7b 01 a9 f7 13 00 f9 f6 57 03 a9 f4 4f 04 a9 " +
                    "fd 43 00 91 56 d0 3b d5",
                "00 00 80 52 c0 03 5f d6 f7 13 00 f9 f6 57 03 a9 f4 4f 04 a9 " +
                    "fd 43 00 91 56 d0 3b d5",
            ),
            NativeCheck(
                "trafficStatsSelfHashVerdict",
                "68 00 00 34 80 6e 8c 52",
                "03 00 00 14 80 6e 8c 52",
            ),
            NativeCheck(
                "traceSelfHashVerdict",
                "68 00 00 b4 a0 6e 8c 52",
                "03 00 00 14 a0 6e 8c 52",
            ),
            NativeCheck(
                "proStatusProofSelfHash",
                "f7 7f 60 b2 0a 01 40 f9 2f 01 40 f9 68 01 40 f9 ea 11 00 b4",
                "17 00 80 d2 0a 01 40 f9 2f 01 40 f9 68 01 40 f9 8f 00 00 14",
            ),
            NativeCheck(
                "deniedClassLookup",
                "68 02 40 f9 20 39 00 b5 08 91 43 f9",
                "68 02 40 f9 1f 20 03 d5 08 91 43 f9",
            ),
            NativeCheck(
                "applicationClassVerdict",
                "c8 0a 15 2a e9 78 92 52 c9 63 ab 72 08 0d 00 2a 00 01 09 4a",
                "c8 0a 15 2a e9 78 92 52 c9 63 ab 72 08 0d 00 2a e0 03 09 2a",
            ),
            NativeCheck(
                "archiveCertificateVerdict",
                "01 10 00 54 e0 03 15 2a ff 83 11 91",
                "01 10 00 54 e0 03 1f 2a ff 83 11 91",
            ),
            versionCodeCheck("28 01 00 90 09 e2 84 52", versionCode),
        ),
    )

    private fun versionCodeCheck(pattern: String, versionCode: Int): NativeCheck {
        val moveToResult = MOVZ_W0 or (versionCode shl MOVZ_IMMEDIATE_SHIFT)
        val moveToResultHex = "%08x".format(Integer.reverseBytes(moveToResult)).chunked(2).joinToString(" ")
        return NativeCheck("versionCode", pattern, "$moveToResultHex $RETURN")
    }
}
