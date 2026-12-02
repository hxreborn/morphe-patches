/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.showly.layout.navigationbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.sharedGlassNavigationExtensionPatch
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_SETTING_CLASS
import app.morphe.patches.shared.misc.glass.fillFloatingBarSettings
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.shared.misc.smali.toJavaClassName
import app.morphe.patches.showly.misc.settings.markPatchApplied
import app.morphe.patches.showly.misc.settings.patchesSettingsPatch
import app.morphe.util.findElementByAttributeValueOrThrow
import app.morphe.util.indexOfFirstLiteralInstructionOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val APP_NAMESPACE = "http://schemas.android.com/apk/res-auto"
private const val NAVIGATION_VIEW_CLASS = "Lapp/hxreborn/extension/shared/glass/FloatingNavigationView;"
private val NAVIGATION_VIEW_TAG = NAVIGATION_VIEW_CLASS.toJavaClassName()
private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/showly/navigation/FloatingNavigationBar;"
private const val SEARCH_BAR_CLASS = "Lapp/hxreborn/extension/showly/navigation/GlassSearchBar;"
private const val GLASS_MENU_LAYOUT = "hx_showly_view_bottom_menu_glass"
private const val UNLABELED_GLASS_MENU_LAYOUT = "hx_showly_view_bottom_menu_glass_unlabeled"
private const val GLASS_MENU_TINT = "hx_showly_selector_bottom_menu_glass"
private val SETTING_STUBS = mapOf(
    "blurStrengthDp" to "$EXTENSION_CLASS->blurStrengthDp(Landroid/content/Context;)I",
    "tintAlpha" to "$EXTENSION_CLASS->tintAlpha(Landroid/content/Context;)I",
    "labelsMode" to "$EXTENSION_CLASS->labelsMode(Landroid/content/Context;)I",
)

@Suppress("unused")
val floatingNavigationBarPatch: Patch = patch(
    name = "Floating navigation bar",
    description = "Shows the bottom tabs in a floating glass bar over the page, with an option for a glass search bar. " +
        "Uses translucency on Android 13 and earlier.",
) {
    compatibleWith(AppCompatibilities.SHOWLY)
    dependsOn(sharedGlassNavigationExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("floatingNavigationBar", floatingNavigationBarPatch)
        mutableClassDefBy(FLOATING_BAR_SETTING_CLASS).fillFloatingBarSettings(
            "$EXTENSION_CLASS->preferences(Landroid/content/Context;)Landroid/content/SharedPreferences;",
            "glass_navigation_bar_",
            "hx_showly_ic_",
        )
        mutableClassDefBy(NAVIGATION_VIEW_CLASS).apply {
            replaceResourceIdStubs(
                ResourceType.ID,
                mapOf(
                    "sourceId" to "navigationHost",
                    "iconId" to "navigation_bar_item_icon_view",
                    "labelId" to "navigation_bar_item_labels_group",
                ),
            )
            replaceStub(
                "isEnabled",
                2,
                """
                    invoke-static { p0 }, $EXTENSION_CLASS->isEnabled(Landroid/content/Context;)Z
                    move-result v0
                    return v0
                """,
            )
            replaceStub(
                "dragsIndicator",
                1,
                """
                    const/4 v0, 0x0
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
        resourceFile("res/drawable/selector_bottom_menu.xml")
            .copyTo(resourceFile("res/drawable/$GLASS_MENU_TINT.xml", false), overwrite = true)
        resourceFile("res/layout/$BOTTOM_MENU_LAYOUT.xml")
            .copyTo(resourceFile("res/layout/$GLASS_MENU_LAYOUT.xml", false), overwrite = true)
        document("res/drawable/$GLASS_MENU_TINT.xml").use { document ->
            document.getElementsByTagName("item")
                .findElementByAttributeValueOrThrow("android:state_checked", "false")
                .setAttribute("android:color", "?colorBottomMenuItemChecked")
        }
        document("res/layout/$GLASS_MENU_LAYOUT.xml").use { document ->
            val navigation = document.getElementsByTagName("*")
                .findElementByAttributeValueOrThrow("android:id", "@id/bottomNavigationView")
            navigation.setAttributeNS(APP_NAMESPACE, "app:itemActiveIndicatorStyle", "@null")
            listOf("app:itemIconTint", "app:itemTextColor").forEach { attribute ->
                navigation.setAttributeNS(APP_NAMESPACE, attribute, "@drawable/$GLASS_MENU_TINT")
            }
        }
        resourceFile("res/layout/$GLASS_MENU_LAYOUT.xml")
            .copyTo(resourceFile("res/layout/$UNLABELED_GLASS_MENU_LAYOUT.xml", false), overwrite = true)
        document("res/layout/$UNLABELED_GLASS_MENU_LAYOUT.xml").use { document ->
            document.getElementsByTagName("*")
                .findElementByAttributeValueOrThrow("android:id", "@id/bottomNavigationView")
                .setAttributeNS(APP_NAMESPACE, "app:labelVisibilityMode", "unlabeled")
        }
        val layoutStubs = mapOf(
            "glassMenuLayoutId" to GLASS_MENU_LAYOUT,
            "unlabeledGlassMenuLayoutId" to UNLABELED_GLASS_MENU_LAYOUT,
        )
        val ids = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
            layoutStubs.values.forEach { layout -> publicIds.createPublicId("layout", layout) }
            publicIds.getDefinedIds()
        }
        mutableClassDefBy(EXTENSION_CLASS).apply {
            layoutStubs.forEach { (stub, layout) ->
                val layoutId = ids.getValue("layout" to layout)
                replaceStub(
                    stub,
                    1,
                    """
                        const v0, $layoutId
                        return v0
                    """,
                )
            }
        }
        BottomMenuViewConstructorFingerprint.method.apply {
            val layoutIndex = indexOfFirstLiteralInstructionOrThrow(resourceId(ResourceType.LAYOUT, BOTTOM_MENU_LAYOUT))
            val layout = getInstruction<OneRegisterInstruction>(layoutIndex).registerA
            addInstructions(
                layoutIndex + 1,
                """
                    invoke-static { p0, v$layout }, $EXTENSION_CLASS->bottomMenuLayout(Landroid/view/View;I)I
                    move-result v$layout
                """,
            )
        }
        SearchViewConstructorFingerprint.match().apply {
            val inflate = instructionMatches.last()
            val card = method.getInstruction<OneRegisterInstruction>(inflate.index + 1).registerA
            method.addInstructions(
                inflate.index + 2,
                "invoke-static { p0, v$card }, $SEARCH_BAR_CLASS->apply(Landroid/view/View;Landroid/view/View;)V",
            )
        }
        document("res/layout/activity_main.xml").use { document ->
            val menu = document.getElementsByTagName("*")
                .findElementByAttributeValueOrThrow("android:id", "@id/bottomMenuView")
            val parent = menu.parentNode
            val wrapper = document.createElement(NAVIGATION_VIEW_TAG)
            wrapper.setAttribute("android:layout_width", menu.getAttribute("android:layout_width"))
            wrapper.setAttribute("android:layout_height", "wrap_content")
            parent.replaceChild(wrapper, menu)
            wrapper.appendChild(menu)
        }
    }
}
