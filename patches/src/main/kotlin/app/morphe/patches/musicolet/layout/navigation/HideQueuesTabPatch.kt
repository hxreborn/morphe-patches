/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.musicolet.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.musicolet.misc.protection.removeAppProtectionPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.musicoletHideQueuesTabExtensionPatch
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.smali.addOverride
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.findInstructionIndicesReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val EXTENSION_PACKAGE = "Lapp/hxreborn/extension/musicolet/navigation"
private const val QUEUES_TAB_CLASS = "$EXTENSION_PACKAGE/QueuesTab;"
private const val TAB_ORDER_CLASS = "$EXTENSION_PACKAGE/TabOrder;"
private const val PAGE_LEFT_CHECKS = 2

@Suppress("unused")
val hideQueuesTabPatch = patch(
    name = "Hide Queues tab",
    description = "Lets you turn off the Queues tab in the app's Arrange tabs setting. " +
        "You can still open queues from the widget and notification.",
    default = false,
) {
    compatibleWith(AppCompatibilities.MUSICOLET)

    availability(requireArm64)

    dependsOn(removeAppProtectionPatch, musicoletHideQueuesTabExtensionPatch)

    execute {
        hideTurnedOffTab()
        stopPagingAtNowPlaying()
        unlockRowInArrangeTabs()
    }
}

private fun hideTurnedOffTab() {
    TabBarFingerprint.match().apply {
        val (_, _, savedOrder, setIconTint, pagerRead) = instructionMatches
        val tabBarRegister = setIconTint.getInstruction<FiveRegisterInstruction>().registerC

        method.addInstructions(
            setIconTint.index + 1,
            """
                iget-object t0, p0, ${pagerRead.fieldReference}
                invoke-static { v$tabBarRegister, t0 }, $QUEUES_TAB_CLASS->hideIfTurnedOff(Landroid/view/ViewGroup;Landroid/view/View;)V
            """,
        )
        val orderRegister = method.getInstruction<OneRegisterInstruction>(savedOrder.index).registerA
        method.addInstructions(
            savedOrder.index + 1,
            """
                iget-object t0, p0, ${pagerRead.fieldReference}
                invoke-static { v$orderRegister, t0 }, $QUEUES_TAB_CLASS->withQueuesFirst(Ljava/lang/String;Landroid/view/View;)Ljava/lang/String;
                move-result-object v$orderRegister
            """,
        )
    }

    TabViewFingerprint.classDef.addOverride(
        "setVisibility",
        listOf("I"),
        "V",
        AccessFlags.PUBLIC,
        2,
        """
            invoke-static { p0, p1 }, $QUEUES_TAB_CLASS->tabVisibility(Landroid/view/View;I)I
            move-result p1
            invoke-super { p0, p1 }, Landroid/widget/LinearLayout;->setVisibility(I)V
            return-void
        """,
    )
}

private fun stopPagingAtNowPlaying() {
    PageByKeyboardFingerprint.method.apply {
        val pageLeftChecks = findInstructionIndicesReversed(Opcode.IF_LEZ)
        if (pageLeftChecks.size != PAGE_LEFT_CHECKS) {
            throw PatchException("$this has ${pageLeftChecks.size} page left checks, expected $PAGE_LEFT_CHECKS")
        }
        pageLeftChecks.forEach { index ->
            val pageRegister = getInstruction<OneRegisterInstruction>(index).registerA
            addInstructions(
                index,
                """
                    invoke-static { p0, v$pageRegister }, $QUEUES_TAB_CLASS->pagesToTheLeft(Landroid/view/View;I)I
                    move-result v$pageRegister
                """,
            )
        }
    }

    PageOffsetsFingerprint.match().apply {
        val (pageStepSum, _, _, _, firstOffsetWrite) = instructionMatches
        val pageStepRegister = pageStepSum.getInstruction<TwoRegisterInstruction>().registerA
        val write = firstOffsetWrite.getInstruction<TwoRegisterInstruction>()

        method.addInstructions(
            firstOffsetWrite.index + 1,
            """
                invoke-static { v${write.registerB}, v${write.registerA}, v$pageStepRegister }, $QUEUES_TAB_CLASS->firstPageOffset(Landroid/view/View;FF)F
                move-result t0
                iput t0, v${write.registerB}, ${firstOffsetWrite.fieldReference}
            """,
        )
    }
}

private fun unlockRowInArrangeTabs() {
    val dialog = ArrangeTabsDialogFingerprint.originalClassDef
    fun dialogField(type: String): FieldReference = dialog.fields.single { it.type == type }
    val tabs = dialogField(ARRAY_LIST_CLASS)
    val enabledCount = dialogField("I")
    val rows = dialogField(RECYCLER_VIEW_CLASS)

    tabRowTypeFingerprint(tabs, enabledCount).match().apply {
        val (_, _, _, _, queuesCheck) = instructionMatches
        method.removeInstruction(queuesCheck.index)
    }

    DropTabRowFingerprint.match().apply {
        val (_, _, returnAfterDrop) = instructionMatches
        val dialogOwner = classDef.fields.single { it.type == "Ljava/lang/Object;" }

        method.addInstructions(
            returnAfterDrop.index,
            """
                iget-object t0, p0, $dialogOwner
                check-cast t0, ${dialog.type}
                iget-object t1, t0, $rows
                iget-object t2, t0, $tabs
                iget t0, t0, $enabledCount
                invoke-static { t1, t2, t0 }, $TAB_ORDER_CLASS->returnQueuesToFront(Landroid/view/View;Ljava/util/List;I)V
            """,
        )
    }

    MoveTabRowFingerprint.match().apply {
        val (tabsRead, fromFirstRow, _, toFirstRow, toSecondRow) = instructionMatches
        val tabsLoad = tabsRead.getInstruction<TwoRegisterInstruction>()
        val fromRegister = fromFirstRow.getInstruction<OneRegisterInstruction>().registerA
        val toRegister = toFirstRow.getInstruction<OneRegisterInstruction>().registerA
        val allowedMove = method.getInstruction(toSecondRow.index + 2)

        method.addInstructions(
            toSecondRow.index + 1,
            """
                iget t0, v${tabsLoad.registerB}, $enabledCount
                invoke-static { v${tabsLoad.registerA}, t0, v$fromRegister, v$toRegister }, $TAB_ORDER_CLASS->canMove(Ljava/util/List;III)Z
                move-result t0
                if-nez t0, :allowed
            """,
            ExternalLabel("allowed", allowedMove),
        )
        method.removeInstructions(fromFirstRow.index, toSecondRow.index - fromFirstRow.index + 1)
    }

    val adapterClass = classDefBy(RECYCLER_VIEW_CLASS).methods.single { it.name == "getAdapter" }.returnType
    mutableClassDefBy(TAB_ORDER_CLASS).replaceStub(
        "reloadRows",
        2,
        """
            check-cast p0, $RECYCLER_VIEW_CLASS
            invoke-virtual { p0 }, $RECYCLER_VIEW_CLASS->getAdapter()$adapterClass
            move-result-object v0
            invoke-virtual { p0, v0 }, $RECYCLER_VIEW_CLASS->setAdapter($adapterClass)V
            return-void
        """,
    )
}
