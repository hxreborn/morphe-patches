/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.acalendar.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val ALARM_MANAGER = "Landroid/app/AlarmManager;"
internal const val PENDING_INTENT = "Landroid/app/PendingIntent;"
internal const val MIDNIGHT_EXTRA = "EXTRA_MIDNIGHT"

private const val CONTEXT = "Landroid/content/Context;"

private val alarmParameters = listOf(ALARM_MANAGER, "I", "J", PENDING_INTENT)

internal object ScheduleSnoozeFingerprint : Fingerprint(
    returnType = "V",
    isStatic = true,
    filters = listOf(
        string("acalendar.SNOOZE_SHOW"),
        methodCall(parameters = listOf(ALARM_MANAGER), returnType = "Z"),
        methodCall(parameters = alarmParameters, returnType = "V"),
    ),
)

internal object ScheduleEventReminderFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(CONTEXT, "J"),
    isStatic = true,
    filters = listOf(
        string("acalendar.EVENT_REMINDER"),
        methodCall(parameters = alarmParameters, returnType = "V"),
    ),
)

internal object ScheduleDailyNotificationFingerprint : Fingerprint(
    returnType = "V",
    isStatic = true,
    filters = listOf(
        string("extra_timed"),
        string(MIDNIGHT_EXTRA),
        methodCall(definingClass = PENDING_INTENT, name = "getBroadcast"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(parameters = listOf(CONTEXT, PENDING_INTENT, "J"), returnType = "V"),
    ),
)
