/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tradingview.layout.community

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode

private const val BOTTOM_TABS_CLASS = "Lcom/tradingview/tradingviewapp/core/base/model/BottomTabs;"
private const val COMMUNITY_TAB = "COMMUNITY"
private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/tradingview/community/CommunityTab;"

@Suppress("unused")
val hideCommunityTabPatch: Patch = patch(
    name = "Hide Community tab",
    description = "Hides the Community tab from the bottom bar.",
    default = false,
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
            val register = getFreeRegisterProvider(returnIndex, 1).getFreeRegister4Bit()
            addInstructions(
                returnIndex,
                """
                    sget-object v$register, $BOTTOM_TABS_CLASS->$COMMUNITY_TAB:$BOTTOM_TABS_CLASS
                    invoke-virtual { v$register }, $BOTTOM_TABS_CLASS->getIndex()I
                    move-result v$register
                    invoke-direct { p0, v$register }, $tabView
                    move-result-object v$register
                    invoke-static { v$register }, $EXTENSION_CLASS->hide(Landroid/view/View;)V
                """,
            )
        }
    }
}
