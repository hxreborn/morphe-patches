/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.shumei.nativechecks

import app.morphe.patcher.patch.PatchException

private const val BYTE_MASK = 0xff

internal class EncryptedString(val start: Int, val key: Int, val length: Int)

internal fun ByteArray.encryptedPrefixes(prefix: String): List<EncryptedString> {
    val text = prefix.toByteArray(Charsets.ISO_8859_1)
    return (0..size - text.size).mapNotNull { start ->
        val key = (this[start].toInt() xor text.first().toInt()) and BYTE_MASK
        val matches = text.indices.all { (this[start + it].toInt() and BYTE_MASK) xor key == text[it].toInt() }
        EncryptedString(start, key, text.size).takeIf { matches }
    }
}

internal fun ByteArray.encryptedStrings(plain: String): List<EncryptedString> =
    encryptedPrefixes(plain).filter {
        val terminator = it.start + it.length
        terminator < size && (this[terminator].toInt() and BYTE_MASK) == it.key
    }

internal fun ByteArray.requireEncryptedStrings(plain: String, expected: Int): List<EncryptedString> {
    val found = encryptedStrings(plain)
    if (found.size != expected) {
        throw PatchException("\"$plain\": expected $expected copies in $SMSDK_ARM64_LIBRARY, found ${found.size}")
    }
    return found
}

internal fun ByteArray.overwrite(string: EncryptedString, replacement: String) {
    require(replacement.length <= string.length) { "\"$replacement\" does not fit in ${string.length} bytes" }
    for (index in 0..string.length) {
        val plain = if (index < replacement.length) replacement[index].code else 0
        this[string.start + index] = (plain xor string.key).toByte()
    }
}
