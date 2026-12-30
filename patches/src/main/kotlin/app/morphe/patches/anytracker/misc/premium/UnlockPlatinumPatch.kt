/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.anytracker.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.validate
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.revenuecat.grantRevenueCatEntitlements
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patches.shared.misc.extension.sharedRevenuecatExtensionPatch

private const val ENTITLEMENT = "android-platinum"
private const val PRODUCT = "android_platinum_yearly"

@Suppress("unused")
val unlockPlatinumPatch = patch(
    name = "Unlock Platinum",
    description = "Unlocks the Platinum plan with unlimited tracked items, every-minute updates, widgets, " +
        "watchlists and backups.",
) {
    dependsOn(sharedRevenuecatExtensionPatch, spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.ANYTRACKER)
    dependsOn(removePairipProtectionPatch)

    execute {
        grantRevenueCatEntitlements(ENTITLEMENT to PRODUCT)

        val verifiedPlanConstructor = VerifiedPlanConstructorFingerprint.matchOrNull()?.method
        if (verifiedPlanConstructor != null) {
            verifiedPlanConstructor.keepPlatinumPlanVerified()
        } else {
            unlockUnverifiedPlan()
        }
    }
}

private fun MutableMethod.keepPlatinumPlanVerified() {
    val instantClass = parameterTypes[1]
    addInstructions(
        0,
        """
            const-string p1, "PLATINUM"
            invoke-static { p1 }, $PLAN_CLASS->valueOf(Ljava/lang/String;)$PLAN_CLASS
            move-result-object p1
            invoke-static {}, $instantClass->now()$instantClass
            move-result-object p2
            const/4 p3, 0x0
        """,
    )
}

private fun unlockUnverifiedPlan() {
    RequestCustomerInfoFingerprint.match().let { match ->
        val (fetchPolicyCall) = match.instructionMatches
        match.method.useCachedCustomerInfo(fetchPolicyCall.index)

        planStateConstructorFingerprint(match.classDef.type).match().let { constructor ->
            constructor.method.loadPlatinumPlan(constructor.instructionMatches.single().index)
        }
    }

    FetchPlanFingerprint.match().let { match ->
        val (invalidateCacheIndex, fetchPolicyIndex, _, basicFallbackIndex) =
            match.instructionMatches.map { it.index }
        match.method.apply {
            loadPlatinumPlan(basicFallbackIndex)
            useCachedCustomerInfo(fetchPolicyIndex)
            removeInstruction(invalidateCacheIndex)
        }
    }

    if (validate) StoredPlanDefaultFingerprint.matchAll(3..3)

    StoredPlanDefaultFingerprint.matchAllMethodIndicesForEach { defaultIndex ->
        val register = getInstruction<OneRegisterInstruction>(defaultIndex).registerA
        replaceInstruction(defaultIndex, "const-string v$register, \"PLATINUM\"")
    }
}

private fun MutableMethod.useCachedCustomerInfo(policyIndex: Int) {
    val register = getInstruction<OneRegisterInstruction>(policyIndex).registerA
    replaceInstruction(
        policyIndex,
        "sget-object v$register, $CACHE_FETCH_POLICY_CLASS->CACHED_OR_FETCHED:$CACHE_FETCH_POLICY_CLASS",
    )
}

private fun MutableMethod.loadPlatinumPlan(planReadIndex: Int) {
    val register = getInstruction<OneRegisterInstruction>(planReadIndex).registerA
    replaceInstruction(planReadIndex, "const-string v$register, \"PLATINUM\"")
    addInstructions(
        planReadIndex + 1,
        """
            invoke-static { v$register }, $PLAN_CLASS->valueOf(Ljava/lang/String;)$PLAN_CLASS
            move-result-object v$register
        """,
    )
}
