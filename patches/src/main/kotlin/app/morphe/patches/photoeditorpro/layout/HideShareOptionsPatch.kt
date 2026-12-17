/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.photoeditorpro.layout

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.photoeditorpro.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.photoeditorpro.shared.EXTENSION_PACKAGE
import app.morphe.patches.photoeditorpro.shared.markPatchInstalled
import app.morphe.patches.photoeditorpro.shared.markPatchMetadata
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import app.morphe.patches.shared.misc.extension.photoeditorproHideShareOptionsExtensionPatch

private const val RESULT_SCREEN_CLASS = "$EXTENSION_PACKAGE/share/ResultScreen;"

@Suppress("unused")
val hideShareOptionsPatch: Patch = patch(
    name = "Hide share options",
    description = "Removes share buttons from the save screen and centers the saved photo.",
) {
    dependsOn(photoeditorproHideShareOptionsExtensionPatch)
    compatibleWith(AppCompatibilities.PHOTO_EDITOR_PRO)
    dependsOn(spoofSignaturePatch)

    execute {
        markPatchMetadata("hideShareOptions", hideShareOptionsPatch)
        SHARE_ROW_FINGERPRINTS.forEach { fingerprint ->
            val match = fingerprint.match()
            val setAdapterCall = match.instructionMatches.single()
            val shareRowRegister = setAdapterCall.getInstruction<FiveRegisterInstruction>().registerC

            match.method.addInstruction(
                setAdapterCall.index + 1,
                "invoke-static { v$shareRowRegister }, " +
                    "$RESULT_SCREEN_CLASS->hideShareRowAndCenterPreview(Landroid/view/View;)V",
            )
        }
        markPatchInstalled("pep_hide_share")
    }
}
