/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.sleeptimer

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val OFF_CHECK_WINDOW = 1
private const val ONE_HOUR_MINUTES = 60

internal object SleepTimerChoicesFingerprint : Fingerprint(
    name = "<clinit>",
    superclass = "Landroid/app/Fragment;",
    filters = listOf(
        literal(60),
        literal(15),
        literal(30),
        literal(45),
        fieldAccess(type = "[I", opcode = Opcode.SPUT_OBJECT),
    ),
)

internal object SleepTimerChoiceClickFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.SYNTHETIC),
    returnType = "V",
    parameters = listOf("L", "I", "Landroid/view/View;"),
    filters = listOf(
        methodCall(parameters = listOf("I"), returnType = "V", opcode = Opcode.INVOKE_STATIC),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(name = "onBackPressed", location = MatchAfterImmediately()),
    ),
)

internal fun sleepTimerRowFingerprint(adapter: String) = Fingerprint(
    definingClass = adapter,
    name = "getView",
    filters = listOf(
        opcode(Opcode.AGET),
        opcode(Opcode.IF_NEZ, location = MatchAfterWithin(OFF_CHECK_WINDOW)),
        literal(ONE_HOUR_MINUTES),
        methodCall(definingClass = "Landroid/view/View;", name = "findViewById"),
        methodCall(definingClass = "Landroid/widget/TextView;", name = "setText"),
    ),
)

internal fun sleepTimerMinutesFingerprint(setter: MethodReference) = Fingerprint(
    definingClass = setter.definingClass,
    name = setter.name,
    parameters = listOf("I"),
    returnType = "V",
    filters = listOf(
        fieldAccess(type = setter.definingClass, opcode = Opcode.SGET_OBJECT),
        fieldAccess(type = "I", opcode = Opcode.IGET, location = MatchAfterImmediately()),
    ),
)

internal fun settingsGetterFingerprint(settings: String) = Fingerprint(
    definingClass = settings,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    returnType = settings,
    filters = listOf(
        fieldAccess(type = settings, opcode = Opcode.SGET_OBJECT),
    ),
)
