/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bluetoothkeyboard.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.util.indexOfFirstStringInstruction

private const val ACKNOWLEDGED_STATE = "SKU_STATE_PURCHASED_AND_ACKNOWLEDGED"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Pro layouts, themes and settings.",
) {
    compatibleWith(AppCompatibilities.BLUETOOTH_KEYBOARD_MOUSE)

    dependsOn(removePairipProtectionPatch, spoofCertificateHeaderPatch)

    execute {
        val stored = StoredSkuStateFingerprint.match().method
        val writer = SkuStateWriterFingerprint.match().method

        val stateType = stored.returnType
        if (writer.parameterTypes.last().toString() != stateType) {
            throw PatchException("Stored and written SKU state types differ")
        }

        if (classDefBy(stateType).methods.none { it.indexOfFirstStringInstruction(ACKNOWLEDGED_STATE) >= 0 }) {
            throw PatchException("$stateType does not declare $ACKNOWLEDGED_STATE")
        }

        val loadAcknowledged = """
            const-string t0, "$ACKNOWLEDGED_STATE"
            invoke-static {t0}, $stateType->valueOf(Ljava/lang/String;)$stateType
            move-result-object t0
        """.trimIndent()

        stored.addInstructions(0, "$loadAcknowledged\nreturn-object t0")
        writer.addInstructions(0, "$loadAcknowledged\nmove-object p2, t0")
    }
}
