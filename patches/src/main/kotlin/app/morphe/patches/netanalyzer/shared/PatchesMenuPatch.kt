/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.netanalyzerFeaturesExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedActivityCallbacksAdapterExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedDimensionsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedProxyHandlerExtensionPatch
import app.morphe.patches.shared.misc.hostedcomponents.CORE_COMPONENT_FACTORY
import app.morphe.patches.shared.misc.hostedcomponents.ComponentHost
import app.morphe.patches.shared.misc.hostedcomponents.HostedComponents
import app.morphe.patches.shared.misc.hostedcomponents.addStyle
import app.morphe.patches.shared.misc.hostedcomponents.replaceThemeStub
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.util.StringUtils.escapeString
import org.w3c.dom.Element

internal const val FEATURES_CLASS = "Lapp/hxreborn/extension/netanalyzer/features/Features;"
internal const val EXTENSION_PACKAGE = "app.hxreborn.extension.netanalyzer"
private const val SERVICE_NAMES_CLASS = "Lapp/hxreborn/extension/netanalyzer/network/ServiceNames;"
private const val ACTIVITY_THEME = "@android:style/Theme.DeviceDefault.DayNight"
private const val ACTIVITY_STYLE = "hx_netanalyzer_screen"
private const val HOST_SCREEN_ACTIVITY = "Lapp/hxreborn/extension/netanalyzer/ui/HostScreenActivity;"
private val screenHostActivity = ComponentHost(
    "activity",
    "com.google.android.gms.ads.OutOfContextTestingActivity",
    mapOf("configChanges" to "keyboard|keyboardHidden|orientation|screenLayout|screenSize|smallestScreenSize|uiMode"),
)
private const val PATCHES_SECTION_METHOD = "hxPatchesSection"
private const val PATCHES_SECTION_HEADER = "Patches"
private const val PATCHES_MENU_TITLE = "hxreborn patches"
private const val PATCHES_MENU_ACTIVITY = "$EXTENSION_PACKAGE.patchesmenu.PatchesMenuActivity"
private const val MENU_ENTRY_SEPARATOR = ";"
private const val MENU_FIELD_SEPARATOR = "|"
private const val ABOUT_SECTION_BELOW = "Support"
private const val APPLIED_PATCHES_CLASS = "Lapp/hxreborn/extension/netanalyzer/patchesmenu/AppliedPatches;"
private const val APPLIED_PATCHES_METHOD = "entries"
private const val APPLIED_NAME_SEPARATOR = "\n"

private const val ROW_TITLE = "keyText"
private const val ROW_VALUE = "valueText"
private const val ROW_DIVIDER = "showDivider"
private const val ROW_ON_CLICK = "onClick"
private const val HEADER_TITLE = "title"
private const val COMPOSE_CHANGED_UNCERTAIN = 0
private const val SYNTHETIC_COMPOSE_PARAMETERS = 3
private const val NO_DIVIDER = 0

internal enum class MenuSection(val title: String) {
    NETWORK("Network"),
    TOOLS("Tools"),
    SETTINGS("Settings"),
}

private class MenuEntry(val section: MenuSection, val title: String, val activity: String)

private val menuEntries = mutableListOf<MenuEntry>()

private val featureActivities = mutableListOf<String>()

private val appliedPatches = mutableListOf<Patch>()

internal fun addAppliedPatch(patch: Patch) {
    appliedPatches += patch
}

internal fun addMenuEntry(section: MenuSection, title: String, activity: String) {
    menuEntries += MenuEntry(section, title, activity)
    addFeatureActivity(activity)
}

internal fun addFeatureActivity(activity: String) {
    featureActivities += activity
}

private const val EXPORT_FILE_PROVIDER = "$EXTENSION_PACKAGE.export.ExportFileProvider"
private const val EXPORT_PROVIDER_AUTHORITY_SUFFIX = ".netanalyzer-an.provider"

private val hostedComponents = HostedComponents(CORE_COMPONENT_FACTORY)

private val featureActivitiesPatch = patch {
    dependsOn(netanalyzerFeaturesExtensionPatch, hostedComponents.patch)
    finalize {
        featureActivities.distinct().forEach { hostedComponents.host(it, screenHostActivity) }
        mutableClassDefBy(HOST_SCREEN_ACTIVITY).replaceThemeStub("screenTheme", addStyle(ACTIVITY_STYLE, ACTIVITY_THEME))
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            featureActivities.distinct().forEach { name ->
                val activity = document.createElement("activity")
                activity.setAttribute("android:name", name)
                activity.setAttribute("android:exported", "false")
                activity.setAttribute("android:theme", "@style/$ACTIVITY_STYLE")
                application.appendChild(activity)
            }
            val provider = document.createElement("provider")
            provider.setAttribute("android:name", EXPORT_FILE_PROVIDER)
            provider.setAttribute("android:authorities", document.documentElement.getAttribute("package") + EXPORT_PROVIDER_AUTHORITY_SUFFIX)
            provider.setAttribute("android:exported", "false")
            provider.setAttribute("android:grantUriPermissions", "true")
            application.appendChild(provider)
        }
    }
}

