/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.xtreamplayer.misc.androidauto

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.androidauto.declareParkedGame
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.xtreamplayer.misc.premium.unlockPremiumPatch
import app.morphe.util.asSequence
import org.w3c.dom.Element

@Suppress("unused")
val androidAutoSupportPatch = patch(
    name = "Full Android Auto screen",
    description = "Shows full app in Android Auto while parked. " +
        "Requires Android 15 or newer and Unknown sources in Android Auto developer settings. " +
        "Xtream's own driving screens, with Video in motion, show instead when Android records " +
        "Google Play as the installer. Install as Play Store in Morphe Manager does not set that " +
        "on Android 15 and 17.",
) {
    compatibleWith(AppCompatibilities.XTREAM_PLAYER)
    availability(requireStandardInstall)
    dependsOn(unlockPremiumPatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            declareParkedGame(document)
            val mediaBrowserFilters = document.getElementsByTagName("intent-filter").asSequence()
                .filterIsInstance<Element>()
                .filter { filter ->
                    filter.parentNode.nodeName == "service" &&
                        filter.getElementsByTagName("action").asSequence().filterIsInstance<Element>().any {
                            it.getAttribute("android:name") == "android.media.browse.MediaBrowserService"
                        }
                }
                .toList()
            if (mediaBrowserFilters.isEmpty()) throw PatchException("Media browser service filter not found")
            mediaBrowserFilters.forEach { it.parentNode.removeChild(it) }
        }
    }
}
