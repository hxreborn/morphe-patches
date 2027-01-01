/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.grammarly.misc.pairip

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.RestoredMethod
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.pairip.restoreVirtualizedMethods

private const val NOTIFICATION_RECEIVER =
    "Lcom/grammarly/widget/service/notification/NotificationActionReceiver;"
private const val INACTIVE_NOTIFICATION_RECEIVER =
    "Lcom/grammarly/widget/service/notification/inactive/InactiveNotificationActionReceiver;"
private const val NOTIFICATIONS = "Lzs8;"
private const val NOTIFICATION_CHANNEL = "Ljx5;"
private const val ASSISTANT = "Lfx5;"
private const val ASSISTANT_SWITCH = "Lzp;"
private const val INACTIVE_NOTIFICATION = "Ltm6;"
private const val SCREEN_STATE_RECEIVER = "Lj6b;"
private const val STATE_FLOW = "Ledc;"
private const val SCREEN_ON = "Lg6b;"
private const val SCREEN_OFF = "Lf6b;"
private const val USER_PRESENT = "Lh6b;"

private val RESTORED_METHODS = listOf(
    RestoredMethod(
        SCREEN_STATE_RECEIVER, "onReceive", 7,
        """
            invoke-virtual { p2 }, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const-string v1, "android.intent.action.SCREEN_ON"
            invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :not_on
            sget-object v1, $SCREEN_ON->a:$SCREEN_ON
            goto :set
            :not_on
            const-string v1, "android.intent.action.SCREEN_OFF"
            invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :not_off
            sget-object v1, $SCREEN_OFF->a:$SCREEN_OFF
            goto :set
            :not_off
            const-string v1, "android.intent.action.USER_PRESENT"
            invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :done
            sget-object v1, $USER_PRESENT->a:$USER_PRESENT
            :set
            iget-object v2, p0, $SCREEN_STATE_RECEIVER->a:$STATE_FLOW
            const/4 v3, 0x0
            invoke-virtual { v2, v3, v1 }, $STATE_FLOW->l(Ljava/lang/Object;Ljava/lang/Object;)Z
            :done
            return-void
        """,
    ),
    RestoredMethod(
        NOTIFICATION_RECEIVER, "onReceive", 8,
        """
            invoke-virtual { p0, p1, p2 }, $NOTIFICATION_RECEIVER->a(Landroid/content/Context;Landroid/content/Intent;)V
            invoke-virtual { p2 }, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const/4 v3, 0x0
            const-string v1, "android.intent.action.LOCALE_CHANGED"
            invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :button
            iget-object v2, p0, $NOTIFICATION_RECEIVER->d:$NOTIFICATION_CHANNEL
            invoke-virtual { v2, v3 }, $NOTIFICATION_CHANNEL->a(Z)V
            return-void
            :button
            const-string v0, "requestAction"
            invoke-virtual { p2, v0 }, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            iget-object v2, p0, $NOTIFICATION_RECEIVER->c:Lnb7;
            iget-object v2, v2, Lnb7;->d:Ljava/lang/Object;
            check-cast v2, $ASSISTANT
            const-string v1, "dismiss"
            invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :switch
            invoke-virtual { v2, v3 }, $ASSISTANT->a(Z)V
            iget-object v2, v2, $ASSISTANT->c:$NOTIFICATIONS
            iget-object v2, v2, $NOTIFICATIONS->b:Landroid/app/NotificationManager;
            const/4 v0, 0x0
            const/16 v1, 0x3ed
            invoke-virtual { v2, v0, v1 }, Landroid/app/NotificationManager;->cancel(Ljava/lang/String;I)V
            return-void
            :switch
            iget-object v2, v2, $ASSISTANT->h:$ASSISTANT_SWITCH
            const-string v1, "grammarlyOff"
            invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :apply
            const/4 v3, 0x1
            const-string v1, "grammarlyOn"
            invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :done
            :apply
            invoke-virtual { v2, v3 }, $ASSISTANT_SWITCH->a(Z)V
            :done
            return-void
        """,
    ),
    RestoredMethod(
        INACTIVE_NOTIFICATION_RECEIVER, "onReceive", 6,
        """
            invoke-virtual { p0, p1, p2 }, $INACTIVE_NOTIFICATION_RECEIVER->a(Landroid/content/Context;Landroid/content/Intent;)V
            const-string v0, "requestAction"
            invoke-virtual { p2, v0 }, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            const-string v1, "dismiss"
            invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :done
            iget-object v2, p0, $INACTIVE_NOTIFICATION_RECEIVER->c:Lnm6;
            iget-object v2, v2, Lnm6;->a:Ljava/lang/Object;
            check-cast v2, $INACTIVE_NOTIFICATION
            iget-object v2, v2, $INACTIVE_NOTIFICATION->a:$NOTIFICATIONS
            iget-object v2, v2, $NOTIFICATIONS->b:Landroid/app/NotificationManager;
            const-string v0, "inactive"
            const/16 v1, 0x3ee
            invoke-virtual { v2, v0, v1 }, Landroid/app/NotificationManager;->cancel(Ljava/lang/String;I)V
            :done
            return-void
        """,
    ),
)

internal val restoreVirtualizedMethodsPatch = patch {
    compatibleWith(AppCompatibilities.GRAMMARLY)
    dependsOn(removePairipVirtualizationPatch)

    execute { restoreVirtualizedMethods(RESTORED_METHODS) }
}
