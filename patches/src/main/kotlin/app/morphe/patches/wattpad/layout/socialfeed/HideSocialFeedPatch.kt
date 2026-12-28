/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.wattpad.layout.socialfeed

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val DEFAULT_POSITION_ARGUMENT = 2

@Suppress("unused")
val hideSocialFeedPatch = patch(
    name = "Hide Social Feed",
    description = "Removes the Social Feed tab from Updates, which then opens on Notifications.",
    default = false,
) {
    compatibleWith(AppCompatibilities.WATTPAD)

    execute {
        val (_, notificationsTab, messagesTab, tabArray) = UpdatesTabsFingerprint.instructionMatches
        val notificationsRegister = notificationsTab.getInstruction<OneRegisterInstruction>().registerA
        val messagesRegister = messagesTab.getInstruction<OneRegisterInstruction>().registerA
        UpdatesTabsFingerprint.method.replaceInstruction(
            tabArray.index,
            "filled-new-array { v$notificationsRegister, v$messagesRegister }, [$TAB_TYPE",
        )

        val onCreateMatches = UpdatesOnCreateFingerprint.instructionMatches
        val (_, readPosition, positionResult, _, showFeedTitle) = onCreateMatches
        val (firstTabCheck, onTabSelected) = onCreateMatches.takeLast(2)
        val positionRegister = positionResult.getInstruction<OneRegisterInstruction>().registerA
        val defaultPositionRegister = readPosition.instruction.argumentRegister(DEFAULT_POSITION_ARGUMENT)
        UpdatesOnCreateFingerprint.method.apply {
            removeInstruction(firstTabCheck.index)
            removeInstruction(showFeedTitle.index)
            addInstructions(
                positionResult.index + 1,
                """
                    add-int/lit8 v$positionRegister, v$positionRegister, -0x1
                    invoke-static { v$positionRegister, v$defaultPositionRegister }, Ljava/lang/Math;->max(II)I
                    move-result v$positionRegister
                """,
            )
        }

        val (_, leavingNotificationsCheck) = UpdateSelectedTabFingerprint.instructionMatches
        UpdateSelectedTabFingerprint.method.removeInstruction(leavingNotificationsCheck.index)

        val (getActivity, updateEmptyState, returnVoid) = NotificationsLoadedFingerprint.instructionMatches
        val fragmentRegister = updateEmptyState.instruction.argumentRegister(0)
        NotificationsLoadedFingerprint.method.addInstructions(
            returnVoid.index,
            """
                invoke-virtual { v$fragmentRegister }, ${descriptor(getActivity.methodReference)}
                move-result-object t0
                instance-of t1, t0, $UPDATES_ACTIVITY
                if-eqz t1, :not_selected
                check-cast t0, $UPDATES_ACTIVITY
                invoke-static { t0 }, ${descriptor(SelectedTabPositionFingerprint.method)}
                move-result t1
                if-nez t1, :not_selected
                invoke-interface { v$fragmentRegister }, ${descriptor(onTabSelected.methodReference)}
                :not_selected
            """,
        )
    }
}
