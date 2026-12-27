/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.promotions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.terabox.misc.settings.PROMOTIONS_HIDDEN
import app.morphe.patches.terabox.misc.settings.TERABOX_PATCH_SETTINGS_CLASS
import app.morphe.patches.terabox.misc.settings.markPatchApplied
import app.morphe.patches.terabox.misc.settings.overrideWhenEnabled
import app.morphe.patches.terabox.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PREMIUM_HOME_CARD_TYPE = 6

@Suppress("unused")
val hidePromotionsPatch: Patch = patch(
    name = "Hide promotions",
    description = "Removes Premium and sale offers, plus prize and campaign cards, speed-up prompts, " +
        "floating invites, coupon popups, rating prompts and the import banner on Files.",
) {
    compatibleWith(AppCompatibilities.TERABOX)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("hidePromotions", hidePromotionsPatch)
        listOf(
            VipStatusSectionFingerprint,
            CreditsUnlockDividerFingerprint,
            OperationCardFingerprint,
            ActivityPopupFingerprint,
            DiscountPopupFingerprint,
            CouponPopupFingerprint,
            VipGuidePopupFingerprint,
            NewUserGiftPopupFingerprint,
            VideoPlayerUpsellFingerprint,
            AccelerateToastFingerprint,
            AccelerateTrialToastFingerprint,
            WebPlayerStutterGuideFingerprint,
            FloatWindowUpdateFingerprint,
            ImportBannerFingerprint,
        ).forEach { it.method.overrideWhenEnabled(PROMOTIONS_HIDDEN) { returnEarly() } }

        listOf(PremiumPopupLimitFingerprint, RatingPromptFingerprint).forEach {
            it.method.overrideWhenEnabled(PROMOTIONS_HIDDEN) { returnEarly(false) }
        }

        SearchOperationEntryFingerprint.method.overrideWhenEnabled(PROMOTIONS_HIDDEN) { returnEarly(null) }

        SpeedUpSheetAutoShowFingerprint.match().apply {
            val flagResult = instructionMatches.last()
            val register = flagResult.getInstruction<OneRegisterInstruction>().registerA
            method.addInstructions(
                flagResult.index + 1,
                """
                    invoke-static/range { v$register .. v${register + 1} }, $TERABOX_PATCH_SETTINGS_CLASS->promotionAutoShow(J)J
                    move-result-wide v$register
                """,
            )
        }

        HomeCardVisibilityFingerprint.method.apply {
            addInstructions(
                0,
                """
                    const/4 t0, $PREMIUM_HOME_CARD_TYPE
                    if-ne p2, t0, :check
                    invoke-static {}, $TERABOX_PATCH_SETTINGS_CLASS->isPromotionsHidden()Z
                    move-result t0
                    if-eqz t0, :check
                    const/4 t0, 0x0
                    return t0
                """,
                ExternalLabel("check", getInstruction(0)),
            )
        }
    }
}
