/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.writeit.misc.bundle

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith

class DisableLiveUpdatesPatchTest {
    @Test
    fun setsLiveUpdateStrategyToNone() {
        val patched = disableLiveUpdates("""{"autoUpdateStrategy":"background"}""", "capacitor.config.json")

        assertContains(patched, """"autoUpdateStrategy":"none"""")
    }

    @Test
    fun rejectsDuplicateLiveUpdateStrategies() {
        assertFailsWith<PatchException> {
            disableLiveUpdates(
                """{"autoUpdateStrategy":"background","autoUpdateStrategy":"background"}""",
                "capacitor.config.json",
            )
        }
    }
}
