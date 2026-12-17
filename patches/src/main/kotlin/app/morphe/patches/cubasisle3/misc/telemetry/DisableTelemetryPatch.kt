/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.cubasisle3.misc.telemetry

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Stops crash reports, sessions and configuration requests from reaching Bugsnag.",
) {
    compatibleWith(AppCompatibilities.CUBASIS_LE_3)

    execute {
        val start = BugsnagStartFingerprint.match()
        val startIndex = start.instructionMatches.single().index

        start.method.apply {
            removeInstruction(startIndex)
            addInstructions(
                startIndex,
                """
                    invoke-static { p0 }, Lcom/bugsnag/android/Configuration;->load(Landroid/content/Context;)Lcom/bugsnag/android/Configuration;
                    move-result-object t0
                    invoke-static {}, Ljava/util/Collections;->emptySet()Ljava/util/Set;
                    move-result-object t1
                    invoke-virtual { t0, t1 }, Lcom/bugsnag/android/Configuration;->setEnabledReleaseStages(Ljava/util/Set;)V
                    new-instance t2, Lcom/bugsnag/android/EndpointConfiguration;
                    const-string t1, ""
                    invoke-direct { t2, t1, t1 }, Lcom/bugsnag/android/EndpointConfiguration;-><init>(Ljava/lang/String;Ljava/lang/String;)V
                    invoke-virtual { t0, t2 }, Lcom/bugsnag/android/Configuration;->setEndpoints(Lcom/bugsnag/android/EndpointConfiguration;)V
                    invoke-static { p0, t0 }, Lcom/bugsnag/android/Bugsnag;->start(Landroid/content/Context;Lcom/bugsnag/android/Configuration;)Lcom/bugsnag/android/Client;
                """,
            )
        }
    }
}
