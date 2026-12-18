/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.ai

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.viberDisableAiFeaturesExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.viber.layout.business.ChatSelectionFingerprint
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.addFilterCall
import app.morphe.patches.viber.shared.addFilterCallAfter
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.patches.viber.shared.redirectPreferences
import app.morphe.patches.viber.shared.returnWhenEnabled
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/viber/chats/AiPreferences;"
private const val CHATGPT_REPLIES_CLASS = "Lapp/hxreborn/extension/viber/chats/ChatGptReplies;"
private const val PREFERENCE_KEY_OVERRIDE = "$EXTENSION_CLASS_DESCRIPTOR->preferenceKey(Ljava/lang/String;)Ljava/lang/String;"
private const val AI_FEATURES_BANNER_PREFERENCE_CALLS = 2

@Suppress("unused")
val disableAiFeaturesPatch: Patch = patch(
    name = "Disable AI features",
    description = "Removes AI, Dailies and inline Translate, and hides ChatGPT replies in chats behind a Show reply link.",
) {
    dependsOn(viberDisableAiFeaturesExtensionPatch)
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("disableAiFeatures", disableAiFeaturesPatch)
        ChatSelectionFingerprint.clearMatch()
        ChatSelectionFingerprint.match().apply {
            val (selectionPrefix, _) = instructionMatches
            method.addFilterCallAfter(selectionPrefix.index, "$EXTENSION_CLASS_DESCRIPTOR->filterSelection(Ljava/lang/String;)Ljava/lang/String;")
        }
        SearchChatGptEntryPointAvailabilityFingerprint.method.returnWhenEnabled(
            "$VIBER_SETTINGS_CLASS->disableAiFeatures()Z",
        )
        SettingsChatGptRowFingerprint.match().apply {
            val (_, availability, _) = instructionMatches
            method.addFilterCallAfter(availability.index, "$EXTENSION_CLASS_DESCRIPTOR->showFeature(Z)Z")
        }
        InlineTranslateVisibilityFingerprint.match().apply {
            val (_, visibility, _, _) = instructionMatches
            method.addFilterCallAfter(visibility.index, "$EXTENSION_CLASS_DESCRIPTOR->showFeature(Z)Z")
        }
        MoreScreenDailiesGateFingerprint.matchOrNull()?.apply {
            val (_, _, availability, dailiesRow) = instructionMatches
            val availabilityRegister = method.getInstruction<OneRegisterInstruction>(availability.index).registerA
            method.addFilterCall(
                dailiesRow.index,
                "v$availabilityRegister",
                "$EXTENSION_CLASS_DESCRIPTOR->showFeature(Z)Z",
            )
        }
        DailiesActivityCreateFingerprint.matchOrNull()?.apply {
            val (superCall) = instructionMatches
            val afterSuperCall = superCall.index + 1
            method.addInstructions(
                afterSuperCall,
                """
                    invoke-static {}, $VIBER_SETTINGS_CLASS->disableAiFeatures()Z
                    move-result t0
                    if-eqz t0, :original
                    invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                    return-void
                """,
                ExternalLabel("original", afterSuperCall),
            )
        }
        ImageRemixIntroductionFingerprint.method.returnWhenEnabled(
            "$VIBER_SETTINGS_CLASS->disableAiFeatures()Z",
        )
        ImageRemixPresetsFingerprint.match().apply {
            val (_, _, availability) = instructionMatches
            method.addFilterCallAfter(availability.index, "$EXTENSION_CLASS_DESCRIPTOR->showImageRemix(Z)Z")
        }
        listOf(
            ChatSummaryPreferenceFingerprint,
            ImageRemixPreferenceFingerprint,
            AiInChatPreferenceFingerprint,
            AiReplyPreferenceFingerprint,
            SmartRecapPreferenceFingerprint,
        ).map { it.match() }
            .redirectPreferences(PREFERENCE_KEY_OVERRIDE, "$EXTENSION_CLASS_DESCRIPTOR->showFeature(Z)Z")
        NewsBriefBannerEligibilityFingerprint.method.returnWhenEnabled(
            "$VIBER_SETTINGS_CLASS->disableAiFeatures()Z",
            "sget-object t0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\nreturn-object t0",
        )
        LinkSummaryHostAllowedFingerprint.method.returnWhenEnabled(
            "$VIBER_SETTINGS_CLASS->disableAiFeatures()Z",
        )
        ChatGptReplyBindFingerprint.match().apply {
            val (mediaCheck, _, replyView, _, replyBind) = instructionMatches
            val messageRegister = (mediaCheck.instruction as FiveRegisterInstruction).registerC
            val replyViewRegister = (replyView.instruction as TwoRegisterInstruction).registerA
            method.addInstructions(
                replyBind.index + 1,
                """
                    invoke-static { v$messageRegister }, ${descriptor(mediaCheck.instruction.getReference<MethodReference>()!!)}
                    move-result t0
                    invoke-static { v$replyViewRegister, t0 }, $CHATGPT_REPLIES_CLASS->collapse(Landroid/widget/TextView;Z)V
                """,
            )
        }
        val bannerSites = listOf(AiFeaturesBannerPreferenceFingerprint, SharedKeyAiFeaturesBannerPreferenceFingerprint)
            .flatMap { it.matchAllOrNull().orEmpty() }
        val bannerCalls = bannerSites.sumOf { it.instructionMatches.size - 1 }
        if (bannerCalls != AI_FEATURES_BANNER_PREFERENCE_CALLS) {
            throw PatchException("Expected $AI_FEATURES_BANNER_PREFERENCE_CALLS AI features banner preference reads, found $bannerCalls")
        }
        bannerSites.redirectPreferences(PREFERENCE_KEY_OVERRIDE, "$EXTENSION_CLASS_DESCRIPTOR->markDismissed(Z)Z")
    }
}
