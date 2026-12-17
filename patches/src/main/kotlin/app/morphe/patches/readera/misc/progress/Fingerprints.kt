/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.progress

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PAGE_INDICATOR_CHOICES = "Lorg/readera/pref/a0;"
private const val PAGE_INDICATOR_SETTINGS = "Lorg/readera/pref/x;"
private const val PROGRESS_HELPER = "Lorg/readera/read/widget/w;"
private const val TEXT_VIEW = "Landroid/widget/TextView;"

internal object ProgressModeFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("DOT_ON_LINE"),
        string("PAGE_NUMBER"),
        string("PERCENT_READ"),
        string("NONE"),
    ),
)

internal object ChoiceRowsFingerprint : Fingerprint(
    definingClass = PAGE_INDICATOR_CHOICES,
    name = "onCreateView",
    filters = listOf(
        opcode(Opcode.CONST),
        methodCall(name = "inflate"),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            parameters = listOf("Landroid/view/View;", "I", "Z", "Landroid/view/View${'$'}OnClickListener;"),
        ),
    ),
)

internal fun choiceHandlerFingerprint(mode: String) = Fingerprint(
    definingClass = PAGE_INDICATOR_CHOICES,
    accessFlags = listOf(AccessFlags.PROTECTED, AccessFlags.ABSTRACT),
    returnType = "V",
    parameters = listOf(mode),
)

internal fun progressUpdateFingerprint(mode: String) = Fingerprint(
    definingClass = PROGRESS_HELPER,
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;", "D"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = mode),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    ),
)

internal fun progressVisibilityFingerprint(mode: String, page: FieldReference) = Fingerprint(
    definingClass = PROGRESS_HELPER,
    returnType = "V",
    parameters = listOf("Z", "L", "L", "L"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = mode),
        fieldAccess(page, Opcode.SGET_OBJECT),
        opcode(Opcode.IF_EQ, location = MatchAfterImmediately()),
    ),
)

internal fun progressSummaryFingerprint(mode: String) = Fingerprint(
    definingClass = PAGE_INDICATOR_SETTINGS,
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(type = "[I", opcode = Opcode.SGET_OBJECT),
        methodCall(opcode = Opcode.INVOKE_STATIC),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        fieldAccess(type = mode, opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        fieldAccess(type = TEXT_VIEW, opcode = Opcode.IGET_OBJECT),
    ),
)
