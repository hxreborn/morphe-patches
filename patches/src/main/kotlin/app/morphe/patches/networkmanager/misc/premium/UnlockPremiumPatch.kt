/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.networkmanager.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.networkmanager.misc.protection.removeLicenseCheckPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium tools such as Network Change Tracer, Bonjour scanner and backup. Tools the app downloads from Play, such as Nmap and the VPN clients, can't download on a standard install.",
) {
    compatibleWith(AppCompatibilities.NETWORK_MANAGER)
    dependsOn(removeLicenseCheckPatch)

    execute {
        PremiumOwnedFingerprint.method.returnEarly(true)
    }
}
