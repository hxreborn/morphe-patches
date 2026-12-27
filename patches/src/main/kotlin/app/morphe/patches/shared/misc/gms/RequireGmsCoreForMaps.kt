/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val MAPS_SDK_CLASS = "Lcom/google/android/gms/maps/GoogleMapOptions;"
private const val CAN_SHOW_MAP_POSITION = "Lapp/hxreborn/extension/shared/gms/MapPosition;->canShow(Z)Z"
private const val SERVICE_MISSING = 1
private const val WIDER_THAN_ANY_SCREEN_PX = 0x7fff
private const val GRAVITY_CENTER_HORIZONTAL = 1

internal fun requireGmsCoreForMaps() {
    if (classDefByOrNull(MAPS_SDK_CLASS) == null) return

    val microG = selectedMicroG
    val mapsLoader = MapsCreatorFingerprint.matchSingle().originalClassDef
    MapsPlayServicesCheckFingerprint.matchAll(mapsLoader, 1..1).single().let { match ->
        val statusCheck = match.instructionMatches.last()
        val statusRegister = statusCheck.getInstruction<OneRegisterInstruction>().registerA
        match.method.addInstructions(
            statusCheck.index,
            """
                invoke-virtual { p0 }, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
                move-result-object t0
                const-string t1, "${microG.packageName}"
                invoke-virtual { t0, t1, t1 }, Landroid/content/pm/PackageManager;->checkSignatures(Ljava/lang/String;Ljava/lang/String;)I
                move-result v$statusRegister
                if-eqz v$statusRegister, :gms_core_installed
                const/4 v$statusRegister, $SERVICE_MISSING
            """,
            ExternalLabel("gms_core_installed", statusCheck),
        )
    }

    MapUnavailableMessageFingerprint.matchSingle().let { match ->
        val (_, setText) = match.instructionMatches
        val setTextCall = setText.getInstruction<FiveRegisterInstruction>()
        match.method.addInstructions(
            setText.index,
            """
                const/4 t0, 0x1
                invoke-virtual { v${setTextCall.registerC}, t0 }, Landroid/view/View;->setFitsSystemWindows(Z)V
                const/16 t0, $WIDER_THAN_ANY_SCREEN_PX
                invoke-virtual { v${setTextCall.registerC}, t0 }, Landroid/view/View;->setMinimumWidth(I)V
                const/4 t0, $GRAVITY_CENTER_HORIZONTAL
                invoke-virtual { v${setTextCall.registerC}, t0 }, Landroid/widget/TextView;->setGravity(I)V
                const-string v${setTextCall.registerD}, "Install ${microG.label} to see this map"
            """,
        )
    }

    hidePositionWithoutLocationAccess()
}

private fun hidePositionWithoutLocationAccess() {
    val delegateTypes = MapDelegateFingerprint.matchAllOrNull().orEmpty().flatMap { match ->
        val createdTypes = match.method.instructions
            .filter { it.opcode == Opcode.NEW_INSTANCE }
            .mapNotNull { it.getReference<TypeReference>()?.type }
        createdTypes + match.classDef.type
    }.distinct()

    delegateTypes.mapNotNull { classDefByOrNull(it) }.forEach { delegate ->
        ShowMapPositionFingerprint.matchAllOrNull(delegate)?.forEach { match ->
            match.method.addInstructions(
                0,
                """
                    invoke-static { p1 }, $CAN_SHOW_MAP_POSITION
                    move-result p1
                """,
            )
        }
    }
}
