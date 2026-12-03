/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.switches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.copyResourceVariant
import app.morphe.patches.shared.misc.pepper.fillVariantStub
import app.morphe.patches.shared.misc.pepper.initializeAtLaunch
import app.morphe.patches.shared.misc.pepper.registerResourceVariants
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import org.w3c.dom.Element

private const val THUMB = "hx_pepper_switch_thumb"
private const val TRACK = "hx_pepper_switch_track"
private const val ANDROID = "http://schemas.android.com/apk/res/android"
private const val ON_THUMB = "@color/static_graphic_neutral_inverted_primary"
private const val ACCENT = "@color/static_bg_accent_brand_primary"
private const val OUTLINE = "@color/graphic_neutral_secondary"
private const val OFF_TRACK = "@color/bg_neutral_secondary"
private const val SWITCH_DRAWABLE_PADDING = "7dp"
private const val CHECK = "M12,16l2.5,2.5L20,13"
private const val CLOSE = "M13,13l6,6M19,13l-6,6"
private const val MATERIAL_SWITCHES = "Lapp/hxreborn/extension/pepper/switches/MaterialSwitches;"
private const val STOCK_STYLE = "Pepper.Switch"
private const val MATERIAL_STYLE = "hx_pepper_switch_material3"

private val materialSwitchesExtensionPatch = patch {
    extendWith("extensions/hxreborn/pepper-material-switches.mpe")
}

@Suppress("unused")
val materialSwitchesPatch: Patch = patch(
    name = "Material 3 switches",
    description = "Styles settings switches with a Material 3 track and check and close icons.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch, materialSwitchesExtensionPatch)

    execute {
        writeDrawable(THUMB, switchSelector(THUMB, pressed = true))
        writeDrawable("${THUMB}_on", thumb(checked = true))
        writeDrawable("${THUMB}_off", thumb(checked = false))
        writeDrawable("${THUMB}_pressed_on", thumb(checked = true, pressed = true))
        writeDrawable("${THUMB}_pressed_off", thumb(checked = false, pressed = true))
        writeDrawable("${THUMB}_disabled", thumb(checked = false, enabled = false))
        writeDrawable(TRACK, switchSelector(TRACK))
        writeDrawable("${TRACK}_on", track(ACCENT))
        writeDrawable("${TRACK}_off", track(OFF_TRACK, OUTLINE))
        writeDrawable("${TRACK}_disabled", track(OFF_TRACK, "@color/border_neutral_primary"))

        document("res/values/styles.xml").use { document ->
            val stockStyle = document.getElementsByTagName("style").findElementByAttributeValueOrThrow("name", STOCK_STYLE)
            val style = document.createElement("style").apply {
                setAttribute("name", MATERIAL_STYLE)
                setAttribute("parent", "@style/$STOCK_STYLE")
            }
            stockStyle.parentNode.appendChild(style)
            val attributes = mapOf(
                "android:thumb" to "@drawable/$THUMB",
                "track" to "@drawable/$TRACK",
                "thumbTint" to "@null",
                "trackTint" to "@null",
                "switchMinWidth" to "@dimen/mtrl_switch_track_width",
                "splitTrack" to "false",
                "showText" to "false",
            )
            attributes.forEach { (name, value) ->
                val names = if (name.startsWith("android:")) listOf(name) else listOf(name, "android:$name")
                names.forEach { attribute ->
                    style.appendChild(document.createElement("item").apply {
                        setAttribute("name", attribute)
                        textContent = value
                    })
                }
            }
        }

        val switchTags = mapOf(
            "preference_widget_switch_compat" to "androidx.appcompat.widget.SwitchCompat",
            "preference_widget_switch" to "Switch",
            "row_two_part_preference_switch_widget" to "androidx.appcompat.widget.SwitchCompat",
        )
        val layouts = switchTags.keys.associateWith { "hx_pepper_${it}_material3" }
        switchTags.forEach { (layout, tag) ->
            val material = layouts.getValue(layout)
            copyResourceVariant(ResourceType.LAYOUT, layout, material)
            document("res/layout/$material.xml").use { document ->
                val switch = document.getElementsByTagName(tag).let {
                    if (it.length != 1) throw PatchException("Expected one switch in $layout.xml")
                    it.item(0) as Element
                }
                switch.setAttribute("style", "@style/$MATERIAL_STYLE")
                switch.setAttributeNS(ANDROID, "android:background", "@null")
            }
        }
        fillVariantStub(MATERIAL_SWITCHES, "materialWidgetLayout", registerResourceVariants(mapOf(ResourceType.LAYOUT to layouts)))
        val inflate = PreferenceWidgetInflateFingerprint.match()
        val call = inflate.instructionMatches.last()
        val layout = (call.instruction as FiveRegisterInstruction).registerD
        inflate.method.addInstructions(
            call.index,
            """
                invoke-static/range { v$layout .. v$layout }, $MATERIAL_SWITCHES->widgetLayout(I)I
                move-result v$layout
            """,
        )
        initializeAtLaunch(MATERIAL_SWITCHES)
        copyResources("pepper", ResourceGroup("drawable", "hx_pepper_ic_toggle_on.xml"))
        markPatchApplied("material3Switches", materialSwitchesPatch, withDescription = true)
    }
}

