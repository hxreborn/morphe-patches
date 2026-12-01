/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch

internal val pepperDealLinksExtensionPatch = patch {
    extendWith("extensions/hxreborn/pepper-deal-links.mpe")
}

internal val pepperPrivacyExtensionPatch = patch {
    extendWith("extensions/hxreborn/pepper-privacy.mpe")
}

internal val pepperLocalAlertsExtensionPatch = patch {
    extendWith("extensions/hxreborn/pepper-local-alerts.mpe")
}

internal val pepperNavigationBarExtensionPatch = patch {
    dependsOn(sharedGlassNavigationExtensionPatch)
    extendWith("extensions/hxreborn/pepper-navigation-bar.mpe")
}
