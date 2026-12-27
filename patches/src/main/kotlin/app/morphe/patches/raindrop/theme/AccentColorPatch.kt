/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.raindrop.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.hermes.hermesVariantsPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patches.shared.misc.extension.raindropAccentColorExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/raindrop/theme/AccentColor;"

private const val LIGHT_ACCENT_ENTRY_4_8_1 = "52 88 07 3E 07"
private const val LIGHT_ACCENT_ENTRY_4_8_1_TO_SILVER = "52 8F 08 3E 07"
private const val DARK_ACCENT_ENTRY_4_8_1 = "52 A6 08 3D 09"
private const val DARK_ACCENT_ENTRY_4_8_1_TO_MAROON = "52 11 08 3D 09"
private const val LIGHT_ACCENT_ENTRY_4_8_3 = "52 D6 07 94 07"
private const val LIGHT_ACCENT_ENTRY_4_8_3_TO_SILVER = "52 DB 08 94 07"
private const val DARK_ACCENT_ENTRY_4_8_3 = "52 F3 08 7D 09"
private const val DARK_ACCENT_ENTRY_4_8_3_TO_MAROON = "52 6A 08 7D 09"
private const val SILVER_KEYWORD_HEX = "23 63 30 63 30 63 30"
private const val LIGHT_PLACEHOLDER = "23 31 39 38 38 65 30"
private const val MAROON_KEYWORD_HEX = "23 38 30 30 30 30 30"
private const val DARK_PLACEHOLDER = "23 44 43 43 32 38 46"

private val KEYWORD_REPLACEMENTS = setOf(
    SILVER_KEYWORD_HEX to LIGHT_PLACEHOLDER,
    MAROON_KEYWORD_HEX to DARK_PLACEHOLDER,
)

private val HEX_COLOR = Regex("#(?:[0-9A-Fa-f]{2})?([0-9A-Fa-f]{6})")

@Suppress("unused")
val accentColorPatch = patch(
    name = "Accent color",
    description = "Replaces the accent color with the wallpaper color on Android 12 and later, or with a chosen " +
        "color. A new wallpaper color applies after the app restarts.",
) {
    dependsOn(raindropAccentColorExtensionPatch)
    compatibleWith(AppCompatibilities.RAINDROP)
    dependsOn(spoofCertificateHeaderPatch)
    dependsOn(
        hermesVariantsPatch(
            setOf(
                LIGHT_ACCENT_ENTRY_4_8_1 to LIGHT_ACCENT_ENTRY_4_8_1_TO_SILVER,
                DARK_ACCENT_ENTRY_4_8_1 to DARK_ACCENT_ENTRY_4_8_1_TO_MAROON,
            ) + KEYWORD_REPLACEMENTS,
            setOf(
                LIGHT_ACCENT_ENTRY_4_8_3 to LIGHT_ACCENT_ENTRY_4_8_3_TO_SILVER,
                DARK_ACCENT_ENTRY_4_8_3 to DARK_ACCENT_ENTRY_4_8_3_TO_MAROON,
            ) + KEYWORD_REPLACEMENTS,
        ),
    )

    val materialYou by booleanOption(
        key = "materialYou",
        default = true,
        title = "Material You",
        description = "Takes the accent from the wallpaper on Android 12 and later.",
        required = true,
    )

    val accentColor by stringOption(
        key = "accentColor",
        title = "Accent color",
        description = "Hex color such as #1988E0. Applies when Material You is off or unavailable. " +
            "Leave empty for the stock accent.",
        validator = { it.isNullOrBlank() || HEX_COLOR.matches(it.trim()) },
    )

    execute {
        val customColor = accentColor?.trim()?.takeIf { it.isNotEmpty() }?.let {
            "#" + HEX_COLOR.matchEntire(it)!!.groupValues[1].lowercase()
        }

        CreateBundleLoaderFingerprint.match().apply {
            val (_, _, createAssetLoader) = instructionMatches
            val callIndex = createAssetLoader.index
            val call = method.getInstruction<FiveRegisterInstruction>(callIndex)
            val companionRegister = call.registerC
            val contextRegister = call.registerD
            val urlRegister = call.registerE
            val loaderRegister = method.getInstruction<OneRegisterInstruction>(callIndex + 1).registerA
            val insertIndex = callIndex + 2

            val loadColor = customColor?.let { "const-string t1, \"$it\"" }
                ?: "const/4 t1, 0x0"

            method.addInstructions(
                insertIndex,
                """
                    const/4 t0, ${if (materialYou == true) "0x1" else "0x0"}
                    $loadColor
                    invoke-static { v$contextRegister, v$urlRegister, t0, t1 }, $EXTENSION_CLASS->recoloredBundlePath(Landroid/content/Context;Ljava/lang/String;ZLjava/lang/String;)Ljava/lang/String;
                    move-result-object t2
                    if-eqz t2, :stock
                    invoke-virtual { v$companionRegister, t2 }, $JS_BUNDLE_LOADER_COMPANION->createFileLoader(Ljava/lang/String;)Lcom/facebook/react/bridge/JSBundleLoader;
                    move-result-object v$loaderRegister
                """,
                ExternalLabel("stock", method.getInstruction(insertIndex)),
            )
        }
    }
}
