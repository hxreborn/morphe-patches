/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonauthenticator.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.protonauthenticator.misc.settings.patchesSettingsPatch
import app.morphe.patches.protonauthenticator.shared.ThemeColor
import app.morphe.patches.protonauthenticator.shared.forEachThemeColorWrite
import app.morphe.patches.protonauthenticator.shared.themeColorReadInstructions
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.AMOLED_BACKGROUND_OVERLAY_STYLE
import app.morphe.patches.shared.misc.proton.AMOLED_THEME_CLASS
import app.morphe.patches.shared.misc.proton.amoledBackgroundOverlayPatch
import app.morphe.patches.shared.misc.proton.markFeaturePatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.proton.transformCoreDarkBackgrounds
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patches.shared.misc.extension.protonAmoledDarkThemeExtensionPatch

private const val EMPTY_STATE_COLOR_FILTER_METHOD = "placeholderColorFilter"
private const val COLOR_FILTER_PARAMETER = 6
private const val COMPOSER_PARAMETER = 7
private const val AMOLED_PLACEHOLDER_CLASS = "Lapp/hxreborn/extension/protonauthenticator/theme/AmoledPlaceholder;"
private const val SRC_IN_BLEND_MODE = 5
private const val FIRST_CONSTRUCTOR_ARGUMENT_REGISTER = 3
private val BLEND_MODE_COLOR_FILTER_VALUES = setOf("J", "I")
private val BACKGROUND_COLORS = setOf(
    ThemeColor.BACKGROUND_GRADIENT_TOP,
    ThemeColor.BACKGROUND_GRADIENT_BOTTOM,
    ThemeColor.BACKGROUND_TOP_BAR,
)
private val RAISED_SURFACE_COLORS = setOf(
    ThemeColor.ICON_BACKGROUND,
    ThemeColor.MENU_LIST_BACKGROUND,
    ThemeColor.SURFACE_CONTAINER_HIGH,
)
private const val LAUNCHER_THEME = "Theme.ProtonAuthenticator"

private val amoledSplashBackgroundPatch = patch {
    execute {
        document("res/values-night/styles.xml").use { document ->
            document.getElementsByTagName("style")
                .findElementByAttributeValueOrThrow("name", LAUNCHER_THEME)
                .appendChild(
                    document.createElement("item").apply {
                        setAttribute("name", "android:windowSplashScreenBackground")
                        textContent = "@android:color/black"
                    },
                )
        }
    }
}

private val amoledWindowBackgroundPatch = patch {
    finalize {
        document("res/values/styles.xml").use { document ->
            document.getElementsByTagName("style")
                .findElementByAttributeValueOrThrow("name", AMOLED_BACKGROUND_OVERLAY_STYLE)
                .appendChild(
                    document.createElement("item").apply {
                        setAttribute("name", "android:windowBackground")
                        textContent = "@android:color/black"
                    },
                )
        }
    }
}

private fun blendModeColorFilterConstructor(): Method {
    val filter = BlendModeColorFilterFingerprint.originalClassDef
    return filter.methods
        .filter { method ->
            method.name == "<init>" && !AccessFlags.PRIVATE.isSet(method.accessFlags) &&
                method.parameterTypes.take(BLEND_MODE_COLOR_FILTER_VALUES.size).map(CharSequence::toString).toSet() ==
                BLEND_MODE_COLOR_FILTER_VALUES
        }
        .minByOrNull { it.parameterTypes.size }
        ?: throw PatchException("No color and blend mode constructor in ${filter.type}")
}

private fun tintEmptyStatePlaceholder() {
    val image = EmptyStateImageFingerprint.match()
    val (_, imageInvocation) = image.instructionMatches
    val imageIndex = imageInvocation.index
    val imageCall = image.method.getInstruction<RegisterRangeInstruction>(imageIndex)
    val imageReference = imageCall.getReference<MethodReference>()!!
    val colorFilterType = imageReference.parameterTypes[COLOR_FILTER_PARAMETER].toString()
    val composerType = imageReference.parameterTypes[COMPOSER_PARAMETER].toString()
    val constructor = blendModeColorFilterConstructor()

    var register = FIRST_CONSTRUCTOR_ARGUMENT_REGISTER
    val constructorArguments = constructor.parameterTypes.joinToString("\n") { type ->
        when (type.toString()) {
            "J" -> "move-wide v$register, v0".also { register += 2 }
            "I" -> "const/4 v$register, $SRC_IN_BLEND_MODE".also { register++ }
            else -> "const/4 v$register, 0x0".also { register++ }
        }
    }

    val colorFilterMethod = image.classDef.addMethod(
        EMPTY_STATE_COLOR_FILTER_METHOD,
        listOf(composerType),
        colorFilterType,
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        register + 1,
        """
            ${themeColorReadInstructions(ThemeColor.BACKGROUND_GRADIENT_TOP, composerType)}
            invoke-static { v0, v1 }, $AMOLED_PLACEHOLDER_CLASS->tint(J)J
            move-result-wide v0
            const-wide/16 v2, 0x0
            cmp-long v2, v0, v2
            if-nez v2, :tint
            const/4 v0, 0x0
            return-object v0
            :tint
            new-instance v2, ${constructor.definingClass}
            $constructorArguments
            invoke-direct/range { v2 .. v${register - 1} }, ${descriptor(constructor)}
            return-object v2
        """,
    )

    val composer = imageCall.startRegister + COMPOSER_PARAMETER
    val defaultsMask = imageCall.startRegister + imageCall.registerCount - 1
    image.method.addInstructions(
        imageIndex,
        """
            invoke-static { v$composer }, ${descriptor(colorFilterMethod)}
            move-result-object v${imageCall.startRegister + COLOR_FILTER_PARAMETER}
            and-int/lit16 v$defaultsMask, v$defaultsMask, ${(1 shl COLOR_FILTER_PARAMETER).inv()}
        """,
    )
}

@Suppress("unused")
val amoledThemePatch: Patch = patch(
    name = "AMOLED dark theme",
    description = "Replaces the dark theme background with pure black and can dim menus, bars and buttons.",
) {
    dependsOn(protonAmoledDarkThemeExtensionPatch)
    compatibleWith(AppCompatibilities.PROTON_AUTHENTICATOR)
    dependsOn(
        patchesSettingsPatch,
        amoledBackgroundOverlayPatch,
        amoledWindowBackgroundPatch,
        amoledSplashBackgroundPatch,
    )

    execute {
        markPatchMetadata("amoledDarkTheme", amoledThemePatch, withDescription = true)
        markFeaturePatched(AMOLED_THEME_CLASS)
        transformCoreDarkBackgrounds()
        tintEmptyStatePlaceholder()

        forEachThemeColorWrite(BACKGROUND_COLORS + RAISED_SURFACE_COLORS) { initializer, index, color ->
            val register = initializer.getInstruction<OneRegisterInstruction>(index).registerA
            val transform = if (color in RAISED_SURFACE_COLORS) "transformPackedRaisedSurface" else "transformPackedBackground"
            initializer.addInstructions(
                index,
                """
                    invoke-static/range { v$register .. v${register + 1} }, $AMOLED_THEME_CLASS->$transform(J)J
                    move-result-wide v$register
                """,
            )
        }
    }
}
