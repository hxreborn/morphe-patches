/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.musicoletcastplugin.misc.protection

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch

@Suppress("unused")
val removeAppProtectionPatch = patch(
    name = "Remove app protection",
    description = "Lets a patched build start. " +
        "Cast in Musicolet requires both apps patched with the same signing key.",
) {
    compatibleWith(AppCompatibilities.MUSICOLET_CAST_PLUGIN)

    dependsOn(removePairipVirtualizationPatch, removePairipProtectionPatch)
}
