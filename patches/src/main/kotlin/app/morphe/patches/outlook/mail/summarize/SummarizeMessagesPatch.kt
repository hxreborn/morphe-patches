/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.mail.summarize

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.outlook.misc.fix.signin.fixSignInPatch
import app.morphe.patches.outlook.misc.settings.markPatchApplied
import app.morphe.patches.outlook.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.outlookAppliedPatchesExtensionPatch
import app.morphe.patches.shared.misc.extension.outlookSummarizeExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.parameterPosition
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.ResourceGroup
import app.morphe.util.asSequence
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val SUMMARIZE_ACTION = "Lapp/hxreborn/extension/outlook/summarize/SummarizeAction;"
private const val OPEN_MESSAGE = "Lapp/hxreborn/extension/outlook/summarize/OpenMessage;"
private const val PANEL_STYLE = "Lapp/hxreborn/extension/outlook/summarize/PanelStyle;"
private const val PROVIDER_ROWS = "Lapp/hxreborn/extension/outlook/summarize/ProviderRows;"
private const val PATCHES_SETTINGS_DIALOG = "Lapp/hxreborn/extension/outlook/settings/PatchesSettingsDialog;"
private const val DRAWABLE_IMAGE = "Lcom/microsoft/office/outlook/platform/sdk/DrawableImage;"
private const val MESSAGE_IMPL = "Lcom/microsoft/office/outlook/platform/contracts/mail/MessageImpl;"
private const val WEAK_REFERENCE = "Ljava/lang/ref/WeakReference;"
private const val OBJECT = "Ljava/lang/Object;"
private const val FRAGMENT = "Landroidx/fragment/app/Fragment;"
private const val SUMMARIZE_ACTION_TITLE = "hx_outlook_summarize_action"
private const val RECIPIENT = "Lcom/microsoft/office/outlook/olmcore/model/interfaces/Recipient;"
private const val STRING = "Ljava/lang/String;"
private const val MESSAGE_ACTIONS_MENU_FILE = "res/menu/$MESSAGE_ACTIONS_MENU.xml"
private const val SUMMARIZE_ITEM_ID = "hx_outlook_summarize_with_ai"
private const val SUMMARIZE_ITEM_ICON = "ic_fluent_sparkle_24_regular"
private val ICON_RESOURCES = arrayOf(
    "hx_outlook_ic_summarize.xml",
    "hx_outlook_ic_provider.xml",
    "hx_outlook_ic_base_url.xml",
    "hx_outlook_ic_model.xml",
    "hx_outlook_ic_api_key.xml",
    "hx_outlook_ic_instructions.xml",
    "hx_outlook_ic_test_connection.xml",
    "hx_outlook_ic_request_log.xml",
    "hx_outlook_ic_saved_summaries.xml",
    "hx_outlook_ic_quick_prompts.xml",
)

internal fun hostGetter(type: String, name: String, returnType: String): String =
    classDefBy(type).methods.singleOrNull {
        it.name == name && it.parameterTypes.isEmpty() && it.returnType == returnType
    }?.let(::descriptor) ?: throw PatchException("$type has no $name() returning $returnType")

internal fun hostMethod(type: String, name: String, parameters: String, returnType: String): String =
    classDefBy(type).methods.singleOrNull {
        it.name == name && it.parameterTypes.joinToString("") == parameters && it.returnType == returnType
    }?.also { requirePublic(type, descriptor(it), it.accessFlags) }?.let(::descriptor)
        ?: throw PatchException("$type has no $name($parameters) returning $returnType")

private fun MutableClass.replaceMessageGetterStub(stub: String, getter: String, returnType: String) {
    val (moveResult, returnValue) =
        if (returnType == "Z") "move-result" to "return" else "move-result-object" to "return-object"
    replaceStub(
        stub,
        2,
        """
            check-cast p0, $MESSAGE
            invoke-interface {p0}, ${hostGetter(MESSAGE, getter, returnType)}
            $moveResult v0
            $returnValue v0
        """,
    )
}

private fun publicIds(vararg resources: Pair<String, String>): List<Int> =
    PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
        resources.forEach { (type, name) -> publicIds.createPublicId(type, name) }
        val defined = publicIds.getDefinedIds()
        resources.map(defined::getValue)
    }

