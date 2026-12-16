/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.moviebox.misc.clone

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.clone.cloneOptions
import app.morphe.patches.shared.misc.clone.renameCloneManifest
import app.morphe.patches.shared.misc.requireStandardInstall
import org.w3c.dom.Element

@Suppress("unused")
val cloneAppPatch: Patch = patch(
    name = "Install as clone",
    description = "Installs MovieBox alongside the original with a separate package name.",
    default = false,
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    availability(requireStandardInstall)

    val clone = cloneOptions(AppCompatibilities.MOVIEBOX, "MovieBox")

    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.renameCloneManifest(clone, emptySet())
            (manifest.getElementsByTagName("application").item(0) as? Element)
                ?.setAttribute("android:label", clone.cloneLabel)
        }
    }
}
