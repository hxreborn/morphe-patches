/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.listposition

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.addPublicField
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

internal fun holdListWhileToolbarExpands(host: ToolbarHost) {
    val topBar = mutableClassDefBy(host.topBarType)
    val listField = topBar.addPublicField("list", host.listType)
    val isHeldField = mutableClassDefBy(host.listType).addPublicField("isHeld", "Z")

    host.holdListDuringSelection(listField, isHeldField)
    host.moveHeldListWithToolbar(topBar, listField, isHeldField)
    host.keepHeldListFromSnappingToTop(isHeldField)
}

private fun ToolbarHost.holdListDuringSelection(listField: String, isHeldField: String) {
    val match = configureTopBarFingerprint(topBarType, listType).match()
    val (listRead, scrollEnabledWrite) = match.instructionMatches
    val listRegister = listRead.getInstruction<TwoRegisterInstruction>().registerA
    val scrollEnabled = scrollEnabledWrite.getInstruction<TwoRegisterInstruction>()
    match.method.addInstructions(
        scrollEnabledWrite.index,
        """
            iput-object v$listRegister, v${scrollEnabled.registerB}, $listField
            xor-int/lit8 t0, v${scrollEnabled.registerA}, 0x1
            if-eqz t0, :hold
            invoke-static { }, $IS_LIST_POSITION_KEPT
            move-result t0
            :hold
            iput-boolean t0, v$listRegister, $isHeldField
        """,
    )
}

private fun ToolbarHost.moveHeldListWithToolbar(topBar: MutableClass, listField: String, isHeldField: String) {
    val match = layoutTopBarFingerprint(topBarType).match()
    val offsetWrite = match.instructionMatches.last()
    val setPosition = setListPositionFingerprint(listType).match()
    val (position, firstIndex, readInt, firstOffset) = setPosition.instructionMatches
    val moveHeldList = topBar.addMethod(
        "moveHeldList",
        listOf("I"),
        "V",
        AccessFlags.PUBLIC.value,
        5,
        """
            iget-object v0, p0, $listField
            if-eqz v0, :unchanged
            iget-boolean v1, v0, $isHeldField
            if-eqz v1, :unchanged
            iget v1, p0, ${descriptor(offsetWrite.fieldReference)}
            sub-int/2addr p1, v1
            if-eqz p1, :unchanged

            iget-object v1, v0, ${descriptor(position.fieldReference)}
            iget-object v2, v1, ${descriptor(firstOffset.fieldReference)}
            invoke-virtual { v2 }, ${descriptor(readInt.methodReference)}
            move-result v2
            add-int/2addr p1, v2
            iget-object v1, v1, ${descriptor(firstIndex.fieldReference)}
            invoke-virtual { v1 }, ${descriptor(readInt.methodReference)}
            move-result v1
            const/4 v2, 0x0
            invoke-virtual { v0, v1, p1, v2 }, ${descriptor(setPosition.originalMethod)}
            :unchanged
            return-void
        """,
    )
    val offset = offsetWrite.getInstruction<TwoRegisterInstruction>()
    match.method.addInstructions(
        offsetWrite.index,
        "invoke-virtual { v${offset.registerB}, v${offset.registerA} }, ${descriptor(moveHeldList)}",
    )
}

private fun ToolbarHost.keepHeldListFromSnappingToTop(isHeldField: String) {
    val match = snapToTopFingerprint(listType).match()
    val (_, unitRead, _, listCast) = match.instructionMatches
    val snapIndex = listCast.index + 1
    match.method.addInstructions(
        snapIndex,
        """
            iget-boolean t0, v${listCast.getInstruction<OneRegisterInstruction>().registerA}, $isHeldField
            if-eqz t0, :snap
            return-object v${unitRead.getInstruction<OneRegisterInstruction>().registerA}
        """,
        ExternalLabel("snap", snapIndex),
    )
}
