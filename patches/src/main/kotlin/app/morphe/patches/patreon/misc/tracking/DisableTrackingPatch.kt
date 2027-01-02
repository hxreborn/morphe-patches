/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.patreon.misc.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.patreon.misc.featureflags.featureFlagsPatch
import app.morphe.patches.patreon.misc.settings.PATREON_EXTENSION_PACKAGE
import app.morphe.patches.patreon.misc.settings.markFeaturePatched
import app.morphe.patches.patreon.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.AppsFlyerInitFingerprint
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val TRACKING_CLASS = "${PATREON_EXTENSION_PACKAGE}tracking/Tracking;"

private fun MutableMethod.skipWhenTrackingDisabled(returnInstructions: String) = addInstructions(
    0,
    """
        invoke-static { }, $TRACKING_CLASS->isDisabled()Z
        move-result v0
        if-eqz v0, :track
        $returnInstructions
    """,
    ExternalLabel("track", getInstruction(0)),
)

@Suppress("unused")
val disableTrackingPatch: Patch = patch(
    name = "Disable tracking",
    description = "Disables Amplitude, AppsFlyer, Sentry, Sift and Mux data collection.",
) {
    compatibleWith(AppCompatibilities.PATREON)

    dependsOn(patchesSettingsPatch, featureFlagsPatch)

    execute {
        markFeaturePatched(TRACKING_CLASS, disableTrackingPatch)

        AmplitudeLogEventFingerprint.method.skipWhenTrackingDisabled(
            """
                const-wide/16 v0, -0x1
                return-wide v0
            """,
        )
        AppsFlyerInitFingerprint.method.skipWhenTrackingDisabled("return-object p0")
        listOf(
            AppsFlyerStartFingerprint,
            SiftOpenFingerprint,
            SiftCollectFingerprint,
            MuxEventDispatchFingerprint,
        ).forEach { it.method.skipWhenTrackingDisabled("return-void") }

        val setDsnIndex = SentryOptionsFingerprint.instructionMatches.single().index
        SentryOptionsFingerprint.method.apply {
            val dsnRegister = getInstruction<FiveRegisterInstruction>(setDsnIndex).registerD
            addInstructions(
                setDsnIndex,
                """
                    invoke-static { v$dsnRegister }, $TRACKING_CLASS->sentryDsn(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$dsnRegister
                """,
            )
        }
    }
}
