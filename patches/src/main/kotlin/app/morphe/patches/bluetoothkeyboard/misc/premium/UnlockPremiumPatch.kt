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
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val ACKNOWLEDGED_STATE = "SKU_STATE_PURCHASED_AND_ACKNOWLEDGED"

private fun MutableMethod.requireFreeRegister() {
    val receiver = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    if (implementation!!.registerCount <= parameterTypes.size + receiver) {
        throw PatchException("No free register in $definingClass->$name")
    }
}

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

        val declaresAcknowledged = classDefBy(stateType).methods
            .flatMap { it.implementation?.instructions?.toList().orEmpty() }
            .any { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference
                reference is StringReference && reference.string == ACKNOWLEDGED_STATE
            }
        if (!declaresAcknowledged) {
            throw PatchException("$stateType does not declare $ACKNOWLEDGED_STATE")
        }

        stored.requireFreeRegister()
        writer.requireFreeRegister()

        val loadAcknowledged = """
            const-string v0, "$ACKNOWLEDGED_STATE"
            invoke-static {v0}, $stateType->valueOf(Ljava/lang/String;)$stateType
            move-result-object v0
        """.trimIndent()

        stored.addInstructions(0, "$loadAcknowledged\nreturn-object v0")
        writer.addInstructions(0, "$loadAcknowledged\nmove-object p2, v0")
    }
}
