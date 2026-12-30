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
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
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
import app.morphe.patches.shared.misc.smali.parameterRegisterNumber
import app.morphe.util.adoptChild
import app.morphe.util.findElementByAttributeValueOrThrow
import app.morphe.util.getNode
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import kotlin.math.abs

private const val AMOLED_THEME_CLASS = "Lapp/hxreborn/extension/deepseek/theme/AmoledTheme;"

private const val BACKGROUND_HOOK = "$AMOLED_THEME_CLASS->background(J)J"

private const val SETTINGS_PAGE_HOOK = "$AMOLED_THEME_CLASS->settingsPage(J)J"

private const val SETTINGS_CARD_HOOK = "$AMOLED_THEME_CLASS->settingsCard(J)J"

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

private const val CARD_ARGUMENT = 1

private const val CARD_ARGB = 0xFF292929L

private const val SETTINGS_PAGE_ARGUMENT = 6

private const val SETTINGS_PAGE_ARGB = 0xFF1E1E1EL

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

private fun Method.paletteArgument(constructorIndex: Int, argument: Int, expectedArgb: Long): Int {
    val call = implementation!!.instructions.elementAt(constructorIndex) as RegisterRangeInstruction
    val register = call.startRegister + OBJECT_REGISTER_COUNT + argument * WIDE_REGISTER_COUNT
    val argb = argbWrittenTo(register, constructorIndex)
        ?: throw PatchException("Cannot resolve dark palette color $argument in v$register in $definingClass->$name")
    if (argb != expectedArgb) {
        throw PatchException(
            "Dark palette color $argument is 0x${argb.toString(16)}, expected 0x${expectedArgb.toString(16)}",
        )
    }
    return register
}

private fun paletteField(constructor: MethodReference, argument: Int): FieldReference {
    val method = classDefBy(constructor.definingClass).methods.single {
        it.name == "<init>" && it.parameterTypes.size == PALETTE_CONSTRUCTOR_PARAMETER_COUNT
    }
    val implementation = method.implementation!!
    val firstArgument = implementation.registerCount - PALETTE_CONSTRUCTOR_PARAMETER_COUNT * WIDE_REGISTER_COUNT
    val register = firstArgument + argument * WIDE_REGISTER_COUNT
    return implementation.instructions.firstOrNull {
        it.opcode == Opcode.IPUT_WIDE && (it as TwoRegisterInstruction).registerA == register
    }?.getReference<FieldReference>()
        ?: throw PatchException("${constructor.definingClass} does not store palette color $argument")
}

private fun MutableMethod.hookColor(index: Int, register: Int, hook: String) = addInstructions(
    index,
    """
        invoke-static/range { v$register .. v${register + 1} }, $hook
        move-result-wide v$register
    """,
)

private fun MutableMethod.hookContainerColor() {
    val argument = parameterTypes.indexOfFirst { it == "J" }
    if (argument < 0) {
        throw PatchException("$definingClass->$name takes no container color")
    }
    hookColor(0, parameterRegisterNumber(argument), SETTINGS_PAGE_HOOK)
}

private fun MutableMethod.hookColorReads(field: FieldReference, hook: String) {
    val reads = instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.IGET_WIDE && instruction.getReference<FieldReference>() == field
    }
    if (reads.isEmpty()) {
        throw PatchException("$definingClass->$name does not read ${descriptor(field)}")
    }
    reads.asReversed().forEach { (index, instruction) ->
        hookColor(index + 1, (instruction as TwoRegisterInstruction).registerA, hook)
    }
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
    description = "Replaces the dark theme page background with pure black on the chat, drawer, welcome and Settings " +
        "pages, with dark grey cards in Settings. The dark launch screen is black too.",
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
        val (constructorIndex, constructorCall) = builder.instructions.withIndex().single { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_DIRECT_RANGE && instruction.getReference<MethodReference>()?.let {
                it.name == "<init>" && it.parameterTypes.size == PALETTE_CONSTRUCTOR_PARAMETER_COUNT &&
                    it.parameterTypes.all { type -> type == "J" }
            } == true
        }

        val register = builder.paletteArgument(constructorIndex, BACKGROUND_ARGUMENT, BACKGROUND_ARGB)
        builder.paletteArgument(constructorIndex, CARD_ARGUMENT, CARD_ARGB)
        builder.paletteArgument(constructorIndex, SETTINGS_PAGE_ARGUMENT, SETTINGS_PAGE_ARGB)
        val paletteConstructor = constructorCall.getReference<MethodReference>()!!
        val pageField = paletteField(paletteConstructor, SETTINGS_PAGE_ARGUMENT)
        val cardField = paletteField(paletteConstructor, CARD_ARGUMENT)
        val loadIndex = builder.indexOfLastWriteOrNull(register, constructorIndex)
            ?: throw PatchException("Nothing loads the dark palette background before the palette constructor")
        val load = builder.getInstruction(loadIndex)

        builder.addInstructions(constructorIndex + 1, load.reload(register))
        builder.hookColor(constructorIndex, register, BACKGROUND_HOOK)

        ScaffoldFingerprint.method.hookContainerColor()
        listOf(
            AccountPageFingerprint,
            SettingsBackdropFingerprint,
            SettingsTopBarFingerprint,
            FontSizePageFingerprint,
        ).forEach { it.method.hookColorReads(pageField, SETTINGS_PAGE_HOOK) }
        listOf(
            SettingItemFingerprint,
            SettingItemGapFingerprint,
            DeviceItemFingerprint,
            ShareLinkItemFingerprint,
            SwipeableCardFingerprint,
            CardSurfaceFingerprint,
        ).forEach { it.method.hookColorReads(cardField, SETTINGS_CARD_HOOK) }
    }
}
