/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.navigation

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.viberFloatingNavigationBarExtensionPatch
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_SETTING_CLASS
import app.morphe.patches.shared.misc.glass.fillFloatingBarSettings
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.shared.misc.smali.toJavaClassName
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.util.findElementByAttributeValueOrThrow
import app.morphe.util.childElementsSequence
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Attr
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val APP_NAMESPACE = "http://schemas.android.com/apk/res-auto"
private const val NAVIGATION_VIEW_CLASS = "Lapp/hxreborn/extension/shared/glass/FloatingNavigationView;"
private val NAVIGATION_VIEW_TAG = NAVIGATION_VIEW_CLASS.toJavaClassName()
private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/viber/navigation/FloatingNavigationBar;"
private const val PREVIEW_CLASS = "Lapp/hxreborn/extension/viber/navigation/NavigationBarPreview;"
private const val MENU_CLASS = "Lapp/hxreborn/extension/viber/navigation/NavigationBarMenu;"
private const val SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/viber/settings/PatchesSettingsActivity;"
private const val MENU_BASE = "Lapp/hxreborn/extension/shared/patchesmenu/PatchesSettingsActivityBase;"
private const val MENU_STYLE = "Lapp/hxreborn/extension/shared/patchesmenu/SettingsStyle;"
private const val MENU_ROWS = "Lapp/hxreborn/extension/shared/patchesmenu/SettingsRows;"
private const val HOME_LAYOUT = "activity_home"
private const val GLASS_HOME_LAYOUT = "hx_viber_activity_home_glass"
private const val ITEM_LAYOUT = "view_bottom_navigation_item"
private const val GLASS_ITEM_LAYOUT = "hx_viber_view_bottom_navigation_item_glass"
private const val CONTENT_ID = "hx_viber_home_content"
private const val BAR_ID = "@id/bottom_nav_bar"
private const val SIDE_MARGIN = "24.0dp"
private const val BOTTOM_GAP = "8.0dp"
private const val ABOVE_BAR = "layout_constraintBottom_toTopOf"
private val BAR_CONSTRAINTS = listOf(
    "layout_constraintBottom_toBottomOf",
    "layout_constraintEnd_toEndOf",
    "layout_constraintStart_toStartOf",
)
private val SETTING_STUBS = mapOf(
    "blurStrengthDp" to "$EXTENSION_CLASS->blurStrengthDp(Landroid/content/Context;)I",
    "tintAlpha" to "$EXTENSION_CLASS->tintAlpha(Landroid/content/Context;)I",
    "labelsMode" to "$EXTENSION_CLASS->labelsMode(Landroid/content/Context;)I",
)

