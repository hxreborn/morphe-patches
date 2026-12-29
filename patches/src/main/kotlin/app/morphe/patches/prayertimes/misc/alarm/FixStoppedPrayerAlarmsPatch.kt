/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.prayertimes.misc.alarm

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val fixStoppedPrayerAlarmsPatch = patch(
    name = "Fix stopped prayer alarms",
    description = "Schedules the next prayer alarm even when the current one fails to start.",
) {
    compatibleWith(AppCompatibilities.PRAYER_TIMES)

    execute {
        val (startAction) = AlarmReceivedFingerprint.match().instructionMatches
        AlarmReceivedFingerprint.method.addInstructions(
            startAction.index,
            """
                const/4 t0, 0x0
                invoke-static {p1, t0}, ${ScheduleNextAlarmFingerprint.method}
            """,
        )
    }
}
