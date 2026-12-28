/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.weather24.forecast

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.patches.weather24.misc.settings.HIDE_SKI_AREAS
import app.morphe.patches.weather24.misc.settings.clearArgument
import app.morphe.patches.weather24.misc.settings.markPatchApplied
import app.morphe.patches.weather24.misc.settings.patchesSettingsPatch

@Suppress("unused")
val hideSkiAreasPatch: Patch = patch(
    name = "Hide ski areas",
    description = "Hides the ski areas and the ski button on the forecast page.",
) {
    dependsOn(spoofCertificateHeaderPatch, patchesSettingsPatch)
    compatibleWith(AppCompatibilities.WEATHER24)

    execute {
        markPatchApplied("hideSkiAreas", hideSkiAreasPatch)
        StoreSkiAreasFingerprint.method.clearArgument("p1", HIDE_SKI_AREAS)
    }
}
