/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.peppedia.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.peppediaUnlockPremiumExtensionPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.reactnative.BlobResponseDataFingerprint
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/peppedia/premium/SubscriptionStatus;"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks unlimited protocols and inventory, the active level chart, saved calculations and data " +
        "export. The server still locks the audit log, AI insights, lab reports, Protocol Builder and progress photos.",
) {
    compatibleWith(AppCompatibilities.PEPPEDIA)
    dependsOn(peppediaUnlockPremiumExtensionPatch, removePairipProtectionPatch)

    execute {
        val (_, bytesResult) = BlobResponseDataFingerprint.instructionMatches.map { it.index }
        BlobResponseDataFingerprint.method.apply {
            val bytesRegister = getInstruction<OneRegisterInstruction>(bytesResult).registerA
            addInstructions(
                bytesResult + 1,
                """
                    invoke-static { v$bytesRegister }, $EXTENSION_CLASS->grantPremium([B)[B
                    move-result-object v$bytesRegister
                """,
            )
        }
    }
}
