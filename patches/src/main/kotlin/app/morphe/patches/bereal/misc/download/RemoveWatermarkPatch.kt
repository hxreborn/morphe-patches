/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.download

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

private const val EXTENSION_CLASS = "${BEREAL_EXTENSION_PACKAGE}download/DownloadWatermark;"

@Suppress("unused")
val removeWatermarkPatch: Patch = patch(
    name = "Remove watermark",
    description = "Saves downloaded BeReals at full size without the BeReal logo.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched(EXTENSION_CLASS, removeWatermarkPatch)

        val method = DownloadImageFingerprint.method
        method.addInstructions(
            0,
            """
                invoke-static { }, $EXTENSION_CLASS->removeLogo()Z
                move-result v0
                if-eqz v0, :keep
                return-object p1
            """,
            ExternalLabel("keep", method.getInstruction(0)),
        )
    }
}
