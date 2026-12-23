/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.networkmanager.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.networkmanager.misc.protection.removeLicenseCheckPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium tools such as Network Change Tracer, Bonjour scanner and backup. Tools the app downloads from Play, such as Nmap and the VPN clients, can't download on a standard install.",
) {
    compatibleWith(AppCompatibilities.NETWORK_MANAGER)
    dependsOn(removeLicenseCheckPatch, spoofCertificateHeaderPatch)

    execute {
        PremiumOwnedFingerprint.method.returnEarly(true)
    }
}
