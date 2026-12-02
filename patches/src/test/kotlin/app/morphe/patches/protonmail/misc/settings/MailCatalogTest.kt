/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.protonmail.misc.settings

import app.morphe.patches.BundlePatches
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val MAIL_PACKAGE = "ch.protonmail.android"

internal class MailCatalogTest {
    @Test
    fun `catalog equals the declared named patches compatible with Proton Mail`() {
        // given
        val declaredNames = BundlePatches.declared.map { it.patch }
            .filter { patch -> patch.name != null && patch.compatibility.orEmpty().any { it.packageName == MAIL_PACKAGE } }
            .map { it.name }
            .toSet()

        // when
        val catalogNames = mailCatalog().map { it.name }

        // then
        assertEquals(declaredNames, catalogNames.toSet())
        assertEquals(catalogNames.size, catalogNames.toSet().size)
    }

    @Test
    fun `every catalog patch is compatible with Proton Mail and has a description`() {
        // when
        val catalog = mailCatalog()

        // then
        assertTrue(catalog.all { patch -> patch.compatibility.orEmpty().any { it.packageName == MAIL_PACKAGE } })
        assertTrue(catalog.all { !it.description.isNullOrBlank() })
    }
}
