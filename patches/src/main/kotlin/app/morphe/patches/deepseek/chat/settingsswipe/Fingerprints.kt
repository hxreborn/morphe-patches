/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.settingsswipe

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object ChatDrawerHostFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("L", "L", "L", "L", "Z", "L", "L", "L", "I"),
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.chat.drawer.ChatDrawerHost (ChatDrawerHost.kt:",
            StringComparisonType.STARTS_WITH,
        ),
    ),
)

internal object ProfileRowTapFingerprint : Fingerprint(
    filters = listOf(
        string("profile"),
        string("click", MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf(
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/Integer;",
                "Ljava/lang/Boolean;",
            ),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "INSTANCE", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = emptyList(),
            returnType = "L",
            location = MatchAfterImmediately(),
        ),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(3)),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(3)),
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterWithin(3)),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "V",
            location = MatchAfterWithin(3),
        ),
    ),
)

internal object ChatRouteClassFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "INSTANCE"),
        string("com.deepseek.chat.ui.pages.ChatRoute", MatchAfterWithin(3)),
    ),
)

internal object ChatEntryLookupFingerprint : Fingerprint(
    filters = listOf(
        opcode(Opcode.CONST_CLASS),
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("Ljava/lang/Class;"),
            returnType = "L",
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("L"),
            returnType = "L",
            location = MatchAfterImmediately(),
        ),
        string("key_chat_viewmodel", MatchAfterWithin(4)),
    ),
)

internal object MainActivityFingerprint : Fingerprint(
    definingClass = "Lcom/deepseek/chat/MainActivity;",
    name = "dispatchKeyEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/KeyEvent;"),
)
