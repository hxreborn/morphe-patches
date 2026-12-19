/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.anytracker.misc.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val disableTrackingPatch: Patch = patch(
    name = "Disable tracking",
    description = "Stops Firebase Analytics and Crashlytics from collecting usage data and crash reports.",
) {
    compatibleWith(AppCompatibilities.ANYTRACKER)

    dependsOn(
        disableAnalyticsCollectionPatch,
        deactivateFirebaseAnalyticsPatch,
        disableCrashlyticsCollectionPatch,
        disableFirebaseSessionsPatch,
    )

    execute {
        val start = CollectionEnabledFingerprint.match()
        start.instructionMatches.map { it.index }.sortedDescending().forEach { index ->
            val enabled = start.method.getInstruction<FiveRegisterInstruction>(index).registerD
            start.method.addInstruction(index, "const/4 v$enabled, 0x0")
        }
    }
}
