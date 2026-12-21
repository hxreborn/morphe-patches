/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.rpgcompanion.misc.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes banner, interstitial and rewarded video ads and the ad consent form. " +
        "Cosmetics that cost ad credits can only be bought.",
) {
    compatibleWith(AppCompatibilities.RPG_COMPANION)

    dependsOn(removePairipProtectionPatch)

    execute {
        AppodealInitializeFingerprint.method.returnEarly()
        ConsentRequestInfoUpdateFingerprint.method.returnEarly()
    }
}
