/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.patreon.layout.launcher

import app.morphe.patcher.Match.InstructionMatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.patreon.misc.settings.PATREON_EXTENSION_PACKAGE
import app.morphe.patches.patreon.misc.settings.markFeaturePatched
import app.morphe.patches.patreon.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val HOME_TAB_CLASS = "${PATREON_EXTENSION_PACKAGE}navigation/HomeTab;"

@Suppress("unused")
val hideHomeTabPatch: Patch = patch(
    name = "Hide Home tab",
    description = "Removes the Home tab and starts on Memberships. " +
        "Accounts without memberships keep the tab.",
) {
    compatibleWith(AppCompatibilities.PATREON)

    dependsOn(patchesSettingsPatch)

    execute {
        markFeaturePatched(HOME_TAB_CLASS, hideHomeTabPatch)

        val tabInterface = LauncherStateToStringFingerprint.instructionMatches[1].fieldReference.type
        val membershipsTab = launcherTabToStringFingerprint(tabInterface, "Memberships").classDef
        val homeTab = launcherTabToStringFingerprint(tabInterface, "Home").classDef
        val launcherState = launcherStateFingerprint(membershipsTab.type, homeTab.type)
        val (membershipsRead, homeRead, containsCall, fallbackRead) = launcherState.instructionMatches
        launcherState.method.apply {
            val tabsRegister = getInstruction<FiveRegisterInstruction>(containsCall.index).registerC
            val fallbackIndex = fallbackRead.index
            val fallbackRegister = fallbackRead.getInstruction<OneRegisterInstruction>().registerA
            replaceInstruction(fallbackIndex, "const/4 v$fallbackRegister, 0x0")
            addInstructions(
                fallbackIndex + 1,
                """
                    invoke-interface { v$tabsRegister, v$fallbackRegister }, Ljava/util/List;->get(I)Ljava/lang/Object;
                    move-result-object v$fallbackRegister
                    check-cast v$fallbackRegister, $tabInterface
                """,
            )

            hideHomeRead(membershipsRead, homeRead)
        }
    }
}

private fun MutableMethod.hideHomeRead(membershipsRead: InstructionMatch, homeRead: InstructionMatch) {
    val membershipsRegister = membershipsRead.getInstruction<OneRegisterInstruction>().registerA
    val homeIndex = homeRead.index
    val homeRegister = homeRead.getInstruction<OneRegisterInstruction>().registerA
    val homeTab = homeRead.fieldReference
    addInstructions(
        homeIndex + 1,
        """
            if-eqz v$membershipsRegister, :keep_home
            invoke-static { }, $HOME_TAB_CLASS->isHidden()Z
            move-result v$homeRegister
            if-eqz v$homeRegister, :show_home
            const/4 v$homeRegister, 0x0
            goto :keep_home
            :show_home
            sget-object v$homeRegister, ${descriptor(homeTab)}
        """,
        ExternalLabel("keep_home", getInstruction(homeIndex + 1)),
    )
}