private fun addSummarizeMenuItem() = document(MESSAGE_ACTIONS_MENU_FILE).use { menu ->
    val firstItem = menu.getElementsByTagName("item").asSequence().filterIsInstance<Element>().firstOrNull()
        ?: throw PatchException("$MESSAGE_ACTIONS_MENU_FILE has no items")
    val item = menu.createElement("item")
    item.setAttribute("android:id", "@+id/$SUMMARIZE_ITEM_ID")
    item.setAttribute("android:icon", "@drawable/$SUMMARIZE_ITEM_ICON")
    item.setAttribute("android:title", "@string/$SUMMARIZE_ACTION_TITLE")
    firstItem.parentNode.insertBefore(item, firstItem)
}

internal fun requirePublic(type: String, member: String, accessFlags: Int) {
    if (!AccessFlags.PUBLIC.isSet(accessFlags) || !AccessFlags.PUBLIC.isSet(classDefBy(type).accessFlags)) {
        throw PatchException("$member is not public, so the extension cannot call it")
    }
}

private fun publicConstructor(type: String, parameters: String): String {
    val constructor = classDefBy(type).methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.joinToString("") == parameters
    } ?: throw PatchException("$type has no constructor ($parameters)")
    requirePublic(type, descriptor(constructor), constructor.accessFlags)
    return descriptor(constructor)
}

private fun addSummarizeSheetEntry(icon: Int, title: Int) {
    val entries = ActionSheetEntriesFingerprint.match()
    val hostRegister = entries.instructionMatches.first().getInstruction<FiveRegisterInstruction>().registerD
    val clickableEntry = ActionSheetClickableEntryFingerprint.method
    requirePublic(ACTION_SHEET_CLICKABLE_ENTRY, descriptor(clickableEntry), clickableEntry.accessFlags)
    val clickType = clickableEntry.parameterTypes.last().toString()
    val flowFactory = ActionSheetVisibleFingerprint.instructionMatches.last().instruction
        .getReference<MethodReference>()!!
    val toolbarGetter = ReadingPaneToolbarHostFingerprint.method
    val latestMessage = ReadingPaneLatestMessageFingerprint.method
    requirePublic(READING_PANE_ACTION_HOST, descriptor(toolbarGetter), toolbarGetter.accessFlags)
    requirePublic(READING_PANE_TOOLBAR_HOST, descriptor(latestMessage), latestMessage.accessFlags)
    val toOlm = hostGetter(MESSAGE_IMPL, "toOlm", MESSAGE)
    val messagesGetter = ReadingPaneMessagesFingerprint.method
    requirePublic(READING_PANE_TOOLBAR_HOST, descriptor(messagesGetter), messagesGetter.accessFlags)
    val snapshot = publicConstructor(
        ACTION_SHEET_ENTRY_SNAPSHOT,
        "ILcom/microsoft/office/outlook/platform/sdk/Image;I$STRING$STRING",
    )
    val drawableImage = publicConstructor(DRAWABLE_IMAGE, "IZ")

    mutableClassDefBy(SUMMARIZE_ACTION).apply {
        interfaces.add(clickType)
        replaceStub(
            "sheetEntry",
            17,
            """
                move-object/from16 v1, p0
                instance-of v0, v1, $WEAK_REFERENCE
                if-eqz v0, :unwrapped
                check-cast v1, $WEAK_REFERENCE
                invoke-virtual { v1 }, $WEAK_REFERENCE->get()$OBJECT
                move-result-object v1
                :unwrapped
                invoke-static { v1 }, $SUMMARIZE_ACTION->showsInSheet($OBJECT)Z
                move-result v0
                if-eqz v0, :none
                new-instance v4, $DRAWABLE_IMAGE
                const v0, $icon
                const/4 v2, 0x0
                invoke-direct { v4, v0, v2 }, $drawableImage
                new-instance v2, $ACTION_SHEET_ENTRY_SNAPSHOT
                const v3, $title
                move v5, v3
                const-string v6, "$SUMMARIZE_ITEM_ID"
                move-object v7, v6
                invoke-direct/range { v2 .. v7 }, $snapshot
                move-object v9, v2
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-static { v0 }, ${descriptor(flowFactory)}
                move-result-object v10
                invoke-static { v0 }, ${descriptor(flowFactory)}
                move-result-object v11
                const/4 v12, 0x0
                const/4 v13, 0x0
                const/4 v14, 0x0
                invoke-static { v1 }, $SUMMARIZE_ACTION->sheetClick($OBJECT)$OBJECT
                move-result-object v15
                check-cast v15, $clickType
                new-instance v8, $ACTION_SHEET_CLICKABLE_ENTRY
                invoke-direct/range { v8 .. v15 }, ${descriptor(clickableEntry)}
                return-object v8
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )
        replaceStub(
            "sheetMessage",
            3,
            """
                instance-of v1, p0, $READING_PANE_ACTION_HOST
                if-eqz v1, :none
                check-cast p0, $READING_PANE_ACTION_HOST
                invoke-virtual { p0 }, ${descriptor(toolbarGetter)}
                move-result-object v0
                instance-of v1, v0, $READING_PANE_TOOLBAR_HOST
                if-eqz v1, :none
                check-cast v0, $READING_PANE_TOOLBAR_HOST
                invoke-virtual { v0 }, ${descriptor(latestMessage)}
                move-result-object v0
                instance-of v1, v0, $MESSAGE_IMPL
                if-eqz v1, :none
                check-cast v0, $MESSAGE_IMPL
                invoke-virtual { v0 }, $toOlm
                move-result-object v0
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )
        replaceStub(
            "sheetMessages",
            3,
            """
                instance-of v1, p0, $READING_PANE_ACTION_HOST
                if-eqz v1, :none
                check-cast p0, $READING_PANE_ACTION_HOST
                invoke-virtual { p0 }, ${descriptor(toolbarGetter)}
                move-result-object v0
                instance-of v1, v0, $READING_PANE_TOOLBAR_HOST
                if-eqz v1, :none
                check-cast v0, $READING_PANE_TOOLBAR_HOST
                invoke-virtual { v0 }, ${descriptor(messagesGetter)}
                move-result-object v0
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )
        replaceStub(
            "olmMessage",
            3,
            """
                instance-of v1, p0, $MESSAGE_IMPL
                if-eqz v1, :none
                check-cast p0, $MESSAGE_IMPL
                invoke-virtual { p0 }, $toOlm
                move-result-object v0
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )
        replaceStub(
            "isReadingPaneHost",
            2,
            """
                instance-of v0, p0, $READING_PANE_ACTION_HOST
                return v0
            """,
        )
        replaceListSelectionStub()
    }
    val instructions = entries.method.implementation!!.instructions.toList()
    val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    val listRegister = (instructions[returnIndex] as OneRegisterInstruction).registerA
    val firstParameter = entries.method.implementation!!.registerCount - entries.method.parameterPosition(2)
    if (hostRegister != firstParameter + entries.method.parameterPosition(1)) {
        throw PatchException("${descriptor(entries.method)} no longer passes its host parameter to each entry")
    }
    entries.method.addInstructionsAtControlFlowLabel(
        returnIndex,
        """
            invoke-static { ${entries.method.parameterRegister(1)} }, $SUMMARIZE_ACTION->sheetEntry($OBJECT)$OBJECT
            move-result-object t0
            if-eqz t0, :stock_entries
            const/4 t1, 0x0
            invoke-interface { v$listRegister, t1, t0 }, Ljava/util/List;->add(I$OBJECT)V
            :stock_entries
            nop
        """,
    )
}

