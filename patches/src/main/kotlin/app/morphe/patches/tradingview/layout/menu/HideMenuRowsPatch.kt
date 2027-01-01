/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.menu

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.misc.settings.isSwitchOn
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch

private const val HIDE_REFER_FRIEND_KEY = "hide_refer_friend"
private const val HIDE_RATE_US_KEY = "hide_rate_us"

@Suppress("unused")
val hideMenuRowsPatch: Patch = patch(
    name = "Hide referral and rating rows",
    description = "Hides Refer a friend and Rate us in the Menu tab.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("hideMenuRows", hideMenuRowsPatch)
        val mainRows = MenuMainRowsFingerprint.matchOrNull()
        if (mainRows != null) {
            mainRows.skipHiddenRows()
        } else {
            hideMappedRows()
        }
    }
}

private fun Match.skipHiddenRows() {
    val (referRead, referAdd, rateRead, rateAdd) = instructionMatches
    method.skipRowWhenSwitchOn(HIDE_RATE_US_KEY, rateRead.index, rateAdd.index)
    method.skipRowWhenSwitchOn(HIDE_REFER_FRIEND_KEY, referRead.index, referAdd.index)
}

private fun MutableMethod.skipRowWhenSwitchOn(settingKey: String, firstIndex: Int, addIndex: Int) =
    addInstructions(
        firstIndex,
        """
            ${isSwitchOn("t0", settingKey)}
            if-nez t0, :next_row
        """,
        ExternalLabel("next_row", getInstruction(addIndex + 1)),
    )

private fun hideMappedRows() {
    MenuRowMapperFingerprint.method.apply {
        addInstructions(
            0,
            """
                instance-of t0, p1, $REFER_FRIEND_ITEM
                if-eqz t0, :rate_us
                ${isSwitchOn("t0", HIDE_REFER_FRIEND_KEY)}
                if-nez t0, :hidden
                :rate_us
                instance-of t0, p1, $RATE_US_ITEM
                if-eqz t0, :shown
                ${isSwitchOn("t0", HIDE_RATE_US_KEY)}
                if-eqz t0, :shown
                :hidden
                const/4 t0, 0x0
                return-object t0
            """,
            ExternalLabel("shown", getInstruction(0)),
        )
    }
    ProfileMenuCardFingerprint.method.apply {
        addInstructions(
            0,
            """
                invoke-interface { p1 }, Ljava/util/List;->isEmpty()Z
                move-result t0
                if-eqz t0, :card
                return-void
            """,
            ExternalLabel("card", getInstruction(0)),
        )
    }
}
