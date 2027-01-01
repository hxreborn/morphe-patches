/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.ai

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.viberDisableAiFeaturesExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.viber.layout.business.ChatSelectionFingerprint
import app.morphe.patches.viber.layout.unfiled.FolderQueryFingerprint
import app.morphe.patches.viber.misc.businessmute.CONVERSATION_ENTITY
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
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/viber/chats/AiPreferences;"
private const val ASSISTANT_CHATS_CLASS = "Lapp/hxreborn/extension/viber/chats/AssistantChats;"
private const val CONVERSATION_QUERY_FILTER =
    "$ASSISTANT_CHATS_CLASS->filterConversationQuery(Ljava/lang/String;)Ljava/lang/String;"
private const val UNREAD_VIEW_QUERY_FILTER =
    "$ASSISTANT_CHATS_CLASS->filterUnreadViewQuery(Ljava/lang/String;)Ljava/lang/String;"
private const val CHATGPT_REPLIES_CLASS = "Lapp/hxreborn/extension/viber/chats/ChatGptReplies;"
private const val PREFERENCE_KEY_OVERRIDE = "$EXTENSION_CLASS_DESCRIPTOR->preferenceKey(Ljava/lang/String;)Ljava/lang/String;"

@Suppress("unused")
val disableAiFeaturesPatch: Patch = patch(
    name = "Disable AI features",
    description = "Removes AI, Viber's bot chats, Dailies and inline Translate, and hides ChatGPT replies in chats " +
        "behind a Show reply link.",
) {
    dependsOn(viberDisableAiFeaturesExtensionPatch)
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("disableAiFeatures", disableAiFeaturesPatch)
        ChatSelectionFingerprint.clearMatch()
        ChatSelectionFingerprint.match().apply {
            val (selectionPrefix, _) = instructionMatches
            method.addFilterCallAfter(selectionPrefix.index, "$ASSISTANT_CHATS_CLASS->filterSelection(Ljava/lang/String;)Ljava/lang/String;")
        }
        FolderQueryFingerprint.clearMatch()
        FolderQueryFingerprint.match().apply {
            val (_, existingChats) = instructionMatches
            method.addFilterCallAfter(existingChats.index, "$ASSISTANT_CHATS_CLASS->filterFolderSelection(Ljava/lang/String;)Ljava/lang/String;")
        }
        hideAssistantNotifications()
        excludeAssistantsFromUnreadCounts()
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
        MoreScreenDailiesGateFingerprint.match().apply {
            val (_, _, availability, dailiesRow) = instructionMatches
            val availabilityRegister = method.getInstruction<OneRegisterInstruction>(availability.index).registerA
            method.addFilterCall(
                dailiesRow.index,
                "v$availabilityRegister",
                "$EXTENSION_CLASS_DESCRIPTOR->showFeature(Z)Z",
            )
        }
        DailiesActivityCreateFingerprint.match().apply {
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
        AiFeatureFlagFingerprint.method.returnWhenEnabled(
            "$EXTENSION_CLASS_DESCRIPTOR->isDisabledFeature(Ljava/lang/String;)Z",
            argument = "p1",
        )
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
        listOf(AiFeaturesBannerPreferenceFingerprint.match())
            .redirectPreferences(PREFERENCE_KEY_OVERRIDE, "$EXTENSION_CLASS_DESCRIPTOR->markDismissed(Z)Z")
    }
}

private fun hideAssistantNotifications() {
    AssistantReminderFingerprint.method.returnWhenEnabled(
        "$VIBER_SETTINGS_CLASS->disableAiFeatures()Z",
        "sget-object t0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;\nreturn-object t0",
    )
    MessageNotificationDecisionFingerprint.method.addInstructions(
        0,
        """
            invoke-virtual { p1 }, $CONVERSATION_ENTITY->getFlags2()J
            move-result-wide t0
            invoke-static { t0, t1 }, $ASSISTANT_CHATS_CLASS->isHidden(J)Z
            move-result t0
            if-eqz t0, :original
            const/4 t0, 0x0
            return-object t0
        """,
        ExternalLabel("original", 0),
    )
    UnreadNotificationMessagesFingerprint.method.addFilterCall(0, "p1", CONVERSATION_QUERY_FILTER)
}

private fun excludeAssistantsFromUnreadCounts() {
    filterFirstString(
        CONVERSATION_QUERY_FILTER,
        UnreadMessageCountFingerprint,
        UnreadRecountFingerprint,
        MarkedUnreadChatCountFingerprint,
    )
    filterFirstString(
        UNREAD_VIEW_QUERY_FILTER,
        AllChatsTabCountFingerprint,
        UnreadChatsFingerprint,
        UnreadChatsByIdFingerprint,
        FolderUnreadChatsFingerprint,
    )
    addMarkedUnreadChatsToRecount()
    recountUnreadChatsAtStartup()
}

private fun filterFirstString(filter: String, vararg fingerprints: Fingerprint) =
    fingerprints.map { it.match() }
        .forEach { it.method.addFilterCallAfter(it.instructionMatches.first().index, filter) }

private fun addMarkedUnreadChatsToRecount() {
    val markedUnreadCount = MarkedUnreadChatCountFingerprint.method
    val chatStore = chatStoreInstanceFingerprint(markedUnreadCount.definingClass).method
    UnreadRecountFingerprint.match().apply {
        method.addInstructions(
            instructionMatches.first().index,
            """
                invoke-static { }, ${descriptor(chatStore)}
                move-result-object t0
                invoke-virtual { t0 }, ${descriptor(markedUnreadCount)}
            """,
        )
    }
}

private fun recountUnreadChatsAtStartup() {
    val recountConstructor = UnreadRecountConstructorFingerprint.method
    val counterType = recountConstructor.parameterTypes.first().toString()
    val messagesThread = MessagesThreadFingerprint.match().instructionMatches.last()
        .instruction.getReference<FieldReference>()!!
    val threadHandler = threadHandlerFingerprint(messagesThread.type).method
    unreadCounterInstanceFingerprint(counterType).match().apply {
        val (counterStored) = instructionMatches
        val counterRegister = method.getInstruction<OneRegisterInstruction>(counterStored.index).registerA
        method.addInstructions(
            counterStored.index + 1,
            """
                new-instance t0, ${recountConstructor.definingClass}
                const/4 t1, 0x0
                invoke-direct { t0, v$counterRegister, t1 }, ${descriptor(recountConstructor)}
                sget-object t1, $messagesThread
                invoke-static { t1 }, ${descriptor(threadHandler)}
                move-result-object t1
                invoke-virtual { t1, t0 }, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
            """,
        )
    }
}
