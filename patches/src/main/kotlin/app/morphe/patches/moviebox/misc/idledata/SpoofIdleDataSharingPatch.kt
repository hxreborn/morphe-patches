/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moviebox.misc.idledata

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.moviebox.misc.playback.playbackPatch
import app.morphe.patches.moviebox.misc.settings.markPatchApplied
import app.morphe.patches.moviebox.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ijiami.editIjiamiPayload
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val DYNAMIC_SO_LOAD_MANAGER = "Lcom/wecloud/load/lib/DySoLoadManager;"
private const val SPOOF_MARKER_ASSET = "assets/hx_spoof_idle_data"
private const val SPOOF_MARKER_CONTENT = "spoofed"

@Suppress("unused")
val spoofIdleDataSharingPatch: Patch = patch(
    name = "Spoof idle data sharing",
    description = "Tells MovieBox servers that Idle Data Sharing is on while the proxy service behind it " +
        "never loads, so no one else's traffic goes through your connection.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(spoofIdleDataSharingPatch)
        resourceFile(SPOOF_MARKER_ASSET, copy = false).writeText(SPOOF_MARKER_CONTENT)

        editIjiamiPayload {
            method(DYNAMIC_SO_LOAD_MANAGER, "c").returnEarly()
        }
    }
}
