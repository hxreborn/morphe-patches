/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.terabox.misc.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.teraboxHideNavigationButtonsExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.terabox.misc.settings.markPatchApplied
import app.morphe.patches.terabox.misc.settings.overrideWhenEnabled
import app.morphe.patches.terabox.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val NAVIGATION_BUTTONS_CLASS = "Lapp/hxreborn/extension/terabox/navigation/NavigationButtons;"
private const val NAVIGATION_TAB_CLASS = "Lapp/hxreborn/extension/terabox/navigation/NavigationTab;"

private enum class NavigationTab(val optionKey: String, val label: String, val hiddenByDefault: Boolean) {
    HOME("hideHome", "Home", false),
    TERA_AI("hideTeraAi", "Tera AI", true),
    DISCOVER("hideDiscover", "Discover", true),
}

@Suppress("unused")
val hideNavigationButtonsPatch: Patch = patch(
    name = "Hide navigation buttons",
    description = "Removes Home, Tera AI or Discover from the bottom bar. Without Home, TeraBox opens on Files.",
    default = false,
) {
    compatibleWith(AppCompatibilities.TERABOX)
    dependsOn(patchesSettingsPatch, teraboxHideNavigationButtonsExtensionPatch)

    val hideTabOptions = NavigationTab.entries.associateWith { tab ->
        booleanOption(
            key = tab.optionKey,
            default = tab.hiddenByDefault,
            title = "Hide ${tab.label}",
            description = "Removes ${tab.label} from the bottom bar.",
        )
    }

    execute {
        markPatchApplied("hideNavigationButtons", hideNavigationButtonsPatch)
        val defaultHiddenTabs = hideTabOptions.filterValues { it.value == true }.keys.joinToString(",") { it.name }
        mutableClassDefBy(NAVIGATION_TAB_CLASS).methods.single { it.name == "defaultHiddenTabs" }
            .returnEarly(defaultHiddenTabs)
        mutableClassDefBy(NAVIGATION_BUTTONS_CLASS).replaceResourceIdStubs(
            ResourceType.ID,
            mapOf(
                "homeTabId" to "llTabHome",
                "homeIconId" to "imgTabHome",
                "homeAnimationId" to "ivTabHomeStub",
                "homeLabelId" to "tvTabHome",
                "teraAiTabId" to "llTabTeraAi",
                "raisedBackgroundId" to "mainTabRaisedBg",
            ),
        )

        val tabBar = MineTabFingerprint.match().classDef.type
        fun firstCall(fingerprint: Fingerprint) =
            descriptor(fingerprint.instructionMatches.first().instruction.getReference<MethodReference>()!!)
        val tabFlagFilters = mapOf(
            firstCall(teraAiTabFingerprint(tabBar)) to "$NAVIGATION_BUTTONS_CLASS->showTeraAiTab(Z)Z",
            firstCall(discoverTabFingerprint(tabBar)) to "$NAVIGATION_BUTTONS_CLASS->showDiscoverTab(Z)Z",
        )

        mutableClassDefBy(tabBar).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.indices.reversed().forEach { index ->
                val call = instructions[index].getReference<MethodReference>() ?: return@forEach
                val filter = tabFlagFilters[descriptor(call)] ?: return@forEach
                val result = instructions.getOrNull(index + 1)
                if (result?.opcode != Opcode.MOVE_RESULT) return@forEach
                val register = (result as OneRegisterInstruction).registerA
                method.addInstructions(
                    index + 2,
                    """
                        invoke-static/range { v$register .. v$register }, $filter
                        move-result v$register
                    """,
                )
            }
        }

        homeTabFingerprint(tabBar).method.overrideWhenEnabled("$NAVIGATION_BUTTONS_CLASS->isHomeTabHidden()Z") {
            returnEarly()
        }

        tabChainFingerprint(tabBar).let { tabChain ->
            val (_, rootRead) = tabChain.instructionMatches
            val root = descriptor(rootRead.instruction.getReference<FieldReference>()!!)
            tabChain.method.apply {
                val register = getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
                addInstructions(
                    0,
                    """
                        iget-object v$register, p0, $root
                        invoke-static { v$register }, $NAVIGATION_BUTTONS_CLASS->arrangeTabBar(Landroid/view/View;)V
                    """,
                )
            }
        }

        selectTabFingerprint(tabBar).method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $NAVIGATION_BUTTONS_CLASS->availableTab(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """,
        )
    }
}
