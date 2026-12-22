/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.listposition

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.addPublicField
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal fun moveSelectAllToToolbar(header: Match, host: ToolbarHost) {
    val toolbarActions = mutableClassDefBy(host.toolbarActionsType)
    val areAllSelected = toolbarActions.addPublicField("areAllSelected", "Ljava/lang/Boolean;")
    val headerActions = toolbarActions.addPublicField("headerActions", host.headerActionsType)
    toolbarActions.compareInEquals(areAllSelected, headerActions)
    host.passSelectionToToolbar(toolbarActions.addSetSelection(header, host, areAllSelected, headerActions))

    val slot = toolbarActionsSlotFingerprint(host.toolbarActionsType).match()
    val drawSelectAll = toolbarActions.addDrawSelectAll(header, slot, host, areAllSelected, headerActions)
    val actionsRegister = slot.instructionMatches.first().getInstruction<OneRegisterInstruction>().registerA
    val groupStart = slot[hiddenActionsGroupStart]
    val composerRegister = groupStart.getInstruction<FiveRegisterInstruction>().registerC
    slot.method.addInstructions(
        groupStart.index + 1,
        "invoke-virtual { v$actionsRegister, v$composerRegister }, $drawSelectAll",
    )

    header.keepSelectAllOnlyInCategoryView()
}

private fun MutableClass.compareInEquals(vararg comparedFields: String) {
    val equals = methods.single { it.name == "equals" }
    val index = equals.indexOfFirstInstructionOrThrow(Opcode.CHECK_CAST) + 1
    comparedFields.forEach { field ->
        equals.addInstructions(
            index,
            """
                iget-object t0, p0, $field
                iget-object t1, p1, $field
                invoke-static { t0, t1 }, Ljava/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result t0
                if-nez t0, :same
                return t0
            """,
            ExternalLabel("same", index),
        )
    }
}

private fun ToolbarHost.passSelectionToToolbar(setSelection: String) {
    val (newActions, constructorCall) = actionsFactory.instructionMatches
    val actionsRegister = newActions.getInstruction<OneRegisterInstruction>().registerA
    actionsFactory.method.addInstructions(
        constructorCall.index + 1,
        """
            iget-object t0, p0, ${capturedField(mailboxStateType)}
            check-cast t0, $mailboxStateType
            iget-object t1, p0, ${capturedField(headerActionsType)}
            check-cast t1, $headerActionsType
            invoke-virtual { v$actionsRegister, t0, t1 }, $setSelection
        """,
    )
}

private fun MutableClass.addSetSelection(
    header: Match,
    host: ToolbarHost,
    areAllSelected: String,
    headerActions: String,
): String {
    val selectionModeType = header[selectionModeCheck].typeReference
    return descriptor(
        addMethod(
            "setSelection",
            listOf(host.mailboxStateType, host.headerActionsType),
            "V",
            AccessFlags.PUBLIC.value,
            5,
            """
                invoke-static { }, $IS_LIST_POSITION_KEPT
                move-result v0
                if-eqz v0, :hidden
                iput-object p2, p0, $headerActions
                iget-object v0, p1, ${descriptor(header[categoryStateRead].fieldReference)}
                instance-of v0, v0, ${header[categoryViewCheck].typeReference}
                if-nez v0, :hidden
                iget-object v0, p1, ${descriptor(header[listStateRead].fieldReference)}
                instance-of v1, v0, $selectionModeType
                if-eqz v1, :hidden
                check-cast v0, $selectionModeType
                iget-boolean v0, v0, ${descriptor(header[allSelectedRead].fieldReference)}
                invoke-static { v0 }, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v0
                iput-object v0, p0, $areAllSelected
                :hidden
                return-void
            """,
        ),
    )
}

private fun MutableClass.addDrawSelectAll(
    header: Match,
    slot: Match,
    host: ToolbarHost,
    areAllSelected: String,
    headerActions: String,
): String {
    val chipActionsConstructor = header[chipActionsConstructor].methodReference
    return descriptor(
        addMethod(
            "drawSelectAll",
            listOf(host.composerType),
            "V",
            AccessFlags.PUBLIC.value,
            7,
            """
                iget-object v0, p0, $areAllSelected
                if-eqz v0, :hidden
                invoke-virtual { v0 }, Ljava/lang/Boolean;->booleanValue()Z
                move-result v0

                iget-object v1, p0, $headerActions
                iget-object v2, v1, ${descriptor(header[onSelectAllRead].fieldReference)}
                iget-object v3, v1, ${descriptor(header[onDeselectAllRead].fieldReference)}
                new-instance v1, ${chipActionsConstructor.definingClass}
                invoke-direct { v1, v2, v3 }, ${descriptor(chipActionsConstructor)}

                sget-object v2, ${descriptor(header[emptyModifierRead].fieldReference)}
                sget v3, ${descriptor(header[chipHeightRead].fieldReference)}
                invoke-static { v2, v3 }, ${descriptor(header[heightCall].methodReference)}
                move-result-object v3
                const/4 v4, 0x0
                invoke-static { v3, v0, v1, p1, v4 }, ${descriptor(header[chipCall].methodReference)}

                sget v3, ${descriptor(slot[endPaddingRead].fieldReference)}
                invoke-static { v2, v3 }, ${descriptor(slot[widthCall].methodReference)}
                move-result-object v3
                invoke-static { p1, v3 }, ${descriptor(header[chipSpacerCall].methodReference)}
                :hidden
                return-void
            """,
        ),
    )
}

private fun Match.keepSelectAllOnlyInCategoryView() {
    val chipIndex = this[chipCall].index
    val mailboxState = method.parameterRegister(HEADER_STATE_PARAMETER)
    method.addInstructions(
        chipIndex,
        """
            invoke-static { }, $IS_LIST_POSITION_KEPT
            move-result t0
            if-eqz t0, :selectAll
            iget-object t0, $mailboxState, ${descriptor(this[categoryStateRead].fieldReference)}
            instance-of t0, t0, ${this[categoryViewCheck].typeReference}
            if-eqz t0, :spamTrashFilter
        """,
        ExternalLabel("selectAll", chipIndex),
        ExternalLabel("spamTrashFilter", this[chipSpacerCall].index + 1),
    )
}

private val Match.InstructionMatch.typeReference get() = instruction.getReference<TypeReference>()!!.type
