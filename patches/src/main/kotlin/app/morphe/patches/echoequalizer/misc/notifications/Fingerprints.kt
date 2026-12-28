/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.echoequalizer.misc.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val NOTIFICATIONS_PERMISSION = "android.permission.POST_NOTIFICATIONS"

private val permissionResultFilters = listOf(
    methodCall(
        opcode = Opcode.INVOKE_STATIC,
        parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
        returnType = "I",
        location = MatchAfterImmediately(),
    ),
    opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
)

internal object StartAllEffectsFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("START_ALL_BLOCKED: Notification permission not granted, aborting startAllLifters"),
    ),
)

internal fun effectNotificationCheckFingerprint(viewModel: String) = Fingerprint(
    definingClass = viewModel,
    filters = listOf(string(NOTIFICATIONS_PERMISSION)) + permissionResultFilters,
)

internal fun profileNotificationCheckFingerprint(viewModel: String) = Fingerprint(
    name = "invokeSuspend",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = viewModel,
            type = "Landroid/app/Application;",
        ),
        string(NOTIFICATIONS_PERMISSION, location = MatchAfterImmediately()),
    ) + permissionResultFilters,
)
