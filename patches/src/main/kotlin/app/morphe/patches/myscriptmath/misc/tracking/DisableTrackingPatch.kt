/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.myscriptmath.misc.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.SetCrashlyticsCollectionEnabledFingerprint
import app.morphe.patches.shared.misc.analytics.SurvicateInitFingerprint
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Firebase Analytics, Crashlytics, Firebase Sessions and Survicate surveys from " +
        "collecting usage data.",
) {
    compatibleWith(AppCompatibilities.MYSCRIPT_MATH)

    dependsOn(deactivateFirebaseAnalyticsPatch, disableFirebaseSessionsPatch)

    execute {
        SetCrashlyticsCollectionEnabledFingerprint.method.addInstruction(0, "const/4 p1, 0x0")
        SurvicateInitFingerprint.method.returnEarly()
    }
}
