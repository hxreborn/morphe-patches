/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.depthpix.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.depthpix.misc.installer.playStoreInstallerHeaderPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Pro wallpapers, 3D motion, particles and clock presets. " +
        "Unlimited photo designs are not included.",
) {
    compatibleWith(AppCompatibilities.DEPTHPIX)

    dependsOn(removePairipProtectionPatch, playStoreInstallerHeaderPatch, spoofCertificateHeaderPatch)

    execute {
        val userToString = UserToStringFingerprint.match()
        val (_, _, subscribedRead, _, lifetimeRead) = userToString.instructionMatches
        val subscribedField = subscribedRead.getInstruction<ReferenceInstruction>().reference as FieldReference
        val lifetimeField = lifetimeRead.getInstruction<ReferenceInstruction>().reference as FieldReference

        userToString.classDef.methods.filter { it.name == "<init>" }.forEach { constructor ->
            constructor.findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID).forEach { index ->
                constructor.replaceInstruction(index, "const/4 p1, 0x1")
                constructor.addInstructions(
                    index + 1,
                    """
                        iput-boolean p1, p0, $subscribedField
                        sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                        iput-object p1, p0, $lifetimeField
                        return-void
                    """,
                )
            }
        }
    }
}
