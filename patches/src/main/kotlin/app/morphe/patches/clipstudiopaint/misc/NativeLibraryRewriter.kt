/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clipstudiopaint.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

private const val LIBRARY = "lib/arm64-v8a/libClipStudioPaint.so"
internal const val WORD_SIZE = 4

private const val MISSING_LIBRARY_MESSAGE = "$LIBRARY is missing. The input lacks the config.arm64_v8a split: " +
    "base.apk alone, or \"Optimize for device architecture\" on a device whose primary ABI is not arm64-v8a"

internal class PatchSite(val pattern: IntArray, val rewrite: (ByteBuffer, Int) -> Unit)

private fun ByteBuffer.matchesAt(offset: Int, words: IntArray) =
    words.indices.all { getInt(offset + it * WORD_SIZE) == words[it] }

private fun ByteBuffer.findPatchSites(patchSites: List<PatchSite>): List<List<Int>> {
    val firstWords = patchSites.map { it.pattern[0] }.toIntArray()
    val found = List(patchSites.size) { mutableListOf<Int>() }
    val longestPatternWords = patchSites.maxOf { it.pattern.size }
    for (offset in 0..limit() - longestPatternWords * WORD_SIZE step WORD_SIZE) {
        val word = getInt(offset)
        for (index in firstWords.indices) {
            if (word == firstWords[index] && matchesAt(offset, patchSites[index].pattern)) found[index] += offset
        }
    }
    return found
}

private fun List<List<Int>>.describeMismatch() = withIndex()
    .filter { it.value.size != 1 }
    .joinToString { "site ${it.index} found ${it.value.size}" }

internal fun rewriteNativeLibrary(vararg layouts: List<PatchSite>) {
    rewriteNativeLibrary { buffer ->
        val mismatches = mutableListOf<String>()
        for (layout in layouts) {
            val found = buffer.findPatchSites(layout)
            if (found.all { it.size == 1 }) {
                layout.forEachIndexed { index, site -> site.rewrite(buffer, found[index].single()) }
                return@rewriteNativeLibrary
            }
            mismatches += "layout ${mismatches.size}: ${found.describeMismatch()}"
        }
        throw PatchException("No supported layout of $LIBRARY matches: ${mismatches.joinToString("; ")}")
    }
}

internal fun rewriteNativeLibrary(rewrite: (ByteBuffer) -> Unit) {
    val library = resourceFile(LIBRARY, true)
    if (!library.exists()) throw PatchException(MISSING_LIBRARY_MESSAGE)

    RandomAccessFile(library, "rw").use { file ->
        val mapped = file.channel.map(FileChannel.MapMode.READ_WRITE, 0, file.length())
        val buffer = mapped.order(ByteOrder.LITTLE_ENDIAN)
        rewrite(buffer)
        mapped.force()
    }
}
