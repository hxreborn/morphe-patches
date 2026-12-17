/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private val disableNativeSignatureChecksPatch = patch {
    execute {
        val library = resourceFile(NativeSignatureChecks.LIBRARY, true)
        val bytes = library.readBytes()
        NativeSignatureChecks.applyTo(bytes)
        library.writeBytes(bytes)
    }
}

internal val disableSignatureChecksPatch = patch {
    dependsOn(disableNativeSignatureChecksPatch)

    execute {
        LinkCodecExecutableFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p2 }, Ljava/io/File;->getName()Ljava/lang/String;
                move-result-object p1
            """,
        )
    }
}
