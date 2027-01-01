/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.misc.tracking

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.botim.misc.settings.markPatchApplied
import app.morphe.patches.botim.misc.settings.patchesSettingsPatch
import app.morphe.patches.botim.misc.signin.fixSignInPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.AdjustInitFingerprint
import app.morphe.patches.shared.misc.analytics.disableFirebaseCollectionPatch

private val NAMED_OPEN_MEASUREMENT_COPIES = 2..2
private val OBFUSCATED_OPEN_MEASUREMENT_COPIES = 3..3

@Suppress("unused")
val disableTrackingPatch: Patch = patch(
    name = "Disable tracking",
    description = "Stops Firebase Analytics, Crashlytics, Adjust, MoEngage, Amplitude, Huawei analytics, " +
        "ad measurement and botim's own screen and tap tracking.",
) {
    compatibleWith(AppCompatibilities.BOTIM)

    dependsOn(
        fixSignInPatch,
        disableFirebaseCollectionPatch,
        patchesSettingsPatch,
    )

    execute {
        markPatchApplied("disableTracking", disableTrackingPatch)

        AdjustInitFingerprint.method.returnEarly()
        MoEngageInitFingerprint.method.returnEarly()
        AmplitudeInitFingerprint.method.returnEarly()
        TrackEventFingerprint.method.returnEarly()
        CrashlyticsEnableCollectionFingerprint.method.returnEarly()
        HuaweiAnalyticsInitFingerprint.method.returnEarly()

        OpenMeasurementActivateFingerprint.matchAll(NAMED_OPEN_MEASUREMENT_COPIES).forEach { it.method.returnEarly() }
        ObfuscatedOpenMeasurementActivateFingerprint.matchAll(OBFUSCATED_OPEN_MEASUREMENT_COPIES)
            .forEach { it.method.returnEarly() }
        GoogleOpenMeasurementActivateFingerprint.method.run {
            if (returnType == "V") returnEarly() else returnEarly(null)
        }
    }
}
