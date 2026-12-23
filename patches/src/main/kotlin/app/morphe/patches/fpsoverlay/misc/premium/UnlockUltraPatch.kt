/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.fpsoverlay.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.dart.DART_AOT_LIBRARY
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.replaceMasked
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal val STORED_TIER_READ =
    (
        "fd79bfa9fd030faaef4100d1502740f9ff0110eb09050054207040b800801c8be10300aa62bb" +
            "78f9ceffff97a0831ff81f00166bc1000054602f4091004845f9ef031daafd79c1a8c0035fd6"
        ).hexToByteArray()

internal val STORED_TIER_READ_MASK =
    (
        "ffffffffffffffffffffffffffffffffffffffff1f0000ffffffffffffffffffffffffffffff" +
            "ffff000000fcffffffffffffffff1f0000ffffffffffffffffffffffffffffffffffffffffff"
        ).hexToByteArray()

internal val STORE_VERIFIED_STATUS_ENTRY =
    (
        "fd79bfa9fd030faaefa103d1b6831ff8a10316f8502740f9ff0110eb491f0054a10080d29bff" +
            "0e94e20300aaa10356f8a28315f841f000b8602f4091003445f95eaf0e94a10356f852030094"
        ).hexToByteArray()

internal val STORE_VERIFIED_STATUS_ENTRY_MASK =
    (
        "ffffffffffffffffffffffffffffffffffffffffffffffffffffffff1f0000ffffffffff0000" +
            "00fcffffffffffffffffffffffffffffffffffffffffffffffff000000fcffffffffffffffff"
        ).hexToByteArray()

internal val RETURN_ULTRA_TIER = "604f409100e446f9c0035fd6".hexToByteArray()

internal val JUMP_TO_STORED_STATUS = "64030014".hexToByteArray()

@Suppress("unused")
val unlockUltraPatch = patch(
    name = "Unlock Ultra",
    description = "Unlocks session detail, unlimited overlay time, full history, custom colors, " +
        "the Quick Settings tile and the home screen widget.",
) {
    compatibleWith(AppCompatibilities.FPS_OVERLAY)
    availability(requireArm64)
    dependsOn(removePairipProtectionPatch)

    execute {
        val library = dartAotLibrary()

        if (!library.replaceMasked(STORED_TIER_READ, STORED_TIER_READ_MASK, mapOf(0 to RETURN_ULTRA_TIER))) {
            throw PatchException("Could not find the stored purchase tier read in $DART_AOT_LIBRARY")
        }
        if (!library.replaceMasked(
                STORE_VERIFIED_STATUS_ENTRY,
                STORE_VERIFIED_STATUS_ENTRY_MASK,
                mapOf(0 to JUMP_TO_STORED_STATUS),
            )
        ) {
            throw PatchException("Could not find the store verification of the purchase status in $DART_AOT_LIBRARY")
        }

        listOf(
            TileRefreshFingerprint,
            TileClickFingerprint,
            WidgetReceiveFingerprint,
            WidgetUpdateFingerprint,
        ).forEach { fingerprint ->
            val match = fingerprint.match()
            val (_, tierCheckResult) = match.instructionMatches
            val lockedRegister = tierCheckResult.getInstruction<OneRegisterInstruction>().registerA
            match.method.addInstruction(tierCheckResult.index + 1, "const/4 v$lockedRegister, 0x0")
        }
    }
}
