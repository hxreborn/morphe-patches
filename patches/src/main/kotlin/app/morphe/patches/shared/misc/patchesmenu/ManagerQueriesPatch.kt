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
import app.morphe.patches.shared.misc.manifest.queryPackage

private const val MANAGER_PACKAGE = "app.morphe.manager"

internal val managerQueriesPatch = patch {
    execute {
        document("AndroidManifest.xml").use { it.queryPackage(MANAGER_PACKAGE) }
    }
}
