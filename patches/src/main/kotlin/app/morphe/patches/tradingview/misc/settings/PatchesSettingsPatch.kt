/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.settings

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.extension.tradingviewSettingsExtensionPatch
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_ICONS
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.ResourceGroup
import app.morphe.util.asSequence
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element
import java.util.logging.Logger

private const val APPLIED_PATCHES_CLASS = "Lapp/hxreborn/extension/tradingview/settings/AppliedPatches;"
private const val SETTINGS_STYLE_CLASS = "Lapp/hxreborn/extension/tradingview/settings/SettingsStyle;"
private const val PATCHES_MENU_CLASS = "Lapp/hxreborn/extension/tradingview/settings/PatchesMenu;"
private const val SETTINGS_ROW_TITLE = "hxreborn patches"
private const val SETTINGS_MENU = "res/menu/menu_settings.xml"
private const val ANCHOR_ITEM_ID = "@id/menu_languages"
private const val SETTINGS_ITEM_ID = "hx_tradingview_patches"
private const val STRINGS = "res/values/strings.xml"
private const val SETTINGS_TITLE_NAME = "hx_tradingview_patches_title"
private const val LEGACY_ICON_ATTRIBUTE = "colorButtonIcon"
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
        val menuSelection = SettingsMenuSelectionFingerprint.matchOrNull()
        if (menuSelection != null) {
            addToolbarMenuRow(menuSelection)
        } else {
            addSettingsListRow()
        }
    }
}

