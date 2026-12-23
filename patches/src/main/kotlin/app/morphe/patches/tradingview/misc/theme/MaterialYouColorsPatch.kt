/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.tradingviewMaterialYouColorsExtensionPatch
import app.morphe.patches.shared.misc.smali.replaceArrayStub
import app.morphe.patches.tradingview.chart.InitWebViewFingerprint
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import app.morphe.util.asSequence
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/tradingview/theme/MaterialYouColors;"
private const val RECOLOR = "$EXTENSION_CLASS->recolor(J)J"
private const val RECOLOR_CONTROL = "$EXTENSION_CLASS->recolorControl(J)J"
private const val RECOLOR_CARD = "$EXTENSION_CLASS->recolorCard(J)J"
private const val RESTORE_BUY_BLUE = "$EXTENSION_CLASS->restoreBuyBlue(J)J"
private const val COLOR_REFERENCE = "@color/"
private const val COLORS_FILE = "res/values/colors.xml"
private const val STYLES_FILE = "res/values/styles.xml"
private val HOST_BLUES = setOf("tv_blue_a_400", "tvblue_a_200")
private const val ACCENT_GETTER = "getPrimaryAccent-"
private val COMPOSE_GRAY_PREFIXES = listOf("coldGray", "main")
private val PALETTE_COLOR_PREFIXES = listOf("cold_gray_", "tv_blue_", "tvblue_", "main_white", "white_transparent")
private val PALETTE_COLORS = setOf("white", "black", "main_black", "black_transparent_10_percent")
private val THEME_STYLES = setOf("DsAppTheme", "DsAppTheme.Dark", "AppTheme", "AppTheme.Dark")

private enum class ColorRole(val idsStub: String, val attributes: Set<String>) {
    CONTROL(
        "controlColorIds",
        setOf(
            "colorButtonPrimary",
            "colorBackgroundCommonButtonFilledBrand",
            "colorProgressBar",
            "colorSliderPrimary",
            "dsFillColorPrimaryNeutralExtraHeavy",
        ),
    ),
    CONTAINER("containerColorIds", setOf("colorBackgroundChip")),
    ;

    companion object {
        fun of(attribute: String) = entries.firstOrNull { attribute in it.attributes }
    }
}

private data class ColorAlias(val role: ColorRole, val hostReference: String) {
    val name = "hx_tradingview_${role.name.lowercase()}_${hostReference.removePrefix(COLOR_REFERENCE)}"
}

@Suppress("unused")
val materialYouColorsPatch: Patch = patch(
    name = "Material You colors",
    description = "Adds Neutral, Balance and Vivid color styles that follow your wallpaper. " +
        "Requires Android 12 or later. Starts after you pick a style in the Patches menu.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch, tradingviewMaterialYouColorsExtensionPatch)

    execute {
        markPatchApplied("materialYouColors", materialYouColorsPatch)
        val aliasIds = addColorAliases()
        val paletteIds = document(COLORS_FILE).use { colors ->
            colors.getElementsByTagName("color").asSequence().filterIsInstance<Element>()
                .filter { it.textContent.startsWith("#") }
                .map { it.getAttribute("name") }
                .filter { it !in HOST_BLUES && (it in PALETTE_COLORS || PALETTE_COLOR_PREFIXES.any(it::startsWith)) }
                .map { resourceId(ResourceType.COLOR, it).toInt() }
                .toList()
        }
        PaletteColorIdsFingerprint.classDef.apply {
            replaceColorIds("paletteColorIds", paletteIds)
            aliasIds.forEach { (role, ids) -> replaceColorIds(role.idsStub, ids) }
        }

        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->initialize(Landroid/app/Application;)V",
        )
        DesignPaletteFingerprint.method.recolorGrays()
        listOf(
            LightDesignColorsFingerprint,
            DarkDesignColorsFingerprint,
            LightAppColorsFingerprint,
            DarkAppColorsFingerprint,
        ).forEach { fingerprint ->
            if (fingerprint.method.recolorGetterResults(RECOLOR) { !it.readsPaletteGray() } == 0) {
                throw PatchException("${fingerprint.method.name} reads no palette colors")
            }
        }
        recolorField(DESIGN_COLORS_CLASS, "buttonBrandBackgroundColor", RECOLOR_CONTROL)
        recolorField(DESIGN_FILL_CLASS, "primaryNeutralExtraHeavy", RECOLOR_CONTROL)
        recolorField(APP_COLORS_CLASS, "settingsCardColor", RECOLOR_CARD)
        listOfNotNull(
            OrderSideTextFingerprint.method,
            OrderSubmitButtonFingerprint.method,
            CompactOrderSideButtonFingerprint.matchOrNull()?.method,
            ReplayTradingPanelFingerprint.method,
            TradingActivityBarFingerprint.method,
        ).forEach { it.restoreBuyBlue() }
        InitWebViewFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, $EXTENSION_CLASS->addChartFrameStyle(Landroid/webkit/WebView;)V",
        )
    }
}

