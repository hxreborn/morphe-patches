/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shahid.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes video ads, pause ads and sponsored cards on the home, show and Shorts pages.",
) {
    compatibleWith(AppCompatibilities.SHAHID)

    execute {
        listOf(
            PlayoutAdvertisementsFingerprint,
            PlayoutNativeAdvertisementsFingerprint,
            PlayoutMediaSsaiFingerprint,
        ).forEach { fingerprint ->
            fingerprint.matchAll(2..2).forEach { it.method.returnEarly(null) }
        }

        AdLoaderLoadFingerprint.matchAll(2..2).forEach { it.method.returnEarly() }
    }
}
