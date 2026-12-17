/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.uptcl.misc.update

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.uptcl.misc.fix.signature.trustInstalledCertificatePatch
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import app.morphe.patches.shared.misc.extension.uptclRemoveForcedUpdateExtensionPatch

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/uptcl/update/AppVersionCheck;"

@Suppress("unused")
val removeForcedUpdatePatch = patch(
    name = "Remove forced update",
    description = "Removes the update prompts that block the app at launch.",
) {
    dependsOn(uptclRemoveForcedUpdateExtensionPatch)
    compatibleWith(AppCompatibilities.UPTCL)
    dependsOn(trustInstalledCertificatePatch)

    execute {
        AppVersionResultFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow(
                methodCall(definingClass = "Ljava/lang/String;", name = "hashCode"),
            ).forEach { index ->
                val codeRegister = getInstruction<FiveRegisterInstruction>(index).registerC
                addInstructions(
                    index,
                    """
                        invoke-static { v$codeRegister }, $EXTENSION_CLASS_DESCRIPTOR->replaceUpdateCode(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$codeRegister
                    """,
                )
            }
        }
    }
}
