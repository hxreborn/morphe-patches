/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.hypic.misc.upselling

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PROMOTION_SLOT_PATH = "/commerce/v1/resource_position"
private const val PRO_CARD_EXPERIMENT = "hypic_subscription_flow_config"

@Suppress("unused")
val hideUpgradePromotionsPatch = patch(
    name = "Hide upgrade promotions",
    description = "Hides the Pro button on the home screen, the Pro banner and promotions on the Me tab, " +
        "free trial tips in the editor and on export, and Plans & billing in Settings. " +
        "Closes subscription pages before they show.",
) {
    compatibleWith(AppCompatibilities.HYPIC)

    execute {
        HomeProButtonFingerprint.method.returnEarly(null)

        fun Fingerprint.treatSubscriptionsAsDisabled() = match().let { match ->
            val (_, subscriptionsEnabled) = match.instructionMatches
            val subscriptionsEnabledRegister = subscriptionsEnabled.getInstruction<OneRegisterInstruction>().registerA
            match.method.addInstruction(subscriptionsEnabled.index + 1, "const/4 v$subscriptionsEnabledRegister, 0x0")
        }
        SettingsPlansRowFingerprint.treatSubscriptionsAsDisabled()
        ProfileProEntranceFingerprint.treatSubscriptionsAsDisabled()

        LynxExperimentRequestFingerprint.match().let { match ->
            val (_, experimentName, experimentConfig, _, configLength) = match.instructionMatches
            val nameRegister = experimentName.getInstruction<OneRegisterInstruction>().registerA
            val configRegister = experimentConfig.getInstruction<OneRegisterInstruction>().registerA
            val lengthRegister = configLength.getInstruction<OneRegisterInstruction>().registerA
            val configRead = experimentConfig.index + 1
            match.method.addInstructions(
                configRead,
                """
                    const-string v$lengthRegister, "$PRO_CARD_EXPERIMENT"
                    invoke-virtual { v$nameRegister, v$lengthRegister }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v$lengthRegister
                    if-eqz v$lengthRegister, :other_experiment
                    const-string v$configRegister, ""
                """,
                ExternalLabel("other_experiment", match.method.getInstruction(configRead)),
            )
        }

        val appFetch = LynxAppFetchFingerprint.method
        appFetch.addInstructions(
            0,
            """
                const-string v0, "$PROMOTION_SLOT_PATH"
                invoke-virtual { p1, v0 }, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result v0
                if-eqz v0, :fetch
                const-string p1, ""
            """,
            ExternalLabel("fetch", appFetch.getInstruction(0)),
        )

        val slotRequest = PromotionSlotRequestFingerprint.method
        val (_, slotCallback) = slotRequest.parameterTypes
        slotRequest.addInstructions(
            0,
            """
                if-eqz p1, :done
                const/4 v0, 0x0
                invoke-interface { p1, v0 }, $slotCallback->onFinish(Z)V
                :done
                return-void
            """,
        )

        SubscribePageCreateFingerprint.match().let { match ->
            val (subscribePageReferenceStored) = match.instructionMatches
            match.method.addInstructions(
                subscribePageReferenceStored.index + 1,
                """
                    invoke-virtual { p0 }, Landroid/app/Activity;->finish()V
                    return-void
                """,
            )
        }
    }
}
