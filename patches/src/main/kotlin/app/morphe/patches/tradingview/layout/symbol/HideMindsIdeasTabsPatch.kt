/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.symbol

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val KEEP_TABS = "Lapp/hxreborn/extension/tradingview/symbol/SymbolTabs;->keepOverviewAndNews(Ljava/util/List;)Ljava/util/List;"
private val SHOWN_TABS = listOf("OVERVIEW", "NEWS")

private fun keepTabs(register: Int) =
    """
        invoke-static { v$register }, $KEEP_TABS
        move-result-object v$register
    """

@Suppress("unused")
val hideMindsIdeasTabsPatch: Patch = patch(
    name = "Hide Minds and Ideas tabs",
    description = "Hides the Minds and Ideas tabs on symbol pages. Starts after you turn it on in the Patches menu.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("hideMindsIdeasTabs", hideMindsIdeasTabsPatch)
        val socialTabs = classDefBy(SOCIAL_TAB).methods.single { it.name == "<clinit>" }.implementation
            ?.instructions?.filter { it.opcode == Opcode.CONST_STRING }
            ?.map { ((it as ReferenceInstruction).reference as StringReference).string }
            .orEmpty()
        if (socialTabs.take(SHOWN_TABS.size) != SHOWN_TABS) {
            throw PatchException("$SOCIAL_TAB no longer starts with $SHOWN_TABS: $socialTabs")
        }

        SymbolPagesFingerprint.method.apply {
            val returnIndex = indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_OBJECT)
            addInstructions(returnIndex, keepTabs(getInstruction<OneRegisterInstruction>(returnIndex).registerA))
        }

        SymbolTabChipsFingerprint.method.apply {
            val setTabsIndex = indexOfFirstInstructionOrThrow {
                ((this as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setTabs\$default"
            }
            val listRegister = getInstruction<RegisterRangeInstruction>(setTabsIndex).startRegister + 1
            addInstructions(setTabsIndex, keepTabs(listRegister))
        }
    }
}
