/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.rise.misc.telemetry

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val disableUsageTrackingPatch = patch(
    name = "Disable usage tracking",
    description = "Stops app usage events from being uploaded. " +
        "Local usage tracking remains enabled.",
) {
    compatibleWith(AppCompatibilities.RISE)

    execute {
        val eventType = UsageEventToStringFingerprint.match().originalClassDef.type

        usageEventMapFingerprint(eventType).method
            .addInstructions(
                0,
                """
                    new-instance v0, Ljava/util/ArrayList;
                    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                    return-object v0
                """,
            )
    }
}
