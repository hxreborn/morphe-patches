/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch

internal val pepperDealLinksExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/pepper-deal-links.mpe")
}

internal val pepperPrivacyExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/pepper-privacy.mpe")
}

internal val pepperLocalAlertsExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/pepper-local-alerts.mpe")
}

internal val pepperNavigationBarExtensionPatch = patch {
    dependsOn(sharedGlassNavigationExtensionPatch)
    extendWithLicensed("extensions/hxreborn/pepper-navigation-bar.mpe")
}
