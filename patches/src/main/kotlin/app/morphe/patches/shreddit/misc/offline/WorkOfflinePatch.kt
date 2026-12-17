/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shreddit.misc.offline

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shreddit.misc.pro.unlockProPatch

@Suppress("unused")
val workOfflinePatch = patch(
    name = "Work offline",
    description = "Skips the remote settings download and the recovery email upload to the developer's server " +
        "at launch. Passcode recovery by email still needs a connection. Includes Unlock Pro, which removes ads.",
) {
    compatibleWith(AppCompatibilities.SHREDDIT)

    dependsOn(unlockProPatch)

    execute {
        RemoteSettingsFetchFingerprint.method.returnEarly(false)
        DonorStatusLookupFingerprint.method.returnEarly(false)
    }
}
