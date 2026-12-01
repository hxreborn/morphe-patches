/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.sygic.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val PREMIUM_VALID_UNTIL_MILLIS = "4102444800000"
private const val NON_PRINTABLE_ASCII_PATTERN = "[^ -~]"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Premium+ features, including live traffic, speed cameras and " +
        "Motorbike mode. Removes ads, upgrade banners and full-screen promotions.",
) {
    compatibleWith(AppCompatibilities.SYGIC)

    execute {
        FeatureIsValidFingerprint.method.returnEarly(true)
        GoogleAdsEligibilityFingerprint.method.returnEarly(false)
        NewFeaturePromoSelectionFingerprint.method.returnEarly(null)
        PremiumLicenseConstructorFingerprint.match()

        val bannerViewModel = LifetimeBannerPaywallFingerprint.match()
        val visibilityStateClass = bannerViewModel.classDef.methods.single { it.name == "<init>" }
            .parameterTypes[1].toString()
        val visibilityState = lifetimeBannerVisibilityStateConstructorFingerprint(visibilityStateClass).match()
        val initialVisibility = visibilityState.instructionMatches.single()
        val visibilityRegister = initialVisibility.getInstruction<OneRegisterInstruction>().registerA
        visibilityState.method.replaceInstruction(
            initialVisibility.index,
            "sget-object v$visibilityRegister, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;",
        )

        PromoWebViewActivityOnCreateFingerprint.match().let { promoActivity ->
            promoActivity.method.addInstruction(
                promoActivity.instructionMatches.last().index + 1,
                "invoke-virtual { p0 }, Landroid/app/Activity;->finish()V",
            )
        }

        What3WordsInterceptorConstructorFingerprint.match().let { match ->
            val userAgentStore = match.instructionMatches.last()
            val userAgentIndex = userAgentStore.index
            match.method.apply {
                val userAgentRegisters = userAgentStore.getInstruction<TwoRegisterInstruction>()
                val userAgentRegister = userAgentRegisters.registerA
                val registers = getFreeRegisterProvider(userAgentIndex, 2, userAgentRegister, userAgentRegisters.registerB)
                val patternRegister = registers.getFreeRegister4Bit()
                val replacementRegister = registers.getFreeRegister4Bit()

                addInstructions(
                    userAgentIndex,
                    """
                        const-string v$patternRegister, "$NON_PRINTABLE_ASCII_PATTERN"
                        const-string v$replacementRegister, ""
                        invoke-virtual { v$userAgentRegister, v$patternRegister, v$replacementRegister }, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$userAgentRegister
                    """,
                )
            }
        }

        LicenseParserFingerprint.match().let { match ->
            val constructorIndex = match.instructionMatches.last().index
            match.method.apply {
                val constructor = getInstruction<FiveRegisterInstruction>(constructorIndex)
                val licenseRegister = constructor.registerD
                val registers = getFreeRegisterProvider(
                    constructorIndex,
                    2,
                    constructor.registerC,
                    licenseRegister,
                    constructor.registerE,
                )
                val premiumPlusRegister = registers.getFreeRegister4Bit()
                val validUntilRegister = registers.getFreeRegister4Bit()

                addInstructions(
                    constructorIndex,
                    """
                        const/4 v$premiumPlusRegister, 0x1
                        const-string v$validUntilRegister, "$PREMIUM_VALID_UNTIL_MILLIS"
                        invoke-static { v$validUntilRegister }, Ljava/lang/Long;->valueOf(Ljava/lang/String;)Ljava/lang/Long;
                        move-result-object v$validUntilRegister
                        new-instance v$licenseRegister, $PREMIUM_LICENSE_CLASS
                        invoke-direct { v$licenseRegister, v$premiumPlusRegister, v$validUntilRegister }, $PREMIUM_LICENSE_CLASS-><init>(ZLjava/lang/Long;)V
                    """,
                )
            }
        }
    }
}
