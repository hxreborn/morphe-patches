/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.details

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val USAGE_CONSTRUCTOR_WINDOW = 6

private val ROW_RECORD_CONSTRUCTOR_PARAMETERS = listOf(
    "I", "Ljava/lang/Integer;", "Ljava/lang/String;", "Ljava/lang/Boolean;", "Ljava/lang/String;", "D",
    "Ljava/lang/String;", "I", "Z", "Z", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
    "Ljava/lang/String;", "Ljava/lang/String;",
)

private fun ownGetter(returnType: String) = methodCall(
    definingClass = "this",
    opcode = Opcode.INVOKE_VIRTUAL,
    parameters = emptyList(),
    returnType = returnType,
)

internal object MessageRecordFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    returnType = "L",
    filters = listOf(
        ownGetter("I"),
        ownGetter("Ljava/lang/Integer;"),
        ownGetter("Ljava/lang/String;"),
        ownGetter("Ljava/lang/String;"),
        ownGetter("D"),
        ownGetter("I"),
        ownGetter("Z"),
        ownGetter("Z"),
        ownGetter("Z"),
        methodCall(name = "<init>", parameters = ROW_RECORD_CONSTRUCTOR_PARAMETERS),
    ),
)

internal object UsageRowFingerprint : Fingerprint(
    isStatic = true,
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.chat.session.components.message_items.menu.buildAssistantMenuItems (ContextMenu.kt:",
            StringComparisonType.STARTS_WITH,
        ),
        resourceLiteral(ResourceType.STRING, "message_usage"),
        methodCall(
            name = "<init>",
            opcode = Opcode.INVOKE_DIRECT_RANGE,
            location = MatchAfterWithin(USAGE_CONSTRUCTOR_WINDOW),
        ),
    ),
)
