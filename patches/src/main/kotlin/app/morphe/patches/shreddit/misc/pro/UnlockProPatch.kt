/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shreddit.misc.pro

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Shreddit Pro Lifetime: all 16 erase standards with up to 7 passes, erase verification, " +
        "external and OTG storage, file-system metadata erasure, simultaneous and background jobs, " +
        "passcode and biometric lock, and the dark theme. Removes ads and the Google Play billing connection.",
) {
    compatibleWith(AppCompatibilities.SHREDDIT)

    execute {
        lifetimeLicenseCheckFingerprint(LifetimeTokenFingerprint.method).method.returnEarly(true)
        BillingConnectionFingerprint.matchAll().forEach { it.method.returnEarly() }
    }
}
