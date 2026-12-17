/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.channelusage

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.netanalyzer.shared.addAppliedPatch
import app.morphe.patches.netanalyzer.shared.EXTENSION_PACKAGE
import app.morphe.patches.netanalyzer.shared.FEATURES_CLASS
import app.morphe.patches.netanalyzer.shared.MenuSection
import app.morphe.patches.netanalyzer.shared.WIFI_PAGER_MENU
import app.morphe.patches.netanalyzer.shared.addMenuEntry
import app.morphe.patches.netanalyzer.shared.composableFingerprint
import app.morphe.patches.netanalyzer.shared.composableParameters
import app.morphe.patches.netanalyzer.shared.patchesMenuPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.util.MethodUtil
import app.morphe.patches.shared.misc.extension.netanalyzerChannelUsageActivityExtensionPatch
import app.morphe.patches.shared.misc.extension.netanalyzerChartViewExtensionPatch

private const val HAS_USAGE_PAGE = "hasUsagePage"
private const val SHOW_USAGE_PAGE = 1
private const val CHANNEL_USAGE_ACTIVITY = "$EXTENSION_PACKAGE.channelusage.ChannelUsageActivity"

@Suppress("unused")
val channelUsagePatch: Patch = patch(
    name = "Wi-Fi channel usage",
    description = "Adds a chart of how busy each Wi-Fi channel is, stacking the networks that share it.",
) {
    dependsOn(netanalyzerChannelUsageActivityExtensionPatch, netanalyzerChartViewExtensionPatch)
    compatibleWith(AppCompatibilities.NETWORK_ANALYZER)
    availability(requireArm64)
    dependsOn(patchesMenuPatch)

    execute {
        addAppliedPatch(channelUsagePatch)
        addMenuEntry(MenuSection.NETWORK, "Channel Usage", CHANNEL_USAGE_ACTIVITY)

        val menu = composableFingerprint(WIFI_PAGER_MENU).match()
        val parameters = menu.composableParameters()
        val usagePageIndex = parameters.indexOf(HAS_USAGE_PAGE)
        if (usagePageIndex < 0) throw PatchException("$WIFI_PAGER_MENU takes $parameters, expected $HAS_USAGE_PAGE")
        val method = menu.method
        if (method.parameterTypes.take(usagePageIndex).any { it.toString() == "J" || it.toString() == "D" }) {
            throw PatchException("$WIFI_PAGER_MENU has a wide parameter before $HAS_USAGE_PAGE")
        }
        val usagePageRegister = method.implementation!!.registerCount - MethodUtil.getParameterRegisterCount(method) + usagePageIndex
        method.addInstruction(0, "const/4 v$usagePageRegister, $SHOW_USAGE_PAGE")

        val usageItem = ChannelUsageMenuItemFingerprint.match()
        val (_, _, itemCall) = usageItem.instructionMatches
        val onClickRegister = itemCall.getInstruction<FiveRegisterInstruction>().registerE
        val onClickType = usageItem.method.instructions.take(itemCall.index).last {
            it.opcode == Opcode.NEW_INSTANCE && (it as OneRegisterInstruction).registerA == onClickRegister
        }.getReference<TypeReference>()!!.type

        val selection = pageSelectionFingerprint(onClickType).match()
        val (pageLiteral, selectPage, savePage) = selection.instructionMatches
        val register = pageLiteral.getInstruction<OneRegisterInstruction>().registerA
        selection.method.replaceInstruction(
            pageLiteral.index,
            "const-string v$register, \"$CHANNEL_USAGE_ACTIVITY\"",
        )
        selection.method.replaceInstruction(selectPage.index, "invoke-static { v$register }, $FEATURES_CLASS->open(Ljava/lang/String;)V")
        selection.method.replaceInstruction(savePage.index, "nop")
    }
}
