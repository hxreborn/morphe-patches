/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.watchlist

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.tradingviewHideWatchlistBarExtensionPatch
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/tradingview/watchlist/WatchlistBar;"

@Suppress("unused")
val hideWatchlistBarPatch: Patch = patch(
    name = "Hide watchlist bar",
    description = "Hides Add list on free and signed-out accounts, and the watchlist bar when only one " +
        "watchlist exists. Paid plans keep the bar. Starts after you turn it on in the Patches menu.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch, tradingviewHideWatchlistBarExtensionPatch)

    execute {
        markPatchApplied("hideWatchlistBar", hideWatchlistBarPatch)

        PlanRestrictionsFingerprint.match().let { match ->
            val (proUserRead) = match.instructionMatches
            match.method.apply {
                val proUserRegister = getInstruction<TwoRegisterInstruction>(proUserRead.index).registerA
                addInstructions(
                    proUserRead.index + 1,
                    "invoke-static { v$proUserRegister }, $EXTENSION_CLASS->setPaidPlan(Z)V",
                )
            }
        }

        WatchlistChipsFingerprint.match().let { match ->
            val (addListChipRead, addListChipAdd) = match.instructionMatches
            match.method.apply {
                addInstructions(
                    addListChipRead.index,
                    """
                        invoke-static { }, $EXTENSION_CLASS->showsAddListChip()Z
                        move-result t0
                        if-eqz t0, :skip
                    """,
                    ExternalLabel("skip", getInstruction(addListChipAdd.index + 1)),
                )
            }
        }

        ChipsEditableModeFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $EXTENSION_CLASS->setEditing(Z)V
                invoke-static { }, $EXTENSION_CLASS->isBarHidden()Z
                move-result p1
            """,
        )

        WatchlistCatalogCollectorFingerprint.match().let { match ->
            val (_, chipsResult, fragmentRead) = match.instructionMatches
            match.method.apply {
                val chipsRegister = getInstruction<OneRegisterInstruction>(chipsResult.index).registerA
                val fragmentRegister = getInstruction<TwoRegisterInstruction>(fragmentRead.index).registerA
                addInstructions(
                    fragmentRead.index + 1,
                    """
                        invoke-static { v$chipsRegister }, $EXTENSION_CLASS->setChips(Ljava/util/List;)V
                        invoke-static { }, $EXTENSION_CLASS->isEditing()Z
                        move-result t0
                        invoke-static { v$fragmentRegister, t0 }, ${ChipsEditableModeAccessorFingerprint.method}
                    """,
                )
            }
        }
    }
}
