/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.extension.tradingviewSettingsExtensionPatch
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_ICONS
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.ResourceGroup
import app.morphe.util.asSequence
import app.morphe.util.copyResources
import org.w3c.dom.Element
import java.util.logging.Logger

private const val APPLIED_PATCHES_CLASS = "Lapp/hxreborn/extension/tradingview/settings/AppliedPatches;"
private const val SETTINGS_STYLE_CLASS = "Lapp/hxreborn/extension/tradingview/settings/SettingsStyle;"
private const val PATCHES_MENU_CLASS = "Lapp/hxreborn/extension/tradingview/settings/PatchesMenu;"
private const val SETTINGS_ROW_TITLE = "hxreborn patches"
private const val SETTINGS_MENU = "res/menu/menu_settings.xml"
private const val ANCHOR_ITEM_ID = "@id/menu_languages"
private const val SETTINGS_ITEM_ID = "hx_tradingview_patches"
private const val CONTEXT_TYPE = "Landroid/content/Context;"
private val ICON_RESOURCES = arrayOf(
    "hx_tradingview_ic_patches.xml",
    "hx_tradingview_ic_community.xml",
    "hx_tradingview_ic_brokers.xml",
    "hx_tradingview_ic_buy_sell_bar.xml",
    "hx_tradingview_ic_refer.xml",
    "hx_tradingview_ic_rate.xml",
    "hx_tradingview_ic_ideas.xml",
    "hx_tradingview_ic_watchlist.xml",
    "hx_tradingview_ic_navigation.xml",
    "hx_tradingview_ic_blur.xml",
    "hx_tradingview_ic_opacity.xml",
    "hx_tradingview_ic_labels.xml",
    "hx_tradingview_ic_tune.xml",
    "hx_tradingview_ic_style.xml",
    "hx_tradingview_ic_colors.xml",
    "hx_tradingview_ic_badge.xml",
    "hx_tradingview_ic_refresh.xml",
    "hx_tradingview_ic_start_tab.xml",
    "hx_tradingview_ic_promotions.xml",
    "hx_tradingview_ic_rating_prompt.xml",
    "hx_tradingview_ic_sign_up.xml",
    "hx_tradingview_ic_tour.xml",
)

private val logger = Logger.getLogger("app.morphe.patches.tradingview.misc.settings")

internal fun markPatchApplied(key: String, patch: Patch) = addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch)

internal fun isSwitchOn(register: String, settingKey: String) =
    """
        const-string $register, "$settingKey"
        invoke-static { $register }, Lapp/hxreborn/extension/tradingview/settings/PatchSwitch;->isOn(Ljava/lang/String;)Z
        move-result $register
    """

internal fun MutableMethod.addInstructionsWhenSwitchOn(
    settingKey: String,
    instructions: String,
    index: Int = 0,
) = addInstructions(
    index,
    """
        ${isSwitchOn("t0", settingKey)}
        if-eqz t0, :host
        $instructions
    """,
    ExternalLabel("host", getInstruction(index)),
)

internal val patchesSettingsPatch = patch {
    dependsOn(tradingviewSettingsExtensionPatch, sharedPatchesAboutExtensionPatch)

    execute {
        val match = SettingsMenuSelectionFingerprint.matchOrNull()
        val contextField = match?.classDef?.fields?.singleOrNull { it.type == CONTEXT_TYPE }
        if (contextField == null) {
            logger.warning("Skipped the patches settings row: the settings menu click handler changed")
            return@execute
        }
        val forwardableMethod = SettingsMenuForwardableFingerprint.matchOrNull()?.method
        if (forwardableMethod == null) {
            logger.warning("Skipped the patches settings row: the settings menu forwardable helper changed")
            return@execute
        }

        val settingsItemId = document(SETTINGS_MENU).use { menu ->
            val anchor = menu.getElementsByTagName("item").asSequence().filterIsInstance<Element>()
                .singleOrNull { it.getAttribute("android:id") == ANCHOR_ITEM_ID }
            if (anchor == null) {
                logger.warning("Skipped the patches settings row: $ANCHOR_ITEM_ID is not in $SETTINGS_MENU")
                return@execute
            }
            val identifier = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
                publicIds.createPublicId("id", SETTINGS_ITEM_ID)
                publicIds.getDefinedIds().getValue("id" to SETTINGS_ITEM_ID)
            }
            val entry = menu.createElement("item")
            entry.setAttribute("android:id", "@+id/$SETTINGS_ITEM_ID")
            entry.setAttribute("android:icon", "@drawable/hx_tradingview_ic_patches")
            entry.setAttribute("android:title", SETTINGS_ROW_TITLE)
            anchor.parentNode.insertBefore(entry, anchor.nextSibling)
            identifier
        }
        addAboutRow(AppCompatibilities.TRADINGVIEW)
        copyResources(
            "tradingview",
            ResourceGroup("drawable", *ICON_RESOURCES, *FLOATING_BAR_ICONS.map { "hx_tradingview_ic_$it.xml" }.toTypedArray()),
        )

        mutableClassDefBy(PATCHES_MENU_CLASS).methods.single { it.name == "settingsItemId" }
            .returnEarly(settingsItemId.toInt())
        forwardableMethod.apply {
            addInstructions(
                0,
                """
                    array-length t0, p1
                    add-int/lit8 t1, t0, 0x1
                    invoke-static { p1, t1 }, Ljava/util/Arrays;->copyOf([II)[I
                    move-result-object p1
                    const t1, $settingsItemId
                    aput t1, p1, t0
                """,
            )
        }
        mutableClassDefBy(SETTINGS_STYLE_CLASS).apply {
            replaceResourceIdStubs(
                ResourceType.ATTR,
                mapOf(
                    "backgroundAttr" to "colorBackground",
                    "cardAttr" to "dsBackgroundColorPrimaryNeutralLight",
                    "textAttr" to "colorText",
                    "secondaryTextAttr" to "colorContentDescription",
                    "accentAttr" to "colorText",
                    "rippleAttr" to "colorControlHighlight",
                    "regularFontAttr" to "fontRegular",
                    "mediumFontAttr" to "fontMedium",
                ),
            )
            replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("backIconDrawable" to "ic_back"))
            replaceResourceIdStubs(ResourceType.STYLE, mapOf("appSwitchStyle" to "AppSwitch"))
        }

        match.method.apply {
            addInstructions(
                0,
                """
                    iget-object t0, p0, $contextField
                    invoke-static { p1, t0 }, $PATCHES_MENU_CLASS->openIfSelected(Landroid/view/MenuItem;$CONTEXT_TYPE)Z
                    move-result t0
                    if-eqz t0, :host
                    const/4 t0, 0x0
                    return t0
                """,
                ExternalLabel("host", getInstruction(0)),
            )
        }
    }
}
