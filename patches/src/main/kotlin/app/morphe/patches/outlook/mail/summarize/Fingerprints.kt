/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.mail.summarize

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val MESSAGE_ACTIONS_MENU = "menu_message_header_actions"
internal const val MESSAGE_ACTIONS_DIALOG =
    "Lcom/acompli/acompli/ui/conversation/v3/dialogs/SingleMessageActionDialog;"
private const val FRAGMENT = "Landroidx/fragment/app/Fragment;"
private const val BOTTOM_SHEET_DIALOG_FRAGMENT = "Lcom/google/android/material/bottomsheet/BottomSheetDialogFragment;"
private const val COLOR_PALETTE_MANAGER = "Lcom/microsoft/office/outlook/uikit/accessibility/ColorPaletteManager;"
private const val THEME_COLOR_OPTION = "Lcom/microsoft/office/outlook/uikit/accessibility/ThemeColorOption;"
private const val CONTEXT = "Landroid/content/Context;"
internal const val MESSAGE = "Lcom/microsoft/office/outlook/olmcore/model/interfaces/Message;"
internal const val COMPOSE_INTENT_BUILDER = "Lcom/microsoft/office/outlook/compose/ComposeIntentBuilder;"
private const val INTENT = "Landroid/content/Intent;"
private const val STRING = "Ljava/lang/String;"
private const val SEND_TYPE = "Lcom/microsoft/office/outlook/olmcore/enums/SendType;"
private const val INITIAL_DATA = "Lcom/microsoft/office/outlook/compose/InitialData;"
internal const val CONVERSATION_FRAGMENT = "Lcom/acompli/acompli/ui/conversation/v3/ConversationFragmentV3;"
private const val LIST = "Ljava/util/List;"

internal object MessageActionsMenuFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.MENU, MESSAGE_ACTIONS_MENU),
        methodCall(
            name = "inflate",
            parameters = listOf("I", "Landroid/view/Menu;"),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
        fieldAccess(definingClass = MESSAGE_ACTIONS_DIALOG, opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
    ),
)

internal object MessageActionSelectedFingerprint : Fingerprint(
    definingClass = MESSAGE_ACTIONS_DIALOG,
    name = "onMenuItemSelected",
    returnType = "Z",
    parameters = listOf("L", "Landroid/view/MenuItem;"),
    filters = listOf(
        methodCall(definingClass = FRAGMENT, name = "getActivity", parameters = emptyList()),
        methodCall(
            definingClass = BOTTOM_SHEET_DIALOG_FRAGMENT,
            name = "dismiss",
            parameters = emptyList(),
            returnType = "V",
        ),
    ),
)

internal object ColorPaletteApplyFingerprint : Fingerprint(
    definingClass = COLOR_PALETTE_MANAGER,
    name = "apply",
    isStatic = true,
    returnType = "V",
    parameters = listOf(CONTEXT),
    filters = listOf(
        methodCall(
            definingClass = COLOR_PALETTE_MANAGER,
            name = "getThemeColorOption",
            parameters = listOf(CONTEXT),
            returnType = THEME_COLOR_OPTION,
        ),
        methodCall(
            definingClass = COLOR_PALETTE_MANAGER,
            name = "apply",
            parameters = listOf(CONTEXT, THEME_COLOR_OPTION),
            returnType = "V",
        ),
    ),
)

internal const val ACTION_SHEET_ENTRIES =
    "Lcom/microsoft/office/outlook/ui/dynamicactionbar/composable/DynamicActionBarFromContributionsKt;"
internal const val ACTION_SHEET_CLICKABLE_ENTRY =
    "Lcom/microsoft/office/outlook/ui/dynamicactionbar/composable/DynamicActionBarClickableEntry;"
internal const val ACTION_SHEET_ENTRY_SNAPSHOT =
    "Lcom/microsoft/office/outlook/ui/dynamicactionbar/composable/DynamicActionBarEntrySnapshot;"
internal const val ACTION_SHEET_ENTRY =
    "Lcom/microsoft/office/outlook/ui/dynamicactionbar/contribution/DynamicActionBarEntry;"
private const val ACTION_SHEET_CONTRIBUTION =
    "Lcom/microsoft/office/outlook/ui/dynamicactionbar/contribution/DynamicActionBarContribution;"
internal const val READING_PANE_ACTION_HOST =
    "Lcom/microsoft/office/outlook/conversation/v3/ReadingPaneDynamicActionBarHost;"
internal const val READING_PANE_TOOLBAR_HOST =
    "Lcom/microsoft/office/outlook/conversation/v3/CentralDynamicActionBarReadingPaneFloatingToolbarHost;"

internal object ActionSheetEntriesFingerprint : Fingerprint(
    definingClass = ACTION_SHEET_ENTRIES,
    name = "toClickableEntries",
    returnType = "Ljava/util/List;",
    parameters = listOf("Ljava/util/List;", "L"),
    filters = listOf(
        methodCall(definingClass = ACTION_SHEET_ENTRIES, name = "getClickableEntry"),
    ),
)

internal object ActionSheetClickableEntryFingerprint : Fingerprint(
    definingClass = ACTION_SHEET_CLICKABLE_ENTRY,
    name = "<init>",
    parameters = listOf(
        ACTION_SHEET_ENTRY,
        "L",
        "L",
        "Lcom/microsoft/outlook/telemetry/generated/OTDynamicActionBarActionType;",
        "Lkotlin/jvm/functions/Function0;",
        "Ljava/lang/Integer;",
        "L",
    ),
)

