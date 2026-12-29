/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.deepseek.misc.settings.MainActivityCreateFingerprint
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekThemeExtensionPatch
import app.morphe.patches.shared.misc.hostedcomponents.addStyle
import app.morphe.patches.shared.misc.hostedcomponents.replaceThemeStub
import app.morphe.patches.shared.misc.proton.indexOfLastWriteOrNull
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.util.adoptChild
import app.morphe.util.findElementByAttributeValueOrThrow
import app.morphe.util.getNode
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import kotlin.math.abs

private const val AMOLED_THEME_CLASS = "Lapp/hxreborn/extension/deepseek/theme/AmoledTheme;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

private const val COLORS = "res/values/colors.xml"

private const val NIGHT_COLORS = "res/values-night/colors.xml"

private const val STYLES = "res/values/styles.xml"

private const val SPLASH_STYLES = "res/values-v31/styles.xml"

private const val SPLASH_STYLE = "Theme.DeepSeek"

private const val STOCK_SPLASH_STYLE = "HxDeepSeekStockSplash"

private const val STOCK_SPLASH_COLOR = "@color/splashscreenBackground"

private const val SPLASH_ITEM = "android:windowSplashScreenBackground"

private const val SPLASH_COLOR_NAME = "hx_deepseek_splash_background"

private const val STOCK_SPLASH = "#ffffffff"

private const val BLACK = "#ff000000"

private const val PALETTE_CONSTRUCTOR_PARAMETER_COUNT = 10

private const val BACKGROUND_ARGUMENT = 2

private const val BACKGROUND_ARGB = 0xFF0F0F0FL

private const val PACKED_COLOR_SHIFT = 32

private const val LOW_WORD_MASK = 0xFFFFFFFFL

private const val OBJECT_REGISTER_COUNT = 1

private const val WIDE_REGISTER_COUNT = 2

private fun Long.toArgb() = if (this and LOW_WORD_MASK == 0L) this ushr PACKED_COLOR_SHIFT else this

private fun Long.toSmaliLiteral() = "${if (this < 0) "-" else ""}0x${abs(this).toString(16)}L"

private fun staticArgb(field: FieldReference): Long? {
    val initializer = classDefBy(field.definingClass).methods.single { it.name == "<clinit>" }
    val instructions = initializer.implementation!!.instructions
    val store = instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.SPUT_WIDE && instruction.getReference<FieldReference>()?.let {
            it.definingClass == field.definingClass && it.name == field.name
        } == true
    }
    if (store < 0) return null
    return initializer.argbWrittenTo((instructions.elementAt(store) as OneRegisterInstruction).registerA, store)
}

private fun Method.argbWrittenTo(register: Int, before: Int): Long? {
    val index = indexOfLastWriteOrNull(register, before) ?: return null
    val instructions = implementation!!.instructions
    val instruction = instructions.elementAt(index)
    return when (instruction.opcode) {
        Opcode.CONST_WIDE -> (instruction as WideLiteralInstruction).wideLiteral.toArgb()
        Opcode.SGET_WIDE -> instruction.getReference<FieldReference>()?.let(::staticArgb)
        Opcode.MOVE_RESULT_WIDE -> when (val call = instructions.elementAt(index - 1)) {
            is FiveRegisterInstruction -> argbWrittenTo(call.registerC, index - 1)
            is RegisterRangeInstruction -> argbWrittenTo(call.startRegister, index - 1)
            else -> null
        }
        else -> null
    }
}

private fun Instruction.reload(register: Int) = when (opcode) {
    Opcode.SGET_WIDE -> "sget-wide v$register, ${descriptor(getReference<FieldReference>()!!)}"
    Opcode.CONST_WIDE -> "const-wide v$register, ${(this as WideLiteralInstruction).wideLiteral.toSmaliLiteral()}"
    else -> throw PatchException("Dark palette background is loaded by $opcode, not a static field or a constant")
}

private fun addStockSplashStyle(): Long {
    val style = addStyle(STOCK_SPLASH_STYLE, "@style/$SPLASH_STYLE")
    document(STYLES).use { document ->
        document.getElementsByTagName("style")
            .findElementByAttributeValueOrThrow("name", STOCK_SPLASH_STYLE)
            .adoptChild("item") {
                setAttribute("name", SPLASH_ITEM)
                textContent = STOCK_SPLASH_COLOR
            }
    }
    return style
}

private val splashBackgroundPatch = patch {
    execute {
        mapOf(COLORS to STOCK_SPLASH, NIGHT_COLORS to BLACK).forEach { (file, value) ->
            document(file).use { document ->
                document.getNode("resources").adoptChild("color") {
                    setAttribute("name", SPLASH_COLOR_NAME)
                    textContent = value
                }
            }
        }
        document(SPLASH_STYLES).use { document ->
            document.getElementsByTagName("style")
                .findElementByAttributeValueOrThrow("name", SPLASH_STYLE)
                .getElementsByTagName("item")
                .findElementByAttributeValueOrThrow("name", SPLASH_ITEM)
                .textContent = "@color/$SPLASH_COLOR_NAME"
        }
    }
}

@Suppress("unused")
val amoledThemePatch: Patch = patch(
    name = "AMOLED dark theme",
    description = "Replaces the dark theme page background with pure black on the chat, drawer and welcome pages and " +
        "leaves in-app Settings pages dark grey. The dark launch screen is black too.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekThemeExtensionPatch, patchesSettingsPatch, splashBackgroundPatch)

    execute {
        markPatchApplied("amoledTheme", amoledThemePatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "selectLaunchScreen", AMOLED_THEME_CLASS, "selectLaunchScreen")
        mutableClassDefBy(AMOLED_THEME_CLASS).replaceThemeStub("stockSplashStyle", addStockSplashStyle())
        MainActivityCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $AMOLED_THEME_CLASS->selectLaunchScreen(Landroid/app/Activity;)V",
        )

        val (_, paletteCall) = ForceDarkPaletteFingerprint.match().instructionMatches
        val builder = paletteCall.getMethodCalled()
        val constructorIndex = builder.instructions.withIndex().single { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_DIRECT_RANGE && instruction.getReference<MethodReference>()?.let {
                it.name == "<init>" && it.parameterTypes.size == PALETTE_CONSTRUCTOR_PARAMETER_COUNT &&
                    it.parameterTypes.all { type -> type == "J" }
            } == true
        }.index

        val arguments = builder.getInstruction<RegisterRangeInstruction>(constructorIndex)
        val register = arguments.startRegister + OBJECT_REGISTER_COUNT + BACKGROUND_ARGUMENT * WIDE_REGISTER_COUNT
        val loadIndex = builder.indexOfLastWriteOrNull(register, constructorIndex)
            ?: throw PatchException("Nothing loads the dark palette background before the palette constructor")
        val argb = builder.argbWrittenTo(register, constructorIndex)
            ?: throw PatchException(
                "Cannot resolve the dark palette background in v$register before the palette constructor in ${builder.definingClass}->${builder.name}",
            )
        if (argb != BACKGROUND_ARGB) {
            throw PatchException(
                "Dark palette background in v$register is 0x${argb.toString(16)}, expected 0x${BACKGROUND_ARGB.toString(16)}",
            )
        }
        val load = builder.getInstruction(loadIndex)

        builder.addInstructions(constructorIndex + 1, load.reload(register))
        builder.addInstructions(
            constructorIndex,
            """
                invoke-static/range { v$register .. v${register + 1} }, $AMOLED_THEME_CLASS->background(J)J
                move-result-wide v$register
            """,
        )
    }
}
