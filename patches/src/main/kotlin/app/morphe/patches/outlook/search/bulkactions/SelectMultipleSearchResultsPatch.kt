/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.search.bulkactions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.outlook.misc.fix.signin.fixSignInPatch
import app.morphe.patches.outlook.misc.settings.OUTLOOK_PATCH_SETTINGS_CLASS
import app.morphe.patches.outlook.misc.settings.markPatchApplied
import app.morphe.patches.outlook.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.outlookAppliedPatchesExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

@Suppress("unused")
val selectMultipleSearchResultsPatch: Patch = patch(
    name = "Select multiple search results",
    description = "Long-press search results to select several, then mark, move or delete them together. " +
        "Mail tab of search only.",
) {
    dependsOn(outlookAppliedPatchesExtensionPatch)
    compatibleWith(AppCompatibilities.OUTLOOK)

    dependsOn(fixSignInPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("selectMultipleSearchResults", selectMultipleSearchResultsPatch)
        val constructor = MailSearchResultsViewModelConstructorFingerprint.match()
        val (messageListActionBarResult, centralActionBarResult, searchListActionBarResult) =
            constructor.instructionMatches.filter { it.instruction.opcode == Opcode.MOVE_RESULT }

        constructor.method.apply {
            listOf(searchListActionBarResult, centralActionBarResult, messageListActionBarResult).forEach { featureCheckResult ->
                val featureRegister = featureCheckResult.getInstruction<OneRegisterInstruction>().registerA
                addInstructions(
                    featureCheckResult.index + 1,
                    """
                        invoke-static { v$featureRegister }, $OUTLOOK_PATCH_SETTINGS_CLASS->searchActionBarEnabled(Z)Z
                        move-result v$featureRegister
                    """,
                )
            }
        }

        val listAction = SearchListActionFingerprint.match()
        val (viewModelCall, conversationSelectedCall, _, _, onTapCast) = listAction.instructionMatches
        val viewModelGetter = viewModelCall.getInstruction<ReferenceInstruction>().reference
        val onConversationSelected = conversationSelectedCall.getInstruction<ReferenceInstruction>().reference
        val selectionStateFlow = SelectionUiStateFingerprint.method.returnType

        listAction.method.apply {
            addInstructions(
                onTapCast.index,
                """
                    invoke-static {}, $OUTLOOK_PATCH_SETTINGS_CLASS->selectMultipleSearchResults()Z
                    move-result t1
                    if-eqz t1, :open_conversation
                    invoke-virtual {p0}, $viewModelGetter
                    move-result-object t0
                    invoke-virtual {t0}, $SEARCH_CONVERSATIONS_VIEW_MODEL_CLASS->getSelectionUiState()$selectionStateFlow
                    move-result-object t1
                    invoke-interface {t1}, $selectionStateFlow->getValue()Ljava/lang/Object;
                    move-result-object t1
                    instance-of t1, t1, $HAS_SELECTION_STATE_CLASS
                    if-eqz t1, :open_conversation
                    move-object t1, p1
                    check-cast t1, $ON_TAP_CLASS
                    invoke-virtual {t1}, $ON_TAP_CLASS->getConversationHeader()Lcom/microsoft/office/outlook/mail/ConversationHeader;
                    move-result-object t1
                    invoke-virtual {t0, t1}, $onConversationSelected
                    return-void
                """,
                ExternalLabel("open_conversation", getInstruction(onTapCast.index)),
            )
        }
    }
}
