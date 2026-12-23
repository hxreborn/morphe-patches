/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.clone

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class CloneStringsTest {
    private val renames = mapOf(
        "com.example.app" to "com.example.app.clone1",
        "com.example.app.provider.contacts" to "com.example.app.clone1.provider.contacts",
    )

    @Test
    fun `rename an exact match`() {
        assertEquals("com.example.app.clone1", cloneString("com.example.app", renames))
    }

    @Test
    fun `rename the authority of a content uri`() {
        assertEquals(
            "content://com.example.app.clone1.provider.contacts/calls",
            cloneString("content://com.example.app.provider.contacts/calls", renames),
        )
    }

    @Test
    fun `keep a content uri with an unrelated authority`() {
        assertNull(cloneString("content://com.other.provider/calls", renames))
    }

    @Test
    fun `keep a string that only contains a rename`() {
        assertNull(cloneString("prefix com.example.app", renames))
    }
}
