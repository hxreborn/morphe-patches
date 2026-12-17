/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.musclewiki.misc.clone

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.clone.cloneOptions
import app.morphe.patches.shared.misc.clone.renameCloneManifest
import app.morphe.patches.shared.misc.requireStandardInstall

private val APP_LABELS = setOf("MuscleWiki")

@Suppress("unused")
val cloneAppPatch: Patch = patch(
    name = "Clone app",
    description = "Installs MuscleWiki as a separate app alongside the original, with its own account and settings. " +
        "Each copy needs a different clone number.",
    default = false,
) {
    compatibleWith(AppCompatibilities.MUSCLEWIKI)
    availability(requireStandardInstall)

    val clone = cloneOptions(AppCompatibilities.MUSCLEWIKI, "MuscleWiki")

    execute {
        document("AndroidManifest.xml").use { it.renameCloneManifest(clone, APP_LABELS) }
    }
}
