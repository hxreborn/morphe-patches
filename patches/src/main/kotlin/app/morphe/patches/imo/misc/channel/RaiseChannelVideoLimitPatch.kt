/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.channel

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

private const val CHANNEL_VIDEO_MINUTES = 1_440L

@Suppress("unused")
val raiseChannelVideoLimitPatch = patch(
    name = "Raise channel video limit",
    description = "Raises the length limit on videos posted to a channel to 24 hours.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        ChannelVideoDurationFingerprint.method.returnEarly(CHANNEL_VIDEO_MINUTES)
    }
}
