/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.analytics

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Stops usage, performance and crash reports to Google.",
) {
    compatibleWith(AppCompatibilities.SNAPSEED)

    execute {
        SendLogEventFingerprint.method.removeInstruction(
            SendLogEventFingerprint.instructionMatches.first().index,
        )
    }
}
