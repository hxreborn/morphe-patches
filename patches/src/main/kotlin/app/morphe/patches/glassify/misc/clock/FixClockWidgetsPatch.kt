/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.glassify.misc.clock

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.glassify.misc.sync.markWidgetSyncAttestedPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val ALARM_TYPE_RTC = 1
private const val EXACT_ALARM_PARAMETER = "p4"

@Suppress("unused")
val fixClockWidgetsPatch = patch(
    name = "Fix clock widgets",
    description = "Updates clock widgets when the screen turns on, even with Live updates off.",
) {
    compatibleWith(AppCompatibilities.GLASSIFY)

    dependsOn(removePairipProtectionPatch, markWidgetSyncAttestedPatch)

    execute {
        redrawClocksWhenTheScreenTurnsOn()
    }
}

internal fun redrawClocksWhenTheScreenTurnsOn() {
    ClockPeriodFingerprint.let {
        val (_, _, _, screenOffBranch) = it.instructionMatches
        it.method.removeInstruction(screenOffBranch.index)
    }

    WidgetAlarmFingerprint.let {
        val (_, _, otherPeriodBranch, exactAlarm) = it.instructionMatches
        val alarmType = it.method.getInstruction<FiveRegisterInstruction>(exactAlarm.index).registerD
        it.method.addInstructions(
            otherPeriodBranch.index + 1,
            """
                const/4 v$alarmType, 0x$ALARM_TYPE_RTC
                const/4 $EXACT_ALARM_PARAMETER, 0x1
            """,
        )
    }
}
