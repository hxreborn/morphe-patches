/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.networkmanager.misc.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.networkmanager.misc.protection.removeLicenseCheckPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes ads and the ad consent form.",
) {
    compatibleWith(AppCompatibilities.NETWORK_MANAGER)
    dependsOn(removeLicenseCheckPatch)

    execute {
        AdsRemovedOwnedFingerprint.method.returnEarly(true)
    }
}
