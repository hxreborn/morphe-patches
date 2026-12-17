/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.apnatunnel.misc.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.apnatunnel.misc.signature.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ads.ConsentInfoUpdateFingerprint

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes app open, banner and interstitial ads and the ad consent form.",
) {
    compatibleWith(AppCompatibilities.APNA_TUNNEL_LITE)

    dependsOn(spoofSignaturePatch)

    execute {
        AdLoadFingerprint.method.returnEarly()
        ConsentInfoUpdateFingerprint.method.returnEarly()
    }
}
