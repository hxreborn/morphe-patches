/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.fix.version

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class SpoofVersionPatchTest {
    @Test
    fun `report newer version for apps below friends feed minimum`() {
        listOf("3.98.0", "3.101.1", "3.102.0").forEach { assertTrue(isBelowFriendsFeedMinimum(it), it) }
    }

    @Test
    fun `keep own version from friends feed minimum up`() {
        listOf("3.103.1", "3.104.0", "3.105.1", "4.0.0").forEach { assertFalse(isBelowFriendsFeedMinimum(it), it) }
    }
}
