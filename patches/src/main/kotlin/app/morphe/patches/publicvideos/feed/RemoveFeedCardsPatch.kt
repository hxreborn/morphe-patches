/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.publicvideos.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val REMOVED_CARD_TYPES = listOf("CUSTOM_CARD", "MULTI_INFLUENCER_VIEW")
private const val DROP_REMOVED_CARD_TYPES_METHOD = "hxDropRemovedCardTypes"
private const val DROP_REMOVED_CARD_TYPES_REGISTERS = 8
private const val STRING_TYPE = "Ljava/lang/String;"

private fun Method.propertyLabelsBefore(instructionIndex: Int): Int {
    val body = checkNotNull(implementation) { "$this has no body" }
    return body.instructions.take(instructionIndex).count { instruction ->
        instruction.opcode == Opcode.CONST_STRING &&
            ((instruction as ReferenceInstruction).reference as StringReference).string.endsWith("=")
    }
}

@Suppress("unused")
val removeFeedCardsPatch = patch(
    name = "Remove feed cards",
    description = "Removes follow suggestion cards and custom cards from the For You feed.",
) {
    compatibleWith(AppCompatibilities.PUBLIC)

    execute {
        val cardModel = FeedCardModelToStringFingerprint.match()
        val (_, cardTypeRead) = cardModel.instructionMatches
        val cardTypeField = cardTypeRead.getInstruction<ReferenceInstruction>().reference as FieldReference
        val cardTypeClass = cardTypeField.type
        val removedTypeFields = REMOVED_CARD_TYPES.map { constantName ->
            val (_, _, assignment) = feedCardTypeConstantFingerprint(cardTypeClass, constantName).match().instructionMatches
            assignment.getInstruction<ReferenceInstruction>().reference as FieldReference
        }

        val feedStateToString = FeedStateToStringFingerprint.match()
        val feedState = FeedStateConstructorFingerprint.match()
        val parameterTypes = feedState.method.parameterTypes.map(CharSequence::toString)
        val topicChipsIndex = feedStateToString.method.propertyLabelsBefore(feedStateToString.instructionMatches.first().index)
        val listType = parameterTypes.getOrNull(topicChipsIndex)
            ?: throw PatchException("Feed state constructor has no parameter $topicChipsIndex for topicChips")
        val headerIdIndex = topicChipsIndex + 1
        val headerIdType = parameterTypes.getOrNull(headerIdIndex)
        if (headerIdType != STRING_TYPE) {
            throw PatchException(
                "Feed state constructor parameter $headerIdIndex after topicChips is $headerIdType, expected $STRING_TYPE",
            )
        }
        val listIndices = parameterTypes.indices.filter { parameterTypes[it] == listType }
        if (listIndices.size != 2) {
            throw PatchException("Feed state constructor has ${listIndices.size} parameters of type $listType, expected 2")
        }
        val cardListIndex = listIndices.last()
        val toList = toImmutableListFingerprint(listType).method

        val removedChecks = removedTypeFields.joinToString("\n") { field ->
            """
                sget-object v4, ${descriptor(field)}
                if-eq v3, v4, :next
            """
        }
        val dropRemovedCardTypes = mutableClassDefBy(feedState.classDef).addStaticMethod(
            DROP_REMOVED_CARD_TYPES_METHOD,
            listOf(listType, STRING_TYPE),
            listType,
            DROP_REMOVED_CARD_TYPES_REGISTERS,
            """
                if-nez p1, :keep
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;
                move-result-object v1
                :next
                invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
                move-result v2
                if-eqz v2, :done
                invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v2
                instance-of v3, v2, ${cardModel.classDef.type}
                if-eqz v3, :add
                move-object v3, v2
                check-cast v3, ${cardModel.classDef.type}
                iget-object v3, v3, ${descriptor(cardTypeField)}
                $removedChecks
                :add
                invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                goto :next
                :done
                invoke-static {v0}, ${descriptor(toList)}
                move-result-object p0
                :keep
                return-object p0
            """,
        )

        val headerRegister = feedState.method.parameterRegister(headerIdIndex)
        val listRegister = feedState.method.parameterRegister(cardListIndex)
        feedState.method.addInstructions(
            0,
            """
                invoke-static {$listRegister, $headerRegister}, $dropRemovedCardTypes
                move-result-object $listRegister
            """,
        )
    }
}
