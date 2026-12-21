/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moviebox.misc.permanentnotification

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.moviebox.misc.playback.playbackPatch
import app.morphe.patches.moviebox.misc.settings.markPatchApplied
import app.morphe.patches.moviebox.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ijiami.editIjiamiPayload
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val PERMANENT_CONFIG = "Lcom/transsion/mpush/core/config/PermanentConfig;"

@Suppress("unused")
val hidePermanentNotificationPatch: Patch = patch(
    name = "Hide permanent notification",
    description = "Hides the permanent notification.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(hidePermanentNotificationPatch)

        editIjiamiPayload {
            method(PERMANENT_CONFIG, "getEnable").returnEarly(false)
        }
    }
}
