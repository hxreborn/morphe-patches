/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.weather24.forecast

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.weather24RememberForecastListExtensionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.weather24.misc.settings.markPatchApplied
import app.morphe.patches.weather24.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val REMEMBERED_LIST_CLASS = "Lapp/hxreborn/extension/weather24/forecast/RememberedList;"
private const val LINK_TIMESTAMP = Int.MIN_VALUE
private const val TIMESTAMP_ARGUMENT = 3

private fun saveChosenList() {
    val storePreferences = DetailViewModelConstructorFingerprint.instructionMatches.single()
    val preferences = storePreferences.getInstruction<TwoRegisterInstruction>().registerA
    DetailViewModelConstructorFingerprint.method.addInstruction(
        storePreferences.index + 1,
        "invoke-static { v$preferences }, $REMEMBERED_LIST_CLASS->attach(Landroid/content/SharedPreferences;)V",
    )
    listOf(DetailTabTappedFingerprint, DetailPageSwipedFingerprint).forEach {
        it.method.addInstruction(0, "invoke-static { p1 }, $REMEMBERED_LIST_CLASS->save(Ljava/lang/Enum;)V")
    }
}

private fun openSavedList() {
    val copyState = OpenedDetailListFingerprint.instructionMatches.single()
    val listPosition = copyState.methodReference.parameterTypes.indexOf(DETAIL_LIST_CLASS)
    val list = copyState.instruction.argumentRegister(listPosition)
    OpenedDetailListFingerprint.method.addInstructions(
        copyState.index,
        """
            invoke-virtual { p1 }, $DETAIL_TIMESTAMP_CLASS->getTimeStampInMillis()J
            move-result-wide t0
            invoke-static { v$list, t0, t1 }, $REMEMBERED_LIST_CLASS->listToOpen(Ljava/lang/Enum;J)Ljava/lang/Enum;
            move-result-object v$list
            check-cast v$list, $DETAIL_LIST_CLASS
        """,
    )
}

private fun keepListOfLinks() {
    val buildIntent = OpenDetailsFromLinkFingerprint.instructionMatches.single()
    val timestamp = buildIntent.instruction.argumentRegister(TIMESTAMP_ARGUMENT)
    OpenDetailsFromLinkFingerprint.method.addInstructions(
        buildIntent.index,
        """
            const v$timestamp, $LINK_TIMESTAMP
            invoke-static { v$timestamp }, $DETAIL_TIMESTAMP_CLASS->create(I)$DETAIL_TIMESTAMP_CLASS
            move-result-object v$timestamp
        """,
    )
}

@Suppress("unused")
val rememberForecastListPatch: Patch = patch(
    name = "Remember forecast list",
    description = "Opens the forecast details on the list you chose last: 48 hours, 7 days or 16 days. " +
        "A tapped hour or day opens as usual, and links open 48 hours.",
) {
    dependsOn(weather24RememberForecastListExtensionPatch, spoofCertificateHeaderPatch, patchesSettingsPatch)
    compatibleWith(AppCompatibilities.WEATHER24)

    execute {
        markPatchApplied("rememberForecastList", rememberForecastListPatch)
        saveChosenList()
        openSavedList()
        keepListOfLinks()
    }
}
