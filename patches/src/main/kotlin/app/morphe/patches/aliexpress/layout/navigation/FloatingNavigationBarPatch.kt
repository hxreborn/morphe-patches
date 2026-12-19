/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.aliexpress.misc.settings.patchesSettingsPatch
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.aliexpressFloatingNavigationBarExtensionPatch
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_SETTING_CLASS
import app.morphe.patches.shared.misc.glass.fillFloatingBarSettings
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/aliexpress/navigation/FloatingNavigationBar;"
private const val PREVIEW_CLASS = "Lapp/hxreborn/extension/aliexpress/navigation/NavigationBarPreview;"
private const val MENU_CLASS = "Lapp/hxreborn/extension/aliexpress/navigation/NavigationBarMenu;"
private const val SETTINGS_DIALOG_CLASS = "Lapp/hxreborn/extension/aliexpress/settings/PatchesSettingsDialog;"
private const val NAVIGATION_VIEW_CLASS = "Lapp/hxreborn/extension/shared/glass/FloatingNavigationView;"
private const val GLASS_BACKDROP_CLASS = "Lapp/hxreborn/extension/shared/glass/GlassBackdrop;"
private const val UC_WEB_VIEW_CLASS = "Lcom/uc/webview/internal/android/WebViewAndroid;"
private const val MENU_ACTIVITY = "Landroid/app/Activity;"
private const val MENU_SETTINGS = "Lapp/hxreborn/extension/shared/patchesmenu/SettingsMenu;"
private const val MENU_STYLE = "Lapp/hxreborn/extension/shared/patchesmenu/SettingsStyle;"
private const val MENU_ROWS = "Lapp/hxreborn/extension/shared/patchesmenu/SettingsRows;"
private const val RECYCLER_VIEW = "Landroidx/recyclerview/widget/RecyclerView;"
private const val NESTED_SCROLL_VIEW = "Landroidx/core/widget/NestedScrollView;"
private const val NAVIGATION_INSET = "$EXTENSION_CLASS->navigationInset(Landroid/app/Activity;I)I"
private const val BADGE_ID = "hx_aliexpress_tab_badge"
private const val CHOICE_ICON = "hx_aliexpress_ic_choice"
private const val ICON_VIEW_ID = "game_navigation_bar_item_icon_view"
private const val LABELS_GROUP_ID = "game_navigation_bar_item_labels_group"
private val SETTING_STUBS = mapOf(
    "blurStrengthDp" to "$EXTENSION_CLASS->blurStrengthDp(Landroid/content/Context;)I",
    "tintAlpha" to "$EXTENSION_CLASS->tintAlpha(Landroid/content/Context;)I",
    "labelsMode" to "$EXTENSION_CLASS->labelsMode(Landroid/content/Context;)I",
)

