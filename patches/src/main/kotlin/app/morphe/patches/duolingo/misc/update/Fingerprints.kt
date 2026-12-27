/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private const val CONFIG_PACKAGE = "Lcom/duolingo/core/config"
internal const val UPDATE_WALL_CLASS = "$CONFIG_PACKAGE/UpdateWall;"
internal const val UPDATE_MESSAGE_CLASS = "$CONFIG_PACKAGE/UpdateWall\$UpdateMessage;"
private const val INSTALLED_VERSION_WINDOW = 3
private const val DISPLAY_FREQUENCY_WINDOW = 1

internal object UpdateWallCheckFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = UPDATE_WALL_CLASS,
            type = "Ljava/lang/Integer;",
        ),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        methodCall(name = "intValue", location = MatchAfterImmediately()),
        opcode(Opcode.CONST_16, MatchAfterWithin(INSTALLED_VERSION_WINDOW)),
        opcode(Opcode.IF_GE, MatchAfterImmediately()),
    ),
)

internal object UpdateMessageSourceFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "$CONFIG_PACKAGE/Config;",
            type = UPDATE_WALL_CLASS,
        ),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = UPDATE_WALL_CLASS,
            type = UPDATE_MESSAGE_CLASS,
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object UpdateMessageConstructorFingerprint : Fingerprint(
    definingClass = UPDATE_MESSAGE_CLASS,
    name = "<init>",
    returnType = "V",
    parameters = listOf("I", "I", "I", "I"),
)

private fun updateMessageRead(location: InstructionLocation) = fieldAccess(
    opcode = Opcode.IGET,
    definingClass = UPDATE_MESSAGE_CLASS,
    type = "I",
    location = location,
)

internal object UpdateReminderDecisionFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, definingClass = "Landroid/os/Build\$VERSION;", name = "SDK_INT"),
        updateMessageRead(MatchAfterImmediately()),
        opcode(Opcode.CONST_16),
        updateMessageRead(MatchAfterImmediately()),
        updateMessageRead(MatchAfterWithin(DISPLAY_FREQUENCY_WINDOW)),
    ),
)

private fun dialogMessageFilters() = listOf(
    opcode(Opcode.CONST),
    methodCall(
        definingClass = "Landroid/app/AlertDialog\$Builder;",
        name = "setMessage",
        parameters = listOf("I"),
        location = MatchAfterImmediately(),
    ),
)

internal object UpdateReminderDialogFingerprint : Fingerprint(
    definingClass = "Lcom/duolingo/home/UpdateMessageDialogFragment;",
    name = "onCreateDialog",
    filters = dialogMessageFilters(),
)

internal object ForcedUpdateDialogFingerprint : Fingerprint(
    definingClass = "Lcom/duolingo/home/ForceUpdateDialogFragment;",
    name = "onCreateDialog",
    filters = dialogMessageFilters(),
)
