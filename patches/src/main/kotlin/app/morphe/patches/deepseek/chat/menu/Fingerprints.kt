/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.menu

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val SELECT_TEXT_CONSTRUCTOR_WINDOW = 6

private const val MENU_PACKAGE = "com.deepseek.chat.ui.pages.chat.session.components.message_items.menu."

private fun menuItemsFilters(builder: String) = listOf(
    string("$MENU_PACKAGE$builder (ContextMenu.kt:", StringComparisonType.STARTS_WITH),
    methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("Ljava/util/List;")),
    opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
)

private fun menuActionFilters(action: String) = listOf(
    string("$MENU_PACKAGE$action (ContextMenu.kt:", StringComparisonType.STARTS_WITH),
)

internal object AssistantMenuItemsFingerprint : Fingerprint(
    isStatic = true,
    filters = menuItemsFilters("buildAssistantMenuItems"),
)

internal object UserMenuItemsFingerprint : Fingerprint(
    isStatic = true,
    filters = menuItemsFilters("buildUserMenuItems"),
)

internal object SelectTextActionFingerprint : Fingerprint(
    isStatic = true,
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "message_select_text"),
        methodCall(
            name = "<init>",
            opcode = Opcode.INVOKE_DIRECT_RANGE,
            location = MatchAfterWithin(SELECT_TEXT_CONSTRUCTOR_WINDOW),
        ),
    ),
)

internal object CopyActionFingerprint : Fingerprint(
    isStatic = true,
    filters = menuActionFilters("buildCopyAction"),
)

internal object ShareActionFingerprint : Fingerprint(
    isStatic = true,
    filters = menuActionFilters("buildShareAction"),
)

internal object MessageTextFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("USER")),
)

internal object MessageFragmentsFingerprint : Fingerprint(
    classFingerprint = MessageTextFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = emptyList()),
        methodCall(opcode = Opcode.INVOKE_INTERFACE, name = "size", parameters = emptyList()),
        string(""),
        opcode(Opcode.INSTANCE_OF),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = emptyList(),
            returnType = "Ljava/lang/String;",
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "Ljava/lang/String;",
        ),
    ),
)

internal object ReasoningFragmentFingerprint : Fingerprint(
    name = "hashCode",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = emptyList(), returnType = "Ljava/lang/Float;"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = "Ljava/lang/Float;",
            name = "hashCode",
            parameters = listOf("F"),
        ),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = emptyList(), returnType = "Ljava/lang/String;"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Ljava/lang/String;",
            name = "hashCode",
            parameters = emptyList(),
        ),
    ),
)
