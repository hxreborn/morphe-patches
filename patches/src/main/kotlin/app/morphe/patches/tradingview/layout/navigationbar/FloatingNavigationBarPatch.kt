/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.navigationbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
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
import app.morphe.patches.tradingview.layout.community.BottomTabViewInitViewsFingerprint
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.findElementByAttributeValueOrThrow
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val ANDROID_ICON_ID = "0x01020006"
private const val ANDROID_TEXT1_ID = "0x01020014"
private const val NAVIGATION_VIEW_CLASS = "Lapp/hxreborn/extension/shared/glass/FloatingNavigationView;"
private val NAVIGATION_VIEW_TAG = NAVIGATION_VIEW_CLASS.toJavaClassName()
private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/tradingview/navigation/FloatingNavigationBar;"
private const val RESERVE_SPACE = "$EXTENSION_CLASS->reserveSpace(Landroid/view/View;)V"
private const val DIVIDER_VIEW = "com.tradingview.tradingviewapp.core.view.custom.DividerView"
private const val DIVIDER_ID = "hx_tradingview_navigation_divider"
private const val PILL_DRAWABLE = "hx_tradingview_glass_navigation"
private const val CONTENT_ID = "main_fl_content_container"
private const val SNACKBAR_VIEW = "$SNACKBAR_CLASS->view:Lcom/google/android/material/snackbar/BaseTransientBottomBar\$SnackbarBaseLayout;"
private const val VIEW_HOLDER_ITEM = "Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;->itemView:Landroid/view/View;"
private val SETTING_STUBS = mapOf(
    "blurStrengthDp" to "$EXTENSION_CLASS->blurStrengthDp(Landroid/content/Context;)I",
    "tintAlpha" to "$EXTENSION_CLASS->tintAlpha(Landroid/content/Context;)I",
    "labelsMode" to "$EXTENSION_CLASS->labelsMode(Landroid/content/Context;)I",
)

@Suppress("unused")
val floatingNavigationBarPatch: Patch = patch(
    name = "Floating navigation bar",
    description = "Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. Starts after you turn it on in the Patches menu.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(sharedGlassNavigationExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("floatingNavigationBar", floatingNavigationBarPatch)
        mutableClassDefBy(FLOATING_BAR_SETTING_CLASS).fillFloatingBarSettings(
            "$EXTENSION_CLASS->preferences(Landroid/content/Context;)Landroid/content/SharedPreferences;",
            "floating_navigation_bar_",
            "hx_tradingview_ic_",
            "$EXTENSION_CLASS->isEnabled()Z",
            offersStyle = true,
        )
        copyResources("tradingview", ResourceGroup("drawable", "$PILL_DRAWABLE.xml"))
        document("res/layout/fragment_main.xml").use { document ->
            val elements = document.getElementsByTagName("*")
            val overlay = elements.findElementByAttributeValueOrThrow("android:id", "@id/main_cbo_bottom")
            val bar = elements.findElementByAttributeValueOrThrow("android:id", "@id/main_btv")
            val divider = overlay.getElementsByTagName(DIVIDER_VIEW).item(0) as? Element
                ?: throw PatchException("No divider in the tab bar")
            divider.setAttribute("android:id", "@+id/$DIVIDER_ID")
            val navigation = document.createElement(NAVIGATION_VIEW_TAG)
            navigation.setAttribute("android:layout_width", "match_parent")
            navigation.setAttribute("android:layout_height", "wrap_content")
            overlay.replaceChild(navigation, bar)
            navigation.appendChild(bar)
        }
        val ids = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
            publicIds.createPublicId("drawable", PILL_DRAWABLE)
            publicIds.createPublicId("id", DIVIDER_ID)
            publicIds.getDefinedIds()
        }
        mutableClassDefBy(EXTENSION_CLASS).apply {
            mapOf("pillDrawableId" to ids.getValue("drawable" to PILL_DRAWABLE), "dividerId" to ids.getValue("id" to DIVIDER_ID))
                .forEach { (stub, id) ->
                    replaceStub(
                        stub,
                        1,
                        """
                            const v0, $id
                            return v0
                        """,
                    )
                }
            replaceResourceIdStubs(ResourceType.ID, mapOf("overlayId" to "main_cbo_bottom", "contentId" to CONTENT_ID))
            replaceResourceIdStubs(ResourceType.ARRAY, mapOf("tabIconsId" to "tab_icons", "tabTitlesId" to "tab_titles"))
            replaceResourceIdStubs(ResourceType.DIMEN, mapOf("barHeightId" to "bottom_tab_layout_size"))
            replaceResourceIdStubs(
                ResourceType.LAYOUT,
                mapOf("tabLayoutId" to "layout_tab", "tabSpaceLayoutId" to "layout_tab_space"),
            )
        }
        mutableClassDefBy(NAVIGATION_VIEW_CLASS).apply {
            replaceResourceIdStubs(ResourceType.ID, mapOf("sourceId" to CONTENT_ID))
            mapOf("iconId" to ANDROID_ICON_ID, "labelId" to ANDROID_TEXT1_ID).forEach { (stub, id) ->
                replaceStub(
                    stub,
                    1,
                    """
                        const v0, $id
                        return v0
                    """,
                )
            }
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

        BottomTabViewInitViewsFingerprint.method.apply {
            addInstruction(
                indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID),
                "invoke-static { p0 }, $EXTENSION_CLASS->attach(Landroid/view/View;)V",
            )
        }
        WatchlistInsetsFingerprint.method.apply {
            val returnIndex = indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID)
            addInstructions(
                returnIndex,
                """
                    const t0, ${resourceId(ResourceType.ID, "default_rv")}
                    invoke-virtual { p1, t0 }, Landroid/view/View;->findViewById(I)Landroid/view/View;
                    move-result-object t0
                    invoke-static { t0 }, $RESERVE_SPACE
                """,
            )
        }
        MarketsPageFingerprint.method.apply {
            val returnIndex = indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_OBJECT)
            val holder = getInstruction<OneRegisterInstruction>(returnIndex).registerA
            addInstructions(
                returnIndex,
                """
                    iget-object t0, v$holder, $VIEW_HOLDER_ITEM
                    invoke-static { t0 }, $RESERVE_SPACE
                """,
            )
        }
        ChartInsetsFingerprint.method.addInstruction(0, "invoke-static { p1 }, $RESERVE_SPACE")
        SnackbarMarginsFingerprint.method.apply {
            val insetIndex = SnackbarMarginsFingerprint.instructionMatches.first().index
            val inset = getInstruction<OneRegisterInstruction>(insetIndex).registerA
            addInstructions(
                insetIndex + 1,
                """
                    iget-object t0, p0, $SNACKBAR_VIEW
                    invoke-static { t0, v$inset }, $EXTENSION_CLASS->snackbarBottomInset(Landroid/view/View;I)I
                    move-result v$inset
                """,
            )
        }
    }
}
