/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.nextdoor.misc.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Sentry error reporting and session replay, Datadog logs and traces, " +
        "Firebase Analytics and Mapbox telemetry from collecting usage data.",
) {
    compatibleWith(AppCompatibilities.NEXTDOOR)

    dependsOn(disableAnalyticsCollectionPatch, deactivateFirebaseAnalyticsPatch, spoofCertificateHeaderPatch)

    execute {
        SentryInitFingerprint.method.returnEarly()

        ApplicationInitializerFingerprint.apply {
            val mapboxIndex = instructionMatches.single { it.filter === mapboxAccessToken }.index
            val datadogIndex = instructionMatches.single { it.filter === datadogEnvironment }.index

            method.apply {
                addInstruction(datadogIndex, "return-void")

                val token = getInstruction<FiveRegisterInstruction>(mapboxIndex)
                val enabled = token.registerC
                val callback = findFreeRegister(mapboxIndex, enabled)
                addInstructions(
                    mapboxIndex + 1,
                    """
                        const/4 v$enabled, 0x0
                        const/4 v$callback, 0x0
                        invoke-static { v$enabled, v$callback }, Lcom/mapbox/common/TelemetryUtils;->setEventsCollectionState(ZLcom/mapbox/common/TelemetryUtilsResponseCallback;)V
                    """,
                )
            }
        }
    }
}