private fun addDialogThreadReader() {
    val messagesField = ConversationMessagesFingerprint.instructionMatches.last().instruction
        .getReference<FieldReference>()!!
    val field = classDefBy(CONVERSATION_FRAGMENT).fields.single {
        it.name == messagesField.name && it.type == messagesField.type
    }
    requirePublic(CONVERSATION_FRAGMENT, descriptor(messagesField), field.accessFlags)
    mutableClassDefBy(SUMMARIZE_ACTION).replaceStub(
        "dialogThread",
        2,
        """
            check-cast p0, $FRAGMENT
            invoke-virtual { p0 }, ${hostGetter(FRAGMENT, "getParentFragment", FRAGMENT)}
            move-result-object p0
            instance-of v0, p0, $CONVERSATION_FRAGMENT
            if-eqz v0, :none
            check-cast p0, $CONVERSATION_FRAGMENT
            iget-object p0, p0, ${descriptor(messagesField)}
            return-object p0
            :none
            const/4 p0, 0x0
            return-object p0
        """,
    )
}

private fun publicPaletteApply(): String {
    val apply = ColorPaletteApplyFingerprint.method
    requirePublic(ColorPaletteApplyFingerprint.classDef.type, descriptor(apply), apply.accessFlags)
    return descriptor(apply)
}