private fun addColorAliases(): Map<ColorRole, List<Int>> {
    val aliases = document(STYLES_FILE).use { styles ->
        styles.getElementsByTagName("item").asSequence().filterIsInstance<Element>()
            .filter { (it.parentNode as Element).getAttribute("name") in THEME_STYLES }
            .mapNotNull { item ->
                ColorRole.of(item.getAttribute("name"))?.let { role ->
                    ColorAlias(role, item.textContent).also { item.textContent = COLOR_REFERENCE + it.name }
                }
            }
            .toSet()
    }
    document(COLORS_FILE).use { colors ->
        aliases.forEach { alias ->
            colors.documentElement.appendChild(
                colors.createElement("color").apply {
                    setAttribute("name", alias.name)
                    textContent = alias.hostReference
                },
            )
        }
    }
    return PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
        aliases.forEach { publicIds.createPublicId("color", it.name) }
        val ids = publicIds.getDefinedIds()
        aliases.groupBy(ColorAlias::role) { ids.getValue("color" to it.name) }
    }
}

private fun MutableClass.replaceColorIds(stub: String, ids: List<Int>) = replaceArrayStub(stub, "I", Int.SIZE_BYTES, ids.map(Int::toString))

private fun MutableMethod.recolorGrays() {
    instructions.withIndex()
        .filter { (_, instruction) ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SPUT_WIDE && field != null &&
                COMPOSE_GRAY_PREFIXES.any(field.name::startsWith)
        }
        .map { it.index }
        .asReversed()
        .forEach { recolorRegister(it, getInstruction<OneRegisterInstruction>(it).registerA) }
}

private fun MutableMethod.recolorGetterResults(hook: String, isColorGetter: (MethodReference) -> Boolean): Int {
    val results = instructions.withIndex()
        .filter { (index, instruction) ->
            val getter = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            getter != null && getter.returnType == "J" && getter.parameterTypes.isEmpty() && isColorGetter(getter) &&
                getInstruction(index + 1).opcode == Opcode.MOVE_RESULT_WIDE
        }
        .map { it.index + 1 }
    results.asReversed().forEach { recolorRegister(it + 1, getInstruction<OneRegisterInstruction>(it).registerA, hook) }
    return results.size
}

private fun MethodReference.readsPaletteGray() = COMPOSE_GRAY_PREFIXES.any { name.startsWith("get" + it.replaceFirstChar(Char::uppercase)) }

private fun MutableMethod.restoreBuyBlue() {
    if (recolorGetterResults(RESTORE_BUY_BLUE) { it.name.startsWith(ACCENT_GETTER) } != 1) {
        throw PatchException("$definingClass->$name does not read the accent color exactly once")
    }
}

private fun MutableMethod.recolorRegister(index: Int, register: Int, hook: String = RECOLOR) = addInstructions(
    index,
    """
        invoke-static/range { v$register .. v${register + 1} }, $hook
        move-result-wide v$register
    """,
)

private fun recolorField(className: String, field: String, hook: String) {
    val write = colorFieldWriteFingerprint(className, field).matchAll(1..1).single()
    val index = write.instructionMatches.first().index
    write.method.recolorRegister(index, write.method.getInstruction<TwoRegisterInstruction>(index).registerA, hook)
}
