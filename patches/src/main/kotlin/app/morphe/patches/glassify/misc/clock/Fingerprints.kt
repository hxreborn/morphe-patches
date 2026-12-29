/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.glassify.misc.clock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private const val MINUTE_MS = 60_000L
private const val SCREEN_OFF_PERIOD_MS = 900_000L

internal object ClockPeriodFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/Boolean;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/os/PowerManager;", name = "isInteractive"),
        literal(SCREEN_OFF_PERIOD_MS),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        literal(MINUTE_MS, location = MatchAfterImmediately()),
    ),
)

internal object WidgetAlarmFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/app/AlarmManager;", "J", "Z"),
    filters = listOf(
        literal(MINUTE_MS),
        opcode(Opcode.CMP_LONG, location = MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ),
        methodCall(definingClass = "Landroid/app/AlarmManager;", name = "setExactAndAllowWhileIdle"),
        methodCall(definingClass = "Landroid/app/AlarmManager;", name = "setAndAllowWhileIdle"),
    ),
)
