/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.candycrushsaga.misc.events

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.candycrushsaga.shared.candyCrushModifiersPatch
import app.morphe.patches.candycrushsaga.shared.serverresponse.SERVER_RESPONSES
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64StandardInstall
import app.morphe.patches.shared.misc.smali.replaceStub

private const val MODIFIERS = "Lapp/hxreborn/extension/candycrushsaga/modifiers/GameModifiers;"

@Suppress("unused")
val toggleEventsPatch = patch(
    name = "Toggle events",
    description = "Adds an Events switch to Settings > Features. " +
        "Turning it on brings races, quests and leagues back on the next game start.",
) {
    compatibleWith(AppCompatibilities.CANDY_CRUSH_SAGA)
    availability(requireArm64StandardInstall)
    dependsOn(disableEventsPatch, candyCrushModifiersPatch)

    execute {
        mutableClassDefBy(MODIFIERS).replaceStub("eventsSwitchEnabled", 1, """
            const/4 v0, 0x1
            return v0
        """)
        mutableClassDefBy(SERVER_RESPONSES).replaceStub("eventsShown", 1, """
            invoke-static {}, $MODIFIERS->eventsShown()Z
            move-result v0
            return v0
        """)
    }
}
