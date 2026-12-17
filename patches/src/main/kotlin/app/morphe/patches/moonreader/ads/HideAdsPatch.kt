/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moonreader.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Hides full-screen ads and the Remove ads button in the side menu.",
) {
    compatibleWith(AppCompatibilities.MOON_READER)

    execute {
        DisableAdsFingerprint.method.returnEarly(true)
        CanShowAdsFingerprint.method.returnEarly(false)
    }
}
