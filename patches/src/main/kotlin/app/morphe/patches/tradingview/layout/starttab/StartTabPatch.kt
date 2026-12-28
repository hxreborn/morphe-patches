/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.starttab

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val START_TAB_CLASS = "Lapp/hxreborn/extension/tradingview/navigation/StartTab;"
private const val TAB_PAGER_ID = "main_tv"
private val START_TABS = setOf("WATCHLIST", "CHART", "MARKETS", "COMMUNITY", "MENU")

@Suppress("unused")
val startTabPatch: Patch = patch(
    name = "Start tab",
    description = "Opens the app on the tab you choose in the Patches menu. Watchlist until you change it.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("startTab", startTabPatch)
        val missingTabs = START_TABS - classDefBy(BOTTOM_TABS_CLASS).fields.map { it.name }.toSet()
        if (missingTabs.isNotEmpty()) {
            throw PatchException("$BOTTOM_TABS_CLASS has no ${missingTabs.joinToString()} entry")
        }
        openSelectedTab()
        findCurrentTabByPagerTag()
    }
}

private fun openSelectedTab() {
    val defaultTabIndex = TabNavigatorConstructorFingerprint.instructionMatches.first().index
    TabNavigatorConstructorFingerprint.method.apply {
        val tabRegister = getInstruction<OneRegisterInstruction>(defaultTabIndex + 1).registerA
        addInstructions(
            defaultTabIndex + 2,
            """
                invoke-static { }, $START_TAB_CLASS->selectedName()Ljava/lang/String;
                move-result-object v$tabRegister
                invoke-static { v$tabRegister }, $BOTTOM_TABS_CLASS->valueOf(Ljava/lang/String;)$BOTTOM_TABS_CLASS
                move-result-object v$tabRegister
            """,
        )
    }
}

private fun findCurrentTabByPagerTag() {
    val (fragmentsMatch, fragmentMatch) = CurrentTabFragmentFingerprint.instructionMatches.takeLast(2)
    CurrentTabFragmentFingerprint.method.apply {
        val managerRegister = getInstruction<FiveRegisterInstruction>(fragmentsMatch.index).registerC
        val tabIndexRegister = getInstruction<FiveRegisterInstruction>(fragmentMatch.index).registerD
        removeInstructions(fragmentsMatch.index, fragmentMatch.index - fragmentsMatch.index + 1)
        addInstructions(
            fragmentsMatch.index,
            """
                invoke-static { v$tabIndexRegister }, Ljava/lang/String;->valueOf(I)Ljava/lang/String;
                move-result-object v$tabIndexRegister
                const-string t0, "android:switcher:${resourceId(ResourceType.ID, TAB_PAGER_ID)}:"
                invoke-virtual { t0, v$tabIndexRegister }, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
                move-result-object t0
                invoke-virtual { v$managerRegister, t0 }, Landroidx/fragment/app/FragmentManager;->findFragmentByTag(Ljava/lang/String;)Landroidx/fragment/app/Fragment;
            """,
        )
    }
}