private fun publicMethod(reference: MethodReference): String {
    val method = classDefBy(reference.definingClass).methods.singleOrNull {
        descriptor(it) == descriptor(reference)
    } ?: throw PatchException("${descriptor(reference)} is missing")
    requirePublic(reference.definingClass, descriptor(method), method.accessFlags)
    return descriptor(method)
}

private fun MutableClass.replaceReplyStub() {
    val (replyCall, launchCall) = MessageReplyLaunchFingerprint.instructionMatches
    val reply = publicMethod(replyCall.instruction.getReference<MethodReference>()!!)
    val launch = publicMethod(launchCall.instruction.getReference<MethodReference>()!!)
    val initialBody = ComposeInitialBodyFingerprint.method
    val bodyField = ComposeInitialBodyFingerprint.instructionMatches.single().instruction.getReference<FieldReference>()
    val replyBodyField = ComposeReplyBodyFingerprint.instructionMatches.first().instruction.getReference<FieldReference>()
    if (descriptor(bodyField!!) != descriptor(replyBodyField!!)) {
        throw PatchException("$COMPOSE_INTENT_BUILDER no longer passes its initial body to a reply")
    }
    requirePublic(COMPOSE_INTENT_BUILDER, descriptor(initialBody), initialBody.accessFlags)
    replaceStub(
        "hostOpenReply",
        5,
        """
            new-instance v0, $COMPOSE_INTENT_BUILDER
            invoke-direct { v0, p0 }, ${publicConstructor(COMPOSE_INTENT_BUILDER, "Landroid/content/Context;")}
            invoke-virtual { v0, p2 }, ${descriptor(initialBody)}
            move-result-object v0
            check-cast p1, $MESSAGE
            invoke-virtual { v0, p1 }, $reply
            move-result-object v0
            const/4 v1, 0x0
            invoke-static { p0, v0, v1 }, $launch
            const/4 v0, 0x1
            return v0
        """,
    )
}

private fun fillOpenMessage() = mutableClassDefBy(OPEN_MESSAGE).apply {
    replaceReplyStub()
    replaceMessageGetterStub("hostSubject", "getSubject", STRING)
    replaceMessageGetterStub("hostFullBody", "getFullBody", STRING)
    replaceMessageGetterStub("hostTrimmedBody", "getTrimmedBody", STRING)
    replaceMessageGetterStub("hostSnippet", "getSnippetBody", STRING)
    replaceMessageGetterStub("hostMessageId", "getMessageID", STRING)
    replaceMessageGetterStub("hostIsHtml", "isHTML", "Z")
    replaceMessageGetterStub("hostRightsProtected", "isIRMProtected", "Z")
    replaceMessageGetterStub("hostEncrypted", "isEncrypted", "Z")
    replaceMessageGetterStub("hostSignedOrEncrypted", "isSignedOrEncrypted", "Z")
    replaceMessageGetterStub("hostSmimeUnpacked", "isSmimeUnpacked", "Z")
    replaceMessageGetterStub("hostThreadId", "getThreadID", STRING)
    replaceStub(
        "hostSentTimestamp",
        3,
        """
            check-cast p0, $MESSAGE
            invoke-interface {p0}, ${hostGetter(MESSAGE, "getSentTimestamp", "J")}
            move-result-wide v0
            return-wide v0
        """,
    )
    replaceStub(
        "hostSender",
        2,
        """
            check-cast p0, $MESSAGE
            invoke-interface {p0}, ${hostGetter(MESSAGE, "getFromContact", RECIPIENT)}
            move-result-object v0
            if-nez v0, :named
            const/4 v0, 0x0
            return-object v0
            :named
            invoke-interface {v0}, ${hostGetter(RECIPIENT, "toFriendlyString", STRING)}
            move-result-object v0
            return-object v0
        """,
    )
}

