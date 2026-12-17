/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.mail.summarize

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val SUMMARIZE_ACTION = "Lapp/hxreborn/extension/outlook/summarize/SummarizeAction;"
private const val OBJECT = "Ljava/lang/Object;"
private const val WEAK_REFERENCE = "Ljava/lang/ref/WeakReference;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val TOOLBAR_HOST = "Lcom/microsoft/office/outlook/platform/sdk/host/ToolbarMenuContributionHost;"
private const val ACTION_MODE_HOST = "Lcom/microsoft/office/outlook/mail/actions/ConversationListActionModeHost;"
private const val INBOX_ACTION_MODE_HOST =
    "Lcom/microsoft/office/outlook/ui/mail/conversation/contribution/actions/ConversationListActionModeHostImpl;"

private fun publicField(type: String, fieldType: String): String {
    val field = classDefBy(type).fields.singleOrNull { it.type == fieldType }
        ?: throw PatchException("$type has no single $fieldType field")
    val fieldDescriptor = descriptor(field)
    requirePublic(type, fieldDescriptor, field.accessFlags)
    return fieldDescriptor
}

private fun readComposerField(composer: String, field: String) =
    """
        instance-of v0, p0, $composer
        if-eqz v0, :none
        check-cast p0, $composer
        iget-object v0, p0, $field
    """

internal fun addSelectionMenuItem(itemIcon: String) {
    val create = ActionModeCreateFingerprint.match()
    val (holder, holderValue, composerCast) = create.instructionMatches
    val composer = composerCast.instruction.getReference<TypeReference>()!!.type
    val hostField = publicField(composer, TOOLBAR_HOST)
    val activityField = publicField(composer, WEAK_REFERENCE)
    if (ACTION_MODE_HOST !in classDefBy(INBOX_ACTION_MODE_HOST).interfaces) {
        throw PatchException("$INBOX_ACTION_MODE_HOST no longer implements $ACTION_MODE_HOST")
    }
    val selectionState = noArgumentMethod(ACTION_MODE_HOST, "getSelectionUiState")

    mutableClassDefBy(SUMMARIZE_ACTION).apply {
        replaceStub(
            "actionModeSelection",
            3,
            """
                ${readComposerField(composer, hostField)}
                instance-of v1, v0, $INBOX_ACTION_MODE_HOST
                if-eqz v1, :none
                check-cast v0, $ACTION_MODE_HOST
                invoke-interface { v0 }, ${descriptor(selectionState)}
                move-result-object v0
                if-eqz v0, :none
                ${returnSelectionOfState(selectionState.returnType)}
            """,
        )
        replaceStub(
            "actionModeActivity",
            2,
            """
                ${readComposerField(composer, activityField)}
                if-eqz v0, :none
                invoke-virtual { v0 }, $WEAK_REFERENCE->get()$OBJECT
                move-result-object v0
                instance-of p0, v0, $ACTIVITY
                if-eqz p0, :none
                check-cast v0, $ACTIVITY
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )
        replaceResourceIdStubs(
            ResourceType.DRAWABLE,
            mapOf("itemIcon" to itemIcon, "overflowIconFrame" to "ic_menu_overflow_base"),
        )
        replaceResourceIdStubs(ResourceType.ID, mapOf("overflowIconLayer" to "icon"))
        replaceResourceIdStubs(ResourceType.COLOR, mapOf("overflowIconTint" to "fluent_default_icon_tint"))
    }

    val holderField = descriptor(holder.instruction.getReference<FieldReference>()!!)
    val valueField = descriptor(holderValue.instruction.getReference<FieldReference>()!!)
    ActionModePrepareFingerprint.method.addInstructions(
        0,
        """
            iget-object t0, p0, $holderField
            iget-object t0, t0, $valueField
            invoke-static { p2, t0 }, $SUMMARIZE_ACTION->prepareSelectionMenu(Landroid/view/Menu;$OBJECT)V
        """,
    )
}