@Suppress("unused")
val floatingNavigationBarPatch: Patch = patch(
    name = "Floating navigation bar",
    description = "Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later.",
    default = false,
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(viberFloatingNavigationBarExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("floatingNavigationBar", floatingNavigationBarPatch)
        mutableClassDefBy(FLOATING_BAR_SETTING_CLASS).fillFloatingBarSettings(
            "$EXTENSION_CLASS->preferences(Landroid/content/Context;)Landroid/content/SharedPreferences;",
            "floating_navigation_bar_",
            "hx_viber_ic_",
            "$EXTENSION_CLASS->isEnabled()Z",
            offersStyle = true,
        )

        mutableClassDefBy(SETTINGS_ACTIVITY_CLASS).replaceStub(
            "openNavigationBar",
            3,
            """
                invoke-static { p0, p1, p2 }, $MENU_CLASS->open($MENU_BASE$MENU_STYLE$MENU_ROWS)V
                return-void
            """,
        )

        listOf("layout", "layout-land").forEach { folder ->
            resourceFile("res/$folder/$HOME_LAYOUT.xml")
                .copyTo(resourceFile("res/$folder/$GLASS_HOME_LAYOUT.xml", false), overwrite = true)
            document("res/$folder/$GLASS_HOME_LAYOUT.xml").use(::floatBarOverContent)
        }
        resourceFile("res/layout/$ITEM_LAYOUT.xml")
            .copyTo(resourceFile("res/layout/$GLASS_ITEM_LAYOUT.xml", false), overwrite = true)
        document("res/layout/$GLASS_ITEM_LAYOUT.xml").use { document ->
            document.getElementsByTagName("*")
                .findElementByAttributeValueOrThrow("android:id", "@id/bottomBarItemIcon").apply {
                    setAttributeNS(APP_NAMESPACE, "app:layout_constraintBottom_toTopOf", "@id/bottomBarItemTitle")
                    setAttributeNS(
                        APP_NAMESPACE,
                        "app:layout_goneMarginBottom",
                        "@dimen/bottom_navigation_margin_top_inactive",
                    )
                }
        }
        val ids = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
            listOf(GLASS_HOME_LAYOUT, GLASS_ITEM_LAYOUT).forEach { publicIds.createPublicId("layout", it) }
            publicIds.createPublicId("id", CONTENT_ID)
            publicIds.getDefinedIds()
        }

        mutableClassDefBy(EXTENSION_CLASS).apply {
            mapOf("glassHomeLayoutId" to GLASS_HOME_LAYOUT, "glassItemLayoutId" to GLASS_ITEM_LAYOUT)
                .forEach { (stub, layout) ->
                    replaceStub(
                        stub,
                        1,
                        """
                            const v0, ${ids.getValue("layout" to layout)}
                            return v0
                        """,
                    )
                }
            replaceResourceIdStubs(
                ResourceType.ID,
                mapOf(
                    "fabContainerId" to "fab_container",
                    "aiChatTabId" to "bottom_nav_tab_ai_chat",
                    "gptChatTabId" to "bottom_nav_tab_gpt_chat",
                ),
            )
        }
        mutableClassDefBy(PREVIEW_CLASS).apply {
            replaceResourceIdStubs(
                ResourceType.ID,
                mapOf("iconId" to "bottomBarItemIcon", "titleId" to "bottomBarItemTitle"),
            )
            replaceResourceIdStubs(ResourceType.DIMEN, mapOf("barHeightId" to "bottom_navigation_height"))
            replaceResourceIdStubs(ResourceType.ATTR, mapOf("barBackgroundAttribute" to "bottomNavigationBackground"))
        }
        mutableClassDefBy(NAVIGATION_VIEW_CLASS).apply {
            replaceStub(
                "sourceId",
                1,
                """
                    const v0, ${ids.getValue("id" to CONTENT_ID)}
                    return v0
                """,
            )
            replaceResourceIdStubs(
                ResourceType.ID,
                mapOf("iconId" to "bottomBarItemIcon", "labelId" to "bottomBarItemTitle", "badgeId" to "bottomBarItemBadge"),
            )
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

        HomeActivityOnCreateFingerprint.match().swapLayout("$EXTENSION_CLASS->homeLayout(I)I")
        InflateHomeTabsFingerprint.match().swapLayout("$EXTENSION_CLASS->itemLayout(I)I")
        BindHomeTabsFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->attach(Landroid/view/View;)V",
        )
        BottomNavigationMeasureFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0 }, $EXTENSION_CLASS->measuresFreely(Landroid/view/View;)Z
                    move-result t0
                    if-eqz t0, :stock
                    invoke-super/range { p0 .. p2 }, Landroid/widget/LinearLayout;->onMeasure(II)V
                    return-void
                """,
                ExternalLabel("stock", getInstruction(0)),
            )
        }
        BottomNavigationItemActiveFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->setActive(Landroid/view/View;Z)V",
        )
    }
}

private fun floatBarOverContent(document: Document) {
    val elements = document.getElementsByTagName("*")
    val bar = elements.findElementByAttributeValueOrThrow("android:id", BAR_ID)
    val root = bar.parentNode as Element
    val content = document.createElement("FrameLayout")
    content.setAttribute("android:id", "@+id/$CONTENT_ID")
    content.setAttribute("android:layout_width", "match_parent")
    content.setAttribute("android:layout_height", "match_parent")
    root.childElementsSequence().toList()
        .filter { it.appAttribute(ABOVE_BAR)?.value == BAR_ID }
        .forEach { pane ->
            root.removeChild(pane)
            (BAR_CONSTRAINTS + listOf(ABOVE_BAR, "layout_constraintTop_toTopOf"))
                .forEach { constraint -> pane.removeAppAttribute(constraint) }
            pane.setAttribute("android:layout_width", "match_parent")
            pane.setAttribute("android:layout_height", "match_parent")
            content.appendChild(pane)
        }
    root.insertBefore(content, root.firstChild)

    val glass = document.createElement(NAVIGATION_VIEW_TAG)
    glass.setAttribute("android:layout_width", "0.0dp")
    glass.setAttribute("android:layout_height", "wrap_content")
    glass.setAttribute("android:layout_marginStart", SIDE_MARGIN)
    glass.setAttribute("android:layout_marginEnd", SIDE_MARGIN)
    glass.setAttribute("android:layout_marginBottom", BOTTOM_GAP)
    BAR_CONSTRAINTS.forEach { constraint ->
        glass.setAttributeNS(APP_NAMESPACE, "app:$constraint", bar.appAttribute(constraint)!!.value)
        bar.removeAppAttribute(constraint)
    }
    bar.setAttribute("android:layout_width", "match_parent")
    root.replaceChild(glass, bar)
    glass.appendChild(bar)
}

private fun Match.swapLayout(hookDescriptor: String) {
    val layoutIndex = instructionMatches.first().index
    val layout = method.getInstruction<OneRegisterInstruction>(layoutIndex).registerA
    method.addInstructions(
        layoutIndex + 1,
        """
            invoke-static { v$layout }, $hookDescriptor
            move-result v$layout
        """,
    )
}

private fun Element.appAttribute(localName: String): Attr? =
    (0 until attributes.length).map { attributes.item(it) as Attr }
        .singleOrNull { !it.name.startsWith("android:") && it.name.substringAfter(':') == localName }

private fun Element.removeAppAttribute(localName: String) {
    appAttribute(localName)?.let(::removeAttributeNode)
}