internal object ActionSheetVisibleFingerprint : Fingerprint(
    definingClass = ACTION_SHEET_CONTRIBUTION,
    name = "getVisible",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "Ljava/lang/Boolean;", name = "TRUE", opcode = Opcode.SGET_OBJECT),
        methodCall(opcode = Opcode.INVOKE_STATIC, location = MatchAfterImmediately()),
    ),
)

internal object ReadingPaneToolbarHostFingerprint : Fingerprint(
    definingClass = READING_PANE_ACTION_HOST,
    name = "getReadingPaneFloatingToolbarHost",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = READING_PANE_ACTION_HOST,
            name = "readingPaneFloatingToolbarHost",
            opcode = Opcode.IGET_OBJECT,
        ),
    ),
)

internal object ReadingPaneLatestMessageFingerprint : Fingerprint(
    definingClass = READING_PANE_TOOLBAR_HOST,
    name = "getLatestMessage",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = READING_PANE_TOOLBAR_HOST, type = MESSAGE, opcode = Opcode.IGET_OBJECT),
    ),
)

internal object MessageReplyLaunchFingerprint : Fingerprint(
    definingClass = MESSAGE_ACTIONS_DIALOG,
    name = "onMenuItemSelected",
    returnType = "Z",
    parameters = listOf("L", "Landroid/view/MenuItem;"),
    filters = listOf(
        methodCall(definingClass = COMPOSE_INTENT_BUILDER, name = "reply", parameters = listOf(MESSAGE), returnType = INTENT),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            name = "startActivityMultiWindowAware",
            parameters = listOf(CONTEXT, INTENT, "Z"),
            returnType = "V",
        ),
    ),
)

internal object ComposeInitialBodyFingerprint : Fingerprint(
    definingClass = COMPOSE_INTENT_BUILDER,
    name = "initialBody",
    returnType = COMPOSE_INTENT_BUILDER,
    parameters = listOf(STRING),
    filters = listOf(
        fieldAccess(definingClass = COMPOSE_INTENT_BUILDER, type = STRING, opcode = Opcode.IPUT_OBJECT),
    ),
)

internal object ComposeReplyBodyFingerprint : Fingerprint(
    definingClass = COMPOSE_INTENT_BUILDER,
    returnType = INTENT,
    parameters = listOf(MESSAGE, SEND_TYPE),
    filters = listOf(
        fieldAccess(definingClass = COMPOSE_INTENT_BUILDER, type = STRING, opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = INITIAL_DATA, name = "<init>"),
    ),
)

internal object ReadingPaneMessagesFingerprint : Fingerprint(
    definingClass = READING_PANE_TOOLBAR_HOST,
    name = "getMessages",
    returnType = LIST,
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = READING_PANE_TOOLBAR_HOST, type = LIST, opcode = Opcode.IGET_OBJECT),
    ),
)

internal object ConversationMessagesFingerprint : Fingerprint(
    definingClass = CONVERSATION_FRAGMENT,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(CONVERSATION_FRAGMENT, LIST),
    filters = listOf(
        string("setMessages"),
        fieldAccess(definingClass = CONVERSATION_FRAGMENT, type = LIST, opcode = Opcode.IPUT_OBJECT),
    ),
)

internal const val MAIL_ENTRY_POINT =
    "Lcom/microsoft/office/outlook/previewer/officepreviewersdk/OfficePreviewerSdkEntryPoint;"
private const val PREVIEWER_HOST_ACTIVITY =
    "Lcom/microsoft/office/outlook/previewer/officepreviewersdk/OfficePreviewerHostActivity;"
private const val PREVIEWER_SESSION =
    "Lcom/microsoft/office/outlook/previewer/officepreviewersdk/host/OfficePreviewerSession;"

internal object MailEntryPointFingerprint : Fingerprint(
    definingClass = PREVIEWER_HOST_ACTIVITY,
    returnType = PREVIEWER_SESSION,
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf(CONTEXT, "Ljava/lang/Class;"),
            returnType = "Ljava/lang/Object;",
        ),
        checkCast(MAIL_ENTRY_POINT, location = MatchAfterWithin(1)),
    ),
)

internal const val ACTION_MODE_CALLBACK =
    "Lcom/microsoft/office/outlook/platform/navigation/ActionModeContributionComposer\$bind\$actionModeCallback\$1;"
private const val UI_UTILS = "Lcom/microsoft/office/outlook/uikit/util/UiUtils;"
private const val MENU = "Landroid/view/Menu;"

internal object ActionModePrepareFingerprint : Fingerprint(
    definingClass = ACTION_MODE_CALLBACK,
    name = "onPrepareActionMode",
    returnType = "Z",
    parameters = listOf("L", MENU),
    filters = listOf(
        methodCall(
            definingClass = UI_UTILS,
            name = "showMenuIconsInOverflowMenu",
            parameters = listOf(MENU, "Z"),
            returnType = "V",
        ),
    ),
)

internal object ActionModeCreateFingerprint : Fingerprint(
    definingClass = ACTION_MODE_CALLBACK,
    name = "onCreateActionMode",
    returnType = "Z",
    parameters = listOf("L", MENU),
    filters = listOf(
        fieldAccess(
            definingClass = ACTION_MODE_CALLBACK,
            name = "\$partnerToolbarComposer",
            opcode = Opcode.IGET_OBJECT,
        ),
        fieldAccess(type = "Ljava/lang/Object;", opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        opcode(Opcode.CHECK_CAST, location = MatchAfterImmediately()),
        methodCall(parameters = listOf(MENU, "L"), returnType = "V"),
    ),
)
