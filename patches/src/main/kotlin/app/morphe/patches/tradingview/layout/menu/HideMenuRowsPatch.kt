/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tradingview.layout.menu

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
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
        MenuRowMapperFingerprint.method.apply {
            val register = getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
            addInstructionsWithLabels(
                0,
                """
                    instance-of v$register, p1, $REFER_FRIEND_ITEM
                    if-eqz v$register, :rate_us
                    ${isSwitchOn(register, HIDE_REFER_FRIEND_KEY)}
                    if-nez v$register, :hidden
                    :rate_us
                    instance-of v$register, p1, $RATE_US_ITEM
                    if-eqz v$register, :shown
                    ${isSwitchOn(register, HIDE_RATE_US_KEY)}
                    if-eqz v$register, :shown
                    :hidden
                    const/4 v$register, 0x0
                    return-object v$register
                """,
                ExternalLabel("shown", getInstruction(0)),
            )
        }
        ProfileMenuCardFingerprint.method.apply {
            val register = getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
            addInstructionsWithLabels(
                0,
                """
                    invoke-interface { p1 }, Ljava/util/List;->isEmpty()Z
                    move-result v$register
                    if-eqz v$register, :card
                    return-void
                """,
                ExternalLabel("card", getInstruction(0)),
            )
        }
    }
}
