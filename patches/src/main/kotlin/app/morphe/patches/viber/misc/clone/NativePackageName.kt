/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.clone

import app.morphe.patcher.patch.PatchException

private const val ENCODING_KEY = 0x03
private const val TERMINATOR: Byte = 0

internal class NativeNameEdit(val offset: Int, val bytes: ByteArray)

internal fun locateNativePackageName(
    libraryPath: String,
    library: ByteArray,
    original: String,
    clone: String,
): NativeNameEdit {
    if (clone.length > original.length) {
        throw PatchException("Clone package name $clone is longer than $original")
    }

    val target = encodeNativeString(original)
    val matches = generateSequence(library.indexOf(target, 0)) { library.indexOf(target, it + 1) }
        .takeWhile { it >= 0 }
        .toList()
    if (matches.size != 1) {
        throw PatchException("Expected one encoded $original in $libraryPath, found ${matches.size}")
    }

    return NativeNameEdit(matches.single(), encodeNativeString(clone).copyOf(target.size))
}

private fun encodeNativeString(value: String) =
    ByteArray(value.length + 1) { index ->
        if (index < value.length) (value[index].code xor ENCODING_KEY).toByte() else TERMINATOR
    }

private fun ByteArray.indexOf(target: ByteArray, from: Int): Int {
    var offset = from
    val last = size - target.size
    while (offset <= last) {
        if (this[offset] == target[0] && target.indices.all { this[offset + it] == target[it] }) return offset
        offset++
    }
    return -1
}
