/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.internetspeedmeter.statusbar

import app.morphe.patches.idlefish.body
import app.morphe.patches.idlefish.patchedClasses
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import kotlin.test.Test
import kotlin.test.assertEquals

private const val CREATE_CHANNEL =
    "Landroid/app/NotificationManager;->createNotificationChannel(Landroid/app/NotificationChannel;)V"

private fun channelCreator(name: String, channelId: String) = """
.class public Lfixture/$name;
.super Ljava/lang/Object;
.method public static create(Landroid/app/NotificationManager;)V
.registers 5
new-instance v0, Landroid/app/NotificationChannel;
const-string v1, "$channelId"
const/4 v2, 0x2
invoke-direct {v0, v1, v1, v2}, Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V
invoke-virtual {p0, v0}, $CREATE_CHANNEL
return-void
.end method
"""

private const val NOTIFICATION_BUILDER = """
.class public Lfixture/SpeedNotification;
.super Ljava/lang/Object;
.method public static create(Landroid/app/NotificationManager;Landroid/app/NotificationChannel;Landroid/content/Context;)Ljava/lang/Object;
.registers 5
const-string v0, "show_lockscreen_v2"
invoke-virtual {p0, p1}, $CREATE_CHANNEL
new-instance v1, Landroid/app/Notification${'$'}Builder;
invoke-direct {v1, p2, v0}, Landroid/app/Notification${'$'}Builder;-><init>(Landroid/content/Context;Ljava/lang/String;)V
return-object v1
.end method
"""

private const val CHANNEL_LOOKUP = """
.class public Lfixture/ChannelLookup;
.super Ljava/lang/Object;
.method public static find(Landroid/app/NotificationManager;)Landroid/app/NotificationChannel;
.registers 2
const-string v0, "hide_lockscreen_v2"
invoke-virtual {p0, v0}, Landroid/app/NotificationManager;->getNotificationChannel(Ljava/lang/String;)Landroid/app/NotificationChannel;
move-result-object v0
return-object v0
.end method
"""

internal class FixStatusBarSpeedPatchTest {
    private val patched by lazy {
        patchedClasses(
            showSpeedChannelsInStatusBarPatch,
            listOf(
                channelCreator("ServiceChannel", "show_lockscreen_v2"),
                channelCreator("HiddenChannel", "hide_lockscreen_v2"),
                channelCreator("AdviceChannel", "foreground_service"),
                NOTIFICATION_BUILDER,
                CHANNEL_LOOKUP,
            ),
        ).associateBy { it.type.removePrefix("Lfixture/").removeSuffix(";") }
    }

    private fun ClassDef.references() = methods.single().body().filterIsInstance<ReferenceInstruction>().map { it.reference }

    private fun channelIds(name: String) =
        patched.getValue(name).references().filterIsInstance<StringReference>().map { it.string }

    private fun calls(name: String) =
        patched.getValue(name).references().filterIsInstance<MethodReference>().map { it.name }

    @Test
    fun `create both speed channels through the extension`() {
        assertEquals("replaceSilentChannels", calls("ServiceChannel").last())
        assertEquals("replaceSilentChannels", calls("HiddenChannel").last())
        assertEquals("replaceSilentChannels", calls("SpeedNotification").first())
    }

    @Test
    fun `give every speed channel use the new id`() {
        assertEquals(listOf("show_lockscreen_status_bar"), channelIds("ServiceChannel"))
        assertEquals(listOf("show_lockscreen_status_bar"), channelIds("SpeedNotification"))
        assertEquals(listOf("hide_lockscreen_status_bar"), channelIds("HiddenChannel"))
        assertEquals(listOf("hide_lockscreen_status_bar"), channelIds("ChannelLookup"))
    }

    @Test
    fun `alert only once for the speed notification`() {
        assertEquals("setOnlyAlertOnce", calls("SpeedNotification").last())
    }

    @Test
    fun `keep the other channel`() {
        assertEquals(listOf("foreground_service"), channelIds("AdviceChannel"))
        assertEquals("createNotificationChannel", calls("AdviceChannel").last())
    }
}
