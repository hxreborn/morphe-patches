/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val GROUPED_LIST_ITEM_POSITION_CLASS =
    "Lcom/duolingo/core/design/compose/components/GroupedListItemPosition;"
internal const val STRING_TYPE = "Ljava/lang/String;"
private const val FEEDBACK_ROW_CALL_WINDOW = 4
private const val SECTION_HEADER_PARAMETER_COUNT = 6
private val SECTION_HEADER_VALUE_TYPES = listOf("I", "I", "Z", STRING_TYPE).sorted()

private val sectionHeaderCall = InstructionFilter { _, instruction ->
    val target = instruction.getReference<MethodReference>()
    instruction.opcode == Opcode.INVOKE_STATIC_RANGE && target?.returnType == "V" &&
        target.parameterTypes.size == SECTION_HEADER_PARAMETER_COUNT &&
        target.parameterTypes.map(CharSequence::toString).filter { it in SECTION_HEADER_VALUE_TYPES }.sorted() ==
        SECTION_HEADER_VALUE_TYPES
}

internal object SupportSectionFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("helpCenterRowItem"),
    filters = listOf(
        sectionHeaderCall,
        string("feedbackRowItem"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            returnType = "V",
            parameters = listOf(
                STRING_TYPE,
                GROUPED_LIST_ITEM_POSITION_CLASS,
                "L",
                STRING_TYPE,
                STRING_TYPE,
                "Z",
                "Ljava/lang/Integer;",
                STRING_TYPE,
                "F",
                "Lkotlin/jvm/functions/Function0;",
                "L",
                "L",
                "I",
                "I",
            ),
            location = MatchAfterWithin(FEEDBACK_ROW_CALL_WINDOW),
        ),
    ),
)
