/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.proton

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_ICONS
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_SETTING_CLASS
import app.morphe.patches.shared.misc.glass.fillFloatingBarSettings
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val FLOATING_BAR_PACKAGE = "${PROTON_EXTENSION_PACKAGE}floatingbar/"
internal const val FLOATING_BAR_CLASS = "${FLOATING_BAR_PACKAGE}FloatingNavigationBar;"
private const val PROBE_CLASS = "${FLOATING_BAR_PACKAGE}PlaceholderProbe;"
private const val TAB_ROW_CLASS = "${FLOATING_BAR_PACKAGE}NavigationTabRow;"
private const val OVERLAY_CLASS = "${FLOATING_BAR_PACKAGE}NavigationOverlay;"
private const val ROWS_CLASS = "${FLOATING_BAR_PACKAGE}NavigationBarRows;"
internal const val FLOATING_BAR_TABS_CLASS = "${FLOATING_BAR_PACKAGE}BarTabs;"
private const val NAVIGATION_VIEW_CLASS = "Lapp/hxreborn/extension/shared/glass/FloatingNavigationView;"
private const val CONTEXT = "Landroid/content/Context;"
private const val BAR_LAYOUT = "hx_proton_navigation_bar"
private const val ICON_PREFIX = "hx_proton_ic_"
private val SETTING_ICONS = FLOATING_BAR_ICONS + listOf("blur", "opacity", "labels", "reset", "style")
private const val PLACEHOLDER_REGISTERS = 18
private const val SCRIM_VISIBLE_REGISTER = 3
private const val STOCK_BAR_OFFSET_DP = 100_000f
private const val NAVIGATION_INSET_HEIGHT = """
    invoke-static { }, $FLOATING_BAR_CLASS->navigationInsetDp()F
    move-result v2
    add-float/2addr v2, p2
"""

private val SETTING_STUBS = mapOf(
    "blurStrengthDp" to "$FLOATING_BAR_CLASS->blurStrengthDp($CONTEXT)I",
    "tintAlpha" to "$FLOATING_BAR_CLASS->tintAlpha($CONTEXT)I",
    "labelsMode" to "$FLOATING_BAR_CLASS->labelsMode($CONTEXT)I",
)

private val ID_STUBS = mapOf(
    "sourceId" to "$FLOATING_BAR_CLASS->sourceId()I",
    "iconId" to "$FLOATING_BAR_CLASS->iconId()I",
    "labelId" to "$FLOATING_BAR_CLASS->labelId()I",
)

internal fun hideFloatingBarUnderModalSheets() {
    modalSheetScrimFingerprint(ModalSheetStringsFingerprint.method).method.addInstruction(
        0,
        "invoke-static { p$SCRIM_VISIBLE_REGISTER }, $FLOATING_BAR_CLASS->setSheetVisible(Z)V",
    )
}

internal fun installFloatingBar(defaultTabs: String, enabledByDefault: Boolean) {
    markFloatingNavigationBarRows(ROWS_CLASS)
    copyResources(
        "proton/floatingbar",
        ResourceGroup("drawable", *SETTING_ICONS.map { "$ICON_PREFIX$it.xml" }.toTypedArray()),
        ResourceGroup("layout", "$BAR_LAYOUT.xml"),
    )
    val layoutIds = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
        publicIds.createPublicId("layout", BAR_LAYOUT)
        publicIds.getDefinedIds()
    }
    mutableClassDefBy(OVERLAY_CLASS).replaceStub(
        "layoutId",
        1,
        """
            const v0, ${layoutIds.getValue("layout" to BAR_LAYOUT)}
            return v0
        """,
    )
    mutableClassDefBy(FLOATING_BAR_SETTING_CLASS).fillFloatingBarSettings(
        "$FLOATING_BAR_CLASS->preferences($CONTEXT)Landroid/content/SharedPreferences;",
        "floating_navigation_bar_",
        ICON_PREFIX,
        offersStyle = true,
    )
    mutableClassDefBy(FLOATING_BAR_CLASS).apply {
        replaceStub(
            "enabledByDefault",
            1,
            """
                const/4 v0, ${if (enabledByDefault) 1 else 0}
                return v0
            """,
        )
        replaceStub(
            "defaultTabs",
            1,
            """
                invoke-static { }, $defaultTabs
                move-result-object v0
                return-object v0
            """,
        )
    }
    mutableClassDefBy(NAVIGATION_VIEW_CLASS).apply {
        replaceStub(
            "isEnabled",
            2,
            """
                invoke-static { }, $FLOATING_BAR_CLASS->isEnabled()Z
                move-result v0
                return v0
            """,
        )
        ID_STUBS.forEach { (stub, source) ->
            replaceStub(
                stub,
                1,
                """
                    invoke-static { }, $source
                    move-result v0
                    return v0
                """,
            )
        }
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
    mutableClassDefBy(TAB_ROW_CLASS).replaceResourceIdStubs(
        ResourceType.ATTR,
        mapOf("accentAttribute" to "proton_text_accent", "dotAttribute" to "proton_notification_error"),
    )
}

internal fun installFloatingBarPlaceholder(modifierType: String, insets: String = "", addNavigationInset: Boolean = false) {
    val then = classDefBy(modifierType).methods.single {
        it.parameterTypes == listOf(modifierType) && it.returnType == modifierType
    }
    val layer = resolveRoundedLayer()
    val size = resolveSizeElement(layer.elementSuperclass)
    val offset = resolveOffsetElement()
    val probe = resolveBackdropHooks()
    with(probe) {
        mutableClassDefBy(PROBE_CLASS).apply {
            fillCoordinateStubs()
            acceptDrawCallbacks()
        }
    }
    mutableClassDefBy(FLOATING_BAR_CLASS).replaceStub(
        "placeholderModifier",
        PLACEHOLDER_REGISTERS,
        """
            move-object/from16 v14, p0
            check-cast v14, $modifierType
            sget-object v1, $PROBE_CLASS->INSTANCE:$PROBE_CLASS
            ${probe.newElement(0, 1)}
            invoke-interface { v14, v0 }, ${descriptor(then)}
            move-result-object v14
            $insets
            ${size.newHeight(if (addNavigationInset) NAVIGATION_INSET_HEIGHT else "move/from16 v2, p2")}
            invoke-interface { v14, v0 }, ${descriptor(then)}
            move-result-object v14
            ${layer.newLayer(cornerRadiusDp = 0f, alpha = 0f, clip = false)}
            invoke-interface { v14, v0 }, ${descriptor(then)}
            move-result-object v14
            ${offset.newVerticalOffset(STOCK_BAR_OFFSET_DP)}
            invoke-interface { v14, v0 }, ${descriptor(then)}
            move-result-object v14
            return-object v14
        """,
    )
}

internal fun attachFloatingBar(onCreate: MutableMethod) {
    val activityRegister = onCreate.implementation!!.registerCount - onCreate.parameters.size - 1
    onCreate.instructions.forEach { instruction ->
        if (instruction.opcode.setsRegister() && (instruction as? OneRegisterInstruction)?.registerA == activityRegister) {
            throw PatchException("${descriptor(onCreate)} reuses its activity register")
        }
    }
    onCreate.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }.reversed()
        .forEach { index ->
            onCreate.addInstructionsAtControlFlowLabel(
                index,
                "invoke-static { p0 }, $FLOATING_BAR_CLASS->attach(Landroid/app/Activity;)V",
            )
        }
}
