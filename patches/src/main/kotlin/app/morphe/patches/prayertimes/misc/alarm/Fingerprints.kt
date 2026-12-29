/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.prayertimes.misc.alarm

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal object AlarmReceivedFingerprint : Fingerprint(
    definingClass = "Lcom/angga/ahisab/alarm/receivers/AlarmReceiver;",
    name = "onReceive",
    filters = listOf(string("START")),
)

internal object ScheduleNextAlarmFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Z"),
    strings = listOf("is_alarm_", "before_reminder_", "last_build_alarm"),
)
