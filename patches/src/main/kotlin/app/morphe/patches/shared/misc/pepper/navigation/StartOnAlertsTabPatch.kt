/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val START_ITEM_REGISTERS = 5
private const val ALERTS_ITEM_DEFAULTS_MASK = 0x5

@Suppress("unused")
val startOnAlertsTabPatch: Patch = patch(
    name = "Start on Alerts tab",
    description = "Opens the Alerts tab instead of Home when you start the app from the launcher. " +
        "Links and notifications open their own screen.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch)

    execute {
        val alertsItemConstructor = descriptor(AlertsBottomItemDefaultsConstructorFingerprint.originalMethod)
        val initialItemMatch = InitialBottomItemFingerprint.match()
        val (homeInit, initialItemStore) = initialItemMatch.instructionMatches
        val homeRegister = homeInit.getInstruction<FiveRegisterInstruction>().registerC
        val store = initialItemStore.getInstruction<TwoRegisterInstruction>()
        val homeFallbackMove = initialItemMatch.method.getInstruction(initialItemStore.index - 1) as? TwoRegisterInstruction
        if (homeFallbackMove?.registerA != store.registerA || homeFallbackMove.registerB != homeRegister) {
            throw PatchException("No Home fallback move before the initial bottom item store in ${descriptor(initialItemMatch.method)}")
        }

        val startItemMethod = initialItemMatch.classDef.addMethod(
            "hxStartBottomItem",
            listOf(BOTTOM_ITEM),
            BOTTOM_ITEM,
            AccessFlags.PRIVATE.value,
            START_ITEM_REGISTERS,
            """
                invoke-virtual { p0 }, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
                move-result-object v0
                invoke-virtual { v0 }, Landroid/content/Intent;->getAction()Ljava/lang/String;
                move-result-object v1
                const-string v2, "android.intent.action.MAIN"
                invoke-virtual { v2, v1 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :not_launcher_start
                const-string v1, "android.intent.category.LAUNCHER"
                invoke-virtual { v0, v1 }, Landroid/content/Intent;->hasCategory(Ljava/lang/String;)Z
                move-result v1
                if-eqz v1, :not_launcher_start
                new-instance v0, $ALERTS_BOTTOM_ITEM
                const/4 v1, 0x0
                const/4 v2, $ALERTS_ITEM_DEFAULTS_MASK
                invoke-direct { v0, v1, v1, v2 }, $alertsItemConstructor
                return-object v0
                :not_launcher_start
                return-object p1
            """,
        )

        initialItemMatch.method.addInstructions(
            initialItemStore.index,
            """
                invoke-direct { v${store.registerB}, v${store.registerA} }, ${descriptor(startItemMethod)}
                move-result-object v${store.registerA}
            """,
        )
        markPatchApplied("startOnAlertsTab", startOnAlertsTabPatch)
    }
}
