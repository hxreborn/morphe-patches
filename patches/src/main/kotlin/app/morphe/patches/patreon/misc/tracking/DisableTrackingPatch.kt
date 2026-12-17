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
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.patreon.misc.featureflags.featureFlagsPatch
import app.morphe.patches.patreon.misc.settings.PATREON_EXTENSION_PACKAGE
import app.morphe.patches.patreon.misc.settings.markFeaturePatched
import app.morphe.patches.patreon.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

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

private fun MutableMethod.skipReturningDefault() = skipWhenTrackingDisabled(
    when {
        returnType == "V" -> "return-void"
        returnType == "Ljava/lang/Object;" -> {
            val unit = instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .firstOrNull { it.definingClass == "Lkotlin/Unit;" }
                ?: throw PatchException("No kotlin.Unit read in $definingClass->$name")
            "sget-object v0, ${descriptor(unit)}\nreturn-object v0"
        }
        else -> throw PatchException("Unexpected return type $returnType in $definingClass->$name")
    },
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
        listOf(AppsFlyerInitFingerprint, AppsFlyerStartFingerprint)
            .map { it.method }
            .distinctBy { "${it.definingClass}->${it.name}${it.parameterTypes}" }
            .forEach { it.skipReturningDefault() }
        listOf(SiftOpenFingerprint, SiftCollectFingerprint)
            .forEach { it.method.skipWhenTrackingDisabled("return-void") }

        val muxMethods = MuxStatsTrackingFingerprint.matchAll()
        muxMethods.forEach { it.method.skipWhenTrackingDisabled("return-void") }
        muxMethods.first().classDef.methods.single { it.name == "release" && it.parameterTypes.isEmpty() }
            .skipWhenTrackingDisabled("return-void")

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
