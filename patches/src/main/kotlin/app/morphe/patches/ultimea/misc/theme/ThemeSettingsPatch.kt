/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ultimea.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.getReference
import app.morphe.patches.ultimea.misc.settings.patchesSettingsPatch
import app.morphe.patches.ultimea.misc.settings.FlutterInitFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.shared.misc.extension.ultimeaDarkThemeExtensionPatch

private const val THEME_ARTWORK_CLASS = "Lapp/hxreborn/extension/ultimea/theme/ThemeArtwork;"
internal const val THEME_SETTINGS_CLASS = "Lapp/hxreborn/extension/ultimea/theme/ThemeSettings;"

internal val themeSettingsPatch = patch {
    dependsOn(ultimeaDarkThemeExtensionPatch)
    dependsOn(patchesSettingsPatch)

    execute {
        FlutterInitFingerprint.method.addInstructions(0,
            "invoke-static { p1 }, $THEME_SETTINGS_CLASS->prepare(Landroid/content/Context;)V")
        val brightness = PlatformBrightnessFingerprint.match()
        val (_, putBrightness) = brightness.instructionMatches
        val brightnessRegister = putBrightness.getInstruction<com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction>().registerE
        brightness.method.addInstructions(putBrightness.index, "const-string v$brightnessRegister, \"dark\"")
        val imageDecoder = ImageDecoderFingerprint.method
        val headerCallback = ImageHeaderCallbackFingerprint.method
        mutableClassDefBy(THEME_ARTWORK_CLASS).replaceStub("onHeader", 4,
            "invoke-static { p0, p1, p2, p3 }, $headerCallback\nreturn-void")
        imageDecoder.addInstructions(0,
            "invoke-static { p0, p1, p2 }, $THEME_ARTWORK_CLASS->decodeHero(Ljava/nio/ByteBuffer;J)Landroid/graphics/Bitmap;\n" +
                "move-result-object t0\nif-eqz t0, :stock_decoder\nreturn-object t0",
            ExternalLabel("stock_decoder", imageDecoder.getInstruction(0)))
        val systemBarStyle = SystemBarStyleFingerprint.method
        val jsonParameter = systemBarStyle.parameterTypes.indexOf("Lorg/json/JSONObject;")
        check(jsonParameter >= 0) { "The Flutter system bar parser has no JSON argument" }
        val parameter = jsonParameter + if (systemBarStyle.accessFlags and AccessFlags.STATIC.value != 0) 0 else 1
        systemBarStyle.addInstructions(0, "invoke-static { p$parameter }, $THEME_SETTINGS_CLASS->rewriteSystemBars(Lorg/json/JSONObject;)V")
        ActivityCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $THEME_SETTINGS_CLASS->initialize(Landroid/app/Activity;)V",
        )
        mutableClassDefBy("Lapp/hxreborn/extension/ultimea/settings/PatchesSettingsActivity;")
            .methods.single { it.name == "onCreate" }.addInstructions(0,
                "invoke-static { p0 }, $THEME_SETTINGS_CLASS->initialize(Landroid/app/Activity;)V")
        val style = mutableClassDefBy("Lapp/hxreborn/extension/ultimea/settings/SettingsStyle;")
        style.replaceStub("darkThemeApplied", 1, "const/4 v0, 0x1\nreturn v0")
        style.replaceStub("themedPageBackground", 1,
            "invoke-static {}, $THEME_SETTINGS_CLASS->pageBackground()I\nmove-result v0\nreturn v0")
        val content = mutableClassDefBy("Lapp/hxreborn/extension/ultimea/settings/PatchesSettingsActivity;")
            .methods.single { it.name == "createContent" }
        val instructions = content.implementation!!.instructions.toList()
        val cardCall = instructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction && instruction.reference is MethodReference &&
                instruction.getReference<MethodReference>()!!.definingClass in setOf(
                    "Lapp/hxreborn/extension/ultimea/settings/SettingsRows;",
                    "Lapp/hxreborn/extension/shared/patchesmenu/SettingsRows;",
                ) &&
                instruction.getReference<MethodReference>()!!.name == "card"
        }
        check(cardCall >= 0) { "Could not find the patches menu App card" }
        val cardResult = cardCall + 1
        val cardRegister = content.getInstruction<OneRegisterInstruction>(cardResult).registerA
        content.addInstructions(
            cardResult + 1,
            "move-object/from16 t0, p0\ninvoke-static { t0, v$cardRegister }, $THEME_SETTINGS_CLASS->addMenuRow(Landroid/app/Activity;Landroid/widget/LinearLayout;)V",
        )
    }
}
