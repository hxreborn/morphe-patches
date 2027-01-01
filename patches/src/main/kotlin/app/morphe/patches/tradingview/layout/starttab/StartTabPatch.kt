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
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.layout.navigationbar.hasFloatingTabBar
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val START_TAB_CLASS = "Lapp/hxreborn/extension/tradingview/navigation/StartTab;"
private const val TAB_PAGER_ID = "main_tv"
private const val FRAGMENT_MANAGER = "Landroidx/fragment/app/FragmentManager;"
private const val FIND_FRAGMENT_BY_TAG = "$FRAGMENT_MANAGER->" +
    "findFragmentByTag(Ljava/lang/String;)Landroidx/fragment/app/Fragment;"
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
        if (hasFloatingTabBar()) openSelectedTabUnderChartOverlay()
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

private fun openSelectedTabUnderChartOverlay() {
    ChartOverlayStateFingerprint.method.apply {
        addInstructions(
            indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID),
            """
                invoke-static { }, $START_TAB_CLASS->selectedName()Ljava/lang/String;
                move-result-object v0
                invoke-static { v0 }, $BOTTOM_TABS_CLASS->valueOf(Ljava/lang/String;)$BOTTOM_TABS_CLASS
                move-result-object v0
                sget-object v1, $BOTTOM_TABS_CLASS->CHART:$BOTTOM_TABS_CLASS
                if-eq v0, v1, :chart
                invoke-virtual { p0, v0 }, $CHART_OVERLAY_STATE->setPageTab($BOTTOM_TABS_CLASS)V
                return-void
                :chart
                const/4 v1, 0x0
                new-instance v0, $CHART_OVERLAY_SAVED_STATE
                invoke-direct { v0, v1, v1, v1 }, $CHART_OVERLAY_SAVED_STATE-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
                invoke-virtual { p0, v0 }, $CHART_OVERLAY_STATE->restoreShown($CHART_OVERLAY_SAVED_STATE)V
            """,
        )
    }
}

private fun findCurrentTabByPagerTag() {
    val findByTag = if (classDefByOrNull(FRAGMENT_MANAGER) != null) {
        FIND_FRAGMENT_BY_TAG
    } else {
        (PagerFragmentFingerprint.instructionMatches.last().instruction as ReferenceInstruction).reference.toString()
    }
    val (managerResult, fragmentMatch) = CurrentTabFragmentFingerprint.instructionMatches.takeLast(2)
    CurrentTabFragmentFingerprint.method.apply {
        val managerRegister = getInstruction<OneRegisterInstruction>(managerResult.index).registerA
        val tabIndexRegister = getInstruction<FiveRegisterInstruction>(fragmentMatch.index).registerD
        val lookupIndex = managerResult.index + 1
        removeInstructions(lookupIndex, fragmentMatch.index - managerResult.index)
        addInstructions(
            lookupIndex,
            """
                invoke-static { v$tabIndexRegister }, Ljava/lang/String;->valueOf(I)Ljava/lang/String;
                move-result-object v$tabIndexRegister
                const-string t0, "android:switcher:${resourceId(ResourceType.ID, TAB_PAGER_ID)}:"
                invoke-virtual { t0, v$tabIndexRegister }, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
                move-result-object t0
                invoke-virtual { v$managerRegister, t0 }, $findByTag
            """,
        )
    }
}
