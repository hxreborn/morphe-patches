/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.vpnsuper.misc.fix.tamper

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.misc.liapp.disableLiappTamperAlertPatch

internal val disableTamperResponsePatch = patch {
    dependsOn(disableLiappTamperAlertPatch)

    execute {
        val presentLibraries = LiappTamperResponseTarget.targets
            .groupBy { it.libraryPath }
            .map { (path, variants) -> variants to resourceFile(path, true) }
            .filter { (_, library) -> library.exists() }

        if (presentLibraries.isEmpty()) {
            throw PatchException(
                "no LIAPP native library found: expected one of " +
                    LiappTamperResponseTarget.targets.joinToString { it.libraryPath },
            )
        }

        presentLibraries.forEach { (variants, library) ->
            val bytes = library.readBytes()
            val target = variants.singleOrNull()
                ?: variants.firstOrNull { it.matches(bytes) }
                ?: throw PatchException("${variants.first().libraryPath} matches no known LIAPP library build")
            target.applyTo(bytes)
            library.writeBytes(bytes)
        }
    }
}