@Suppress("unused")
val floatingNavigationBarPatch: Patch = patch(
    name = "Floating navigation bar",
    description = "Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. " +
        "Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. " +
        "Starts after you turn it on in the Patches menu.",
) {
    compatibleWith(AppCompatibilities.ALIEXPRESS)
    dependsOn(aliexpressFloatingNavigationBarExtensionPatch, patchesSettingsPatch, addResourcesPatch)

    execute {
        markPatchApplied("floatingNavigationBar", floatingNavigationBarPatch)
        addAppResources("aliexpress")
        mutableClassDefBy(FLOATING_BAR_SETTING_CLASS).fillFloatingBarSettings(
            "$EXTENSION_CLASS->preferences(Landroid/content/Context;)Landroid/content/SharedPreferences;",
            "floating_navigation_bar_",
            "hx_aliexpress_ic_",
            "$EXTENSION_CLASS->isEnabled()Z",
            offersStyle = true,
        )
        mutableClassDefBy(SETTINGS_DIALOG_CLASS).replaceStub(
            "openNavigationBar",
            4,
            """
                invoke-static { p0, p1, p2, p3 }, $MENU_CLASS->open($MENU_ACTIVITY$MENU_SETTINGS$MENU_STYLE$MENU_ROWS)V
                return-void
            """,
        )

        val definedIds = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
            publicIds.createPublicId("id", BADGE_ID)
            publicIds.createPublicId("drawable", CHOICE_ICON)
            publicIds.getDefinedIds()
        }
        val badgeId = definedIds.getValue("id" to BADGE_ID)
        val choiceIconId = definedIds.getValue("drawable" to CHOICE_ICON)
        val contentId = definedIds.getValue("id" to "fragment_container")

        mutableClassDefBy(EXTENSION_CLASS).apply {
            replaceResourceIdStubs(
                ResourceType.ID,
                mapOf(
                    "navigationId" to "navigation",
                    "choiceTabId" to "navigation_choice",
                    "tabOverlayId" to "tab_overlay_container",
                    "iconContainerId" to "game_navigation_bar_item_icon_container",
                    "labelsGroupId" to LABELS_GROUP_ID,
                ),
            )
            replaceStub("contentId", 1, returnConstant(contentId))
            replaceStub("badgeId", 1, returnConstant(badgeId))
            replaceStub("choiceIconId", 1, returnConstant(choiceIconId))
            replaceStub(
                "isHostList",
                2,
                """
                    instance-of v0, p0, $RECYCLER_VIEW
                    if-nez v0, :list
                    instance-of v0, p0, $NESTED_SCROLL_VIEW
                    :list
                    return v0
                """,
            )
            replaceStub(
                "menu",
                2,
                """
                    instance-of v0, p0, $NAVIGATION_BAR_VIEW
                    if-eqz v0, :missing
                    check-cast p0, $NAVIGATION_BAR_VIEW
                    invoke-virtual { p0 }, $NAVIGATION_BAR_VIEW->getMenu()Landroid/view/Menu;
                    move-result-object v0
                    return-object v0
                    :missing
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
        }
        mutableClassDefBy(PREVIEW_CLASS).apply {
            replaceResourceIdStubs(
                ResourceType.ID,
                mapOf(
                    "iconId" to ICON_VIEW_ID,
                    "labelId" to LABELS_GROUP_ID,
                    "titleId" to "game_navigation_bar_item_small_label_view",
                ),
            )
            replaceResourceIdStubs(ResourceType.DIMEN, mapOf("barHeightId" to "main_bottom_navigation_height"))
        }
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        mutableClassDefBy(GLASS_BACKDROP_CLASS).apply {
            replaceStub("skipsBlurOverHostViews", 1, returnTrue)
            replaceStub(
                "blocksBlur",
                2,
                """
                    instance-of v0, p0, $UC_WEB_VIEW_CLASS
                    return v0
                """,
            )
        }
        mutableClassDefBy(NAVIGATION_VIEW_CLASS).apply {
            replaceResourceIdStubs(
                ResourceType.ID,
                mapOf("iconId" to ICON_VIEW_ID, "labelId" to LABELS_GROUP_ID),
            )
            replaceStub("sourceId", 1, returnConstant(contentId))
            replaceStub("badgeId", 1, returnConstant(badgeId))
            replaceStub("measuresTabsWithoutBadge", 1, returnTrue)
            replaceStub("tintsTabsWithColorMatrix", 1, returnTrue)
            replaceStub(
                "isEnabled",
                2,
                """
                    invoke-static { }, $EXTENSION_CLASS->isEnabled()Z
                    move-result v0
                    return v0
                """,
            )
            SETTING_STUBS.forEach { (stub, setting) ->
                replaceStub(
                    stub,
                    2,
                    """
                        invoke-static { p0 }, $setting
                        move-result v0
                        return v0
                    """,
                )
            }
        }

        MainLayoutFingerprint.match().let { match ->
            val addView = match.instructionMatches.last().index
            val call = match.method.getInstruction<FiveRegisterInstruction>(addView)
            match.method.replaceInstruction(
                addView,
                "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                    "$EXTENSION_CLASS->addNavigation(Landroid/view/ViewGroup;Landroid/view/View;)V",
            )
        }
        listOf(NavigationInsetsFingerprint, SelectTabFingerprint).forEach { fingerprint ->
            val match = fingerprint.match()
            val storeMargin = match.instructionMatches.last().index
            val margin = match.method.getInstruction<TwoRegisterInstruction>(storeMargin).registerA
            match.method.addInstructionsAtControlFlowLabel(
                storeMargin,
                """
                    invoke-static { v$margin }, $EXTENSION_CLASS->contentBottomMargin(I)I
                    move-result v$margin
                """,
            )
        }
        NavigationInsetsFingerprint.match().let { match ->
            val storeInset = match.instructionMatches[1].index
            val inset = match.method.getInstruction<TwoRegisterInstruction>(storeInset)
            match.method.addInstructions(
                storeInset + 1,
                """
                    invoke-static { v${inset.registerB}, v${inset.registerA} }, $NAVIGATION_INSET
                    move-result v${inset.registerA}
                """,
            )
        }
        LabelVisibilityModeFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $EXTENSION_CLASS->labelVisibilityMode(Landroid/view/View;I)I
                move-result p1
            """,
        )
    }
}

private fun returnConstant(value: Int) = """
    const v0, $value
    return v0
"""
