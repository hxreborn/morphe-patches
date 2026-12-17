/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.graphmessenger.misc.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.graphmessenger.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Firebase Analytics and AppMetrica from collecting and sending usage data.",
) {
    compatibleWith(AppCompatibilities.GRAPH_MESSENGER)
    availability(requireArm64)

    dependsOn(spoofSignaturePatch, disableAnalyticsCollectionPatch)

    execute {
        val activate = AppMetricaActivateFingerprint.match()
        val afterActivate = activate.instructionMatches.single().index + 1
        activate.method.addInstructions(
            afterActivate,
            """
                const/4 t0, 0x0
                invoke-static { t0 }, Lio/appmetrica/analytics/AppMetrica;->setDataSendingEnabled(Z)V
            """,
        )
    }
}
