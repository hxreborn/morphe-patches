/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.hiddensettings.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.shared.misc.dart.DART_AOT_LIBRARY
import app.morphe.patches.shared.replaceMasked
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal class DartCheck(
    val name: String,
    val pattern: ByteArray,
    val mask: ByteArray,
    val replacements: Map<Int, ByteArray>,
)

internal fun instruction(word: Int): ByteArray =
    ByteBuffer.allocate(Int.SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN).putInt(word).array()

internal fun File.applyDartChecks(checks: List<DartCheck>) = checks.forEach { check ->
    if (!replaceMasked(check.pattern, check.mask, check.replacements)) {
        throw PatchException("Could not find the ${check.name} in $DART_AOT_LIBRARY")
    }
}
