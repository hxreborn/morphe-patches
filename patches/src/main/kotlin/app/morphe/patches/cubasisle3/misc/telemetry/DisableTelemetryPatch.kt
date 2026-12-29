/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.cubasisle3.misc.telemetry

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private val BLOCKING_SETTINGS = listOf(
    "com.bugsnag.android.ENDPOINT_NOTIFY",
    "com.bugsnag.android.ENDPOINT_SESSIONS",
    "com.bugsnag.android.ENABLED_RELEASE_STAGES",
)

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Stops crash reports, sessions and configuration requests from reaching Bugsnag.",
) {
    compatibleWith(AppCompatibilities.CUBASIS_LE_3)

    execute {
        BugsnagManifestSettingsFingerprint.match().let { match ->
            val (apiKey, getApiKey) = match.instructionMatches
            val settings = getApiKey.getInstruction<FiveRegisterInstruction>().registerC

            match.method.addInstructions(
                apiKey.index,
                BLOCKING_SETTINGS.joinToString("\n") { key ->
                    """
                        const-string t0, "$key"
                        const-string t1, ""
                        invoke-virtual { v$settings, t0, t1 }, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V
                    """
                },
            )
        }
    }
}
