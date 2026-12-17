/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.perplexity.misc.upselling

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.misc.kotlin.returnUnitEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val hideUpgradePromotionsPatch = patch(
    name = "Hide upgrade promotions",
    description = "Hides the subscription offer after signing in, the Upgrade plan banner, home screen " +
        "promotions and upgrade cards in answers. Plan limits still apply.",
) {
    compatibleWith(AppCompatibilities.PERPLEXITY)

    execute {
        val userDataType = SignInFunnelUserDataToStringFingerprint.match().classDef.type
        skipPaywallAfterSignInFingerprint(userDataType).method.returnEarly(true)

        returnUnitEarly(HomeUpsellFetchFingerprint.method)

        val upsellTypeEnum = UpsellTypeEnumFingerprint.match().classDef.type
        ThreadUpsellMapperFingerprint.method.apply {
            val remoteUpsellType = parameterTypes.single().toString()
            val upsellTypeField = classDefBy(remoteUpsellType).fields.single { it.type == upsellTypeEnum }
            addInstructions(
                0,
                """
                    iget-object t0, p0, $upsellTypeField
                    if-eqz t0, :keep
                    invoke-virtual {t0}, Ljava/lang/Enum;->name()Ljava/lang/String;
                    move-result-object t0
                    const-string t1, "UPGRADE_TO_"
                    invoke-virtual {t0, t1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                    move-result t1
                    if-nez t1, :drop
                    const-string t1, "OPEN_SUBSCRIPTION_PROMO"
                    invoke-virtual {t0, t1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result t1
                    if-eqz t1, :keep
                    :drop
                    const/4 t0, 0x0
                    return-object t0
                """,
                ExternalLabel("keep", getInstruction(0)),
            )
        }

        if (UpgradePlanBannerToStringFingerprint.matchOrNull() != null) {
            UpgradePlanBannerFlagFingerprint.match().apply {
                val dataFields = HomeStateToStringFingerprint.originalMethod.implementation!!.instructions
                    .filterIsInstance<ReferenceInstruction>()
                    .mapNotNull { it.reference as? FieldReference }
                    .toSet()
                val derivedBooleanWrites = originalMethod.implementation!!.instructions.withIndex().filter { (_, instruction) ->
                    instruction.opcode == Opcode.IPUT_BOOLEAN &&
                        (instruction as ReferenceInstruction).reference.let { it is FieldReference && it !in dataFields }
                }
                if (derivedBooleanWrites.size != 4) {
                    throw PatchException("HomeState has ${derivedBooleanWrites.size} derived boolean fields, expected 4")
                }
                val (index, bannerFlagWrite) = derivedBooleanWrites[1]
                val bannerFlag = (bannerFlagWrite as ReferenceInstruction).reference
                val homeStateRegister = (bannerFlagWrite as TwoRegisterInstruction).registerB

                method.addInstructions(
                    index + 1,
                    """
                        const/4 t0, 0x0
                        iput-boolean t0, v$homeStateRegister, $bannerFlag
                    """,
                )
            }
        }
    }
}
