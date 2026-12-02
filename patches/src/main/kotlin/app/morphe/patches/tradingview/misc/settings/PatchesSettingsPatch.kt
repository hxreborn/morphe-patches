/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tradingview.misc.settings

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
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.extension.tradingviewSettingsExtensionPatch
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_ICONS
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
    "hx_tradingview_ic_reset.xml",
    "hx_tradingview_ic_info.xml",
    "hx_tradingview_ic_brokers.xml",
    "hx_tradingview_ic_refer.xml",
    "hx_tradingview_ic_rate.xml",
    "hx_tradingview_ic_ideas.xml",
    "hx_tradingview_ic_navigation.xml",
    "hx_tradingview_ic_blur.xml",
    "hx_tradingview_ic_opacity.xml",
    "hx_tradingview_ic_labels.xml",
    "hx_tradingview_ic_analytics.xml",
    "hx_tradingview_ic_login.xml",
    "hx_tradingview_ic_gms.xml",
    "hx_tradingview_ic_ads.xml",
    "hx_tradingview_ic_promotions.xml",
    "hx_tradingview_ic_skip_tour.xml",
    "hx_tradingview_ic_sign_up.xml",
    "hx_tradingview_ic_chart.xml",
    "hx_tradingview_ic_tune.xml",
)

private val logger = Logger.getLogger("app.morphe.patches.tradingview.misc.settings")

internal fun markPatchApplied(key: String, patch: Patch) = addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch)

internal fun isSwitchOn(register: Int, settingKey: String) =
    """
        const-string v$register, "$settingKey"
        invoke-static { v$register }, Lapp/hxreborn/extension/tradingview/settings/PatchSwitch;->isOn(Ljava/lang/String;)Z
        move-result v$register
    """

internal val patchesSettingsPatch = patch {
    dependsOn(tradingviewSettingsExtensionPatch)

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
        copyResources(
            "tradingview",
            ResourceGroup("drawable", *ICON_RESOURCES, *FLOATING_BAR_ICONS.map { "hx_tradingview_ic_$it.xml" }.toTypedArray()),
        )

        mutableClassDefBy(PATCHES_MENU_CLASS).methods.single { it.name == "settingsItemId" }
            .returnEarly(settingsItemId.toInt())
        forwardableMethod.apply {
            val registers = getFreeRegisterProvider(0, 2)
            val lengthRegister = registers.getFreeRegister4Bit()
            val itemIdRegister = registers.getFreeRegister4Bit()
            addInstructions(
                0,
                """
                    array-length v$lengthRegister, p1
                    add-int/lit8 v$itemIdRegister, v$lengthRegister, 0x1
                    invoke-static { p1, v$itemIdRegister }, Ljava/util/Arrays;->copyOf([II)[I
                    move-result-object p1
                    const v$itemIdRegister, $settingsItemId
                    aput v$itemIdRegister, p1, v$lengthRegister
                """,
            )
        }
        mutableClassDefBy(SETTINGS_STYLE_CLASS).apply {
            replaceResourceIdStubs(
                ResourceType.ATTR,
                mapOf(
                    "backgroundAttr" to "colorBackground",
                    "cardAttr" to "colorBackgroundChip",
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
            val register = getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
            addInstructionsWithLabels(
                0,
                """
                    iget-object v$register, p0, $contextField
                    invoke-static { p1, v$register }, $PATCHES_MENU_CLASS->openIfSelected(Landroid/view/MenuItem;$CONTEXT_TYPE)Z
                    move-result v$register
                    if-eqz v$register, :host
                    const/4 v$register, 0x0
                    return v$register
                """,
                ExternalLabel("host", getInstruction(0)),
            )
        }
    }
}
