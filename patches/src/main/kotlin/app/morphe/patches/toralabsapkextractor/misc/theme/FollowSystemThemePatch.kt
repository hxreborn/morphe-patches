/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.toralabsapkextractor.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.toralabsApkExtractorFollowSystemThemeExtensionPatch
import app.morphe.util.adoptChild
import app.morphe.util.findElementByAttributeValueOrThrow
import app.morphe.util.getNode
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/toralabsapkextractor/theme/FollowSystemTheme;"
private const val CONTEXT_CLASS = "Landroid/content/Context;"
private const val ACTIVITY_CLASS = "Landroid/app/Activity;"
private const val DIALOG_CLASS = "Landroid/app/Dialog;"

private const val STARTUP_NIGHT_MODE = "$EXTENSION_CLASS->startupNightMode(${CONTEXT_CLASS}I)I"
private const val CHOSEN_NIGHT_MODE = "$EXTENSION_CLASS->chosenNightMode(${CONTEXT_CLASS}I)I"
private const val SHOW_AUTO_OPTION = "$EXTENSION_CLASS->showAutoOption(${DIALOG_CLASS}III)V"
private const val SHOW_AUTO_SUMMARY = "$EXTENSION_CLASS->showAutoSummary(${ACTIVITY_CLASS}II)V"

private const val AUTO_OPTION_ID = "hx_radio_auto"
private const val AUTO_LABEL = "hx_theme_auto"
private const val DARK_OPTION_ID = "radio2"
private const val LIGHT_OPTION_ID = "radio1"
private const val THEME_SUMMARY_ID = "text_themename"

@Suppress("unused")
val followSystemThemePatch = patch(
    name = "Follow system theme",
    description = "Adds an Auto choice to the Theme dialog that follows the system theme.",
) {
    dependsOn(toralabsApkExtractorFollowSystemThemeExtensionPatch)
    compatibleWith(AppCompatibilities.TORALABS_APK_EXTRACTOR)

    execute {
        document("res/values/strings.xml").use { document ->
            document.getNode("resources").adoptChild("string") {
                setAttribute("name", AUTO_LABEL)
                textContent = "Auto"
            }
        }

        document("res/layout/dialog_mode.xml").use { document ->
            val darkRow = document.getElementsByTagName("RadioButton")
                .findElementByAttributeValueOrThrow("android:id", "@id/$DARK_OPTION_ID")
                .parentNode as Element
            val autoRow = darkRow.cloneNode(true) as Element
            val autoRadio = autoRow.getElementsByTagName("RadioButton").item(0) as Element

            autoRadio.setAttribute("android:id", "@+id/$AUTO_OPTION_ID")
            autoRadio.setAttribute("android:text", "@string/$AUTO_LABEL")
            darkRow.parentNode.insertBefore(autoRow, darkRow.nextSibling)
        }

        val ids = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
            publicIds.createPublicId("id", AUTO_OPTION_ID)
            publicIds.createPublicId("string", AUTO_LABEL)
            publicIds.getDefinedIds()
        }
        val autoOptionId = ids.getValue("id" to AUTO_OPTION_ID)
        val autoLabelId = ids.getValue("string" to AUTO_LABEL)

        StartupNightModeFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow { isSetDefaultNightMode() }.forEach { index ->
                val modeRegister = nightModeRegister(index)
                val contextRegister = contextRegisterBefore(index)

                addInstructions(
                    index,
                    """
                        invoke-static { v$contextRegister, v$modeRegister }, $STARTUP_NIGHT_MODE
                        move-result v$modeRegister
                    """,
                )
            }
        }

        ThemeChoiceFingerprint.matchAll(2..2).forEach { match ->
            match.method.apply {
                val callIndex = indexOfSetDefaultNightMode()
                val modeRegister = nightModeRegister(callIndex)
                val activityRegister = settingsActivityRegisterBefore(callIndex)

                addInstructions(
                    callIndex,
                    """
                        invoke-static { v$activityRegister, v$modeRegister }, $CHOSEN_NIGHT_MODE
                        move-result v$modeRegister
                    """,
                )
            }
        }

        ThemeDialogFingerprint.match().apply {
            val literalIndex = instructionMatches.first().index

            method.apply {
                val showIndex = indexOfFirstInstructionOrThrow(literalIndex) {
                    getReference<MethodReference>()?.let {
                        it.definingClass == DIALOG_CLASS && it.name == "show"
                    } == true
                }
                val dialogRegister = getInstruction<FiveRegisterInstruction>(showIndex).registerC

                addInstructions(
                    showIndex,
                    """
                        const t0, $autoOptionId
                        const t1, ${resourceId(ResourceType.ID, LIGHT_OPTION_ID)}
                        const t2, ${resourceId(ResourceType.ID, DARK_OPTION_ID)}
                        invoke-static { v$dialogRegister, t0, t1, t2 }, $SHOW_AUTO_OPTION
                    """,
                )
            }
        }

        SettingsCreateFingerprint.method.apply {
            val returnIndex = indexOfFirstInstructionReversedOrThrow { opcode == Opcode.RETURN_VOID }

            addInstructions(
                returnIndex,
                """
                    const t0, ${resourceId(ResourceType.ID, THEME_SUMMARY_ID)}
                    const t1, $autoLabelId
                    invoke-static { p0, t0, t1 }, $SHOW_AUTO_SUMMARY
                """,
            )
        }
    }
}
