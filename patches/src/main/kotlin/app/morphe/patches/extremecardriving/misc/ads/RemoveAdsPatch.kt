/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.extremecardriving.misc.ads

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.il2cpp.editIl2Cpp
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private val CHECK_NO_ADS_DEBUG_SWITCH = MaskedPattern(
    "check the no ads debug switch",
    """
        08 00 00 12
        ?? ?? ?? 39
        ?? ?? ?? 36
        e0 03 13 aa
    """,
)

private val CHECK_REWARDED_AD_LOADED = MaskedPattern(
    "check that a rewarded ad is loaded",
    """
        e2 03 1f aa
        ?? ?? ?? 94
        ?? ?? ?? 36
    """,
)

private val INVOKE_REWARD_CALLBACK = MaskedPattern(
    "invoke the reward callback",
    """
        a8 00 00 b4
        00 ?? ?? f9
        01 ?? ?? f9
        02 ?? ?? f9
        40 00 1f d6
        c0 03 5f d6
    """,
)

private const val SKIP_NO_ADS_INDEX = 2
private const val REWARD_ARGUMENT_REGISTER = 2
private const val REWARD_CALLBACK_REGISTER = 8

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes banner, interstitial, app open and billboard ads, and the ad-free offer. Grants ad rewards without a video.",
) {
    compatibleWith(AppCompatibilities.EXTREME_CAR_DRIVING)
    availability(requireArm64StandardInstall)

    execute {
        editIl2Cpp {
            val ads = topLevelType("ExtremeAds", "Refactor")
            val checkDebugSwitch = patternOffsetInMethod(methodOffset(ads, "Initialize"), CHECK_NO_ADS_DEBUG_SWITCH)
            writeInstructions(checkDebugSwitch + SKIP_NO_ADS_INDEX * Arm64.INSTRUCTION_BYTES, Arm64.NOP)

            val billboards = topLevelType("ImmersiveAdManager")
            listOf("IsAnzuEnabled", "IsEncoreEnabled", "IsGadsmeBannerEnabled", "IsGadsmeVideoEnabled").forEach {
                writeInstructions(methodOffset(billboards, it), Arm64.clearW(0), Arm64.RETURN)
            }

            val isAdFreeOfferEnabled = methodOffset(topLevelType("RemoteFile_UserConfiguration"), "NoAdsEnabled")
            writeInstructions(isAdFreeOfferEnabled, Arm64.clearW(0), Arm64.RETURN)

            val callLoadedCheck = Arm64.INSTRUCTION_BYTES +
                patternOffsetInMethod(methodOffset(ads, "IsRewardedFlowAvailable", 1), CHECK_REWARDED_AD_LOADED)
            val isRewardedAdLoaded = Arm64.branchLinkTarget(readInstruction(callLoadedCheck), callLoadedCheck)
            writeInstructions(isRewardedAdLoaded, Arm64.moveWideZero(0, 1), Arm64.RETURN)
            writeInstructions(methodOffset(ads, "LoadVideoReward", 1), Arm64.RETURN)

            val adClosed = methodOffset(nestedTypeWithField(ads, "_placement"), "<ShowVideoReward>b__1", 1)
            val invokeReward = patternOffsetInMethod(adClosed, INVOKE_REWARD_CALLBACK)
            writeInstructions(
                methodOffset(ads, "ShowVideoReward", 4),
                Arm64.moveRegister(REWARD_CALLBACK_REGISTER, REWARD_ARGUMENT_REGISTER),
                *IntArray(INVOKE_REWARD_CALLBACK.size / Arm64.INSTRUCTION_BYTES) { readInstruction(invokeReward, it) },
            )
        }
    }
}