private fun writeDrawable(name: String, xml: String) {
    resourceFile("res/drawable/$name.xml").writeText(xml.trimIndent())
}

private fun switchSelector(name: String, pressed: Boolean = false) = """
    <layer-list xmlns:android="$ANDROID"
        android:paddingLeft="$SWITCH_DRAWABLE_PADDING" android:paddingRight="$SWITCH_DRAWABLE_PADDING">
        <item>
            <selector>
                <item android:state_enabled="false" android:drawable="@drawable/${name}_disabled" />
                ${if (pressed) """
                <item android:state_pressed="true" android:state_checked="true" android:drawable="@drawable/${name}_pressed_on" />
                <item android:state_pressed="true" android:drawable="@drawable/${name}_pressed_off" />
                """ else ""}
                <item android:state_checked="true" android:drawable="@drawable/${name}_on" />
                <item android:drawable="@drawable/${name}_off" />
            </selector>
        </item>
    </layer-list>
"""

private fun thumb(checked: Boolean, pressed: Boolean = false, enabled: Boolean = true): String {
    val shape = when {
        pressed -> "pressed"
        checked -> "checked"
        else -> "unchecked"
    }
    val fill = if (checked) ON_THUMB else OUTLINE
    val iconColor = if (checked) ACCENT else OFF_TRACK
    val iconPath = if (checked) CHECK else CLOSE
    return """
        <vector xmlns:android="$ANDROID" android:width="@dimen/mtrl_switch_thumb_size"
            android:height="@dimen/mtrl_switch_thumb_size"
            android:viewportWidth="@integer/mtrl_switch_thumb_viewport_size"
            android:viewportHeight="@integer/mtrl_switch_thumb_viewport_size"
            android:alpha="${if (enabled) "1" else "0.38"}">
            <path android:fillColor="$fill" android:pathData="@string/mtrl_switch_thumb_path_$shape" />
            ${if (enabled) """
            <path android:strokeColor="$iconColor" android:strokeWidth="2" android:strokeLineCap="round"
                android:strokeLineJoin="round" android:pathData="$iconPath" />
            """ else ""}
        </vector>
    """
}

private fun track(fill: String, border: String? = null) = """
    <shape xmlns:android="$ANDROID" android:shape="rectangle">
        <size android:width="@dimen/mtrl_switch_track_width" android:height="@dimen/mtrl_switch_track_height" />
        <corners android:radius="16dp" />
        <solid android:color="$fill" />
        ${border?.let { """<stroke android:width="2dp" android:color="$it" />""" }.orEmpty()}
    </shape>
"""
