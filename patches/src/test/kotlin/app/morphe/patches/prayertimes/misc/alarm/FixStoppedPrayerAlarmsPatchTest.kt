/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.prayertimes.misc.alarm

import app.morphe.patches.idlefish.body
import app.morphe.patches.idlefish.describe
import app.morphe.patches.idlefish.patchedClasses
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val RECEIVER_CLASS = "Lcom/angga/ahisab/alarm/receivers/AlarmReceiver;"

private const val SCHEDULE_NEXT = "Lfixture/Alarms;->scheduleNext(Landroid/content/Context;Z)V"

private const val START_SERVICE = "Lfixture/Services;->start(Landroid/content/Context;Landroid/content/Intent;)V"

private val RECEIVER = """
    .class public final $RECEIVER_CLASS
    .super Landroid/content/BroadcastReceiver;
    .method public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V
        .registers 5
        const-string v0, "STOP"
        invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
        move-result-object v1
        invoke-virtual {v0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :start
        return-void
        :start
        const-string v0, "START"
        invoke-virtual {p2, v0}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;
        :try_start
        invoke-static {p1, p2}, $START_SERVICE
        :try_end
        .catch Ljava/lang/RuntimeException; {:try_start .. :try_end} :failed
        return-void
        :failed
        move-exception p1
        return-void
    .end method
""".trimIndent()

private val ALARMS = """
    .class public abstract Lfixture/Alarms;
    .super Ljava/lang/Object;
    .method public static scheduleNext(Landroid/content/Context;Z)V
        .registers 3
        const-string v0, "is_alarm_"
        const-string v0, "before_reminder_"
        const-string v0, "last_build_alarm"
        return-void
    .end method
    .method public static scheduleReminders(Landroid/content/Context;Z)V
        .registers 3
        const-string v0, "last_build_alarm"
        return-void
    .end method
""".trimIndent()

class FixStoppedPrayerAlarmsPatchTest {
    private val received = patchedClasses(fixStoppedPrayerAlarmsPatch, listOf(RECEIVER, ALARMS))
        .single { it.type == RECEIVER_CLASS }.methods.single { it.name == "onReceive" }.body()

    private val scheduleCall = indexOfCall(SCHEDULE_NEXT)

    private val serviceStart = indexOfCall(START_SERVICE)

    private fun indexOfCall(method: String) = received.indices.single { received[it].describe().endsWith(method) }

    @Test
    fun `schedules the next alarm before the service starts`() {
        assertTrue(scheduleCall < serviceStart)
    }

    @Test
    fun `schedules nothing when the alarm is stopped`() {
        assertTrue(scheduleCall > received.indexOfFirst { it.opcode == Opcode.RETURN_VOID })
    }

    @Test
    fun `passes the service context and leaves auto silent alarms alone`() {
        val call = received[scheduleCall] as FiveRegisterInstruction
        val rebuildAutoSilent = received[scheduleCall - 1]

        assertEquals((received[serviceStart] as FiveRegisterInstruction).registerC, call.registerC)
        assertEquals((rebuildAutoSilent as OneRegisterInstruction).registerA, call.registerD)
        assertEquals(0, (rebuildAutoSilent as NarrowLiteralInstruction).narrowLiteral)
    }
}
