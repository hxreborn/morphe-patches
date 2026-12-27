/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.businessmute

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.viberMuteBusinessChatsExtensionPatch
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.markPatchApplied
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/viber/chats/BusinessChatInfo;"

@Suppress("unused")
val muteBusinessChatsPatch: Patch = patch(
    name = "Mute business chats",
    description = "Adds Viber's own Mute item to the chat list menus of business chats and shows its full " +
        "chat info page with the Mute chat switch. Blocking the business replaces the Receive messages " +
        "switch there.",
    default = false,
) {
    dependsOn(viberMuteBusinessChatsExtensionPatch)
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("muteBusinessChats", muteBusinessChatsPatch)
        BusinessChatInfoSectionsFingerprint.match().apply {
            val (_, noSections, allSections) = instructionMatches
            val sections = method.getInstruction<OneRegisterInstruction>(noSections.index).registerA
            val entries = allSections.instruction.getReference<FieldReference>()!!
            method.addInstructions(
                noSections.index + 1,
                """
                    sget-object t0, $entries
                    invoke-static { v$sections, t0 }, $EXTENSION_CLASS_DESCRIPTOR->sections(Ljava/util/Map;Ljava/lang/Iterable;)Ljava/util/Map;
                    move-result-object v$sections
                """,
            )
        }
        BusinessInboxMuteItemFingerprint.match().apply {
            val flagCheck = instructionMatches.first().index
            method.addInstructions(
                flagCheck + 2,
                """
                    invoke-static { }, $VIBER_SETTINGS_CLASS->muteBusinessChats()Z
                    move-result t0
                    if-nez t0, :show
                """,
                ExternalLabel("show", method.getInstruction(flagCheck + 7)),
            )
        }
        ChatListMuteItemFingerprint.match().apply {
            val notSnoozed = instructionMatches[1].index
            val notSnoozedCall = method.getInstruction<FiveRegisterInstruction>(notSnoozed)
            val menuClass = notSnoozedCall.getReference<MethodReference>()!!.definingClass
            val isBusinessChat = classDefBy(menuClass).methods.single { candidate ->
                candidate.returnType == "Z" && candidate.parameterTypes.isEmpty() &&
                    candidate.implementation?.instructions?.any {
                        it.getReference<MethodReference>()?.name == "getAppId"
                    } == true
            }
            val result = method.getInstruction<OneRegisterInstruction>(notSnoozed + 1).registerA
            val hostCheck = method.getInstruction(notSnoozed + 2)
            method.addInstructions(
                notSnoozed + 2,
                """
                    if-nez v$result, :host
                    invoke-static { }, $VIBER_SETTINGS_CLASS->muteBusinessChats()Z
                    move-result t0
                    if-eqz t0, :host
                    invoke-virtual { v${notSnoozedCall.registerC} }, $menuClass->${isBusinessChat.name}()Z
                    move-result t0
                    if-nez t0, :show
                """,
                ExternalLabel("host", hostCheck),
                ExternalLabel("show", method.getInstruction(notSnoozed + 8)),
            )
        }
        BusinessChatHeaderTapFingerprint.match().apply {
            val (systemAccounts, containsAccount, _, noSections) = instructionMatches
            val account = method.getInstruction<FiveRegisterInstruction>(containsAccount.index)
            val contains = account.getReference<MethodReference>()!!
            val showsAccountPage = method.getInstruction<OneRegisterInstruction>(noSections.index).registerA
            method.addInstructions(
                noSections.index + 1,
                """
                    sget-object t0, ${systemAccounts.instruction.getReference<FieldReference>()!!}
                    invoke-virtual { t0, v${account.registerD}, v${account.registerE} }, $contains
                    move-result t0
                    invoke-static { v$showsAccountPage, t0 }, $EXTENSION_CLASS_DESCRIPTOR->showsAccountPage(ZZ)Z
                    move-result v$showsAccountPage
                """,
            )
        }
        ServerMuteListFingerprint.match().apply {
            val (_, muteStatus, _, mutedResult) = instructionMatches
            val conversation = method.getInstruction<FiveRegisterInstruction>(muteStatus.index).registerC
            val muted = method.getInstruction<OneRegisterInstruction>(mutedResult.index).registerA
            method.addInstructions(
                mutedResult.index + 1,
                """
                    invoke-virtual { v$conversation }, $CONVERSATION_ENTITY->getNotificationExpirationTime()J
                    move-result-wide t0
                    invoke-static { v$muted, t0, t1 }, $EXTENSION_CLASS_DESCRIPTOR->unmuteMissingFromServer(ZJ)Z
                    move-result v$muted
                """,
            )
        }
    }
}
