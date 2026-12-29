/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.skyla

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.oneweather.misc.settings.markPatchApplied
import app.morphe.patches.oneweather.misc.settings.patchesSettingsPatch
import app.morphe.patches.oneweather.misc.settings.skipWhenOff
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideSkylaPatch: Patch = patch(
    name = "Hide Skyla",
    description = "Hides the Skyla AI assistant, its prompts and the Summarize buttons.",
) {
    dependsOn(patchesSettingsPatch)
    compatibleWith(AppCompatibilities.ONE_WEATHER)

    execute {
        markPatchApplied("hideSkyla", hideSkylaPatch)
        SkylaFeatureEnabledFingerprint.method.addInstructions(
            0,
            """
                ${skipWhenOff("hide_skyla", "stock")}
                const/4 t0, 0x0
                return t0
                :stock
            """,
        )
    }
}
