/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.uptcl.misc.promotion

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.uptcl.misc.fix.signature.trustInstalledCertificatePatch

@Suppress("unused")
val hideLaunchPromotionPatch = patch(
    name = "Hide launch promotion",
    description = "Hides the promotional banner and video on the launch splash screen and the full-screen offer " +
        "on the home screen.",
) {
    compatibleWith(AppCompatibilities.UPTCL)
    dependsOn(trustInstalledCertificatePatch)

    execute {
        listOf(ShowLaunchSplashFingerprint, ShowLaunchBannerFingerprint, ShowLaunchVideoFingerprint).forEach {
            it.method.returnEarly("false")
        }
        ShowFullScreenOfferFingerprint.method.returnEarly()
    }
}
