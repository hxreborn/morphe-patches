/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.tracking

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.DEEPSEEK_SETTINGS_CLASS
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.kotlin.returnUnitEarlyWhen

private const val DISABLE_TRACKING_CALL = "$DEEPSEEK_SETTINGS_CLASS->disableTracking()Z"

@Suppress("unused")
val disableTrackingPatch: Patch = patch(
    name = "Disable tracking",
    description = "Stops DeepSeek from starting its AppLog and APMPlus analytics and from uploading its own " +
        "telemetry batches.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("disableTracking", disableTrackingPatch)

        returnUnitEarlyWhen(AnalyticsInitGateFingerprint.method, DISABLE_TRACKING_CALL)
        returnUnitEarlyWhen(TelemetryBatchUploadFingerprint.method, DISABLE_TRACKING_CALL)
    }
}
