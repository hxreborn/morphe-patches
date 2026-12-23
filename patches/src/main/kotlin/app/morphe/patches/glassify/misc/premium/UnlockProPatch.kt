/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.glassify.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.glassify.misc.sync.markWidgetSyncAttestedPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks all widgets and glass styles and removes ads. " +
        "The Walls tab needs a root mount install on a device that passes Play Integrity.",
) {
    compatibleWith(AppCompatibilities.GLASSIFY)

    dependsOn(removePairipProtectionPatch, markWidgetSyncAttestedPatch, spoofCertificateHeaderPatch)

    execute {
        ProUserGetterFingerprint.matchAll().forEach { it.method.returnEarly(true) }
    }
}
