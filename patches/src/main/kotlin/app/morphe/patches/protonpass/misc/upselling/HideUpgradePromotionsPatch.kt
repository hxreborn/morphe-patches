/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.protonpass.misc.upselling

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.protonpass.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonUpgradePromotionRowsExtensionPatch
import app.morphe.patches.shared.misc.proton.UPSELLING_VISIBILITY_CLASS
import app.morphe.patches.shared.misc.proton.markUpgradePromotionsPatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.proton.returnVoidWhenUpsellingHidden
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField

private const val ORIGINAL_UPGRADE_AVAILABLE_FIELD = "originalUpgradeAvailable"
private const val ACCESS_UPSELL = "Upsell"
private const val ACCESS_HIDDEN = "Hidden"
private const val DARK_WEB_LOADING = "FreeLoading"
private const val DARK_WEB_NO_BREACHES = "FreeNoDataBreaches"
private const val SENTINEL_STATE_TEXT = "SecurityCenterHomeState(isSentinelEnabled="
private const val SENTINEL_PAID_FEATURE_LABEL = "isSentinelPaidFeature="
private const val UPSELL_ONBOARDING_ROUTE_TEXT = "UpsellV2AndOnboarding"
private const val ONBOARDING_ROUTE_TEXT = "OnBoarding"

private val Match.originalUpgradeAvailableField
    get() = "${classDef.type}->$ORIGINAL_UPGRADE_AVAILABLE_FIELD:Z"

private fun Match.preserveAndResolveUpgradeAvailable() {
    val (upgradeAvailableWrite) = instructionMatches
    val put = upgradeAvailableWrite.getInstruction<TwoRegisterInstruction>()

    classDef.instanceFields.add(
        ImmutableField(
            classDef.type,
            ORIGINAL_UPGRADE_AVAILABLE_FIELD,
            "Z",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            null,
            null,
            null,
        ).toMutable(),
    )
    method.addInstructions(
        upgradeAvailableWrite.index,
        """
            iput-boolean v${put.registerA}, v${put.registerB}, $originalUpgradeAvailableField
            invoke-static/range { v${put.registerA} .. v${put.registerA} }, $UPSELLING_VISIBILITY_CLASS->resolveUpgradeAvailable(Z)Z
            move-result v${put.registerA}
        """,
    )
}

private fun Match.readOriginalUpgradeAvailable() {
    val (upgradeAvailableRead) = instructionMatches
    val get = upgradeAvailableRead.getInstruction<TwoRegisterInstruction>()
    method.replaceInstruction(
        upgradeAvailableRead.index,
        "iget-boolean v${get.registerA}, v${get.registerB}, $originalUpgradeAvailableField",
    )
}

@Suppress("unused")
val hideUpgradePromotionsPatch: Patch = patch(
    name = "Hide upgrade promotions",
    description = "Hides the Upgrade buttons, upgrade prompts and the welcome offer after signing in. " +
        "Plan limits still apply.",
) {
    compatibleWith(AppCompatibilities.PROTON_PASS, AppCompatibilities.PROTON_PASS_FDROID)
    dependsOn(protonUpgradePromotionRowsExtensionPatch)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata("hideUpgradePromotions", hideUpgradePromotionsPatch, withDescription = true)
        markUpgradePromotionsPatched()

        UpgradeInfoConstructorFingerprint.match().preserveAndResolveUpgradeAvailable()
        PlanLimitReachedFingerprint.match().readOriginalUpgradeAvailable()
        UpgradeButtonFingerprint.matchOrNull()?.method?.returnVoidWhenUpsellingHidden()
        AttachmentsStateConstructorFingerprint.matchOrNull()?.hideAttachmentsUpsell()
        hideDarkWebMonitoringUpsell()
        hideSentinelUpsellRow()
        hideOnboardingUpsell()
    }
}

