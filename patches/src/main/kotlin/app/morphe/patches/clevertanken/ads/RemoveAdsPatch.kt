/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clevertanken.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.manifest.disableApplicationComponents
import app.morphe.patches.shared.misc.manifest.removeMetaData
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private val AD_SDK_PROVIDERS = setOf(
    "com.facebook.ads.AudienceNetworkContentProvider",
    "com.vungle.ads.VungleProvider",
)

private val AD_SDK_INITIALIZERS = setOf("com.unity3d.services.core.configuration.AdsSdkInitializer")

private const val AD_FREE_BUTTON_GROUP_KEY = 0x68784146

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes ads from the station lists and news, sponsored pins from the map, the ad-free offer, " +
        "recommended apps and rating requests.",
) {
    compatibleWith(AppCompatibilities.CLEVER_TANKEN)

    dependsOn(spoofCertificateHeaderPatch)

    execute {
        ShouldShowAdsFingerprint.method.returnEarly(false)
        ShouldShowGlobalCampaignsFingerprint.method.returnEarly(false)
        AddSponsoredMapPinsFingerprint.method.returnEarly()
        InitAdsFingerprint.method.returnEarly()
        InitAdMobSdkFingerprint.method.returnEarly()
        ShowRatingDialogFingerprint.method.returnEarly()
        LoadRecommendedAppsFingerprint.method.returnEarly(null)

        RateAppRowFingerprint.match().let { match ->
            match.method.removeInstruction(match.instructionMatches.last().index)
        }

        AdFreeButtonFingerprint.match().let { match ->
            val (_, showButton, getHasAdFree, startGroup) = match.instructionMatches
            val stateRegister = getHasAdFree.getInstruction<FiveRegisterInstruction>().registerC
            val composerRegister = startGroup.getInstruction<FiveRegisterInstruction>().registerC
            val scratchRegister =
                match.method.findFreeRegister(showButton.index, stateRegister, composerRegister)
            match.method.addInstruction(
                showButton.index + 1,
                "invoke-interface { v$composerRegister }, $COMPOSER->endReplaceGroup()V",
            )
            match.method.addInstructions(
                showButton.index,
                """
                    const v$scratchRegister, $AD_FREE_BUTTON_GROUP_KEY
                    invoke-interface { v$composerRegister, v$scratchRegister }, $COMPOSER->startReplaceGroup(I)V
                    invoke-virtual { v$stateRegister }, ${getHasAdFree.methodReference}
                    move-result v$scratchRegister
                    if-eqz v$scratchRegister, :end_group
                """,
                ExternalLabel("end_group", match.method.getInstruction(showButton.index + 1)),
            )
        }

        document("AndroidManifest.xml").use { document ->
            document.disableApplicationComponents(AD_SDK_PROVIDERS)
            document.removeMetaData(AD_SDK_INITIALIZERS)
        }
    }
}
