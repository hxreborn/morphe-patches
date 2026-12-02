/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val lumoUnlockPremiumExtensionPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch)
    extendWith("extensions/hxreborn/lumo-unlock-premium.mpe")
}

internal val lumoFixInputSpacingExtensionPatch =
    extensionPayload("lumo-fix-input-spacing", morpheLibraryCoreExtensionPatch)
