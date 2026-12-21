/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.podcastrepublic.misc.ads

import app.morphe.patcher.Match
import app.morphe.patcher.Match.InstructionMatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val DEX_TRUE = "0x1"

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes in-app ads and frees up banner space.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.PODCAST_REPUBLIC)

    execute {
        val license = AdLicenseFingerprint.match()
        val (_, _, licenseReadResult) = license.instructionMatches
        license.setResultTrue(licenseReadResult)

        val bannerVisibility = bannerVisibilityFingerprint(license.method.definingClass).match()
        val (_, _, _, noAdsResult) = bannerVisibility.instructionMatches
        bannerVisibility.setResultTrue(noAdsResult)
    }
}

private fun Match.setResultTrue(result: InstructionMatch) {
    val register = result.getInstruction<OneRegisterInstruction>().registerA
    method.addInstruction(result.index + 1, "const/4 v$register, $DEX_TRUE")
}
