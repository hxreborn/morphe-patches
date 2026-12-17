/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val lumoUnlockPremiumExtensionPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch)
    extendWithLicensed("extensions/hxreborn/lumo-unlock-premium.mpe")
}

internal val lumoFixInputSpacingExtensionPatch =
    extensionPayload("lumo-fix-input-spacing", morpheLibraryCoreExtensionPatch)
