/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.networkflow.misc.fix.signature

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

internal val disableNativeChecksPatch = patch {
    execute {
        val versionCode = packageMetadata.versionCode
        val target = NetworkFlowNativeCheckTarget.targetsByVersionCode[versionCode.toInt()]
            ?: throw PatchException(
                "NetworkFlow ${packageMetadata.versionName} build $versionCode is not supported, supported builds: " +
                    NetworkFlowNativeCheckTarget.targetsByVersionCode.keys.joinToString(),
            )
        val library = resourceFile(ENGINE_LIBRARY_PATH, true)
        if (!library.exists()) throw PatchException("$ENGINE_LIBRARY_PATH is missing")

        val bytes = library.readBytes()
        target.applyTo(bytes)
        library.writeBytes(bytes)
    }
}
