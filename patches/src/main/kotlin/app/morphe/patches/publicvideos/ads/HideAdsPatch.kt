/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.publicvideos.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val AD_SOURCE_TYPES = listOf("InlineAdSource", "InterstitialAdSource", "RewardedAdSource", "AppOpenAdSource")

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes ads from the feed and under posts, plus app open, interstitial and rewarded " +
        "placements and the sponsor banner on the launch screen.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.PUBLIC)

    execute {
        InitializeMobileAdsFingerprint.method.addInstructions(
            0,
            """
                sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object p1
            """,
        )

        val amazon = RegisterAmazonAdsFingerprint.match()
        amazon.instructionMatches.reversed().forEach { amazon.method.removeInstruction(it.index) }

        val audienceNetwork = InitializeAudienceNetworkFingerprint.match()
        audienceNetwork.method.removeInstruction(audienceNetwork.instructionMatches.single().index)

        AD_SOURCE_TYPES.forEach { adSourceLookupFingerprint(it).method.returnEarly(null) }
        InitializeAdsSdkMobileAdsFingerprint.method.returnEarly()

        SplashForegroundImageFingerprint.match().apply {
            val (_, _, imageUrlResult) = instructionMatches
            val index = imageUrlResult.index
            val register = imageUrlResult.getInstruction<OneRegisterInstruction>().registerA
            method.addInstruction(index + 1, "const-string v$register, \"\"")
        }
    }
}
