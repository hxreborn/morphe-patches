/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.switches

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.extendWithLicensed
import app.morphe.patches.shared.misc.pepper.copyResourceVariant
import app.morphe.patches.shared.misc.pepper.fillVariantStub
import app.morphe.patches.shared.misc.pepper.initializeAtLaunch
import app.morphe.patches.shared.misc.pepper.registerResourceVariants
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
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
    extendWithLicensed("extensions/hxreborn/pepper-material-switches.mpe")
}

@Suppress("unused")
val materialSwitchesPatch: Patch = patch(
    name = "Material 3 switches",
    description = "Styles in-app switches as Material 3 switches.",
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
        ).filterKeys { resourceFile("res/layout/$it.xml").exists() }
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
                invoke-static { v$layout }, $MATERIAL_SWITCHES->widgetLayout(I)I
                move-result v$layout
            """,
        )
        restyleComposeSwitches()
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

private fun restyleComposeSwitches() {
    val switch = ComposeSwitchFingerprint.match()
    val (travel, _, padding, width, height) = switch.instructionMatches
    passLiteralsThrough(
        switch.method,
        travel.index to "$MATERIAL_SWITCHES->thumbTravelDp(F)F",
        width.index to "$MATERIAL_SWITCHES->trackWidthDp(F)F",
        height.index to "$MATERIAL_SWITCHES->trackHeightDp(F)F",
    )

    val track = ComposeSwitchTrackFingerprint.match()
    passLiteralsThrough(
        track.method,
        track.instructionMatches[0].index to "$MATERIAL_SWITCHES->trackWidthDp(F)F",
        track.instructionMatches[1].index to "$MATERIAL_SWITCHES->trackHeightDp(F)F",
    )

    val colors = switch.method.parameterTypes[5].toString()
    val thumb = composeSwitchThumbFingerprint(switch.classDef.type, colors).match()
    restyleThumbAndTrack(thumb, colors, padding.methodReference)
}

private fun restyleThumbAndTrack(thumb: Match, colors: String, padding: MethodReference) {
    val method = thumb.method
    val matches = thumb.instructionMatches
    val trackFields = matches.take(SWITCH_STATE_COLORS).map { it.fieldReference }
    val trackColorInit = matches[SWITCH_STATE_COLORS]
    val canvas = matches[SWITCH_STATE_COLORS + 1]
    val thumbFields = matches.drop(SWITCH_STATE_COLORS + 2).take(SWITCH_STATE_COLORS).map { it.fieldReference }
    val (thumbColorInit, thumbSize, thumbSizeCall, shapeLoad, shadow) = matches.drop(2 * SWITCH_STATE_COLORS + 2)
    val shadowCall = shadow.instruction as FiveRegisterInstruction
    val modifier = shadow.methodReference.returnType
    val shape = shadow.methodReference.parameterTypes[2].toString()
    val circleShape = shapeLoad.fieldReference
    val border = borderFingerprint(modifier, shape).originalMethod

    val switches = mutableClassDefBy(MATERIAL_SWITCHES)
    val trackColorBridge = switches.addStaticMethod(
        name = "composeTrackColor",
        parameters = listOf("Z", "Z", colors, "J"),
        returnType = "J",
        registers = 11,
        smali = """
            move v0, p0
            move v1, p1
            move-wide v2, p3
            iget-wide v4, p2, ${descriptor(thumbFields[0])}
            invoke-static/range { v0 .. v5 }, $MATERIAL_SWITCHES->trackColor(ZZJJ)J
            move-result-wide v0
            return-wide v0
        """,
    )
    val thumbColorBridge = switches.addStaticMethod(
        name = "composeThumbColor",
        parameters = listOf("Z", "Z", colors, "J"),
        returnType = "J",
        registers = 13,
        smali = """
            move v0, p0
            move v1, p1
            move-wide v2, p3
            iget-wide v4, p2, ${descriptor(thumbFields[1])}
            iget-wide v6, p2, ${descriptor(trackFields[1])}
            invoke-static/range { v0 .. v7 }, $MATERIAL_SWITCHES->thumbColor(ZZJJJ)J
            move-result-wide v0
            return-wide v0
        """,
    )
    val outlineBridge = switches.addStaticMethod(
        name = "composeTrackOutline",
        parameters = listOf(modifier, "Z", "Z", colors),
        returnType = modifier,
        registers = 10,
        smali = """
            invoke-static {}, $MATERIAL_SWITCHES->isEnabled()Z
            move-result v0
            if-eqz v0, :stock
            move v0, p1
            move v1, p2
            iget-wide v2, p3, ${descriptor(trackFields[1])}
            iget-wide v4, p3, ${descriptor(thumbFields[3])}
            invoke-static/range { v0 .. v5 }, $MATERIAL_SWITCHES->outlineColor(ZZJJ)J
            move-result-wide v2
            invoke-static {}, $MATERIAL_SWITCHES->trackOutlineDp()F
            move-result v1
            sget-object v4, ${descriptor(circleShape)}
            invoke-static { p0, v1, v2, v3, v4 }, ${descriptor(border)}
            move-result-object p0
            :stock
            return-object p0
        """,
    )
    val thumbInsetBridge = switches.addStaticMethod(
        name = "composeThumbInset",
        parameters = listOf(modifier, "Z"),
        returnType = modifier,
        registers = 3,
        smali = """
            invoke-static {}, $MATERIAL_SWITCHES->isEnabled()Z
            move-result v0
            if-eqz v0, :stock
            invoke-static { p1 }, $MATERIAL_SWITCHES->thumbInsetDp(Z)F
            move-result v0
            invoke-static { p0, v0 }, ${descriptor(padding)}
            move-result-object p0
            :stock
            return-object p0
        """,
    )

    method.addInstructions(
        shadow.index,
        """
            invoke-static { v${shadowCall.registerD} }, $MATERIAL_SWITCHES->thumbElevationDp(F)F
            move-result v${shadowCall.registerD}
        """,
    )
    val thumbModifier = method.getInstruction<OneRegisterInstruction>(thumbSizeCall.index + 1).registerA
    method.addInstructions(
        thumbSizeCall.index + 2,
        """
            move-object/from16 t0, v$thumbModifier
            move/from16 t1, p0
            invoke-static/range { t0 .. t1 }, $thumbInsetBridge
            move-result-object v$thumbModifier
        """,
    )
    passLiteralsThrough(method, thumbSize.index to "$MATERIAL_SWITCHES->trackHeightDp(F)F")
    replaceColor(method, thumbColorInit, thumbColorBridge)
    val trackModifier = (canvas.instruction as FiveRegisterInstruction).registerE
    method.addInstructions(
        canvas.index,
        """
            move-object/from16 t0, v$trackModifier
            move/from16 t1, p0
            move/from16 t2, p1
            move-object/from16 t3, p2
            invoke-static/range { t0 .. t3 }, $outlineBridge
            move-result-object v$trackModifier
        """,
    )
    replaceColor(method, trackColorInit, trackColorBridge)
}

private fun replaceColor(method: MutableMethod, colorInit: Match.InstructionMatch, bridge: String) {
    val color = (colorInit.instruction as FiveRegisterInstruction).registerD
    method.addInstructions(
        colorInit.index,
        """
            move/from16 t0, p0
            move/from16 t1, p1
            move-object/from16 t2, p2
            move-wide/from16 t3, v$color
            invoke-static/range { t0 .. t4 }, $bridge
            move-result-wide v$color
        """,
    )
}

private fun passLiteralsThrough(
    method: MutableMethod,
    vararg literals: Pair<Int, String>,
) {
    literals.sortedByDescending { it.first }.forEach { (index, target) ->
        val register = method.getInstruction<OneRegisterInstruction>(index).registerA
        method.addInstructions(
            index + 1,
            """
                invoke-static { v$register }, $target
                move-result v$register
            """,
        )
    }
}
