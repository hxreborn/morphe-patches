/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.echogram.misc.premium

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium features. Cloud Sync is not unlocked.",
) {
    dependsOn(removePairipProtectionPatch, spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.ECHOGRAM)

    execute {
        val (_, entitlementStore) = EntitlementSyncFingerprint.match().instructionMatches
        val premiumStateClass = entitlementStore.fieldReference.definingClass

        val premiumStateInitializer = premiumStateInitializerFingerprint(premiumStateClass).match()
        val (mutableStateFlowCall, entitlementStateStore, asStateFlowCall, premiumStateStore) =
            premiumStateInitializer.instructionMatches
        val entitlementState = entitlementStateStore.fieldReference
        val premiumState = premiumStateStore.fieldReference

        val syncCollectorClass = SyncEngineAttachFingerprint.originalMethod.definingClass
        val syncCategoryClass = SyncCategoryFingerprint.originalMethod.definingClass
        val syncUserFlow = syncUserFlowFingerprint(premiumState, syncCollectorClass).match()
        val cloudSyncScreen = cloudSyncScreenFingerprint(premiumState, syncCategoryClass).match()
        val premiumCacheWriter = premiumCacheWriterFingerprint(premiumState, entitlementState).match()

        val (syncUserFlowRead) = syncUserFlow.instructionMatches
        val (cloudSyncScreenRead) = cloudSyncScreen.instructionMatches
        val (_, _, premiumCacheSourceRead) = premiumCacheWriter.instructionMatches

        fun Match.readEntitlementState(premiumStateRead: Match.InstructionMatch) {
            val register = premiumStateRead.getInstruction<OneRegisterInstruction>().registerA
            method.replaceInstruction(premiumStateRead.index, "sget-object v$register, $entitlementState")
        }

        syncUserFlow.readEntitlementState(syncUserFlowRead)
        cloudSyncScreen.readEntitlementState(cloudSyncScreenRead)
        premiumCacheWriter.readEntitlementState(premiumCacheSourceRead)

        val mutableStateFlowFactory = mutableStateFlowCall.methodReference
        val register = asStateFlowCall.getInstruction<FiveRegisterInstruction>().registerC
        premiumStateInitializer.method.addInstructions(
            asStateFlowCall.index,
            """
                sget-object v$register, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-static { v$register }, $mutableStateFlowFactory
                move-result-object v$register
            """,
        )
    }
}