internal val patchesMenuPatch = patch {
    dependsOn(netanalyzerFeaturesExtensionPatch, sharedActivityCallbacksAdapterExtensionPatch, sharedDimensionsExtensionPatch, sharedProxyHandlerExtensionPatch, sharedPatchesAboutExtensionPatch)
    dependsOn(
        disableTamperDetectionPatch,
        hostPalettePatch,
        featureActivitiesPatch,
    )

    execute {
        menuEntries.clear()
        featureActivities.clear()
        appliedPatches.clear()
        mutableClassDefBy(SERVICE_NAMES_CLASS).replaceResourceIdStubs(
            ResourceType.RAW,
            mapOf("portDatabase" to "port_database"),
        )
        addFeatureActivity(PATCHES_MENU_ACTIVITY)
        addAboutRow(AppCompatibilities.NETWORK_ANALYZER)
        val (_, finishingResult) = MainActivityOnCreateFingerprint.instructionMatches
        MainActivityOnCreateFingerprint.method.addInstructions(
            finishingResult.index + 1,
            "invoke-static { p0 }, $FEATURES_CLASS->attach(Landroid/app/Activity;)V",
        )
    }

    finalize {
        if (menuEntries.isEmpty()) return@finalize

        val encodedPatches = appliedPatches.mapNotNull { it.name }.distinct().sorted().joinToString(APPLIED_NAME_SEPARATOR)
        mutableClassDefBy(APPLIED_PATCHES_CLASS).methods.single { it.name == APPLIED_PATCHES_METHOD }
            .returnEarly(escapeString(encodedPatches))

        val headerMatch = HeaderRowFingerprint.match()
        val rowMatch = ClickableRowFingerprint.match()
        val header = headerMatch.originalMethod
        val row = rowMatch.originalMethod
        val headerParameters = headerMatch.composableParameters()
        val rowParameters = rowMatch.composableParameters()
        header.requireParameterCount(HEADER_ROW, headerParameters)
        row.requireParameterCount(CLICKABLE_ROW, rowParameters)

        val aboutSection = Fingerprint(
            filters = listOf(decryptedString(ABOUT_SECTION_BELOW), methodCall(reference = header)),
        ).match()
        val (sectionLabel, headerCall) = aboutSection.instructionMatches
        val sectionLabelIndex = sectionLabel.index
        val composerRegister = headerCall.getInstruction<FiveRegisterInstruction>().registerD
        val composerType = row.parameterTypes[rowParameters.size].toString()
        val onClickType = row.parameterTypes[rowParameters.indexOf(ROW_ON_CLICK)].toString()

        val callRegisters = rowParameters.size + SYNTHETIC_COMPOSE_PARAMETERS
        val rowsMethod = aboutSection.classDef.addMethod(
            PATCHES_SECTION_METHOD,
            listOf(composerType),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            callRegisters + 1,
            buildString {
                append(
                    composableCall(header, headerParameters, emptyMap(), "p0") { parameter ->
                        if (parameter == HEADER_TITLE) "const-string v%d, \"$PATCHES_SECTION_HEADER\"" else null
                    },
                )
                val encodedEntries = menuEntries.sortedWith(compareBy({ it.section.ordinal }, { it.title }))
                    .joinToString(MENU_ENTRY_SEPARATOR) { entry ->
                        listOf(entry.section.title, entry.title, entry.activity).joinToString(MENU_FIELD_SEPARATOR)
                    }
                append(
                    composableCall(row, rowParameters, mapOf(ROW_VALUE to true), "p0") { parameter ->
                        when (parameter) {
                            ROW_TITLE -> "const-string v%d, \"$PATCHES_MENU_TITLE\""
                            ROW_DIVIDER -> "const/4 v%d, $NO_DIVIDER"
                            ROW_ON_CLICK -> """
                                const-class v%1${'$'}d, $onClickType
                                const-string v${callRegisters - 1}, "$encodedEntries"
                                invoke-static { v%1${'$'}d, v${callRegisters - 1} }, $FEATURES_CLASS->onMenuClick(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Object;
                                move-result-object v%1${'$'}d
                                check-cast v%1${'$'}d, $onClickType
                            """.trimIndent()
                            else -> null
                        }
                    },
                )
                appendLine("return-void")
            },
        )

        aboutSection.method.insertBeforeStringLoad(
            sectionLabelIndex,
            "invoke-static { v$composerRegister }, ${descriptor(rowsMethod)}",
        )
    }
}

private fun Method.requireParameterCount(name: String, parameters: List<String>) {
    if (parameterTypes.size != parameters.size + SYNTHETIC_COMPOSE_PARAMETERS &&
        parameterTypes.size != parameters.size + SYNTHETIC_COMPOSE_PARAMETERS - 1
    ) {
        throw PatchException("Composable $name declares $parameters but takes ${parameterTypes.size} parameters")
    }
}

private fun composableCall(
    composable: Method,
    parameters: List<String>,
    defaulted: Map<String, Boolean>,
    composer: String,
    load: (String) -> String?,
): String = buildString {
    parameters.forEachIndexed { register, parameter ->
        appendLine(load(parameter)?.format(register) ?: "const/4 v$register, 0x0")
    }
    val composerRegister = parameters.size
    appendLine("move-object v$composerRegister, $composer")
    appendLine("const/4 v${composerRegister + 1}, $COMPOSE_CHANGED_UNCERTAIN")
    val hasDefaults = composable.parameterTypes.size == parameters.size + SYNTHETIC_COMPOSE_PARAMETERS
    if (hasDefaults) {
        val mask = defaulted.keys.fold(0) { bits, parameter -> bits or (1 shl parameters.indexOf(parameter)) }
        appendLine("const/16 v${composerRegister + 2}, $mask")
    }
    val lastRegister = composerRegister + if (hasDefaults) 2 else 1
    appendLine("invoke-static/range { v0 .. v$lastRegister }, ${descriptor(composable)}")
}
