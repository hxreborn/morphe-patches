/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.spikestats.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removeFullScreenAdsPatch = patch(
    name = "Remove full-screen ads",
    description = "Removes the full-screen ads shown when opening a match.",
) {
    compatibleWith(AppCompatibilities.SPIKE_STATS)

    execute {
        LoadMatchInterstitialFingerprint.method.returnEarly()
    }
}
