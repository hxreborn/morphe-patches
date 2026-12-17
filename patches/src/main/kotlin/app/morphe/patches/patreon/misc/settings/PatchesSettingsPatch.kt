/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.patreon.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patches.patreon.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.fillPatchDetails
import app.morphe.patches.shared.misc.hostedcomponents.CORE_COMPONENT_FACTORY
import app.morphe.patches.shared.misc.hostedcomponents.ComponentHost
import app.morphe.patches.shared.misc.hostedcomponents.HostedComponents
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.returnTrueFrom
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger
import org.w3c.dom.Element
import app.morphe.patches.shared.misc.extension.patreonSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedProxyHandlerExtensionPatch

internal const val PATREON_EXTENSION_PACKAGE = "Lapp/hxreborn/extension/patreon/"
private const val PATCHES_MENU_CLASS = "${PATREON_EXTENSION_PACKAGE}settings/PatchesMenu;"
private const val SETTINGS_STYLE_CLASS = "${PATREON_EXTENSION_PACKAGE}settings/SettingsStyle;"
private const val SETTINGS_ACTIVITY_CLASS = "app.hxreborn.extension.patreon.settings.PatchesSettingsActivity"
private const val SETTINGS_ROW_TITLE = "hxreborn patches"
private const val SETTINGS_ROW_METHOD = "patchesSettingsRow"
private val DRAWABLE_RESOURCES = listOf(
    "hx_patreon_ic_recommended", "hx_patreon_ic_home_tab", "hx_patreon_ic_feed",
    "hx_patreon_ic_library", "hx_patreon_ic_quip", "hx_patreon_ic_community", "hx_patreon_ic_notifications",
    "hx_patreon_ic_reset", "hx_patreon_ic_promotions",
    "hx_patreon_ic_prompts", "hx_patreon_ic_tracking", "hx_patreon_ic_quips", "hx_patreon_ic_search",
    "hx_patreon_switch_thumb", "hx_patreon_switch_thumb_checked", "hx_patreon_switch_thumb_unchecked",
    "hx_patreon_switch_thumb_pressed", "hx_patreon_switch_track", "hx_patreon_switch_track_decoration",
    "hx_patreon_switch_check",
)
private val settingsHostActivity = ComponentHost(
    "activity",
    "com.patreon.android.screens.profile.edit.EditProfileActivity",
    mapOf("theme" to "@style/BaseTheme", "windowSoftInputMode" to "adjustResize"),
)
private val hostedComponents = HostedComponents(CORE_COMPONENT_FACTORY)
private const val ROW_TITLE_PARAMETER = 0

private val logger = Logger.getLogger("app.morphe.patches.patreon.misc.settings")

internal fun markFeaturePatched(
    featureClass: String,
    patch: Patch,
    withDescription: Boolean = true,
) {
    returnTrueFrom(featureClass, "isPatched")
    fillPatchDetails(featureClass, patch, "patchName", "patchDescription".takeIf { withDescription })
}

private fun MethodReference.isSettingsNavigationRow() =
    returnType == "V" && parameterTypes.map(CharSequence::toString).let { types ->
        types.size == settingsNavigationRowParameters.size &&
            types.zip(settingsNavigationRowParameters).all { (type, expected) -> type.startsWith(expected) }
    }

