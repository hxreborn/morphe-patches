/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.community

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.layout.navigationbar.hasFloatingTabBar
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val BOTTOM_TABS_CLASS = "Lcom/tradingview/tradingviewapp/core/base/model/BottomTabs;"
private const val COMMUNITY_TAB = "COMMUNITY"
private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/tradingview/community/CommunityTab;"

@Suppress("unused")
val hideCommunityTabPatch: Patch = patch(
    name = "Hide Community tab",
    description = "Hides the Community tab from the bottom bar. Starts after you turn it on in the Patches menu.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("hideCommunityTab", hideCommunityTabPatch)
        if (classDefBy(BOTTOM_TABS_CLASS).fields.none { it.name == COMMUNITY_TAB }) {
            throw PatchException("$BOTTOM_TABS_CLASS has no $COMMUNITY_TAB entry")
        }
        val tabView = BottomTabViewTabFingerprint.method
        BottomTabViewInitViewsFingerprint.method.apply {
            val returnIndex = indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID)
            addInstructions(
                returnIndex,
                """
                    sget-object t0, $BOTTOM_TABS_CLASS->$COMMUNITY_TAB:$BOTTOM_TABS_CLASS
                    invoke-virtual { t0 }, $BOTTOM_TABS_CLASS->getIndex()I
                    move-result t0
                    invoke-direct { p0, t0 }, $tabView
                    move-result-object t0
                    invoke-static { t0 }, $EXTENSION_CLASS->hide(Landroid/view/View;)V
                """,
            )
        }
        if (!hasFloatingTabBar()) return@execute

        FloatingTabBarItemsFingerprint.method.apply {
            val returnIndex = indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_OBJECT)
            val items = getInstruction<OneRegisterInstruction>(returnIndex).registerA
            addInstructions(
                returnIndex,
                """
                    sget-object t0, $BOTTOM_TABS_CLASS->$COMMUNITY_TAB:$BOTTOM_TABS_CLASS
                    invoke-static { v$items, t0 }, $EXTENSION_CLASS->withoutHidden(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;
                    move-result-object v$items
                """,
            )
        }
    }
}
