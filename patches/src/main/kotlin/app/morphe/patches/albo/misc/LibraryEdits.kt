/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.albo.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.shared.misc.dart.DART_AOT_LIBRARY
import app.morphe.patches.shared.replaceMasked
import java.io.File

internal class LibraryEdit(
    val pattern: ByteArray,
    val mask: ByteArray,
    val replacementOffset: Int,
    val replacement: ByteArray,
)

internal fun File.applyFirstMatchingEdits(alternativesBySite: Map<String, List<LibraryEdit>>) =
    alternativesBySite.forEach { (site, alternatives) ->
        val applied = alternatives.any { edit ->
            replaceMasked(edit.pattern, edit.mask, mapOf(edit.replacementOffset to edit.replacement))
        }
        if (!applied) throw PatchException("Could not find the $site in $DART_AOT_LIBRARY")
    }
