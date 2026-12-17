/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.candycrushsaga.misc.androidauto

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.androidauto.declareParkedGame
import app.morphe.patches.shared.misc.requireStandardInstall

@Suppress("unused")
val parkedAppForAndroidAutoPatch = patch(
    name = "Parked app for Android Auto",
    description = "Lists the game on the Android Auto car screen while parked. " +
        "Requires Android 15 or newer. " +
        "Android Auto needs Unknown sources turned on in its developer settings.",
) {
    compatibleWith(AppCompatibilities.CANDY_CRUSH_SAGA, AppCompatibilities.CANDY_CRUSH_SODA_SAGA)
    availability(requireStandardInstall)

    execute {
        document("AndroidManifest.xml").use(::declareParkedGame)
    }
}
