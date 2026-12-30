/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.networkflow.misc.fix.signature

import app.morphe.patches.shared.misc.AbiTarget
import app.morphe.patches.shared.misc.NativeCheck
import app.morphe.patches.shared.misc.arm64.Arm64
import org.junit.jupiter.api.Assumptions.assumeTrue
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

internal class NetworkFlowNativeCheckTargetTest {
    private val targets = NetworkFlowNativeCheckTarget.targetsByVersionCode
    private val noise: Byte = 0x2A
    private val siteSpacing = targets.values.flatMap { it.checks }.maxOf { it.pattern.size } * 2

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

    private fun givenStockTarget(): AbiTarget {
        val versionCode = System.getenv("NETWORKFLOW_VERSION_CODE")
        assumeTrue(versionCode != null, "NETWORKFLOW_VERSION_CODE is not set")
        return targets.getValue(versionCode!!.toInt())
    }

    private fun sitesOf(library: ByteArray, needle: ByteArray) =
        (0..library.size - needle.size).filter { at -> needle.indices.all { library[at + it] == needle[it] } }

    private fun instructionAt(library: ByteArray, at: Int) =
        ByteBuffer.wrap(library, at, Int.SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN).int

    @Test
    fun `replaces every check pattern in one library`() {
        targets.values.forEach { target ->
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
    fun `makes the library report the version code of its build`() {
        targets.forEach { (versionCode, target) ->
            // given
            val library = givenLibraryWithEveryPattern(target.checks)

            // when
            target.applyTo(library)

            // then
            val site = siteOf(target.checks.indexOfFirst { it.name == "versionCode" })
            assertTrue(Arm64.isMoveWideZeroW(instructionAt(library, site), versionCode))
        }
    }

    @Test
    fun `matches each check pattern exactly once in the stock library`() {
        // given
        val library = givenStockLibrary()
        val target = givenStockTarget()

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
        val target = givenStockTarget()
        val siteByCheck = target.checks.associateWith { sitesOf(library, it.pattern).single() }

        // when
        target.applyTo(library)

        // then
        siteByCheck.forEach { (check, site) ->
            assertContentEquals(check.replacement, library.copyOfRange(site, site + check.replacement.size), check.name)
        }
    }
}
