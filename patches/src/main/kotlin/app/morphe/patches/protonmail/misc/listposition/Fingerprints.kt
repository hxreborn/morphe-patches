/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.listposition

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.Match
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal operator fun Match.get(filter: InstructionFilter) = instructionMatches.single { it.filter === filter }

internal object SelectAllChipFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Z", "L", "L", "I"),
    filters = listOf(string("SelectDeselectAllChip")),
)

internal object MailboxToolbarFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "L", "L", "L", "I"),
    filters = listOf(string("TopAppBarRootItem")),
)

internal val listStateRead = fieldAccess(opcode = Opcode.IGET_OBJECT)
internal val categoryStateRead = fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately())
internal val categoryViewCheck = instanceOf("L")
internal val selectionModeCheck = instanceOf("L")
internal val emptyModifierRead = fieldAccess(opcode = Opcode.SGET_OBJECT)
internal val chipHeightRead = fieldAccess(type = "F", opcode = Opcode.SGET, location = MatchAfterWithin(4))
internal val heightCall = methodCall(
    parameters = listOf("L", "F"),
    returnType = "L",
    opcode = Opcode.INVOKE_STATIC,
    location = MatchAfterImmediately(),
)
internal val allSelectedRead = fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN)
internal val onSelectAllRead = fieldAccess(opcode = Opcode.IGET_OBJECT)
internal val onDeselectAllRead = fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately())
internal val chipActionsConstructor = methodCall(
    name = "<init>",
    opcode = Opcode.INVOKE_DIRECT,
    location = MatchAfterImmediately(),
)
internal val chipCall = methodCall({ SelectAllChipFingerprint.originalMethod })
internal val chipSpacerCall = methodCall(
    parameters = listOf("L", "L"),
    returnType = "V",
    opcode = Opcode.INVOKE_STATIC,
)

internal object StickyHeaderFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "L", "L", "I"),
    filters = listOf(
        listStateRead,
        categoryStateRead,
        opcode(Opcode.CONST, MatchAfterImmediately()),
        categoryViewCheck,
        selectionModeCheck,
        emptyModifierRead,
        chipHeightRead,
        heightCall,
        allSelectedRead,
        onSelectAllRead,
        onDeselectAllRead,
        chipActionsConstructor,
        chipCall,
        chipSpacerCall,
    ),
)

internal fun toolbarHostFingerprint(toolbar: MethodReference, toolbarActionsType: String) = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        newInstance(toolbarActionsType),
        methodCall(definingClass = toolbarActionsType, name = "<init>"),
        methodCall(toolbar),
    ),
)

internal val endPaddingRead = fieldAccess(type = "F", opcode = Opcode.SGET)
internal val widthCall = methodCall(
    parameters = listOf("L", "F"),
    returnType = "L",
    opcode = Opcode.INVOKE_STATIC,
    location = MatchAfterImmediately(),
)
internal val hiddenActionsGroupStart = methodCall(
    parameters = listOf("I"),
    returnType = "V",
    location = MatchAfterImmediately(),
)

internal fun toolbarActionsSlotFingerprint(toolbarActionsType: String) = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        checkCast(toolbarActionsType),
        endPaddingRead,
        widthCall,
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(parameters = listOf("L", "L"), returnType = "V", location = MatchAfterImmediately()),
        methodCall(parameters = listOf("Z"), returnType = "V", location = MatchAfterImmediately()),
        opcode(Opcode.GOTO, MatchAfterImmediately()),
        opcode(Opcode.CONST, MatchAfterImmediately()),
        hiddenActionsGroupStart,
    ),
)

internal fun configureTopBarFingerprint(topBarType: String, listType: String) = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(type = listType, opcode = Opcode.IGET_OBJECT),
        fieldAccess(definingClass = topBarType, type = "Z", opcode = Opcode.IPUT_BOOLEAN),
    ),
)

internal fun layoutTopBarFingerprint(topBarType: String) = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(definingClass = topBarType, type = "F", opcode = Opcode.IPUT),
        fieldAccess(definingClass = topBarType, type = "I", opcode = Opcode.IPUT, location = MatchAfterImmediately()),
    ),
)

internal fun setListPositionFingerprint(listType: String) = Fingerprint(
    definingClass = listType,
    returnType = "V",
    parameters = listOf("I", "I", "Z"),
    filters = listOf(
        fieldAccess(definingClass = "this", opcode = Opcode.IGET_OBJECT),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(parameters = emptyList(), returnType = "I", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT),
    ),
)

internal fun snapToTopFingerprint(listType: String) = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        checkCast("Ljava/lang/Number;"),
        fieldAccess(definingClass = "Lkotlin/", opcode = Opcode.SGET_OBJECT),
        opcode(Opcode.IF_LEZ, MatchAfterImmediately()),
        checkCast(listType, MatchAfterWithin(2)),
        methodCall(definingClass = listType, opcode = Opcode.INVOKE_STATIC, location = MatchAfterWithin(2)),
    ),
)