@Suppress("unused")
val summarizeMessagesPatch: Patch = patch(
    name = "Summarize messages with AI (BYOK)",
    description = "Adds Summarize with AI to the three-dot menu of an open email and to the menus that appear " +
        "when you select emails in the inbox. The panel summarizes one email, or several selected emails " +
        "together, and answers follow-up questions with any OpenAI-compatible provider and your own API key. Set the " +
        "provider, model, key and custom instructions in Outlook settings, hxreborn patches, AI summary.",
    default = false,
) {
    compatibleWith(AppCompatibilities.OUTLOOK)

    dependsOn(
        outlookAppliedPatchesExtensionPatch,
        fixSignInPatch,
        patchesSettingsPatch,
        outlookSummarizeExtensionPatch,
        addResourcesPatch,
    )

    execute {
        markPatchApplied("summarizeMessagesWithAi", summarizeMessagesPatch)
        addAppResources("outlook")
        copyResources("outlook", ResourceGroup("drawable", *ICON_RESOURCES))

        val (itemId, titleId) = publicIds("id" to SUMMARIZE_ITEM_ID, "string" to SUMMARIZE_ACTION_TITLE)
        addSummarizeMenuItem()
        mutableClassDefBy(SUMMARIZE_ACTION).methods.single { it.name == "itemId" }.returnEarly(itemId)
        fillOpenMessage()
        addDialogThreadReader()
        fillListMessage()
        addSummarizeSheetEntry(resourceId(ResourceType.DRAWABLE, SUMMARIZE_ITEM_ICON).toInt(), titleId)
        addSelectionMenuItem(SUMMARIZE_ITEM_ICON)
        mutableClassDefBy(PANEL_STYLE).apply {
            replaceResourceIdStubs(ResourceType.STYLE, mapOf("sheetTheme" to "Theme.Outlook.BottomSheetDialog"))
            replaceResourceIdStubs(ResourceType.DIMEN, mapOf("cornerRadius" to "bottom_sheet_corner_radius"))
            replaceResourceIdStubs(
                ResourceType.ATTR,
                mapOf("dangerAttr" to "dangerPrimary", "successAttr" to "successPrimary"),
            )
            replaceResourceIdStubs(
                ResourceType.DRAWABLE,
                mapOf(
                    "handleDrawable" to "bottom_sheet_handle",
                    "sendIcon" to "ic_fluent_send_24_regular",
                    "closeIcon" to "ic_fluent_dismiss_24_regular",
                    "stopIcon" to "ic_fluent_record_stop_24_regular",
                    "expandIcon" to "ic_fluent_chevron_down_20_regular",
                    "collapseIcon" to "ic_fluent_chevron_up_20_regular",
                    "clearIcon" to "ic_fluent_delete_24_regular",
                    "checkIcon" to "ic_fluent_checkmark_20_regular",
                    "passIcon" to "ic_fluent_checkmark_circle_20_filled",
                    "failIcon" to "ic_fluent_dismiss_circle_20_filled",
                    "uncheckedIcon" to "ic_fluent_circle_20_regular",
                ),
            )
            replaceStub(
                "applyHostTheme",
                1,
                """
                    invoke-static { p0 }, ${publicPaletteApply()}
                    return-void
                """,
            )
        }
        forwardStub(PATCHES_SETTINGS_DIALOG, "addProviderRows", PROVIDER_ROWS)
        forwardStub(PATCHES_SETTINGS_DIALOG, "resetProviderSettings", PROVIDER_ROWS, "resetToDefaults")

        val actionSelected = MessageActionSelectedFingerprint.match()
        val (activityCall, dismissCall) = actionSelected.instructionMatches
        val activityGetter = activityCall.instruction.getReference<MethodReference>()!!

        val actionsMenu = MessageActionsMenuFingerprint.match()
        val inflateCall = actionsMenu.instructionMatches[1]
        val menuRegister = (inflateCall.instruction as? FiveRegisterInstruction)?.registerE
            ?: throw PatchException("The message actions menu is inflated by a range call")
        actionsMenu.method.addInstructions(
            inflateCall.index + 1,
            "invoke-static { v$menuRegister }, $SUMMARIZE_ACTION->prepareMenuItem(Landroid/view/Menu;)V",
        )
        val dismiss = dismissCall.instruction.getReference<MethodReference>()!!
        val messageField = actionSelected.classDef.fields.singleOrNull { it.type == MESSAGE }
            ?: throw PatchException("$MESSAGE_ACTIONS_DIALOG has no single $MESSAGE field")
        actionSelected.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p2 }, $SUMMARIZE_ACTION->isSummarizeItem(Landroid/view/MenuItem;)Z
                    move-result t0
                    if-eqz t0, :stock_action
                    invoke-virtual { p0 }, ${descriptor(activityGetter)}
                    move-result-object t0
                    iget-object t2, p0, ${descriptor(messageField)}
                    invoke-static { t0, t2, p0 }, $SUMMARIZE_ACTION->openFromDialog(Landroid/app/Activity;$OBJECT$OBJECT)V
                    invoke-virtual { p0 }, ${descriptor(dismiss)}
                    const/4 t0, 0x1
                    return t0
                """,
                ExternalLabel("stock_action", getInstruction(0)),
            )
        }
    }
}
