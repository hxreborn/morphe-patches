/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.iiec.misc.fix.signature

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.util.adoptChild
import app.morphe.util.getNode
import org.w3c.dom.Element

private val PLUGIN_PACKAGES = listOf(
    "ru.iiec.pydroid3.quickinstallrepo",
    "ru.iiec.pydroidpermissionsplugin",
)

internal val removeSharedUserIdPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.getElementsByTagName("manifest").item(0) as Element
            manifest.removeAttribute("android:sharedUserId")
            manifest.removeAttribute("android:sharedUserLabel")

            val queries = document.getNode("queries")
            PLUGIN_PACKAGES.forEach { packageName ->
                queries.adoptChild("package") { setAttribute("android:name", packageName) }
            }
        }
    }
}