private fun Match.hideAttachmentsUpsell() {
    val upgradeParameter = method.parameterTypes.last().toString()
    if (upgradeParameter == "Z") {
        method.addInstructions(
            0,
            """
                invoke-static { p5 }, $UPSELLING_VISIBILITY_CLASS->resolveUpgradeAvailable(Z)Z
                move-result p5
            """,
        )
        return
    }

    val upsell = toStringFingerprint(ACCESS_UPSELL, upgradeParameter).matchOrNull()?.classDef ?: return
    val hidden = toStringFingerprint(ACCESS_HIDDEN, upgradeParameter).matchOrNull()?.classDef ?: return
    val hiddenInstance = hidden.staticFields.single { it.type == hidden.type }
    val lastParameter = "p${method.parameterTypes.lastIndex + 1}"
    val register = method.getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
    method.addInstructionsWithLabels(
        0,
        """
            instance-of v$register, $lastParameter, ${upsell.type}
            if-eqz v$register, :shown
            invoke-static { }, $UPSELLING_VISIBILITY_CLASS->isHidden()Z
            move-result v$register
            if-eqz v$register, :shown
            sget-object $lastParameter, ${descriptor(hiddenInstance)}
        """,
        ExternalLabel("shown", method.getInstruction(0)),
    )
}

private fun hideDarkWebMonitoringUpsell() {
    val loading = toStringFingerprint(DARK_WEB_LOADING).matchOrNull()?.classDef ?: return
    val state = loading.interfaces.singleOrNull() ?: return
    val noBreaches = toStringFingerprint(DARK_WEB_NO_BREACHES, state).matchOrNull()?.classDef ?: return
    darkWebMonitoringSectionFingerprint(state).matchOrNull()?.method?.apply {
        val register = getFreeRegisterProvider(0, 1).getFreeRegister4Bit()

        addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $UPSELLING_VISIBILITY_CLASS->isHidden()Z
                move-result v$register
                if-eqz v$register, :shown
                move-object/from16 v$register, p2
                instance-of v$register, v$register, ${noBreaches.type}
                if-nez v$register, :hidden
                move-object/from16 v$register, p2
                instance-of v$register, v$register, ${loading.type}
                if-eqz v$register, :shown
                :hidden
                return-void
            """,
            ExternalLabel("shown", getInstruction(0)),
        )
    }
}

private fun hideSentinelUpsellRow() {
    val state = toStringFingerprint(SENTINEL_STATE_TEXT).matchOrNull() ?: return
    val paidFeature = state.method.instructions.toList()
        .dropWhile { (it as? ReferenceInstruction)?.reference.let { reference -> reference !is StringReference || !reference.string.contains(SENTINEL_PAID_FEATURE_LABEL) } }
        .firstNotNullOfOrNull { (it as? ReferenceInstruction)?.takeIf { instruction -> instruction.opcode == Opcode.IGET_BOOLEAN }?.getReference<FieldReference>() }
        ?: return
    sentinelUpsellRowFingerprint(state.classDef.type, paidFeature.name).matchOrNull()?.run {
        val (_, counterRowCall) = instructionMatches
        val rowIndex = counterRowCall.index
        val hidden = method.getFreeRegisterProvider(rowIndex, 1).getFreeRegister()

        method.addInstructionsWithLabels(
            rowIndex,
            """
                invoke-static { }, $UPSELLING_VISIBILITY_CLASS->isHidden()Z
                move-result v$hidden
                if-nez v$hidden, :skip_row
            """,
            ExternalLabel("skip_row", method.getInstruction(rowIndex + 1)),
        )
    }
}

private fun hideOnboardingUpsell() {
    val upsellRoute = toStringFingerprint(UPSELL_ONBOARDING_ROUTE_TEXT).matchOrNull()?.classDef ?: return
    val navigation = upsellRoute.interfaces.singleOrNull() ?: return
    val onboardingRoute = toStringFingerprint(ONBOARDING_ROUTE_TEXT, navigation).matchOrNull()?.classDef ?: return
    onboardingRouteFingerprint(upsellRoute.type, onboardingRoute.type).matchOrNull()?.run {
        val (upsellRouteRead, onboardingRouteRead) = instructionMatches
        val onboardingRouteReference = onboardingRouteRead.getInstruction<ReferenceInstruction>().reference
        val firstRegister = upsellRouteRead.getInstruction<OneRegisterInstruction>().registerA
        val shownIndex = upsellRouteRead.index + 1
        val hidden = method.getFreeRegisterProvider(shownIndex, 1).getFreeRegister()

        method.addInstructionsWithLabels(
            shownIndex,
            """
                invoke-static { }, $UPSELLING_VISIBILITY_CLASS->isHidden()Z
                move-result v$hidden
                if-eqz v$hidden, :shown
                sget-object v$firstRegister, $onboardingRouteReference
            """,
            ExternalLabel("shown", method.getInstruction(shownIndex)),
        )
    }
}
