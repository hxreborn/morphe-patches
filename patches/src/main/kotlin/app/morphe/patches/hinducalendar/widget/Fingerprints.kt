/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.hinducalendar.widget

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val STRING = "Ljava/lang/String;"
internal const val HIGHEST_TITHI = 30
private const val FEWEST_CELLS = 35

internal object MonthWidgetServiceFingerprint : Fingerprint(
    definingClass = "Lcom/alokmandavgane/hinducalendar/widgets/MonthWidgetService;",
    name = "onGetViewFactory",
    filters = listOf(
        methodCall(name = "<init>", parameters = listOf("Landroid/content/Context;", "I")),
    ),
)

internal object TithiNumberFingerprint : Fingerprint(
    isStatic = true,
    returnType = STRING,
    parameters = listOf("L", "Z"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET, type = "I"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = emptyList()),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN),
        literal(HIGHEST_TITHI),
        string("/1"),
    ),
)

internal object TithiNamesTableFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("Prathama", StringComparisonType.CONTAINS),
        fieldAccess(opcode = Opcode.SPUT_OBJECT),
    ),
)

internal object TithiNameFingerprint : Fingerprint(
    isStatic = true,
    returnType = STRING,
    parameters = listOf("I", "L"),
    filters = listOf(
        fieldAccess(
            reference = { TithiNamesTableFingerprint.instructionMatches.last().fieldReference },
            opcode = Opcode.SGET_OBJECT,
        ),
        opcode(Opcode.ADD_INT_LIT8, MatchAfterImmediately()),
    ),
)

internal object FillMonthFingerprint : Fingerprint(
    definingClass = { MonthWidgetServiceFingerprint.instructionMatches.single().methodReference.definingClass },
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        literal(FEWEST_CELLS),
        methodCall(reference = { TithiNumberFingerprint.method }),
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = STRING),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)
