/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.aliexpress.misc.settings.patchesSettingsPatch
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.aliexpressHideNavigationButtonsExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs

private const val NAVIGATION_BUTTONS_CLASS = "Lapp/hxreborn/extension/aliexpress/navigation/NavigationButtons;"
private const val NAVIGATION_BAR_MENU_VIEW =
    "Lcom/aliexpress/global/arch/material/enhanced/navigation/NavigationBarMenuView;"

@Suppress("unused")
val hideNavigationButtonsPatch: Patch = patch(
    name = "Hide navigation buttons",
    description = "Hides the chosen tabs from the bottom bar.",
) {
    compatibleWith(AppCompatibilities.ALIEXPRESS)
    dependsOn(aliexpressHideNavigationButtonsExtensionPatch, patchesSettingsPatch, addResourcesPatch)

    execute {
        markPatchApplied("hideNavigationButtons", hideNavigationButtonsPatch)
        addAppResources("aliexpress")
        mutableClassDefBy(NAVIGATION_BUTTONS_CLASS).replaceResourceIdStubs(
            ResourceType.ID,
            mapOf(
                "categoriesTabId" to "navigation_category",
                "choiceTabId" to "navigation_choice",
                "cartTabId" to "navigation_cart",
                "accountTabId" to "navigation_my_ae",
                "tabOverlayId" to "tab_overlay_container",
            ),
        )
        val getMenu = mutableClassDefBy(NAVIGATION_BAR_MENU_VIEW).methods.single {
            it.name == "getMenu" && it.parameters.isEmpty()
        }
        BuildMenuViewFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, ${descriptor(getMenu)}
                move-result-object v0
                invoke-static { p0, v0 }, $NAVIGATION_BUTTONS_CLASS->hideTabs(Landroid/view/View;Landroid/view/Menu;)V
            """,
        )
    }
}
