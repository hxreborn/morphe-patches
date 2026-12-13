/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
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
