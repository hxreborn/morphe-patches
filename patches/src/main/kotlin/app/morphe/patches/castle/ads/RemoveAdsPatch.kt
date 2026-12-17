/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.castle.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.baiduprotect.isBaiduProtectBuild
import app.morphe.patches.shared.misc.baiduprotect.unpackBaiduProtectPatch
import app.morphe.patches.shared.misc.secshell.editSecShellPayload
import app.morphe.patches.shared.misc.secshell.secShellPayloadPatch
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val AD_LOCATION_CLASS = "Lcom/gxgx/daqiandy/bean/AdsStateBean;"
private const val AD_PLACEMENT_CLASS = "Lcom/gxgx/daqiandy/bean/AdsMaxStateBean;"
private const val AD_SDK_CLASS = "Lcom/secmtp/sdk/core/api/ATSDK;"
private val AUTO_AD_CLASSES = listOf(
    "Lcom/secmtp/sdk/interstitial/api/ATInterstitialAutoAd;",
    "Lcom/secmtp/sdk/rewardvideo/api/ATRewardVideoAutoAd;",
)

internal const val REWARD_FLOW_LOG = "maxAd====show======adType=="
internal const val REWARD_CLOSE_LOG = "self ads close"

private const val PLACEMENT_DISABLED = """
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    return-object v0
"""

private fun completeRewardedActions(rewardFlow: MutableMethod, fields: List<Field>, completions: List<MethodReference>) {
    val (listener, complete) = fields
        .firstNotNullOfOrNull { field ->
            completions.firstOrNull { it.definingClass == field.type }?.let { field to it }
        } ?: throw PatchException("No reward listener call in ${rewardFlow.definingClass}")

    rewardFlow.addInstructions(
        0,
        """
            iget-object v0, p0, ${descriptor(listener)}
            if-eqz v0, :done
            invoke-interface { v0 }, ${descriptor(complete)}
            :done
            return-void
        """,
    )
}

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes banner, video, interstitial and rewarded ads. Actions that waited on a rewarded ad run immediately.",
) {
    compatibleWith(AppCompatibilities.CASTLE)

    dependsOn(secShellPayloadPatch, unpackBaiduProtectPatch)

    execute {
        if (isBaiduProtectBuild) {
            completeRewardedActions(
                RewardFlowFingerprint.method,
                RewardFlowFingerprint.classDef.instanceFields.toList(),
                RewardCloseFingerprint.originalMethod.instructions.mapNotNull { it.getReference<MethodReference>() },
            )
            AdLocationEnabledFingerprint.method.returnEarly(false)
            AdPlacementStatusFingerprint.method.addInstructions(0, PLACEMENT_DISABLED)
            mutableClassDefBy(AD_SDK_CLASS).methods.filter { it.name == "init" }.forEach { it.returnEarly() }
            AUTO_AD_CLASSES.map(::mutableClassDefBy).forEach { autoAd ->
                autoAd.methods.filter { it.name == "init" || it.name == "show" }.forEach { it.returnEarly() }
                autoAd.methods.single { it.name == "isAdReady" }.returnEarly(false)
            }
            return@execute
        }

        editSecShellPayload {
            val rewardFlow = methodUsingString(REWARD_FLOW_LOG)
            completeRewardedActions(
                rewardFlow,
                instanceFields(rewardFlow.definingClass),
                referencesInMethodUsing(REWARD_CLOSE_LOG).filterIsInstance<MethodReference>(),
            )
            method(AD_LOCATION_CLASS, "getEnable").returnEarly(false)
            replaceBody(AD_PLACEMENT_CLASS, "getStatus", registers = 2, smali = PLACEMENT_DISABLED)
            methods(AD_SDK_CLASS, "init").forEach { it.returnEarly() }
            AUTO_AD_CLASSES.forEach { autoAd ->
                methods(autoAd, "init").forEach { it.returnEarly() }
                methods(autoAd, "show").forEach { it.returnEarly() }
                method(autoAd, "isAdReady").returnEarly(false)
            }
        }
    }
}
