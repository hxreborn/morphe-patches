/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.devcheck.layout.menu

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.shared.compat.AppCompatibilities

private val HIDDEN_MENU_ITEMS = listOf("action_manage_subscriptions", "action_share", "action_about")

@Suppress("unused")
val hideMenuItemsPatch = patch(
    name = "Hide menu items",
    description = "Hides Manage subscription, Share and About from the main menu.",
) {
    compatibleWith(AppCompatibilities.DEVCHECK)

    execute {
        PrepareMainOptionsMenuFingerprint.method.addInstructions(
            0,
            HIDDEN_MENU_ITEMS.joinToString("\n") { name ->
                """
                    const t0, ${resourceId(ResourceType.ID, name)}
                    invoke-interface {p1, t0}, Landroid/view/Menu;->removeItem(I)V
                """
            },
        )
    }
}
