/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.export

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.snapseed.misc.settings.EXPORT_FOLDER
import app.morphe.patches.snapseed.misc.settings.SNAPSEED_EXTENSION_PACKAGE
import app.morphe.patches.snapseed.misc.settings.markPatchApplied
import app.morphe.patches.snapseed.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXPORT_FOLDER_CLASS = "${SNAPSEED_EXTENSION_PACKAGE}export/ExportFolder;"

private fun Fingerprint.replaceFolderWith(getter: String) {
    val (folder) = instructionMatches
    val register = folder.getInstruction<OneRegisterInstruction>().registerA
    method.addInstructions(
        folder.index + 1,
        """
            invoke-static { }, $EXPORT_FOLDER_CLASS->$getter()Ljava/lang/String;
            move-result-object v$register
        """,
    )
}

@Suppress("unused")
val exportFolderPatch: Patch = patch(
    name = "Export folder",
    description = "Saves edited photos, camera shots and layouts to a folder under Pictures that you choose in the " +
        "patches menu.",
) {
    compatibleWith(AppCompatibilities.SNAPSEED)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied(EXPORT_FOLDER, exportFolderPatch)
        ExportRequestFingerprint.replaceFolderWith("path")
        SaveLayoutFingerprint.replaceFolderWith("path")
        CameraFolderFingerprint.replaceFolderWith("pathFromPictures")
    }
}
