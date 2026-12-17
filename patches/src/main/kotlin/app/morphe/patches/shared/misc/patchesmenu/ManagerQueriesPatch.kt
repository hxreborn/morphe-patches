/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.patchesmenu

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.util.adoptChild
import app.morphe.util.asSequence
import app.morphe.util.insertFirst
import org.w3c.dom.Element

private const val MANAGER_PACKAGE = "app.morphe.manager"

internal val managerQueriesPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val listed = document.getElementsByTagName("queries").asSequence()
                .flatMap { (it as Element).getElementsByTagName("package").asSequence() }
                .any { (it as Element).getAttribute("android:name") == MANAGER_PACKAGE }
            if (!listed) {
                manifest.insertFirst(
                    document.createElement("queries").apply {
                        adoptChild("package") { setAttribute("android:name", MANAGER_PACKAGE) }
                    },
                )
            }
        }
    }
}
