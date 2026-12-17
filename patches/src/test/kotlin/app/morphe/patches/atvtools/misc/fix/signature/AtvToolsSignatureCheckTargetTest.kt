/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.atvtools.misc.fix.signature

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.shared.misc.AbiTarget
import app.morphe.patches.shared.misc.NativeCheck
import org.junit.jupiter.api.Assumptions.assumeTrue
import java.io.File
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

internal class AtvToolsSignatureCheckTargetTest {
    private val noise: Byte = 0x2A
    private val allChecks = AtvToolsSignatureCheckTarget.targets.flatMap { it.checks }

    private fun libraryWith(pattern: ByteArray, at: Int, size: Int = 8192): ByteArray {
        val library = ByteArray(size) { noise }
        pattern.copyInto(library, at)
        return library
    }

    @Test
    fun `each check replaces its own site and leaves the rest untouched`() {
        allChecks.forEach { check ->
            val at = 2048
            val library = libraryWith(check.pattern, at)

            check.applyTo(library)

            assertContentEquals(check.replacement, library.copyOfRange(at, at + check.replacement.size), check.name)
            assertTrue(library.copyOfRange(0, at).all { it == noise }, "${check.name}: bytes before the site changed")
            assertTrue(
                library.copyOfRange(at + check.replacement.size, library.size).all { it == noise },
                "${check.name}: bytes after the site changed",
            )
        }
    }

    @Test
    fun `a missing site fails loudly and names the check`() {
        val check = allChecks.first()
        val message = assertFailsWith<PatchException> { check.applyTo(ByteArray(8192) { noise }) }.message
        assertTrue(message!!.contains(check.name) && message.contains("found 0"), message)
    }

    @Test
    fun `an ambiguous site fails loudly with the match count`() {
        val check = allChecks.first()
        val library = ByteArray(8192) { noise }
        check.pattern.copyInto(library, 256)
        check.pattern.copyInto(library, 4096)

        val message = assertFailsWith<PatchException> { check.applyTo(library) }.message
        assertTrue(message!!.contains(check.name) && message.contains("found 2"), message)
    }

    @Test
    fun `an already patched library is rejected rather than silently skipped`() {
        val check = allChecks.first()
        val message = assertFailsWith<PatchException> { check.applyTo(libraryWith(check.replacement, 512)) }.message
        assertTrue(message!!.contains(check.name) && message.contains("found 0"), message)
    }

    @Test
    fun `a library that is not the expected atvTools native library is rejected`() {
        val message = assertFailsWith<PatchException> {
            AtvToolsSignatureCheckTarget.ARM32.applyTo(ByteArray(16384) { (it * 31 + 7).toByte() })
        }.message
        assertTrue(message!!.contains("found 0"), message)
    }

    @Test
    fun `a check whose pattern and replacement differ in length is rejected at definition`() {
        val message = assertFailsWith<PatchException> { NativeCheck("mismatched", "00 11 22", "00 11") }.message
        assertTrue(message!!.contains("mismatched"), message)
    }

    @Test
    fun `applyTo replaces every check pattern on one library`() {
        AtvToolsSignatureCheckTarget.targets.forEach { target ->
            val library = ByteArray(16384) { noise }
            val sites = target.checks.mapIndexed { index, check ->
                val at = 1024 + index * 4096
                check.pattern.copyInto(library, at)
                check to at
            }

            target.applyTo(library)

            sites.forEach { (check, at) ->
                assertContentEquals(check.replacement, library.copyOfRange(at, at + check.replacement.size), check.name)
            }
        }
    }

    @Test
    fun `each version's checks match exactly one site and replace it across the stock samples`() {
        val configured = System.getenv("ATVTOOLS_STOCK_XAPK")
        assumeTrue(configured != null, "ATVTOOLS_STOCK_XAPK is not set")

        configured!!.split(File.pathSeparatorChar).filter { it.isNotBlank() }.forEach { path ->
            val stock = File(path)
            assertTrue(stock.isFile, "configured stock does not exist: $stock")

            val libraryPaths = AtvToolsSignatureCheckTarget.targets.map { it.libraryPath }.distinct()
            val libraries = libraryPaths.mapNotNull { libraryPath -> nativeLibraryOf(stock, libraryPath)?.let { libraryPath to it } }
            assertTrue(libraries.isNotEmpty(), "${stock.name} has none of ${libraryPaths.joinToString()}")

            libraries.forEach { (libraryPath, library) ->
                val matching = AtvToolsSignatureCheckTarget.targetsByVersionCode.filterValues { targets ->
                    targets.filter { it.libraryPath == libraryPath }.any { target ->
                        target.checks.all { indicesOf(library, it.pattern).size == 1 }
                    }
                }
                assertEquals(1, matching.size, "${stock.name} $libraryPath matched the targets of ${matching.keys}")

                val target = matching.values.single().single { it.libraryPath == libraryPath }
                val sites = target.checks.map { check -> check to indicesOf(library, check.pattern).single() }

                target.applyTo(library)

                sites.forEach { (check, at) ->
                    assertTrue(
                        regionMatches(library, at, check.replacement),
                        "${stock.name} $libraryPath: ${check.name} was not replaced at $at",
                    )
                }
            }
        }
    }

    private fun nativeLibraryOf(stock: File, path: String): ByteArray? {
        ZipFile(stock).use { outer ->
            outer.getEntry(path)?.let { entry -> return outer.getInputStream(entry).readBytes() }
            outer.entries().asSequence().filter { it.name.endsWith(".apk") }.forEach { split ->
                ZipInputStream(outer.getInputStream(split)).use { zip ->
                    generateSequence { zip.nextEntry }.forEach { entry ->
                        if (entry.name == path) return zip.readBytes()
                    }
                }
            }
        }
        return null
    }

    private fun regionMatches(haystack: ByteArray, at: Int, needle: ByteArray): Boolean {
        if (at + needle.size > haystack.size) return false
        for (index in needle.indices) if (haystack[at + index] != needle[index]) return false
        return true
    }

    private fun indicesOf(haystack: ByteArray, needle: ByteArray): List<Int> {
        val sites = ArrayList<Int>()
        var start = 0
        val lastStart = haystack.size - needle.size
        while (start <= lastStart) {
            if (regionMatches(haystack, start, needle)) sites += start
            start++
        }
        return sites
    }
}
