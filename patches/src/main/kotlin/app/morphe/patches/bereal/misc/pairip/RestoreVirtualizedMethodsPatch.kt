/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.pairip

import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.RestoredMethod
import app.morphe.patches.shared.misc.pairip.VM_RUNNER
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.pairip.restoreVirtualizedMethods

private const val DO_IN_BACKGROUND = "doInBackground"
private const val DO_WORK = "doWork"
private const val ON_RECEIVE = "onReceive"

private const val AUTO_NIGHT_MODE_MANAGER = "Landroidx/appcompat/app/AppCompatDelegateImpl\$AutoNightModeManager;"
private const val AUTO_NIGHT_RECEIVER = "Landroidx/appcompat/app/AppCompatDelegateImpl\$AutoNightModeManager\$1;"
private const val NETWORK_TYPE_OBSERVER = "Landroidx/media3/common/util/NetworkTypeObserver;"
private const val NETWORK_TYPE_RECEIVER = "Landroidx/media3/common/util/NetworkTypeObserver\$Receiver;"
private const val BACKGROUND_STATE_HANDLER = "Landroidx/media3/common/util/BackgroundThreadStateHandler;"
private const val STREAM_VOLUME_MANAGER = "Landroidx/media3/exoplayer/StreamVolumeManager;"
private const val VOLUME_CHANGE_RECEIVER = "Landroidx/media3/exoplayer/StreamVolumeManager\$VolumeChangeReceiver;"
private const val PALETTE_BUILDER = "Landroidx/palette/graphics/Palette\$Builder;"
private const val PALETTE_TASK = "Landroidx/palette/graphics/Palette\$Builder\$1;"
private const val CONSTRAINT_TRACKER = "Landroidx/work/impl/constraints/trackers/BroadcastReceiverConstraintTracker;"
private const val CONSTRAINT_RECEIVER =
    "Landroidx/work/impl/constraints/trackers/BroadcastReceiverConstraintTracker\$broadcastReceiver\$1;"
private const val WORKER_RESULT = "Landroidx/work/ListenableWorker\$Result;"
private const val WORKER_SUCCESS = "Landroidx/work/ListenableWorker\$Result\$Success;"
private const val WORKER_FAILURE = "Landroidx/work/ListenableWorker\$Result\$Failure;"
private const val OFFLINE_PING_SENDER = "Lcom/google/android/gms/ads/internal/offline/buffering/OfflinePingSender;"
private const val REQUIREMENTS_WATCHER = "Lcom/google/android/exoplayer2/scheduler/RequirementsWatcher;"

