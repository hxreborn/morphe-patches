/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.networkflow.misc.fix.signature

import app.morphe.patches.shared.misc.NativeCheck
import org.junit.jupiter.api.Assumptions.assumeTrue
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

internal class NetworkFlowNativeCheckTargetTest {
    private val targets = NetworkFlowNativeCheckTarget.ALL
    private val noise: Byte = 0x2A
    private val siteSpacing = targets.flatMap { it.checks }.maxOf { it.pattern.size } * 2

    private fun siteOf(index: Int) = siteSpacing * (index + 1)

    private fun givenLibraryWithEveryPattern(checks: List<NativeCheck>): ByteArray {
        val library = ByteArray(siteSpacing * (checks.size + 1)) { noise }
        checks.forEachIndexed { index, check -> check.pattern.copyInto(library, siteOf(index)) }
        return library
    }

    private fun givenStockLibrary(): ByteArray {
        val configured = System.getenv("NETWORKFLOW_LIBENGINE")
        assumeTrue(configured != null, "NETWORKFLOW_LIBENGINE is not set")
        return File(configured!!).readBytes()
    }

    private fun sitesOf(library: ByteArray, needle: ByteArray) =
        (0..library.size - needle.size).filter { at -> needle.indices.all { library[at + it] == needle[it] } }

    @Test
    fun `replaces every check pattern in one library`() {
        targets.forEach { target ->
            // given
            val library = givenLibraryWithEveryPattern(target.checks)

            // when
            target.applyTo(library)

            // then
            target.checks.forEachIndexed { index, check ->
                val site = siteOf(index)
                assertContentEquals(
                    check.replacement,
                    library.copyOfRange(site, site + check.replacement.size),
                    check.name,
                )
            }
        }
    }

    @Test
    fun `matches only the build whose patterns the library has`() {
        targets.forEach { target ->
            // given
            val library = givenLibraryWithEveryPattern(target.checks)

            // when
            val matching = targets.filter { it.matches(library) }

            // then
            assertEquals(listOf(target), matching)
        }
    }

    @Test
    fun `matches each check pattern exactly once in the stock library`() {
        // given
        val library = givenStockLibrary()
        val target = targets.single { it.matches(library) }

        // when
        val sitesByCheck = target.checks.associateWith { sitesOf(library, it.pattern) }

        // then
        sitesByCheck.forEach { (check, sites) ->
            assertEquals(1, sites.size, "${check.name} matched ${sites.size} sites")
        }
    }

    @Test
    fun `writes each check replacement over its pattern in the stock library`() {
        // given
        val library = givenStockLibrary()
        val target = targets.single { it.matches(library) }
        val siteByCheck = target.checks.associateWith { sitesOf(library, it.pattern).single() }

        // when
        target.applyTo(library)

        // then
        siteByCheck.forEach { (check, site) ->
            assertContentEquals(check.replacement, library.copyOfRange(site, site + check.replacement.size), check.name)
        }
    }
}
