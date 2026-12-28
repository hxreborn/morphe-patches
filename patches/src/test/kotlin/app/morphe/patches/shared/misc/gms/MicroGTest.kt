/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.gms

import app.morphe.patcher.patch.OptionException
import app.morphe.patcher.patch.Patch
import app.morphe.patches.BundlePatches
import app.morphe.patches.albo.misc.gms.gmsCoreSupportPatch as alboGmsCoreSupportPatch
import app.morphe.patches.aloa.misc.gms.gmsCoreSupportPatch as aloaGmsCoreSupportPatch
import app.morphe.patches.clevertanken.misc.gms.gmsCoreSupportPatch as cleverTankenGmsCoreSupportPatch
import app.morphe.patches.elements
import app.morphe.patches.parseManifest
import app.morphe.patches.terabox.misc.gms.gmsCoreSupportPatch as teraboxGmsCoreSupportPatch
import app.morphe.patches.viber.misc.gms.gmsCoreSupportPatch
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.w3c.dom.Document

private const val OPTION = "microGVersion"

internal class MicroGTest {
    private val option = gmsCoreSupportPatch.options[OPTION]

    @AfterTest
    fun resetOption() = option.reset()

    private fun Patch.requires(target: Patch): Boolean =
        this === target || dependencies.any { it.requires(target) }

    private fun manifestDeclaring(microG: MicroG, queries: String = ""): Document = parseManifest(
        """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.example">
                $queries<application/>
            </manifest>
        """.trimIndent(),
    ).also { it.declareMicroG(microG) }

    private fun Document.queriedPackages() = elements("package").map { it.getAttribute("android:name") }

    @Test
    fun `uses MicroG 8 unless MicroG 7 is selected`() {
        assertEquals(MicroG.MICROG_8, selectedMicroG)

        gmsCoreSupportPatch.options[OPTION] = "7"

        assertEquals(MicroG.MICROG_7, selectedMicroG)
    }

    @Test
    fun `refuses a version that does not exist`() {
        assertFailsWith<OptionException> { gmsCoreSupportPatch.options[OPTION] = "9" }
    }

    @Test
    fun `every named patch that uses MicroG offers the version`() {
        val users = BundlePatches.declared.map { it.patch }.filter { it.name != null && it.requires(microGDeclarationPatch) }

        assertTrue(users.size >= 50, "found only ${users.size} patches that use MicroG")
        assertEquals(
            emptyList(),
            users.filter { OPTION !in it.options.keys }.map { "${it.name} ${it.compatibility?.map { app -> app.name }}" },
        )
    }

    @Test
    fun `is on by default in Aloa and Albo where an account needs Google`() {
        assertTrue(aloaGmsCoreSupportPatch.default)
        assertTrue(alboGmsCoreSupportPatch.default)
    }

    @Test
    fun `renames Play Services names for each version`() {
        val expectedPrefixes = mapOf(MicroG.MICROG_7 to "app.revanced", MicroG.MICROG_8 to "app.morphe")

        assertEquals(MicroG.entries.toSet(), expectedPrefixes.keys)
        expectedPrefixes.forEach { (microG, prefix) ->
            assertEquals(prefix, microG.nameOf("com.google"))
            assertEquals("$prefix.android.gms", microG.nameOf("com.google.android.gms"))
            assertEquals("$prefix.android.c2dm.intent.RECEIVE", microG.nameOf("com.google.android.c2dm.intent.RECEIVE"))
            assertEquals(
                "content://$prefix.android.gsf.gservices/prefix",
                microG.nameOf("content://com.google.android.gsf.gservices/prefix"),
            )
            assertNull(microG.nameOf("com.google.android.youtube"))
            assertNull(microG.nameOf("content://com.example"))
        }
    }

    @Test
    fun `declares the selected MicroG in the manifest`() {
        MicroG.entries.forEach { microG ->
            val manifest = manifestDeclaring(microG)

            assertEquals(listOf(microG.packageName), manifest.queriedPackages())
            assertEquals(
                listOf("app.revanced.MICROG_PACKAGE_NAME" to microG.packageName),
                manifest.elements("meta-data").map { it.getAttribute("android:name") to it.getAttribute("android:value") },
            )
        }
    }

    @Test
    fun `keeps the packages the app already queries`() {
        val manifest = manifestDeclaring(
            MicroG.MICROG_8,
            """<queries><package android:name="com.example.other"/></queries>""",
        )

        assertEquals(setOf("com.example.other", MicroG.MICROG_8.packageName), manifest.queriedPackages().toSet())
    }

    @Test
    fun `queries a package once`() {
        val manifest = manifestDeclaring(MicroG.MICROG_8)

        manifest.declareMicroG(MicroG.MICROG_8)

        assertEquals(listOf(MicroG.MICROG_8.packageName), manifest.queriedPackages())
    }

    @Test
    fun `starts the MicroG checks with the app`() {
        val manifest = manifestDeclaring(MicroG.MICROG_8)

        manifest.declareMicroGStartup()

        val provider = manifest.elements("provider").single()
        assertEquals("com.example.hxreborn.microg", provider.getAttribute("android:authorities"))
        assertEquals("false", provider.getAttribute("android:exported"))
        assertEquals(MicroG.entries.map { it.packageName }.toSet(), manifest.queriedPackages().toSet())
    }

    @Test
    fun `adds the startup checks only where push goes through MicroG`() {
        assertTrue(gmsCoreSupportPatch.requires(microGStartupPatch))
        assertTrue(getCredentialGmsCoreSupportPatch.requires(microGStartupPatch))
        assertFalse(teraboxGmsCoreSupportPatch.requires(microGStartupPatch))
        assertFalse(cleverTankenGmsCoreSupportPatch.requires(microGStartupPatch))
    }
}
