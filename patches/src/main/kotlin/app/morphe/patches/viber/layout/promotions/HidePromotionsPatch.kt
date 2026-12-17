/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.promotions

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.addFilterCall
import app.morphe.patches.viber.shared.addFilterCallAfter
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.patches.viber.shared.returnWhenEnabled

private const val SHOW_PROMOTION = "$VIBER_SETTINGS_CLASS->showPromotion(Z)Z"

@Suppress("unused")
val hidePromotionsPatch: Patch = patch(
    name = "Hide Viber Out and channel promotions",
    description = "Hides the Viber Out banners and intro on the Calls tab and keypad, and the channel and bot suggestions in the chat list.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)
    execute {
        markPatchApplied("hidePromotions", hidePromotionsPatch)
        ChatSuggestionsVisibilityFingerprint.method.addFilterCall(0, "p1", SHOW_PROMOTION)
        CallsBannerVisibilityFingerprint.match().apply {
            val (cardVisible, _, shadowVisible, _) = instructionMatches
            listOf(shadowVisible, cardVisible).forEach { method.addFilterCallAfter(it.index, SHOW_PROMOTION) }
        }
        ViberOutSectionVisibilityFingerprint.match().apply {
            val (_, _, sectionVisible, _) = instructionMatches
            method.addFilterCallAfter(sectionVisible.index, SHOW_PROMOTION)
        }
        ViberOutBannerVisibilityFingerprint.match().apply {
            val (_, banner2Visible, _, bannerVisible, _) = instructionMatches
            listOf(bannerVisible, banner2Visible).forEach { method.addFilterCallAfter(it.index, SHOW_PROMOTION) }
        }
        KeypadPromoAttachFingerprint.method.returnWhenEnabled("$VIBER_SETTINGS_CLASS->hidePromotions()Z")
        CallsIntroFingerprint.match().apply {
            val (_, flagResult, _) = instructionMatches
            method.addFilterCallAfter(flagResult.index, SHOW_PROMOTION)
        }
    }
}
