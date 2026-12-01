/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.pepperNavigationBarExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedGlassNavigationExtensionPatch
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_ICONS
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_SETTING_CLASS
import app.morphe.patches.shared.misc.glass.fillFloatingBarSettings
import app.morphe.patches.shared.misc.pepper.accent.pepperAccentExtensionPatch
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.shared.misc.smali.toJavaClassName
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.findElementByAttributeValueOrThrow
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstLiteralInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element

private const val NAVIGATION_VIEW_CLASS = "Lapp/hxreborn/extension/shared/glass/FloatingNavigationView;"
private val NAVIGATION_VIEW_TAG = NAVIGATION_VIEW_CLASS.toJavaClassName()
private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/pepper/FloatingNavigationBar;"
private const val VIEW = "Landroid/view/View;"
private const val SIDE_MARGIN = "24.0dp"
private const val PREVIEW_CLASS = "Lapp/hxreborn/extension/pepper/NavigationBarPreview;"
private const val SECTION_CLASS = "Lapp/hxreborn/extension/pepper/NavigationBarSection;"
private const val PATCHES_SETTINGS_CLASS = "Lapp/hxreborn/extension/pepper/PatchesSettingsDialog;"
private const val MENU_BASE_CLASS = "Lapp/hxreborn/extension/shared/patchesmenu/PatchesSettingsDialogBase;"
private const val VIEW_GROUP = "Landroid/view/ViewGroup;"
private const val CONTENT_METHOD = "createContent"
private const val DIALOG_CONTENT_METHOD = "createDialogContent"
private const val PREVIEW_LAYOUT = "hx_pepper_navigation_preview"
private const val MAIN_LAYOUT = "activity_main_v2"
private const val GLASS_MAIN_LAYOUT = "hx_pepper_activity_main_glass"
private val SETTING_ICONS = FLOATING_BAR_ICONS + listOf("blur", "opacity", "labels", "navigation", "reset")
private val SETTING_STUBS = mapOf(
    "blurStrengthDp" to "$EXTENSION_CLASS->blurStrengthDp(Landroid/content/Context;)I",
    "tintAlpha" to "$EXTENSION_CLASS->tintAlpha(Landroid/content/Context;)I",
    "labelsMode" to "$EXTENSION_CLASS->labelsMode(Landroid/content/Context;)I",
)

