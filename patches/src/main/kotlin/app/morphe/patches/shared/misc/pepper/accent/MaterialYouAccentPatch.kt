/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.accent

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.sharedActivityCallbacksAdapterExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedColorResourceTableExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesMenuExtensionPatch
import app.morphe.patches.shared.misc.pepper.privacy.PepperApplicationOnCreateFingerprint
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val MATERIAL_YOU_ACCENT = "Lapp/hxreborn/extension/pepper/MaterialYouAccent;"
private const val PATCHES_MENU = "Lapp/hxreborn/extension/pepper/PatchesMenu;"
private const val PATCHES_SETTINGS = "Lapp/hxreborn/extension/pepper/PatchesSettingsDialog;"
private const val PATCHES_SETTINGS_STYLE = "Lapp/hxreborn/extension/pepper/PatchesSettingsStyle;"
private const val ACCENT_ICON = "hx_pepper_ic_accent.xml"
private const val PREFERENCE_KEY = "hx_pepper_patches"
private const val ANDROID = "http://schemas.android.com/apk/res/android"

private val brandSurfaces = mapOf(
    "bg_accent_brand_muted" to listOf(50 to 900, 100 to 800, 200 to 700),
    "bg_accent_brand_primary" to listOf(600 to 700, 700 to 600, 800 to 500),
    "bg_accent_brand_secondary" to listOf(700 to 800, 800 to 700, 900 to 600),
    "bg_accent_brand_tertiary" to listOf(800 to 900, 900 to 800, 1000 to 700),
    "bg_accent_brand_quaternary" to listOf(900 to 1000, 1000 to 900, 1000 to 800),
)
private val foregroundRoles = listOf(600 to 200, 700 to 300, 800 to 400)
private val interactions = listOf("", "_hover", "_pressed")
private val colorRoles = brandSurfaces +
    mapOf(
        "bg_accent_link" to brandSurfaces.getValue("bg_accent_brand_primary"),
        "bg_accent_link_muted" to brandSurfaces.getValue("bg_accent_brand_muted"),
    ) + listOf("border", "graphic", "text").flatMap { role ->
        listOf("brand", "price", "link").map { accent -> "${role}_accent_$accent" to foregroundRoles }
    }

internal val pepperAccentExtensionPatch = patch {
    dependsOn(sharedPatchesMenuExtensionPatch, sharedColorResourceTableExtensionPatch,
        sharedActivityCallbacksAdapterExtensionPatch)
    extendWith("extensions/hxreborn/pepper-accent.mpe")
}

@Suppress("unused")
val materialYouAccentPatch = patch(
    name = "Material You accent",
    description = "Adds an accent colour setting to use your system palette on Android 12 and later.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(pepperAccentExtensionPatch)

    execute {
        addSettingsEntry()
        hookPreferenceClick()
        resolveMenuResources()
        resolvePalette()
        PepperApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $MATERIAL_YOU_ACCENT->initialize(Landroid/app/Application;)V",
        )
    }
}

private fun addSettingsEntry() {
    document("res/xml/preferences_dark_mode.xml").use { document ->
        val darkMode = document.getElementsByTagName("androidx.preference.ListPreference")
            .findElementByAttributeValueOrThrow("android:key", "@string/preferences_application_default_night_mode_key")
        val item = document.createElement("Preference").apply {
            setAttributeNS(ANDROID, "android:key", PREFERENCE_KEY)
            setAttributeNS(ANDROID, "android:title", "hxreborn patches")
            setAttributeNS(ANDROID, "android:icon", "@drawable/ic_settings")
            setAttributeNS(ANDROID, "android:layout", darkMode.getAttributeNS(ANDROID, "layout"))
            setAttributeNS(ANDROID, "android:persistent", "false")
        }
        darkMode.parentNode.insertBefore(item, darkMode.nextSibling)
    }
}

private fun hookPreferenceClick() {
    val key = PreferenceKeyFingerprint.instructionMatches.first().instruction.getReference<FieldReference>()!!
    val match = PreferenceClickFingerprint.match()
    val context = match.classDef.fields.single { it.type == CONTEXT }
    val (click, registerCopies) = match.method.addFreeRegisters(2)
    val afterClick = match.instructionMatches.first().index + 1 + registerCopies
    click.addInstructionsWithLabels(
        afterClick,
        """
            move-object/from16 v0, p0
            iget-object v1, v0, ${descriptor(key)}
            iget-object v0, v0, ${descriptor(context)}
            invoke-static { v1, v0 }, $PATCHES_MENU->openPreference(Ljava/lang/String;$CONTEXT)Z
            move-result v0
            if-eqz v0, :stock
            return-void
        """,
        ExternalLabel("stock", click.getInstruction(afterClick)),
    )
}

private fun resolveMenuResources() {
    copyResources("pepper", ResourceGroup("drawable", ACCENT_ICON))
    mutableClassDefBy(PATCHES_SETTINGS_STYLE).apply {
        replaceResourceIdStubs(
            ResourceType.COLOR,
            mapOf(
                "pageColorId" to "bg_base_secondary",
                "cardColorId" to "bg_neutral_primary",
                "dividerColorId" to "border_neutral_primary",
                "textColorId" to "text_neutral_primary",
                "summaryColorId" to "text_neutral_secondary",
                "accentColorId" to "graphic_accent_brand",
            ),
        )
        replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("backIconId" to "ic_arrow_back_black_24"))
    }
    mutableClassDefBy(PATCHES_SETTINGS).replaceResourceIdStubs(
        ResourceType.STRING,
        mapOf("navigateUpId" to "abc_action_bar_up_description"),
    )
}

private fun resolvePalette() {
    val entries = listOf("", "static_").flatMap { prefix ->
        colorRoles.flatMap { (role, tones) ->
            interactions.zip(tones).flatMap { (state, tone) ->
                listOf(resourceId(ResourceType.COLOR, "$prefix$role$state").toInt(), tone.first, tone.second)
            }
        }
    }
    mutableClassDefBy(MATERIAL_YOU_ACCENT).replaceStub(
        "paletteEntries",
        1,
        """
            const v0, ${entries.size}
            new-array v0, v0, [I
            fill-array-data v0, :palette
            return-object v0
            :palette
            .array-data 4
                ${entries.joinToString("\n")}
            .end array-data
        """,
    )
}
