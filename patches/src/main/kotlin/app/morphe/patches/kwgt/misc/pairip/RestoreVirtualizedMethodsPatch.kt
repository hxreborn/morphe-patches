/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.kwgt.misc.pairip

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.RestoredMethod
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.pairip.restoreVirtualizedMethods

private const val CORE_SERVICE = "Lorg/kustom/lib/services/CoreService;"
private const val TRAFFIC_RECEIVER = "Lorg/kustom/lib/services/CoreService${'$'}TrafficReceiver;"
private const val PLUGIN_RECEIVER = "Lorg/kustom/lib/services/CoreService${'$'}PluginReceiver;"
private const val BROADCAST_LISTENER = "Lorg/kustom/lib/music/NotificationService${'$'}BroadcastListener;"
private const val NOTIFICATION_SERVICE = "Lorg/kustom/lib/music/NotificationService;"
private const val KEEP_ALIVE_JOB = "Lorg/kustom/lib/scheduler/KeepAliveJob;"
private const val ON_RECEIVE = "onReceive"
private const val DO_WORK = "doWork"

private val RESTORED_METHODS = listOf(
    RestoredMethod(
        TRAFFIC_RECEIVER,
        ON_RECEIVE,
        7,
        """
                iget-object v0, p0, $TRAFFIC_RECEIVER->this$0:$CORE_SERVICE
                iget-object v1, v0, $CORE_SERVICE->mDisposable:Lio/reactivex/rxjava3/disposables/c;
                new-instance v0, Lorg/kustom/lib/services/i;
                invoke-direct {v0, p0}, Lorg/kustom/lib/services/i;-><init>($TRAFFIC_RECEIVER)V
                invoke-static {v0}, Lio/reactivex/rxjava3/core/r0;->D0(Ljava/util/concurrent/Callable;)Lio/reactivex/rxjava3/core/r0;
                move-result-object v0
                invoke-static {}, Lorg/kustom/lib/q0;->o()Lio/reactivex/rxjava3/core/q0;
                move-result-object v2
                invoke-virtual {v0, v2}, Lio/reactivex/rxjava3/core/r0;->P1(Lio/reactivex/rxjava3/core/q0;)Lio/reactivex/rxjava3/core/r0;
                move-result-object v0
                new-instance v2, Lorg/kustom/lib/services/j;
                invoke-direct {v2}, Lorg/kustom/lib/services/j;-><init>()V
                new-instance v3, Lorg/kustom/lib/services/k;
                invoke-direct {v3, p0}, Lorg/kustom/lib/services/k;-><init>($TRAFFIC_RECEIVER)V
                invoke-virtual {v0, v2, v3}, Lio/reactivex/rxjava3/core/r0;->M1(Lwa/g;Lwa/g;)Lio/reactivex/rxjava3/disposables/e;
                move-result-object v0
                invoke-virtual {v1, v0}, Lio/reactivex/rxjava3/disposables/c;->b(Lio/reactivex/rxjava3/disposables/e;)Z
                return-void
            """,
    ),
    RestoredMethod(
        PLUGIN_RECEIVER,
        ON_RECEIVE,
        6,
        """
                invoke-static {}, $CORE_SERVICE->f()Ljava/lang/String;
                move-result-object v0
                new-instance v1, Ljava/lang/StringBuilder;
                invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V
                const-string v2, "Received BR: "
                invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {p2}, Landroid/content/Intent;->toString()Ljava/lang/String;
                move-result-object v2
                invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
                move-result-object v1
                invoke-static {v0, v1}, Lorg/kustom/lib/p0;->f(Ljava/lang/String;Ljava/lang/String;)V
                iget-object v0, p0, $PLUGIN_RECEIVER->this$0:$CORE_SERVICE
                invoke-static {v0, p2}, $CORE_SERVICE->A(${CORE_SERVICE}Landroid/content/Intent;)V
                return-void
            """,
    ),
    RestoredMethod(
        BROADCAST_LISTENER,
        ON_RECEIVE,
        5,
        """
                invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
                move-result-object v0
                const-string v1, "android.intent.action.SCREEN_OFF"
                invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :done
                iget-object v0, p0, $BROADCAST_LISTENER->this$0:$NOTIFICATION_SERVICE
                const/4 v1, 0x0
                invoke-static {v0, v1}, $NOTIFICATION_SERVICE->h(${NOTIFICATION_SERVICE}Z)V
                :done
                return-void
            """,
    ),
    RestoredMethod(
        KEEP_ALIVE_JOB,
        DO_WORK,
        5,
        """
                :try_start
                sget-object v0, $KEEP_ALIVE_JOB->c:Ljava/lang/String;
                const-string v1, "Keep alive triggered"
                invoke-static {v0, v1}, Lorg/kustom/lib/p0;->f(Ljava/lang/String;Ljava/lang/String;)V
                invoke-virtual {p0}, Landroidx/work/e0;->getApplicationContext()Landroid/content/Context;
                move-result-object v0
                invoke-static {v0}, Lorg/kustom/widget/l;->g(Landroid/content/Context;)V
                invoke-static {}, Landroidx/work/e0${'$'}a;->e()Landroidx/work/e0${'$'}a;
                move-result-object v0
                :try_end
                .catch Ljava/lang/Exception; {:try_start .. :try_end} :failed
                return-object v0
                :failed
                move-exception v0
                sget-object v1, Lorg/kustom/lib/utils/q;->g:Lorg/kustom/lib/utils/q;
                invoke-virtual {p0}, Landroidx/work/e0;->getApplicationContext()Landroid/content/Context;
                move-result-object v2
                invoke-virtual {v1, v2, v0}, Lmd/e;->h(Landroid/content/Context;Ljava/lang/Throwable;)V
                invoke-static {}, Landroidx/work/e0${'$'}a;->a()Landroidx/work/e0${'$'}a;
                move-result-object v0
                return-object v0
            """,
    ),
)

val restoreVirtualizedMethodsPatch = patch {
    compatibleWith(AppCompatibilities.KWGT)

    dependsOn(removePairipVirtualizationPatch)

    execute {
        restoreVirtualizedMethods(RESTORED_METHODS)
    }
}
