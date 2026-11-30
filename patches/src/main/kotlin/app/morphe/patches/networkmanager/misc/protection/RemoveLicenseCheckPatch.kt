/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.networkmanager.misc.protection

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch

internal val removeLicenseCheckPatch = patch {
    compatibleWith(AppCompatibilities.NETWORK_MANAGER)
    dependsOn(removePairipProtectionPatch)

    execute {
        LicensePolicyAllowAccessFingerprint.method.returnEarly(true)
    }
}
