/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shahid.misc.tv

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val androidTvSupportPatch = patch(
    name = "Android TV support",
    description = "Opens the app on Android TV in the phone layout.",
) {
    compatibleWith(AppCompatibilities.SHAHID)

    execute {
        TelevisionDeviceCheckFingerprint.method.returnEarly(false)
    }
}
