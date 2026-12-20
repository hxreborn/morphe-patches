/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.radiojavan.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.radiojavan.misc.ads.disableSubscriptionAdFlagsPatch
import app.morphe.patches.radiojavan.shared.subscriptionGetterFingerprint
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks RJ Premium downloads, high quality audio, lyrics, unlimited skips and " +
        "song selection, and hides ads. Requires a signed-in account.",
) {
    compatibleWith(AppCompatibilities.RADIO_JAVAN)

    dependsOn(disableSubscriptionAdFlagsPatch, spoofCertificateHeaderPatch)

    execute {
        fun getter(name: String) = subscriptionGetterFingerprint(name).method

        getter("getSubscription").returnEarly("premium")
        listOf("getAllowSync", "getAllowSyncNewItems", "getAllowLyrics", "getAllowSelectPlay")
            .forEach { getter(it).returnEarly(true) }
        getter("getSkipsLimit").returnEarly(0)
    }
}
