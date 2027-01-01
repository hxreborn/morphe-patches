/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.acalendar.notifications

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.argumentRegisters

private const val ANDROID_12 = 31

@Suppress("unused")
val deliverRemindersOnTimePatch = patch(
    name = "Deliver reminders on time",
    description = "Shows event and task reminders at the set minute, even in deep sleep.",
) {
    compatibleWith(AppCompatibilities.ACALENDAR_INEXACT_REMINDERS)

    execute {
        val scheduleExactAlarm = addScheduleExactAlarm()
        scheduleExactEventReminder(scheduleExactAlarm)
        scheduleExactTaskReminder(scheduleExactAlarm)
    }
}

private fun addScheduleExactAlarm(): String {
    val (_, canScheduleExactAlarms, setExactAlarm) = ScheduleSnoozeFingerprint.instructionMatches

    return ScheduleSnoozeFingerprint.classDef.addStaticMethod(
        "hxScheduleExactAlarm",
        listOf(ALARM_MANAGER, PENDING_INTENT, "J"),
        "Z",
        6,
        """
            invoke-static { }, Ljava/lang/System;->currentTimeMillis()J
            move-result-wide v0
            cmp-long v0, p2, v0
            if-lez v0, :not_scheduled
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, $ANDROID_12
            if-lt v0, v1, :schedule
            invoke-static { p0 }, ${canScheduleExactAlarms.methodReference}
            move-result v0
            if-eqz v0, :not_scheduled
            :schedule
            const/4 v0, 0x0
            invoke-static { p0, v0, p2, p3, p1 }, ${setExactAlarm.methodReference}
            const/4 v0, 0x1
            return v0
            :not_scheduled
            const/4 v0, 0x0
            return v0
        """,
    )
}

private fun scheduleExactEventReminder(scheduleExactAlarm: String) = ScheduleEventReminderFingerprint.match().run {
    val inexactAlarm = instructionMatches.last()
    val (alarmManager, _, time, timeHigh, reminder) = inexactAlarm.instruction.argumentRegisters()

    method.addInstructions(
        inexactAlarm.index,
        """
            invoke-static { v$alarmManager, v$reminder, v$time, v$timeHigh }, $scheduleExactAlarm
            move-result t0
            if-nez t0, :scheduled
        """,
        method.returnLabel(),
    )
}

private fun scheduleExactTaskReminder(scheduleExactAlarm: String) = ScheduleDailyNotificationFingerprint.match().run {
    val (_, _, createReminder, reminderResult, inexactAlarm) = instructionMatches
    val intent = createReminder.instruction.argumentRegisters()[2]
    val (context, reminder, time, timeHigh) = inexactAlarm.instruction.argumentRegisters()

    method.addInstructions(
        reminderResult.index + 1,
        """
            const-string t0, "$MIDNIGHT_EXTRA"
            const/4 t1, 0x0
            invoke-virtual { v$intent, t0, t1 }, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z
            move-result t0
            if-nez t0, :midnight
            const-string t0, "alarm"
            invoke-virtual { v$context, t0 }, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
            move-result-object t0
            check-cast t0, $ALARM_MANAGER
            invoke-static { t0, v$reminder, v$time, v$timeHigh }, $scheduleExactAlarm
            move-result t0
            if-nez t0, :scheduled
        """,
        ExternalLabel("midnight", method.getInstruction(reminderResult.index + 1)),
        method.returnLabel(),
    )
}

private fun MutableMethod.returnLabel() = ExternalLabel("scheduled", instructions.last())
