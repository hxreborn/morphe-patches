/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ultimea.misc.controls

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.ultimea.misc.settings.patchesSettingsPatch
import app.morphe.patches.ultimea.misc.settings.markPatchApplied

@Suppress("unused")
val xupmixPatch: Patch = patch(
    name = "Xupmix",
    description = "Enables Xupmix control on Poseidon D80.",
) {
    compatibleWith(AppCompatibilities.ULTIMEA)
    availability(requireArm64)
    dependsOn(patchesSettingsPatch, xupmixReadbackPatch)
    execute { markPatchApplied("xupmix", xupmixPatch) }
}
