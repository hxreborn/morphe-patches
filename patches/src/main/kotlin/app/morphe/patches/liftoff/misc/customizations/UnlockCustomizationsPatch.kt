/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.liftoff.misc.customizations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.liftoff.misc.settings.markPatchApplied
import app.morphe.patches.liftoff.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.reactnative.BlobResponseDataFingerprint
import app.morphe.patches.shared.misc.reactnative.NetworkResponseReceivedFingerprint
import app.morphe.patches.shared.misc.reactnative.TextResponseReceivedFingerprint
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patches.shared.misc.extension.liftoffUnlockCustomizationsExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/liftoff/customizations/Customizations;"
@Suppress("unused")
val unlockCustomizationsPatch: Patch = patch(
    name = "Unlock customizations",
    description = "Unlocks themes, profile borders and profile banners.",
) {
    dependsOn(liftoffUnlockCustomizationsExtensionPatch, spoofCertificateHeaderPatch)
    dependsOn(patchesSettingsPatch)
    compatibleWith(AppCompatibilities.LIFTOFF)

    execute {
        markPatchApplied("unlockCustomizations", unlockCustomizationsPatch)
        NetworkResponseReceivedFingerprint.method.addInstructions(
            0,
            "invoke-static { p4 }, $EXTENSION_CLASS->onResponse(Ljava/lang/String;)V",
        )
        TextResponseReceivedFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p2 }, $EXTENSION_CLASS->rewriteBody(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """,
        )
        BlobResponseDataFingerprint.match().let { match ->
            val (_, bytesResult, _) = match.instructionMatches
            val method = match.method
            val bytesRegister = method.getInstruction<OneRegisterInstruction>(bytesResult.index).registerA
            method.addInstructions(
                bytesResult.index + 1,
                """
                    invoke-static { v$bytesRegister }, $EXTENSION_CLASS->rewriteBody([B)[B
                    move-result-object v$bytesRegister
                """,
            )
        }
    }
}