@Suppress("unused")
val floatingNavigationBarPatch: Patch = patch(
    name = "Floating navigation bar",
    description = "Shows the bottom tabs in a floating glass bar over the page. Uses translucency on Android 13 and earlier.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(sharedGlassNavigationExtensionPatch, pepperNavigationBarExtensionPatch, pepperAccentExtensionPatch)

    execute {
        mutableClassDefBy(FLOATING_BAR_SETTING_CLASS).fillFloatingBarSettings(
            "$EXTENSION_CLASS->preferences(Landroid/content/Context;)Landroid/content/SharedPreferences;",
            "floating_navigation_bar_",
            "hx_pepper_ic_",
        )
        copyResources(
            "pepper",
            ResourceGroup("drawable", *SETTING_ICONS.map { "hx_pepper_ic_$it.xml" }.toTypedArray()),
            ResourceGroup("layout", "$PREVIEW_LAYOUT.xml"),
        )
        resourceFile("res/layout/$MAIN_LAYOUT.xml")
            .copyTo(resourceFile("res/layout/$GLASS_MAIN_LAYOUT.xml", false), overwrite = true)
        val layoutIds = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
            listOf(PREVIEW_LAYOUT, GLASS_MAIN_LAYOUT).forEach { publicIds.createPublicId("layout", it) }
            publicIds.getDefinedIds()
        }
        mutableClassDefBy(PREVIEW_CLASS).apply {
            replaceStub(
                "previewLayoutId",
                1,
                """
                    const v0, ${layoutIds.getValue("layout" to PREVIEW_LAYOUT)}
                    return v0
                """,
            )
            replaceResourceIdStubs(ResourceType.DIMEN, mapOf("barHeightId" to "design_bottom_navigation_height"))
        }
        document("res/layout/$GLASS_MAIN_LAYOUT.xml").use { document ->
            val navigation = document.getElementsByTagName("*")
                .findElementByAttributeValueOrThrow("android:id", "@id/bottom_navigation_view")
            val column = navigation.parentNode as Element
            val content = document.getElementsByTagName("*")
                .findElementByAttributeValueOrThrow("android:id", "@id/coordinator_layout")
            content.setAttribute("android:layout_height", "match_parent")
            content.removeAttribute("android:layout_weight")
            column.removeAttribute("android:orientation")
            document.renameNode(column, null, "FrameLayout")
            val wrapper = document.createElement(NAVIGATION_VIEW_TAG)
            wrapper.setAttribute("android:layout_width", "match_parent")
            wrapper.setAttribute("android:layout_height", "wrap_content")
            wrapper.setAttribute("android:layout_gravity", "bottom")
            wrapper.setAttribute("android:layout_marginStart", SIDE_MARGIN)
            wrapper.setAttribute("android:layout_marginEnd", SIDE_MARGIN)
            column.replaceChild(wrapper, navigation)
            wrapper.appendChild(navigation)
        }
        mutableClassDefBy(EXTENSION_CLASS).apply {
            replaceResourceIdStubs(ResourceType.ID, mapOf("contentId" to "activity_main_content"))
            replaceStub(
                "glassMainLayoutId",
                1,
                """
                    const v0, ${layoutIds.getValue("layout" to GLASS_MAIN_LAYOUT)}
                    return v0
                """,
            )
        }
        mutableClassDefBy(NAVIGATION_VIEW_CLASS).apply {
            replaceResourceIdStubs(
                ResourceType.ID,
                mapOf(
                    "sourceId" to "coordinator_layout",
                    "iconId" to "navigation_bar_item_icon_view",
                    "labelId" to "navigation_bar_item_labels_group",
                ),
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
        MainActivityOnCreateFingerprint.method.apply {
            val layoutIndex = indexOfFirstLiteralInstructionOrThrow(resourceId(ResourceType.LAYOUT, MAIN_LAYOUT))
            val layout = getInstruction<OneRegisterInstruction>(layoutIndex).registerA
            addInstructions(
                layoutIndex + 1,
                """
                    invoke-static { p0, v$layout }, $EXTENSION_CLASS->mainLayout(Landroid/content/Context;I)I
                    move-result v$layout
                """,
            )
            val navigationIndex = indexOfFirstLiteralInstructionOrThrow(
                resourceId(ResourceType.ID, "bottom_navigation_view"),
            )
            val insetsIndex = indexOfFirstInstructionOrThrow(navigationIndex) {
                val reference = (this as? ReferenceInstruction)?.reference as? MethodReference
                opcode == Opcode.INVOKE_STATIC && reference?.returnType == "V" &&
                    reference.parameterTypes.size == 2 && reference.parameterTypes.first().toString() == VIEW
            }
            val view = getInstruction<FiveRegisterInstruction>(insetsIndex).registerC
            addInstruction(insetsIndex + 1, "invoke-static { v$view }, $EXTENSION_CLASS->attach($VIEW)V")
        }
    }
    finalize {
        mutableClassDefByOrNull(PATCHES_SETTINGS_CLASS)?.let(::addNavigationSection)
    }
}

private fun addNavigationSection(menu: MutableClass) {
    val content = menu.methods.single { it.name == CONTENT_METHOD && it.parameterTypes.isEmpty() }
    menu.methods.remove(content)
    menu.methods.add(
        ImmutableMethod(
            menu.type,
            DIALOG_CONTENT_METHOD,
            content.parameters,
            content.returnType,
            AccessFlags.PRIVATE.value,
            content.annotations,
            content.hiddenApiRestrictions,
            content.implementation,
        ).toMutable(),
    )
    menu.addMethod(
        CONTENT_METHOD,
        emptyList(),
        content.returnType,
        content.accessFlags,
        3,
        """
            invoke-direct { p0 }, ${menu.type}->$DIALOG_CONTENT_METHOD()${content.returnType}
            move-result-object v0
            move-object v1, v0
            check-cast v1, $VIEW_GROUP
            invoke-static { v1, p0 }, $SECTION_CLASS->addTo($VIEW_GROUP$MENU_BASE_CLASS)V
            return-object v0
        """,
    )
}
