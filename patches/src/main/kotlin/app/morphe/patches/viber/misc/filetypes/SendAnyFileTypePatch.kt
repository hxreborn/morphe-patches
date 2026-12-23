/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.filetypes

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.shared.markPatchApplied
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val sendAnyFileTypePatch: Patch = patch(
    name = "Send any file type",
    description = "Lets you pick and send files of any type, such as APK files, from the Send file browser " +
        "and from other apps.",
    default = false,
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch)

    execute {
        markPatchApplied("sendAnyFileType", sendAnyFileTypePatch)
        BlockedFileExtensionsFingerprint.match().apply {
            val store = instructionMatches.last().index
            val register = method.getInstruction<OneRegisterInstruction>(store).registerA
            method.addInstructions(
                store,
                """
                    const/4 v$register, 0x0
                    new-array v$register, v$register, [Ljava/lang/String;
                """,
            )
        }
    }
}
