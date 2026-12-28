/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gammascan.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Disables banner and native ads, skips the ad consent form at start, " +
        "and removes the Remove ads row from the side menu.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.GAMMA_SCAN)

    execute {
        val bannerAdType = BannerAdCreationFingerprint.instructionMatches.first()
            .instruction.getReference<TypeReference>()!!.type
        bannerAdLoadFingerprint(bannerAdType).method.returnEarly()
        NativeAdLoadFingerprint.method.returnEarly()

        ShowConsentFormFingerprint.method.apply {
            addInstructions(
                0,
                """
                    if-nez p2, :requested_by_user
                    return-void
                """,
                ExternalLabel("requested_by_user", getInstruction(0)),
            )
        }

        RemoveAdsRowFingerprint.matchOrNull()?.let { menu ->
            menu.method.removeInstruction(menu.instructionMatches.last().index)
        }
    }
}
