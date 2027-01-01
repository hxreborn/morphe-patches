/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes splash, chat list, story and end-of-call ads, and skips the ad consent form.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        ShouldShowAdFingerprint.matchAll(2..2).forEach { it.method.returnEarly(false) }
        listOf(ConsentSdkAvailabilityFingerprint, AdSdkStartFingerprint).forEach { it.method.returnEarly(false) }
    }
}
