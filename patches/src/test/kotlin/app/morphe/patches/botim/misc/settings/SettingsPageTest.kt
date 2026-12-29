/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.misc.settings

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val ABOUT_ROW = """{
  "viewType": "novaListItemScenarios",
  "titleText": "text://about-1",
  "description": "@{supportVersion:?Version}",
  "leadingIcon": "info_circle_line",
  "trailingIcon": "@{trailingIcon:?chevron_right_line}",
  "events": [ { "event": "onClick", "handler": "@{supportAboutHandler}" } ]
}"""

private const val INVITE_ROW = """{
  "viewType": "novaListItemScenarios",
  "titleText": "text://invite-a-friend",
  "events": [ { "event": "onClick", "handler": "@{supportInviteFriendHandler}" } ]
}"""

private const val PATCHES_ROW = """{
  "viewType": "novaListItemScenarios",
  "titleText": "hxreborn patches",
  "leadingIcon": "magic_wand_02_line",
  "trailingIcon": "@{trailingIcon:?chevron_right_line}",
  "events": [ { "event": "onClick", "handler": "@{hxPatchesHandler}" } ]
}"""

internal class SettingsPageTest {
    @Test
    fun `patches row follows the About row and copies its look`() {
        assertEquals(
            "[$ABOUT_ROW,\n$PATCHES_ROW, $INVITE_ROW]",
            addPatchesRow("[$ABOUT_ROW, $INVITE_ROW]"),
        )
    }

    @Test
    fun `a page without the About row is refused`() {
        assertFailsWith<PatchException> { addPatchesRow("[$INVITE_ROW]") }
    }
}
