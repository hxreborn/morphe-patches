/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.export

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.snapseed.misc.settings.EXPORT_SIZES
import app.morphe.patches.snapseed.misc.settings.SNAPSEED_EXTENSION_PACKAGE
import app.morphe.patches.snapseed.misc.settings.markPatchApplied
import app.morphe.patches.snapseed.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXPORT_SIZES_CLASS = "${SNAPSEED_EXTENSION_PACKAGE}export/ExportSizes;"

@Suppress("unused")
val exportSizesPatch: Patch = patch(
    name = "More export sizes",
    description = "Adds 2500 px and 3000 px to Image sizing. Choose others from 1080 px to 8000 px in the patches menu.",
) {
    compatibleWith(AppCompatibilities.SNAPSEED)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied(EXPORT_SIZES, exportSizesPatch)
        val (_, names, _, values) = ExportSizeListFingerprint.instructionMatches
        val nameRegister = "v${names.getInstruction<OneRegisterInstruction>().registerA}"
        val valueRegister = "v${values.getInstruction<OneRegisterInstruction>().registerA}"
        ExportSizeListFingerprint.method.addInstructions(
            values.index + 1,
            """
                invoke-static { $nameRegister, $valueRegister }, $EXPORT_SIZES_CLASS->names([Ljava/lang/String;[Ljava/lang/String;)[Ljava/lang/String;
                move-result-object $nameRegister
                invoke-static { $valueRegister }, $EXPORT_SIZES_CLASS->values([Ljava/lang/String;)[Ljava/lang/String;
                move-result-object $valueRegister
            """,
        )
    }
}
