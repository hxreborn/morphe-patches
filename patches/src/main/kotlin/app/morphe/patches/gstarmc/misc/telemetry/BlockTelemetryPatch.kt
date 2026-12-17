/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gstarmc.misc.telemetry

import app.morphe.patcher.patch.patch
import app.morphe.patches.gstarmc.misc.jiagu.enableRuntimeFeature
import app.morphe.patches.gstarmc.misc.jiagu.jiaguRuntimePatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val blockTelemetryPatch = patch(
    name = "Block telemetry",
    description = "Blocks the Umeng, ByteDance and ad network analytics endpoints.",
) {
    compatibleWith(AppCompatibilities.DWG_FASTVIEW)
    dependsOn(jiaguRuntimePatch)

    execute {
        enableRuntimeFeature("telemetry")
    }
}
