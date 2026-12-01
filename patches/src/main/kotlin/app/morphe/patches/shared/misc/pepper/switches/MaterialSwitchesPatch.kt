/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.switches

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.util.findElementByAttributeValueOrThrow
import org.w3c.dom.Element

private const val THUMB = "hx_pepper_switch_thumb"
private const val TRACK = "hx_pepper_switch_track"
private const val ANDROID = "http://schemas.android.com/apk/res/android"
private const val CHECK = "M8,12l2.5,2.5L16,9"
private const val CLOSE = "M9,9l6,6M15,9l-6,6"

@Suppress("unused")
val materialSwitchesPatch: Patch = patch(
    name = "Material 3 switches",
    description = "Styles settings switches with a Material 3 track and check and close icons.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch)

    execute {
        writeDrawable(THUMB, switchSelector(THUMB))
        writeDrawable("${THUMB}_on", thumb("@color/static_text_neutral_inverted_primary", "@color/static_bg_accent_brand_primary", CHECK))
        writeDrawable("${THUMB}_off", thumb("@color/graphic_neutral_secondary", "@color/text_neutral_inverted_primary", CLOSE))
        writeDrawable("${THUMB}_disabled", thumb("@color/graphic_neutral_secondary", null, null, alpha = "0.38"))
        writeDrawable(TRACK, switchSelector(TRACK))
        writeDrawable("${TRACK}_on", track("@color/static_bg_accent_brand_primary"))
        writeDrawable("${TRACK}_off", track("@color/bg_neutral_secondary", "@color/graphic_neutral_secondary"))
        writeDrawable("${TRACK}_disabled", track("@color/bg_neutral_secondary", "@color/border_neutral_primary"))

        document("res/values/styles.xml").use { document ->
            val style = document.getElementsByTagName("style").findElementByAttributeValueOrThrow("name", "Pepper.Switch")
            val attributes = mapOf(
                "android:thumb" to "@drawable/$THUMB",
                "track" to "@drawable/$TRACK",
                "thumbTint" to "@null",
                "trackTint" to "@null",
                "switchMinWidth" to "52dp",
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

        mapOf(
            "preference_widget_switch_compat" to "androidx.appcompat.widget.SwitchCompat",
            "preference_widget_switch" to "Switch",
            "row_two_part_preference_switch_widget" to "androidx.appcompat.widget.SwitchCompat",
        ).forEach { (layout, tag) ->
            document("res/layout/$layout.xml").use { document ->
                val switch = document.getElementsByTagName(tag).let {
                    if (it.length != 1) throw PatchException("Expected one switch in $layout.xml")
                    it.item(0) as Element
                }
                switch.setAttribute("style", "@style/Pepper.Switch")
            }
        }
        markPatchApplied("material3Switches", materialSwitchesPatch)
    }
}

private fun writeDrawable(name: String, xml: String) {
    resourceFile("res/drawable/$name.xml").writeText(xml.trimIndent())
}

private fun switchSelector(name: String) = """
    <selector xmlns:android="$ANDROID">
        <item android:state_enabled="false" android:drawable="@drawable/${name}_disabled" />
        <item android:state_checked="true" android:drawable="@drawable/${name}_on" />
        <item android:drawable="@drawable/${name}_off" />
    </selector>
"""

private fun thumb(fill: String, ink: String?, icon: String?, alpha: String = "1") = """
    <vector xmlns:android="$ANDROID" android:width="24dp" android:height="24dp"
        android:viewportWidth="24" android:viewportHeight="24" android:alpha="$alpha">
        <path android:fillColor="$fill" android:pathData="M12,1a11,11 0,1 0,0 22a11,11 0,1 0,0 -22" />
        ${if (ink != null && icon != null) """
        <path android:strokeColor="$ink" android:strokeWidth="2" android:strokeLineCap="round"
            android:strokeLineJoin="round" android:pathData="$icon" />
        """ else ""}
    </vector>
"""

private fun track(fill: String, border: String? = null) = """
    <shape xmlns:android="$ANDROID" android:shape="rectangle">
        <size android:width="52dp" android:height="32dp" />
        <corners android:radius="16dp" />
        <padding android:left="2dp" android:right="2dp" />
        <solid android:color="$fill" />
        ${border?.let { """<stroke android:width="2dp" android:color="$it" />""" }.orEmpty()}
    </shape>
"""
