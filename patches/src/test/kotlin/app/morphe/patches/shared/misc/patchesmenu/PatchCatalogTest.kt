/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.patchesmenu

import app.morphe.patcher.patch.Compatibility
import app.morphe.patches.BundlePatches
import app.morphe.patches.shared.compat.AppCompatibilities
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val MAIL_PACKAGE = "ch.protonmail.android"

internal class PatchCatalogTest {
    private val compatibilities: List<Compatibility> = AppCompatibilities::class.java.declaredFields
        .filter { Compatibility::class.java.isAssignableFrom(it.type) }
        .map { field -> field.isAccessible = true; field.get(AppCompatibilities) as Compatibility }

    private fun declaredNames(packageName: String) = BundlePatches.declared.map { it.patch }
        .filter { patch -> patch.name != null && patch.compatibility.orEmpty().any { it.packageName == packageName } }
        .map { it.name }
        .toSet()

    @Test
    fun `catalog equals the declared named patches of every package`() {
        // given
        val packageNames = compatibilities.mapNotNull { it.packageName }.distinct()

        // then
        packageNames.forEach { packageName ->
            assertEquals(declaredNames(packageName), patchCatalog(packageName).map { it.first }.toSet(), packageName)
        }
    }

    @Test
    fun `every derived changelog scope matches a catalog patch or app name`() {
        compatibilities.forEach { compatibility ->
            // given
            val appName = compatibility.name?.replace(Regex("""\s+\([^()]*\)$"""), "")
            val names = patchCatalog(compatibility.packageName.orEmpty()).map { it.first } + listOfNotNull(appName)

            // when
            val scopes = changelogScopes(compatibility)

            // then
            assertTrue(scopes.isNotEmpty(), "${compatibility.packageName} has no changelog scope")
            assertTrue(scopes.first() in names, "${compatibility.packageName} scopes $scopes")
        }
    }

    @Test
    fun `proton mail keeps its catalog and scopes`() {
        // when
        val catalog = patchCatalog(MAIL_PACKAGE)

        // then
        assertEquals(15, catalog.size)
        assertTrue(catalog.all { (_, description) -> description.isNotBlank() })
        assertEquals(listOf("Proton Mail"), changelogScopes(AppCompatibilities.PROTON_MAIL))
        assertEquals(listOf("Shared", "Proton"), familyScopes(changelogFamily(MAIL_PACKAGE)))
    }

    @Test
    fun `changelog scope drops the variant suffix of the app name`() {
        // when
        val fdroidScopes = changelogScopes(AppCompatibilities.PROTON_PASS_FDROID)

        // then
        assertEquals(listOf("Proton Pass"), fdroidScopes)
        assertEquals(changelogScopes(AppCompatibilities.PROTON_PASS), fdroidScopes)
        assertEquals(listOf("Film(ish)"), changelogScopes(AppCompatibilities.FILMISH))
    }

    @Test
    fun `vpn super also reads its short changelog scope`() {
        assertEquals(listOf("VPN Super Unlimited Proxy", "VPN Super"), changelogScopes(AppCompatibilities.VPN_SUPER))
    }

    @Test
    fun `redreader alpha also reads the redreader changelog scope`() {
        assertEquals(listOf("RedReader Alpha", "RedReader"), changelogScopes(AppCompatibilities.REDREADER_ALPHA))
    }

    @Test
    fun `bittorrent also reads the torrent menus changelog scope`() {
        assertEquals(listOf("BitTorrent", "Torrent menus"), changelogScopes(AppCompatibilities.BITTORRENT))
    }

    @Test
    fun `utorrent also reads the torrent menus changelog scope`() {
        assertEquals(listOf("µTorrent", "Torrent menus"), changelogScopes(AppCompatibilities.UTORRENT))
    }

    @Test
    fun `patches menu scope lists the apps that carry the menu`() {
        // when
        val packages = changelogScopeRows("scope", PATCHES_MENU_SCOPE)

        // then
        assertTrue(MAIL_PACKAGE in packages)
        assertTrue(AppCompatibilities.HIDDEN_SETTINGS.packageName in packages)
        assertTrue(AppCompatibilities.PERPLEXITY.packageName !in packages)
    }

    @Test
    fun `family rows list every app of the pepper and proton families`() {
        // when
        val pepper = changelogScopeRows("family", "Pepper")
        val proton = changelogScopeRows("family", PROTON_SCOPE)

        // then
        assertEquals(AppCompatibilities.PEPPER_APPS.mapNotNull { it.packageName }.toSet(), pepper)
        assertEquals(AppCompatibilities.PROTON_APPS.mapNotNull { it.packageName }.toSet(), proton)
    }

    @Test
    fun `scope of an app lists its variant builds`() {
        // when
        val pass = changelogScopeRows("family", "Proton Pass")
        val vpn = changelogScopeRows("family", "Proton VPN")

        // then
        assertEquals(setOf(AppCompatibilities.PROTON_PASS_FDROID.packageName), pass)
        assertEquals(setOf(AppCompatibilities.PROTON_VPN_FDROID.packageName), vpn)
    }

    @Test
    fun `alias scopes list the apps they name`() {
        // when
        val torrent = changelogScopeRows("family", "Torrent menus")
        val vpnSuper = changelogScopeRows("family", "VPN Super")

        // then
        assertEquals(setOf(AppCompatibilities.BITTORRENT.packageName, AppCompatibilities.UTORRENT.packageName), torrent)
        assertEquals(setOf(AppCompatibilities.VPN_SUPER.packageName), vpnSuper)
    }

    @Test
    fun `family of an app outside every family is null`() {
        // when
        val family = changelogFamily(AppCompatibilities.PERPLEXITY.packageName!!)

        // then
        assertNull(family)
        assertEquals(listOf("Shared"), familyScopes(family))
    }

    private fun changelogScopeRows(kind: String, name: String) =
        PatchCatalogTest::class.java.getResourceAsStream("/changelog-scopes.tsv")!!.bufferedReader().readLines()
            .map { it.split("\t") }.filter { it[0] == kind && it[1] == name }.map { it[2] }.toSet()

    @Test
    fun `catalog lines of other packages and blank names are skipped`() {
        // given
        val lines = listOf("a.b\tFirst\tOne.", "c.d\tOther\tTwo.", "a.b\t\tBlank.", "a.b\tSecond", "a.b\tFirst\tAgain.")

        // when
        val catalog = parseCatalog(lines, "a.b")

        // then
        assertEquals(listOf("First" to "One.", "Second" to ""), catalog)
    }
}
