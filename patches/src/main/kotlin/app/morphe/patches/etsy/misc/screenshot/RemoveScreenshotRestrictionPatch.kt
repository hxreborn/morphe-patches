/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.etsy.misc.screenshot

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removeScreenshotRestrictionPatch = patch(
    name = "Remove screenshot restriction",
    description = "Allows screenshots and screen recording of checkout and the order confirmation.",
    default = false,
) {
    compatibleWith(AppCompatibilities.ETSY)

    execute {
        CheckoutScreenshotsAllowedFingerprint.method.returnEarly(true)
    }
}
