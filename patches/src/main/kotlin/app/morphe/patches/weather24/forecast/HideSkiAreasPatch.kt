/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.weather24.forecast

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val hideSkiAreasPatch = patch(
    name = "Hide ski areas",
    description = "Hides the ski areas and the ski button on the forecast page.",
    default = false,
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.WEATHER24)

    execute {
        StoreSkiAreasFingerprint.method.addInstruction(0, "const/4 p1, 0x0")
    }
}
