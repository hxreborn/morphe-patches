/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.playerpro.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes the banner, video player and full-screen ads, the ad consent form and the trial expired dialog.",
) {
    compatibleWith(AppCompatibilities.PLAYER_PRO)

    execute {
        TrialExpiredCheckFingerprint.matchAll(2..2).forEach { it.method.returnEarly(false) }
    }
}
