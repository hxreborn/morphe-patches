/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ultimea.misc.settings

import app.morphe.patcher.patch.resourceFile
import java.io.DataOutputStream

internal fun writeNativeEdits(
    feature: String,
    library: ByteArray,
    edits: List<Pair<Int, ByteArray>>,
) {
    val file = resourceFile("assets/hx_ultimea/$feature")
    file.parentFile.mkdirs()
    DataOutputStream(file.outputStream()).use { output ->
        output.writeInt(edits.size)
        edits.forEach { (offset, replacement) ->
            output.writeInt(offset)
            output.writeInt(replacement.size)
            output.write(library, offset, replacement.size)
            output.write(replacement)
        }
    }
}
