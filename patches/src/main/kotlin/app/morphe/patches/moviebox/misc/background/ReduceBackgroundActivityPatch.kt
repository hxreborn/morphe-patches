/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moviebox.misc.background

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.moviebox.misc.playback.playbackPatch
import app.morphe.patches.moviebox.misc.settings.markPatchApplied
import app.morphe.patches.moviebox.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ijiami.editIjiamiPayload
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val PUSH_WORKER_SCHEDULER = "Lcom/transsion/mpush/core/trigger/PushWorker\$a;"
private const val PUSH_SDK_CONFIG = "Lcom/transsion/mpush/core/config/PushSdkConfig;"
private const val NETWORK_REPORT_SCHEDULER = "Lcom/transsion/startup/work/a;"

private const val STOPPED_WORKERS_ASSET = "assets/hx_stopped_workers"

private val STOPPED_WORKERS = listOf(
    "com.transsion.mpush.core.trigger.PushWorker",
    "com.transsion.startup.work.NetworkDataSourceWorker",
    "com.wecloud.load.lib.ExitCheckWorker",
)

@Suppress("unused")
val reduceBackgroundActivityPatch: Patch = patch(
    name = "Reduce background activity",
    description = "Stops the push poller, the network report and the notification refresh service from " +
        "waking MovieBox in the background. Downloads keep running.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(reduceBackgroundActivityPatch)

        editIjiamiPayload {
            method(PUSH_WORKER_SCHEDULER, "a").returnEarly()
            method(NETWORK_REPORT_SCHEDULER, "a").returnEarly()
            method(PUSH_SDK_CONFIG, "getEnableRefresh").returnEarly(false)
        }
        resourceFile(STOPPED_WORKERS_ASSET, copy = false).writeText(STOPPED_WORKERS.joinToString("\n", postfix = "\n"))
    }
}
