/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.badge

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.misc.settings.isSwitchOn
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch

private const val PRO_BADGE = "$BADGE_MODEL_PACKAGE/UserBadgeType\$ProUser;"
private const val PRO_BADGE_PLAN = "$BADGE_MODEL_PACKAGE/ProBadgePlan;"
private const val SHOW_ULTIMATE_BADGE_KEY = "show_ultimate_badge"

@Suppress("unused")
val showUltimateBadgePatch: Patch = patch(
    name = "Show Ultimate badge",
    description = "Shows the Ultimate badge next to your username in the Menu tab and on your profile. Only you see it, " +
        "and it unlocks nothing. Starts after you turn it on in the Patches menu.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("showUltimateBadge", showUltimateBadgePatch)
        OwnBadgeFingerprint.method.apply {
            addInstructions(
                0,
                """
                    ${isSwitchOn("t0", SHOW_ULTIMATE_BADGE_KEY)}
                    if-eqz t0, :accountBadge
                    new-instance t0, $PRO_BADGE
                    sget-object t1, $PRO_BADGE_PLAN->ULTIMATE:$PRO_BADGE_PLAN
                    const/4 t2, 0x0
                    invoke-direct { t0, t1, t2 }, $PRO_BADGE-><init>(${PRO_BADGE_PLAN}Z)V
                    return-object t0
                """,
                ExternalLabel("accountBadge", getInstruction(0)),
            )
        }
    }
}