private val RESTORED_METHODS = listOf(
    RestoredMethod(
        AUTO_NIGHT_RECEIVER, ON_RECEIVE, 3,
        """
            iget-object p0, p0, $AUTO_NIGHT_RECEIVER->a:$AUTO_NIGHT_MODE_MANAGER
            invoke-virtual { p0 }, $AUTO_NIGHT_MODE_MANAGER->d()V
            return-void
        """,
    ),
    RestoredMethod(
        NETWORK_TYPE_RECEIVER, ON_RECEIVE, 5,
        """
            iget-object p2, p0, $NETWORK_TYPE_RECEIVER->this$0:$NETWORK_TYPE_OBSERVER
            invoke-static { p2 }, $NETWORK_TYPE_OBSERVER->access${'$'}100($NETWORK_TYPE_OBSERVER)Ljava/util/concurrent/Executor;
            move-result-object p2
            new-instance v0, Landroidx/media3/common/util/b;
            const/4 v1, 0x0
            invoke-direct { v0, p0, p1, v1 }, Landroidx/media3/common/util/b;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V
            invoke-interface { p2, v0 }, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
            return-void
        """,
    ),
    RestoredMethod(
        VOLUME_CHANGE_RECEIVER, ON_RECEIVE, 4,
        """
            iget-object p1, p0, $VOLUME_CHANGE_RECEIVER->this$0:$STREAM_VOLUME_MANAGER
            invoke-static { p1 }, $STREAM_VOLUME_MANAGER->access${'$'}000($STREAM_VOLUME_MANAGER)$BACKGROUND_STATE_HANDLER
            move-result-object p1
            new-instance p2, Landroidx/media3/exoplayer/a;
            const/4 v0, 0x3
            invoke-direct { p2, p0, v0 }, Landroidx/media3/exoplayer/a;-><init>(Ljava/lang/Object;I)V
            invoke-virtual { p1, p2 }, $BACKGROUND_STATE_HANDLER->runInBackground(Ljava/lang/Runnable;)V
            return-void
        """,
    ),
    RestoredMethod(
        PALETTE_TASK, DO_IN_BACKGROUND, 3,
        """
            :try_start
            iget-object p0, p0, $PALETTE_TASK->b:$PALETTE_BUILDER
            invoke-virtual { p0 }, $PALETTE_BUILDER->b()Landroidx/palette/graphics/Palette;
            move-result-object p0
            :try_end
            .catch Ljava/lang/Exception; {:try_start .. :try_end} :failed
            return-object p0
            :failed
            move-exception p0
            const-string p1, "Palette"
            const-string v0, "Exception thrown during async generate"
            invoke-static { p1, v0, p0 }, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
            const/4 p0, 0x0
            return-object p0
        """,
    ),
    RestoredMethod(
        CONSTRAINT_RECEIVER, ON_RECEIVE, 3,
        """
            iget-object p0, p0, $CONSTRAINT_RECEIVER->a:$CONSTRAINT_TRACKER
            invoke-virtual { p0, p2 }, $CONSTRAINT_TRACKER->f(Landroid/content/Intent;)V
            return-void
        """,
    ),
    RestoredMethod(
        "Landroidx/work/impl/workers/CombineContinuationsWorker;", DO_WORK, 2,
        """
            invoke-virtual { p0 }, Landroidx/work/ListenableWorker;->getInputData()Landroidx/work/Data;
            move-result-object p0
            new-instance v0, $WORKER_SUCCESS
            invoke-direct { v0, p0 }, $WORKER_SUCCESS-><init>(Landroidx/work/Data;)V
            return-object v0
        """,
    ),
    RestoredMethod(
        "Lipl;", ON_RECEIVE, 3,
        """
            invoke-virtual { p0 }, Landroid/content/BroadcastReceiver;->isInitialStickyBroadcast()Z
            move-result p1
            if-nez p1, :done
            iget-object p0, p0, Lipl;->a:$REQUIREMENTS_WATCHER
            invoke-static { p0 }, $REQUIREMENTS_WATCHER->access${'$'}200($REQUIREMENTS_WATCHER)V
            :done
            return-void
        """,
    ),
    RestoredMethod(
        OFFLINE_PING_SENDER, DO_WORK, 1,
        """
            :try_start
            iget-object p0, p0, $OFFLINE_PING_SENDER->zza:Lcom/google/android/gms/internal/ads/zzbzm;
            invoke-interface { p0 }, Lcom/google/android/gms/internal/ads/zzbzm;->zzg()V
            invoke-static { }, $WORKER_RESULT->a()$WORKER_SUCCESS
            move-result-object p0
            :try_end
            .catch Landroid/os/RemoteException; {:try_start .. :try_end} :failed
            return-object p0
            :failed
            new-instance p0, $WORKER_FAILURE
            invoke-direct { p0 }, $WORKER_FAILURE-><init>()V
            return-object p0
        """,
    ),
    RestoredMethod(
        "Lcom/google/android/gms/ads/internal/util/zzcf;", ON_RECEIVE, 3,
        """
            iget-object p0, p0, Lcom/google/android/gms/ads/internal/util/zzcf;->zza:Lcom/google/android/gms/ads/internal/util/zzcg;
            invoke-virtual { p0, p1, p2 }, Lcom/google/android/gms/ads/internal/util/zzcg;->zzd(Landroid/content/Context;Landroid/content/Intent;)V
            return-void
        """,
    ),
    RestoredMethod(
        "Lcom/google/android/gms/ads/internal/util/zzp;", ON_RECEIVE, 3,
        """
            invoke-static { }, Lcom/google/android/gms/ads/internal/util/client/zzl;->zzg()V
            invoke-static { p1 }, Lcom/google/android/gms/ads/internal/util/zzd;->zza(Landroid/content/Context;)V
            return-void
        """,
    ),
    RestoredMethod(
        "Lcom/inmobi/media/Wl;", ON_RECEIVE, 4,
        """
            new-instance p0, Lj7q;
            const/4 v0, 0x7
            invoke-direct { p0, p2, p1, v0 }, Lj7q;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V
            sget-object p1, Lcom/inmobi/media/mk;->h:Ljava/util/concurrent/ExecutorService;
            invoke-interface { p1, p0 }, Ljava/util/concurrent/ExecutorService;->submit(Ljava/lang/Runnable;)Ljava/util/concurrent/Future;
            return-void
        """,
    ),
    RestoredMethod(
        "Lq1r;", DO_IN_BACKGROUND, 2,
        """
            const-string p1, "Retrying sending report..."
            invoke-static { p1 }, Lcom/shakebugs/shake/internal/d4;->c(Ljava/lang/String;)V
            new-instance p1, Ljava/io/File;
            iget-object p0, p0, Lq1r;->a:Ljava/lang/String;
            invoke-direct { p1, p0 }, Ljava/io/File;-><init>(Ljava/lang/String;)V
            invoke-static { p1 }, Lcom/shakebugs/shake/internal/l6;->a(Ljava/io/File;)Lcom/shakebugs/shake/internal/p6;
            move-result-object p0
            return-object p0
        """,
    ),
)

internal val restoreVirtualizedMethodsPatch = patch {
    compatibleWith(AppCompatibilities.BEREAL)

    dependsOn(removePairipVirtualizationPatch)

    execute {
        if (classDefByOrNull(VM_RUNNER) == null) return@execute

        restoreVirtualizedMethods(RESTORED_METHODS)
    }
}
