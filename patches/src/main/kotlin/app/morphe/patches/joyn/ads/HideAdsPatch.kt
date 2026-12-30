/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.joyn.ads

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val DISABLED_ARM_SEARCH_RANGE = 10

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes ads before and during videos. Live TV is unavailable from outside Joyn's supported countries.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.JOYN, AppCompatibilities.JOYN_AT)

    execute {
        val adsDisabledLogLambdaType = AdsDisabledLogMessageFingerprint.match().classDef.type
        val match = enableAdsCheckFingerprint(adsDisabledLogLambdaType).match()
        val (_, _, _, enableAdsResult, enableAdsBranch) = match.instructionMatches
        val method = match.method

        val disabledArm = method.getInstruction<BuilderOffsetInstruction>(enableAdsBranch.index).target.location.index
        val logsAdsDisabled = newInstance(adsDisabledLogLambdaType)
        val instructions = method.instructions
        val armLogsAdsDisabled = (disabledArm until minOf(disabledArm + DISABLED_ARM_SEARCH_RANGE, instructions.size))
            .any { logsAdsDisabled.matches(method, instructions[it]) }
        if (!armLogsAdsDisabled) {
            throw PatchException("The enable-ads check does not branch to the ads-disabled log")
        }

        val register = enableAdsResult.getInstruction<OneRegisterInstruction>().registerA
        method.replaceInstruction(enableAdsResult.index, "const/4 v$register, 0x0")
    }
}
