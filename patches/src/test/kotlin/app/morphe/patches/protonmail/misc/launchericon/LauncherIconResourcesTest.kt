/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.launchericon

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class LauncherIconResourcesTest {
    private val colors = EnvelopeColors("envelope", body = "#ffffffff", shade = "#ff8c8c8c")

    @Test
    fun `envelope takes the new body color and gradients`() {
        // given
        val envelope = """<vector><path a="@color/cornflower_blue"/><path a="@drawable/${'$'}ic_launcher_foreground__1"/>""" +
            """<path a="@drawable/${'$'}ic_launcher_foreground__2"/></vector>"""

        // when
        val recolored = recolorEnvelope(envelope, colors)

        // then
        assertEquals(
            """<vector><path a="#ffffffff"/><path a="@drawable/envelope_fold"/><path a="@drawable/envelope_side"/></vector>""",
            recolored,
        )
    }

    @Test
    fun `gradient takes both new colors`() {
        assertEquals(
            """<gradient><item c="#ff8c8c8c"/><item c="#ffffffff"/></gradient>""",
            recolorGradient("""<gradient><item c="#ffe2dbff"/><item c="@color/cornflower_blue"/></gradient>""", colors),
        )
    }

    @Test
    fun `rejects a gradient without the host colors`() {
        assertFailsWith<PatchException> { recolorGradient("<gradient/>", colors) }
    }
}
