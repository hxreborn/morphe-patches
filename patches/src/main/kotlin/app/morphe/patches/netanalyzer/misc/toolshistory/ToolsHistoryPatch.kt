/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.toolshistory

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patches.netanalyzer.shared.addAppliedPatch
import app.morphe.patches.netanalyzer.shared.EXTENSION_PACKAGE
import app.morphe.patches.netanalyzer.shared.FEATURES_CLASS
import app.morphe.patches.netanalyzer.shared.MaterialIcons
import app.morphe.patches.netanalyzer.shared.MenuSection
import app.morphe.patches.netanalyzer.shared.ToolItemNormaliserFingerprint
import app.morphe.patches.netanalyzer.shared.addMenuEntry
import app.morphe.patches.netanalyzer.shared.addToolbarIcon
import app.morphe.patches.netanalyzer.shared.patchesMenuPatch
import app.morphe.patches.netanalyzer.shared.propertyFields
import app.morphe.patches.netanalyzer.shared.textButtonSlot
import app.morphe.patches.netanalyzer.shared.toolbarActionsPatch
import app.morphe.patches.netanalyzer.shared.registerAtLaunch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.smali.toJavaClassName
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import app.morphe.patches.shared.misc.extension.netanalyzerHistoryRowsExtensionPatch
import app.morphe.patches.shared.misc.extension.netanalyzerToolsHistoryExtensionPatch

private const val TOOLS_HISTORY_ACTIVITY = "$EXTENSION_PACKAGE.toolshistory.ToolsHistoryActivity"

private val HISTORY_ITEM_PROPERTIES = listOf("address", "favorite")
private const val CONSTRUCTOR = "<init>"
private const val REGISTRATION_SEPARATOR = ";"

@Suppress("unused")
val toolsHistoryPatch: Patch = patch(
    name = "Tools history",
    description = "Lists the hosts queried in Tools with their last options, and lets you star or delete them. " +
        "Tapping an entry opens it in Tools.",
) {
    dependsOn(netanalyzerHistoryRowsExtensionPatch, netanalyzerToolsHistoryExtensionPatch)
    compatibleWith(AppCompatibilities.NETWORK_ANALYZER)
    availability(requireArm64)
    dependsOn(toolbarActionsPatch, patchesMenuPatch)

    execute {
        addAppliedPatch(toolsHistoryPatch)
        addToolbarIcon(textButtonSlot("ToolsQueryMenu"), "history", MaterialIcons.HISTORY, "History", TOOLS_HISTORY_ACTIVITY)
        addMenuEntry(MenuSection.TOOLS, "Tools History", TOOLS_HISTORY_ACTIVITY)

        val itemType = ToolItemNormaliserFingerprint.originalMethod.returnType
        val itemFields = classDefBy(itemType).propertyFields()
        val fieldNames = HISTORY_ITEM_PROPERTIES.joinToString(",") { property ->
            "$property=${itemFields[property] ?: throw PatchException("$itemType has no $property property")}"
        }
        val historyClass = historyRecorderFingerprint(itemType).match().classDef.type
        val routeClasses = queryRouteNavigationFingerprint(itemType).matchAll().map { navigation ->
            val (_, routeClassLiteral) = navigation.instructionMatches
            routeClassLiteral.instruction.getReference<TypeReference>()!!.type
        }.distinct()
        val routeClass = routeClasses.singleOrNull()
            ?: throw PatchException("Tools query navigation targets $routeClasses, expected one route class")

        val navigate = NavigateFingerprint.match()
        val navigatorType = navigate.originalMethod.parameterTypes.first().toString()
        if (navigate.classDef.type != navigatorType) {
            throw PatchException("${navigate.originalMethod} does not navigate its own class $navigatorType")
        }
        val constructor = navigate.classDef.methods.single { it.name == CONSTRUCTOR }
        val thisRegister = constructor.p0Register
        val superCall = constructor.indexOfFirstInstructionOrThrow {
            opcode == Opcode.INVOKE_DIRECT && getReference<MethodReference>()?.name == CONSTRUCTOR &&
                (this as FiveRegisterInstruction).registerC == thisRegister
        }
        constructor.addInstruction(
            superCall + 1,
            "invoke-static { p0 }, $FEATURES_CLASS->captureNavigator(Ljava/lang/Object;)V",
        )

        val registration = listOf(historyClass.toJavaClassName(), routeClass.toJavaClassName(), navigate.originalMethod.name, fieldNames)
            .joinToString(REGISTRATION_SEPARATOR)
        registerAtLaunch("$FEATURES_CLASS->registerToolsHistory(Ljava/lang/String;)V", registration)
    }
}
