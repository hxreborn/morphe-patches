/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.writeit.misc.tracking

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val TELEMETRY_PLUGIN =
    "setup(e){if(!i_.isNativePlatform())return;" +
        "vv.setEnabled({enabled:!0}).catch(e=>J.error(`Crashlytics setEnabled failed`,e))," +
        "yv.setEnabled({enabled:!0}).catch(e=>J.error(`Performance setEnabled failed`,e))," +
        "yv.startTrace({traceName:`web_boot`})}"

private const val TELEMETRY_MIRROR_PLUGIN =
    "setup(){let{public:e}=Vd();" +
        "b_.setEnabled({enabled:!0}).catch(e=>J.error(`Analytics setEnabled failed`,e));" +
        "let n={buildNumber:e.buildNumber};Uge({sinks:r})}"

private const val TELEMETRY_CHUNK = TELEMETRY_PLUGIN + TELEMETRY_MIRROR_PLUGIN

class DisableTrackingPatchTest {
    @Test
    fun disablesEveryFirebaseSdk() {
        val patched = disableTelemetryPlugins(TELEMETRY_CHUNK, "chunk.js")

        assertEquals(3, Regex("""setEnabled\(\{enabled:!1\}\)""").findAll(patched).count())
        assertEquals(false, "enabled:!0" in patched)
    }

    @Test
    fun returnsBeforeTheMirrorRegistersSinks() {
        val patched = disableTelemetryPlugins(TELEMETRY_CHUNK, "chunk.js")

        assertContains(patched, "`Analytics setEnabled failed`,e));return;let n=")
    }

    @Test
    fun rejectsAMissingSdkCall() {
        assertFailsWith<PatchException> {
            disableTelemetryPlugins(TELEMETRY_MIRROR_PLUGIN, "chunk.js")
        }
    }

    @Test
    fun rejectsAnAnalyticsCallInsideAnExpression() {
        assertFailsWith<PatchException> {
            disableTelemetryPlugins(TELEMETRY_CHUNK.replace("e));let n=", "e)),n="), "chunk.js")
        }
    }

    @Test
    fun disablesSentryWhateverTheDsn() {
        val patched = disableSentry("za({dsn:$.dsn,enabled:!!$.dsn,environment:$.environment})", "sentry.js")

        assertContains(patched, "dsn:$.dsn,enabled:!1,environment")
    }

    @Test
    fun rejectsAMissingSentryOption() {
        assertFailsWith<PatchException> {
            disableSentry("za({dsn:$.dsn,enabled:true})", "sentry.js")
        }
    }
}