private fun addToolbarMenuRow(match: Match) {
    val contextField = match.classDef.fields.singleOrNull { it.type == CONTEXT_TYPE }
    if (contextField == null) {
        logger.warning("Skipped the patches settings row: the settings menu click handler changed")
        return
    }
    val forwardableMethod = SettingsMenuForwardableFingerprint.matchOrNull()?.method
    if (forwardableMethod == null) {
        logger.warning("Skipped the patches settings row: the settings menu forwardable helper changed")
        return
    }

    val settingsItemId = document(SETTINGS_MENU).use { menu ->
        val anchor = menu.getElementsByTagName("item").asSequence().filterIsInstance<Element>()
            .singleOrNull { it.getAttribute("android:id") == ANCHOR_ITEM_ID }
        if (anchor == null) {
            logger.warning("Skipped the patches settings row: $ANCHOR_ITEM_ID is not in $SETTINGS_MENU")
            return
        }
        val identifier = createResourceId("id", SETTINGS_ITEM_ID)
        val entry = menu.createElement("item")
        entry.setAttribute("android:id", "@+id/$SETTINGS_ITEM_ID")
        entry.setAttribute("android:icon", "@drawable/hx_tradingview_ic_patches")
        entry.setAttribute("android:title", SETTINGS_ROW_TITLE)
        anchor.parentNode.insertBefore(entry, anchor.nextSibling)
        identifier
    }
    addMenuResources(
        mapOf(
            "backgroundAttr" to "colorBackground",
            "cardAttr" to "dsBackgroundColorPrimaryNeutralLight",
            "textAttr" to "colorText",
            "secondaryTextAttr" to "colorContentDescription",
            "accentAttr" to "colorText",
        ),
    )
    setSettingsRowId(settingsItemId)

    forwardableMethod.addInstructions(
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

private fun addSettingsListRow() {
    val islandConstructor = SettingsIslandConstructorFingerprint.matchOrNull()
    val rowConstructor = SettingsRowConstructorFingerprint.methodOrNull
    val rowClick = SettingsRowClickFingerprint.methodOrNull
    val createView = SettingsScreenCreateViewFingerprint.methodOrNull
    if (islandConstructor == null || rowConstructor == null || rowClick == null || createView == null) {
        logger.warning("Skipped the patches settings row: the settings screen changed")
        return
    }

    document(STRINGS).use { strings ->
        val title = strings.createElement("string")
        title.setAttribute("name", SETTINGS_TITLE_NAME)
        title.textContent = SETTINGS_ROW_TITLE
        strings.documentElement.appendChild(title)
    }
    val titleId = createResourceId("string", SETTINGS_TITLE_NAME)
    addMenuResources(
        mapOf(
            "backgroundAttr" to "dsBackgroundColorPrimaryInverse",
            "cardAttr" to "dsBackgroundColorPrimaryNeutralLight",
            "textAttr" to "dsContentColorPrimaryNeutralBold",
            "secondaryTextAttr" to "dsContentColorPrimaryNeutral",
            "accentAttr" to "dsContentColorPrimaryNeutralBold",
        ),
    )
    setSettingsRowId(titleId)
    val iconId = createResourceId("drawable", "hx_tradingview_ic_patches")
    val rowDescriptor = rowConstructor.run { "$definingClass->$name(${parameterTypes.joinToString("")})V" }

    islandConstructor.classDef.addMethod(
        name = "withPatchesRow",
        parameters = listOf("Ljava/util/List;"),
        returnType = "Ljava/util/List;",
        accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        registers = 13,
        smali = """
            const/4 v0, 0x0
            :next
            invoke-interface { p0 }, Ljava/util/List;->size()I
            move-result v1
            if-ge v0, v1, :unchanged
            invoke-interface { p0, v0 }, Ljava/util/List;->get(I)Ljava/lang/Object;
            move-result-object v1
            check-cast v1, $SETTINGS_ROW
            invoke-virtual { v1 }, $SETTINGS_ROW->getType()$SETTINGS_ROW_TYPE
            move-result-object v1
            add-int/lit8 v0, v0, 0x1
            sget-object v2, $SETTINGS_ROW_TYPE->LANGUAGE:$SETTINGS_ROW_TYPE
            if-ne v1, v2, :next
            new-instance v2, Ljava/util/ArrayList;
            invoke-direct { v2, p0 }, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
            new-instance v3, $SETTINGS_ROW
            sget-object v4, $SETTINGS_ROW_TYPE->ABOUT:$SETTINGS_ROW_TYPE
            const v5, $titleId
            const v1, $iconId
            invoke-static { v1 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v6
            const/4 v7, 0x0
            sget-object v8, $SETTINGS_ROW_CHEVRON->INSTANCE:$SETTINGS_ROW_CHEVRON
            const/4 v9, 0x0
            const/4 v10, 0x1
            sget-object v11, $BADGE_STATUS->NORMAL:$BADGE_STATUS
            invoke-direct/range { v3 .. v11 }, $rowDescriptor
            invoke-virtual { v2, v0, v3 }, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V
            return-object v2
            :unchanged
            return-object p0
        """,
    )
    islandConstructor.method.addInstructions(
        0,
        """
            invoke-static { p1 }, $SETTINGS_ISLAND->withPatchesRow(Ljava/util/List;)Ljava/util/List;
            move-result-object p1
        """,
    )
    createView.addInstructions(
        0,
        "invoke-static { p1 }, $PATCHES_MENU_CLASS->rememberSettingsHost(Landroid/view/LayoutInflater;)V",
    )
    rowClick.apply {
        addInstructions(
            0,
            """
                invoke-virtual { p0 }, $SETTINGS_ROW->getTitleRes()I
                move-result t0
                invoke-static { t0 }, $PATCHES_MENU_CLASS->openIfSelected(I)Z
                move-result t0
                if-eqz t0, :host
                const/4 t0, 0x0
                return-object t0
            """,
            ExternalLabel("host", getInstruction(0)),
        )
    }
}

private fun createResourceId(type: String, name: String) =
    PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
        publicIds.createPublicId(type, name)
        publicIds.getDefinedIds().getValue(type to name)
    }

private fun setSettingsRowId(id: Int) =
    mutableClassDefBy(PATCHES_MENU_CLASS).methods.single { it.name == "settingsItemId" }.returnEarly(id)

private fun addMenuResources(colorAttributes: Map<String, String>) {
    addAboutRow(AppCompatibilities.TRADINGVIEW)
    val icons = ICON_RESOURCES + FLOATING_BAR_ICONS.map { "hx_tradingview_ic_$it.xml" }
    copyResources("tradingview", ResourceGroup("drawable", *icons))
    tintIconsWithoutLegacyColor(icons)
    mutableClassDefBy(SETTINGS_STYLE_CLASS).apply {
        replaceResourceIdStubs(
            ResourceType.ATTR,
            colorAttributes + mapOf(
                "rippleAttr" to "colorControlHighlight",
                "regularFontAttr" to "fontRegular",
                "mediumFontAttr" to "fontMedium",
            ),
        )
        replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("backIconDrawable" to "ic_back"))
        replaceResourceIdStubs(ResourceType.STYLE, mapOf("appSwitchStyle" to "AppSwitch"))
    }
}

private fun tintIconsWithoutLegacyColor(icons: Array<String>) {
    if (hasResourceId(ResourceType.ATTR, LEGACY_ICON_ATTRIBUTE)) return

    icons.forEach { icon ->
        document("res/drawable/$icon").use { document ->
            document.getElementsByTagName("*").asSequence().filterIsInstance<Element>().forEach { element ->
                listOf("android:fillColor", "android:strokeColor", "android:tint")
                    .filter { element.getAttribute(it) == "?$LEGACY_ICON_ATTRIBUTE" }
                    .forEach { element.setAttribute(it, "?dsContentColorPrimaryNeutralBold") }
            }
        }
    }
}