private fun addPatchesSettingsRow() {
    val section = AccountSettingsSectionFingerprint.method
    val rowIndex = section.indexOfFirstInstructionReversedOrThrow {
        opcode == Opcode.INVOKE_STATIC && getReference<MethodReference>()?.isSettingsNavigationRow() == true
    }
    val rowCall = section.getInstruction<FiveRegisterInstruction>(rowIndex)
    val navigationRow = rowCall.getReference<MethodReference>()!!
    val composer = rowCall.registerE

    val rowClass = mutableClassDefBy(navigationRow.definingClass)
    val navigationRowMethod = rowClass.methods.single { descriptor(it) == descriptor(navigationRow) }
    val templateIndex = navigationRowMethod.indexOfFirstInstructionOrThrow(Opcode.INVOKE_STATIC_RANGE)
    val template = navigationRowMethod.getInstruction<RegisterRangeInstruction>(templateIndex)
    val templateRow = template.getReference<MethodReference>()!!
    val parameterTypes = templateRow.parameterTypes.map(CharSequence::toString)
    val onClickParameter = parameterTypes.indexOfLast { it == "Lkotlin/jvm/functions/Function0;" }
    val composerParameter = onClickParameter + 1
    if (parameterTypes[ROW_TITLE_PARAMETER] != "Ljava/lang/String;" ||
        onClickParameter < 0 ||
        composerParameter >= parameterTypes.lastIndex ||
        parameterTypes.any { it == "J" || it == "D" }
    ) {
        throw PatchException("Unexpected settings row signature ${descriptor(templateRow)}")
    }

    val maskParameter = parameterTypes.lastIndex
    val maskRegister = template.startRegister + maskParameter
    val maskIndex = navigationRowMethod.instructions.withIndex().last { (index, instruction) ->
        index < templateIndex && instruction is OneRegisterInstruction && instruction.registerA == maskRegister
    }.index
    val mask = (navigationRowMethod.getInstruction(maskIndex) as? WideLiteralInstruction)?.wideLiteral
        ?: throw PatchException("No default-arguments mask before ${descriptor(templateRow)}")

    val onClickType = parameterTypes[onClickParameter]
    val assigned = setOf(ROW_TITLE_PARAMETER, onClickParameter, composerParameter, maskParameter)
    val settingsRow = rowClass.addMethod(
        SETTINGS_ROW_METHOD,
        listOf(parameterTypes[composerParameter]),
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        parameterTypes.size + 1,
        """
            ${(parameterTypes.indices - assigned).joinToString("\n") { "const/4 v$it, 0x0" }}
            const-string v$ROW_TITLE_PARAMETER, "$SETTINGS_ROW_TITLE"
            const-class v$onClickParameter, $onClickType
            invoke-static { v$onClickParameter }, $PATCHES_MENU_CLASS->settingsRowOnClick(Ljava/lang/Class;)Ljava/lang/Object;
            move-result-object v$onClickParameter
            check-cast v$onClickParameter, $onClickType
            move-object/from16 v$composerParameter, p0
            const v$maskParameter, $mask
            invoke-static/range { v0 .. v$maskParameter }, ${descriptor(templateRow)}
            return-void
        """,
    )

    section.addInstruction(rowIndex + 1, "invoke-static { v$composer }, ${descriptor(settingsRow)}")
}

internal val patchesSettingsPatch = patch {
    dependsOn(patreonSettingsExtensionPatch, sharedProxyHandlerExtensionPatch, sharedPatchesAboutExtensionPatch)
    dependsOn(
        spoofSignaturePatch,
        hostedComponents.patch,
        patch {
            execute {
                DRAWABLE_RESOURCES.forEach { name ->
                    val drawable = PatreonResources::class.java.getResourceAsStream("/patreon/drawable/$name.xml")
                        ?: throw PatchException("Missing drawable resource $name")
                    drawable.use { resourceFile("res/drawable/$name.xml").outputStream().use(it::copyTo) }
                }
            }
            finalize {
                document("AndroidManifest.xml").use { document ->
                    val application = document.getElementsByTagName("application").item(0) as Element
                    val activity = document.createElement("activity")
                    activity.setAttribute("android:name", SETTINGS_ACTIVITY_CLASS)
                    activity.setAttribute("android:exported", "false")
                    activity.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                    application.appendChild(activity)
                }
            }
        },
    )
    execute {
        hostedComponents.host(SETTINGS_ACTIVITY_CLASS, settingsHostActivity)
        addAboutRow(AppCompatibilities.PATREON)

        try {
            replaceSettingsStyleStubs()
            addPatchesSettingsRow()
        } catch (ex: PatchException) {
            logger.warning("Skipped the patches settings row: ${ex.message}")
        }
    }
}

private fun replaceSettingsStyleStubs() {
    mutableClassDefBy(SETTINGS_STYLE_CLASS).replaceResourceIdStubs(
        ResourceType.DRAWABLE,
        mapOf("backIconDrawable" to "ic_arrow_back_black_24"),
    )
}

private object PatreonResources
