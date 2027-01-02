/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.all.misc.resources.localesAliExpress
import app.morphe.patches.all.misc.resources.setAddResourceLocale
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_ICONS
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patches.shared.misc.extension.aliexpressSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedDimensionsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch

private const val SWITCH_FACTORY_REGISTERS = 3
private const val PATCH_SETTINGS_CLASS = "Lapp/hxreborn/extension/aliexpress/PatchSettings;"
private const val APPLIED_PATCHES_CLASS = "Lapp/hxreborn/extension/aliexpress/settings/AppliedPatches;"
private const val PATCHES_MENU_CLASS = "Lapp/hxreborn/extension/aliexpress/settings/PatchesMenu;"

private val ICON_NAMES = listOf("coins", "spin", "check_in", "timer", "messages", "currency", "promotions", "notifications", "splash", "sponsored", "bundles", "deals", "price", "images", "analytics", "link", "updates", "back", "back_navigation") +
    FLOATING_BAR_ICONS + listOf("floating_navigation", "tune", "blur", "opacity", "labels", "choice", "bottom_navigation", "style")

internal fun markPatchApplied(key: String, patch: Patch) =
    addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch)

internal fun MutableMethod.returnWhenEnabled(settingMethod: String) {
    val returnInstructions = when (returnType) {
        "V" -> "return-void"
        "Z" -> "const/4 v0, 0x0\nreturn v0"
        else -> throw PatchException("Expected a void or boolean method, found $returnType")
    }
    addInstructions(
        0,
        """
            invoke-static { }, $settingMethod
            move-result v0
            if-eqz v0, :original
            $returnInstructions
        """.trimIndent(),
        ExternalLabel("original", getInstruction(0)),
    )
}

internal val patchesSettingsPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch, sharedDimensionsExtensionPatch, sharedPatchesAboutExtensionPatch)
    dependsOn(
        patch {
            dependsOn(addResourcesPatch)
            execute {
                setAddResourceLocale(localesAliExpress)
                addAppResources("aliexpress")
                ICON_NAMES.forEach { name ->
                    val fileName = "hx_aliexpress_ic_$name.xml"
                    val icon = AliExpressResources::class.java.getResourceAsStream("/aliexpress/drawable/$fileName")
                        ?: throw PatchException("Missing patch icon $fileName")
                    icon.use { resourceFile("res/drawable/$fileName").outputStream().use(it::copyTo) }
                }
            }
        },
    )
    execute {
        addAboutRow(AppCompatibilities.ALIEXPRESS)
        val switchConstructor = SwitchConstructorFingerprint.method
        mutableClassDefBy(PATCHES_MENU_CLASS).replaceResourceIdStubs(
            ResourceType.ID,
            mapOf("versionRowId" to "rl_version_settings", "versionTitleId" to "tv_version_title"),
        )
        with(mutableClassDefBy("Lapp/hxreborn/extension/aliexpress/settings/SettingsStyle;")) {
            replaceResourceIdStubs(
                ResourceType.COLOR,
                mapOf(
                    "whiteColor" to "ae_ui_color_white",
                    "lightGrayColor" to "ae_ui_color_grey_1",
                    "brandColor" to "ae_ui_color_brand_primary",
                ).filterValues { hasResourceId(ResourceType.COLOR, it) },
            )
            replaceStub(
                "createSwitch",
                SWITCH_FACTORY_REGISTERS,
                """
                    new-instance v0, ${switchConstructor.definingClass}
                    const/4 v1, 0x0
                    invoke-direct { v0, p0, v1 }, ${descriptor(switchConstructor)}
                    return-object v0
                """.trimIndent(),
            )
        }
        ApplicationOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $PATCH_SETTINGS_CLASS->initialize(Landroid/content/Context;)V",
        )
        SettingsViewFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow(Opcode.RETURN_OBJECT).forEach { index ->
                val viewRegister = getInstruction<OneRegisterInstruction>(index).registerA
                addInstructionsAtControlFlowLabel(
                    index,
                    "invoke-static { v$viewRegister }, $PATCHES_MENU_CLASS->attach(Landroid/view/View;)V",
                )
            }
        }
    }
}

private object AliExpressResources
