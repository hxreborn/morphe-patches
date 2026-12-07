/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.glassify.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.glassify.misc.sync.markWidgetSyncAttestedPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks all widgets and glass styles and removes ads. " +
        "The Walls tab needs a root mount install on a device that passes Play Integrity.",
) {
    compatibleWith(AppCompatibilities.GLASSIFY)

    dependsOn(removePairipProtectionPatch, markWidgetSyncAttestedPatch)

    execute {
        ProUserGetterFingerprint.matchAll().forEach { it.method.returnEarly(true) }
    }
}
