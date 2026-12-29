/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.glassify.misc.clock

import app.morphe.patcher.patch.patch
import app.morphe.patches.idlefish.body
import app.morphe.patches.idlefish.patchedClasses
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import kotlin.test.Test
import kotlin.test.assertEquals

private const val ALARM_TYPE_REGISTER = 4
private const val EXACT_ALARM_REGISTER = 13

private const val WIDGET_ALARMS = """
.class public Lfixture/WidgetAlarms;
.super Ljava/lang/Object;
.method public static schedule(Landroid/content/Context;Ljava/lang/Boolean;)V
.registers 7
invoke-virtual { v1 }, Landroid/os/PowerManager;->isInteractive()Z
move-result p1
and-int/lit8 v2, v1, 0xc
const-wide/32 v3, 0xdbba0
if-eqz v2, :other
if-eqz p1, :schedule
const-wide/32 v3, 0xea60
:schedule
invoke-static { p0, v0, v3, v4, p1 }, Lfixture/WidgetAlarms;->setAlarm(Landroid/content/Context;Landroid/app/AlarmManager;JZ)V
return-void
:other
if-nez p1, :schedule
const-wide/32 v3, 0x1b7740
goto :schedule
.end method
.method public static setAlarm(Landroid/content/Context;Landroid/app/AlarmManager;JZ)V
.registers 14
const-wide/32 v3, 0xea60
cmp-long v3, p2, v3
const/4 v4, 0x0
if-nez v3, :period
const-wide/16 v5, 0x1
goto :set
:period
const-wide/16 v5, 0x2
:set
if-eqz p4, :inexact
invoke-virtual { p1, v4, v5, v6, v0 }, Landroid/app/AlarmManager;->setExactAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V
return-void
:inexact
invoke-virtual { p1, v4, v5, v6, v0 }, Landroid/app/AlarmManager;->setAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V
return-void
.end method
"""

private val redrawOnly = patch { execute { redrawClocksWhenTheScreenTurnsOn() } }

private val patched by lazy { patchedClasses(redrawOnly, listOf(WIDGET_ALARMS)).single() }

private fun patchedBody(name: String) = patched.methods.single { it.name == name }.body()

internal class FixClockWidgetsPatchTest {
    @Test
    fun `clocks keep the minute period whether the screen is on or off`() {
        val body = patchedBody("schedule")
        val periodChoice = body.dropWhile { (it as? WideLiteralInstruction)?.wideLiteral != 900_000L }.take(3)

        assertEquals(listOf(Opcode.CONST_WIDE_32, Opcode.IF_EQZ, Opcode.CONST_WIDE_32), periodChoice.map { it.opcode })
        assertEquals(60_000L, (periodChoice.last() as WideLiteralInstruction).wideLiteral)
    }

    @Test
    fun `only the minute alarm is exact and stops waking the phone`() {
        val body = patchedBody("setAlarm")
        val otherPeriodBranch = body.indexOfFirst { it.opcode == Opcode.IF_NEZ }
        val constants = body.withIndex().filter { it.value.opcode == Opcode.CONST_4 }.map { (index, instruction) ->
            Triple(
                index - otherPeriodBranch,
                (instruction as OneRegisterInstruction).registerA,
                (instruction as WideLiteralInstruction).wideLiteral,
            )
        }

        assertEquals(
            listOf(
                Triple(-1, ALARM_TYPE_REGISTER, 0L),
                Triple(1, ALARM_TYPE_REGISTER, 1L),
                Triple(2, EXACT_ALARM_REGISTER, 1L),
            ),
            constants,
        )
    }
}
