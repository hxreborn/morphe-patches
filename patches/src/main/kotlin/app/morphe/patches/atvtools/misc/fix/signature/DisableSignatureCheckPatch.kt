/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.atvtools.misc.fix.signature

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

internal val disableSignatureCheckPatch = patch {
    execute {
        val version = packageMetadata.versionName
        val targets = AtvToolsSignatureCheckTarget.targetsByVersion[version]
            ?: throw PatchException(
                "no atvTools native targets for version $version: supported " +
                    AtvToolsSignatureCheckTarget.targetsByVersion.keys.joinToString(),
            )

        val present = targets
            .map { it to resourceFile(it.libraryPath, true) }
            .filter { (_, library) -> library.exists() }

        if (present.isEmpty()) {
            throw PatchException(
                "no atvTools native library found: expected one of " +
                    targets.joinToString { it.libraryPath },
            )
        }

        present.forEach { (target, library) ->
            val bytes = library.readBytes()
            target.applyTo(bytes)
            library.writeBytes(bytes)
        }
    }
}
