/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.shumei.nativechecks

import app.morphe.patcher.patch.PatchException

internal const val RISK_LIST_ANCHOR =
    "[{\"path\":\"file:///proc/self/maps\",\"words\":[\"/data/.+\\\\.so\$\",\".*titan.so\""
internal const val RISK_PATH_PREFIX = "{\"path\":\"file://"
internal const val UNMATCHABLE_CHARACTER = '~'
internal const val SU_DIRECTORY_PATH = "/su/"
internal const val SU_DIRECTORY_ENTRIES = 3

internal val ROOT_MARKER_ENTRIES = listOf(
    "mgsk2",
    "su",
    "su-backup",
    "Superuser.apk",
    "su2",
    "com.topjohnwu.magisk",
    "dltm",
    "dlts",
    "root",
)

private class RiskList(val start: Int, val key: Int, val text: String)

private fun ByteArray.locateRiskList(): RiskList {
    val anchors = encryptedPrefixes(RISK_LIST_ANCHOR)
    val anchor = anchors.singleOrNull()
        ?: throw PatchException("risk file list: expected 1 anchor in $SMSDK_ARM64_LIBRARY, found ${anchors.size}")
    val end = (anchor.start until size).firstOrNull { this[it] == anchor.key.toByte() }
        ?: throw PatchException("risk file list: no end after the anchor at 0x${anchor.start.toString(16)}")
    val plain = ByteArray(end - anchor.start) { (this[anchor.start + it].toInt() xor anchor.key).toByte() }
    return RiskList(anchor.start, anchor.key, String(plain, Charsets.ISO_8859_1))
}

private fun RiskList.secondPathCharacterOfEntry(entry: String): Int {
    val marker = "\"key\":\"$entry\",\"option\":"
    val marked = text.indexOf(marker)
    if (marked < 0 || text.indexOf(marker, marked + 1) >= 0) {
        throw PatchException("risk file entry $entry: expected exactly 1 occurrence in the list")
    }
    val prefix = text.lastIndexOf(RISK_PATH_PREFIX, marked)
    if (prefix < 0) {
        throw PatchException("risk file entry $entry: no path before the entry key")
    }
    return secondPathCharacterAfter(prefix, "risk file entry $entry")
}

private fun RiskList.secondPathCharacterAfter(prefix: Int, description: String): Int {
    val path = prefix + RISK_PATH_PREFIX.length
    if (text[path] != '/' || text[path + 1] == UNMATCHABLE_CHARACTER) {
        throw PatchException("$description: the path does not start with a plain absolute path")
    }
    return path + 1
}

private fun RiskList.secondPathCharactersOfSuDirectory(): List<Int> {
    val needle = Regex.escape(RISK_PATH_PREFIX + SU_DIRECTORY_PATH)
    val prefixes = Regex(needle).findAll(text).map { it.range.first }.toList()
    if (prefixes.size != SU_DIRECTORY_ENTRIES) {
        throw PatchException(
            "risk file paths under $SU_DIRECTORY_PATH: expected $SU_DIRECTORY_ENTRIES in the list, found ${prefixes.size}",
        )
    }
    return prefixes.map { secondPathCharacterAfter(it, "risk file path under $SU_DIRECTORY_PATH") }
}

internal fun ByteArray.withRootMarkerPathsUnresolvable(): ByteArray {
    val list = locateRiskList()
    val patched = copyOf()
    val offsets = ROOT_MARKER_ENTRIES.map { list.secondPathCharacterOfEntry(it) } + list.secondPathCharactersOfSuDirectory()
    offsets.forEach { patched[list.start + it] = (UNMATCHABLE_CHARACTER.code xor list.key).toByte() }
    return patched
}
