/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.hiddensettings.misc.premium

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.hiddensettings.misc.settings.markPatchApplied
import app.morphe.patches.hiddensettings.shared.DartCheck
import app.morphe.patches.hiddensettings.shared.applyDartChecks
import app.morphe.patches.hiddensettings.shared.instruction
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64.NOP
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.misc.extension.hiddenSettingsSettingsExtensionPatch
import app.morphe.patches.shared.misc.requireArm64

private val LOAD_TRUE_INTO_X0 = instruction(0x910082c0.toInt())

internal val STORED_PREMIUM_READ = DartCheck(
    name = "stored premium status read",
    pattern = (
        "642340f98d44ff971f00166b41000054c0c20091a28359f8407001b841b041b821801c8b" +
            "20b040b800801c8b03b040f87f0c7ff2a1000054"
        ).hexToByteArray(),
    mask = (
        "ff03c0ff000000fcffffffffffffffffffffffffff0fe0ffff0fe0ffff0fe0ffffffffff" +
            "ff0fe0ffffffffffff0fe0ffffffffff1f0000ff"
        ).hexToByteArray(),
    replacements = mapOf(12 to instruction(NOP), 16 to LOAD_TRUE_INTO_X0),
)

internal val PURCHASE_MANAGER_DEFAULT = DartCheck(
    name = "purchase manager default",
    pattern = (
        "c0c20091e30301aaa1831ff8502740f9ff0110eb290c005462b000b8607001b8615741f9" +
            "c3bef897e30300aa609b49f9a3031ff860b001b87fb000b8607f58f960f000b87f3001b87f7001b8"
        ).hexToByteArray(),
    mask = (
        "ffffffffffffffffff0fe0ffffffffffffffffff1f0000ffff0fe0ffff0fe0ffff03c0ff" +
            "000000fcffffffffff03c0ffff0fe0ffff0fe0ffff0fe0ffff03c0ffff0fe0ffff0fe0ffff0fe0ff"
        ).hexToByteArray(),
    replacements = mapOf(0 to LOAD_TRUE_INTO_X0),
)

internal val DART_CHECKS = listOf(STORED_PREMIUM_READ, PURCHASE_MANAGER_DEFAULT)

@Suppress("unused")
val unlockPremiumPatch: Patch = patch(
    name = "Unlock premium",
    description = "Unlocks Hidden Settings Premium features, including the AI assistant.",
) {
    compatibleWith(AppCompatibilities.HIDDEN_SETTINGS)
    availability(requireArm64)
    dependsOn(hiddenSettingsSettingsExtensionPatch)

    execute {
        markPatchApplied("unlockPremium", unlockPremiumPatch)
        dartAotLibrary().applyDartChecks(DART_CHECKS)
    }
}
