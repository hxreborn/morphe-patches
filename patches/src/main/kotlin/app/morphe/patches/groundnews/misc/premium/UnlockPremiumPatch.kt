/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.groundnews.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val UNLIMITED_FEATURE_LIMIT = -1
private const val VANTAGE_SUBSCRIPTION_STATUS = "vantage"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium features.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.GROUND_NEWS)

    execute {
        UserSubscriptionStatusFingerprint.method.returnEarly(VANTAGE_SUBSCRIPTION_STATUS)
        ServerSubscriptionStatusFingerprint.method.returnEarly(VANTAGE_SUBSCRIPTION_STATUS)
        PaidFeatureEnabledFingerprint.method.returnEarly(true)
        PaidFeatureLimitFingerprint.method.returnEarly(UNLIMITED_FEATURE_LIMIT)
        CoverageFilterLockedFingerprint.method.returnEarly(false)
    }
}
