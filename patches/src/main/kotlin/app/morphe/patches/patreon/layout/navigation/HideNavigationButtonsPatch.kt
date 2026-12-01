/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.patreon.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.patreon.misc.settings.PATREON_EXTENSION_PACKAGE
import app.morphe.patches.patreon.misc.settings.markFeaturePatched
import app.morphe.patches.patreon.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.util.StringUtils.escapeString

private enum class NavigationTab(val label: String, val tabName: String, val optional: Boolean = false) {
    FEED("Feed", "MemberModeHomeTab"),
    LIBRARY("Library", "MemberModeLibraryTab"),
    QUIP("Quip", "MemberModeCreateQuickPostTab", optional = true),
    COMMUNITY("Community", "MemberModeChatTab"),
    NOTIFICATIONS("Notifications", "MemberModeNotificationsTab"),
}

private const val NAVIGATION_BUTTONS_CLASS = "${PATREON_EXTENSION_PACKAGE}navigation/NavigationButtons;"

@Suppress("unused")
val hideNavigationButtonsPatch: Patch = patch(
    name = "Hide navigation buttons",
    description = "Removes chosen tabs from the bottom bar.",
    default = false,
) {
    compatibleWith(AppCompatibilities.PATREON)

    val hideTabOptions = NavigationTab.entries.associateWith { tab ->
        booleanOption(
            key = "hide${tab.name.lowercase().replaceFirstChar(Char::uppercase)}",
            default = false,
            title = "Hide ${tab.label}",
            description = "Removes ${tab.label} from the bottom bar.",
        )
    }

    dependsOn(patchesSettingsPatch)

    execute {
        markFeaturePatched(NAVIGATION_BUTTONS_CLASS, hideNavigationButtonsPatch, withDescription = false)

        val methodsByName = mutableClassDefBy(NAVIGATION_BUTTONS_CLASS).methods.associateBy { it.name }
        hideTabOptions.forEach { (tab, option) ->
            methodsByName.getValue("${tab.name.lowercase()}Description")
                .returnEarly(escapeString(checkNotNull(option.description)))
        }

        val defaultHiddenTabs = hideTabOptions.filterValues { it.value == true }.keys
        mutableClassDefBy(NAVIGATION_BUTTONS_CLASS).methods.single { it.name == "defaultHiddenTabs" }
            .returnEarly(defaultHiddenTabs.joinToString(",") { it.tabName })

        val tabClasses = NavigationTab.entries.mapNotNull { tab ->
            val tabClass = bottomTabToStringFingerprint(tab.tabName).matchOrNull()?.classDef
            if (tabClass == null && !tab.optional) throw PatchException("No ${tab.tabName} class")
            tabClass?.let { tab to it }
        }.toMap()
        val feedType = tabClasses.getValue(NavigationTab.FEED).type

        tabListFingerprint(feedType).matchAll().forEach { match ->
            val callIndex = match.instructionMatches.last().index
            match.method.apply {
                val arrayRegister = when (val call = getInstruction(callIndex)) {
                    is FiveRegisterInstruction -> call.registerC
                    is RegisterRangeInstruction -> call.startRegister
                    else -> throw PatchException("Unexpected tab list call ${call.opcode}")
                }
                addInstructions(
                    callIndex,
                    """
                        invoke-static/range { v$arrayRegister .. v$arrayRegister }, $NAVIGATION_BUTTONS_CLASS->visibleTabs([Ljava/lang/Object;)[Ljava/lang/Object;
                        move-result-object v$arrayRegister
                    """,
                )
            }
        }

        fun MutableMethod.insertStartRoute(routeIndex: Int, routeOf: (NavigationTab, Int) -> String) {
            val register = getInstruction<OneRegisterInstruction>(routeIndex).registerA
            val flag = findFreeRegister(routeIndex + 1, register)
            addInstructionsWithLabels(
                routeIndex + 1,
                """
                    invoke-static { }, $NAVIGATION_BUTTONS_CLASS->startsOnLibrary()Z
                    move-result v$flag
                    if-eqz v$flag, :check_community
                    ${routeOf(NavigationTab.LIBRARY, register)}
                    goto :start_route
                    :check_community
                    invoke-static { }, $NAVIGATION_BUTTONS_CLASS->startsOnCommunity()Z
                    move-result v$flag
                    if-eqz v$flag, :start_route
                    ${routeOf(NavigationTab.COMMUNITY, register)}
                """,
                ExternalLabel("start_route", getInstruction(routeIndex + 1)),
            )
        }

        val specType = NavigationBarSpecToStringFingerprint.classDef.type
        val startRoute = startTabRouteFingerprint(specType, feedType).matchOrNull()
        if (startRoute != null) {
            val routeRead = startRoute.instructionMatches.last()
            val routeField = routeRead.fieldReference!!
            startRoute.method.insertStartRoute(routeRead.index) { tab, register ->
                val field = tabClasses.getValue(tab).fields.single {
                    AccessFlags.STATIC.isSet(it.accessFlags) && it.type == routeField.type
                }
                "sget-object v$register, ${descriptor(field)}"
            }
        } else {
            val legacyRoute = legacyStartTabRouteFingerprint(specType, feedType)
            val (_, routeCall, routeResult) = legacyRoute.instructionMatches
            val routeGetter = routeCall.methodReference
            legacyRoute.method.insertStartRoute(routeResult.index) { tab, register ->
                val tabClass = tabClasses.getValue(tab)
                val instance = tabClass.fields.single {
                    AccessFlags.STATIC.isSet(it.accessFlags) && it.type == tabClass.type
                }
                """
                    sget-object v$register, ${descriptor(instance)}
                    invoke-virtual { v$register }, ${tabClass.type}->${routeGetter.name}()${routeGetter.returnType}
                    move-result-object v$register
                """
            }
        }
    }
}
