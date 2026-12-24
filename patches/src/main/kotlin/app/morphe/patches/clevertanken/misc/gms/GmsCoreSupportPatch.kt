/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clevertanken.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.all.misc.gms.gmsCorePackageQueriesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.cleverTankenGmsCoreMapExtensionPatch
import app.morphe.patches.shared.misc.gms.GMS_CORE_PACKAGE_NAME
import app.morphe.patches.shared.misc.gms.MapUnavailableMessageFingerprint
import app.morphe.patches.shared.misc.gms.MapsCreatorFingerprint
import app.morphe.patches.shared.misc.gms.MapsPlayServicesCheckFingerprint
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.shared.misc.signature.replaceString
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val GMS_CORE_MAP = "Lapp/hxreborn/extension/clevertanken/map/GmsCoreMap;"

private const val GET_SERVICES_STATUS =
    "$GMS_CORE_MAP->getServicesStatus(Landroid/content/Context;Ljava/lang/String;)I"

private const val CAN_SHOW_POSITION =
    "$GMS_CORE_MAP->canShowPosition(Landroid/content/Context;Z)Z"

private const val STYLE_UNAVAILABLE_MESSAGE =
    "$GMS_CORE_MAP->styleUnavailableMessage(Landroid/widget/TextView;)V"

private const val PLAY_SERVICES_REQUIRED_MESSAGE =
    "Bitte installieren Sie für diese Funktion Google Play Services."

private const val GMS_CORE_REQUIRED_MESSAGE =
    "Die Karte braucht GmsCore in der Version für dieses Gerät, zum Beispiel arm64-v8a."

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Shows the map and its price markers through GmsCore. Requires GmsCore for the device's " +
        "architecture. The position dot also needs GmsCore to have precise location access all the time. " +
        "Price alerts keep using Google Play Services.",
    default = true,
) {
    compatibleWith(AppCompatibilities.CLEVER_TANKEN)

    availability(requireStandardInstall)

    dependsOn(gmsCorePackageQueriesPatch, cleverTankenGmsCoreMapExtensionPatch)

    execute {
        val mapsLoader = MapsCreatorFingerprint.matchSingle().originalClassDef
        MapsPlayServicesCheckFingerprint.matchAll(mapsLoader, 1..1).single().let { match ->
            val statusCheck = match.instructionMatches.last()
            val statusRegister = statusCheck.getInstruction<OneRegisterInstruction>().registerA
            match.method.addInstructions(
                statusCheck.index,
                """
                    const-string t0, "$GMS_CORE_PACKAGE_NAME"
                    invoke-static { p0, t0 }, $GET_SERVICES_STATUS
                    move-result v$statusRegister
                """,
            )
        }

        LoadMapsRendererFingerprint.match().let { match ->
            val (_, loadModule, storeContext) = match.instructionMatches
            match.method.addInstructions(
                loadModule.index,
                """
                    const-string t0, "$GMS_CORE_PACKAGE_NAME"
                    const/4 t1, 0x3
                    invoke-virtual { p0, t0, t1 }, Landroid/content/Context;->createPackageContext(Ljava/lang/String;I)Landroid/content/Context;
                    move-result-object p0
                    goto :store_context
                """,
                ExternalLabel("store_context", match.method.getInstruction(storeContext.index)),
            )
            ShowPositionFingerprint.method.addInstructions(
                0,
                """
                    sget-object t0, ${storeContext.fieldReference}
                    invoke-static { t0, p1 }, $CAN_SHOW_POSITION
                    move-result p1
                """,
            )
        }

        CheckMapServicesFingerprint.match().let { match ->
            val index = match.instructionMatches.single().index
            val availabilityCall = match.method.getInstruction<FiveRegisterInstruction>(index)
            val nameRegister = availabilityCall.registerC
            val contextRegister = availabilityCall.registerD
            match.method.replaceInstruction(
                index,
                "invoke-static { v$contextRegister, v$nameRegister }, $GET_SERVICES_STATUS",
            )
            match.method.addInstruction(index, "const-string v$nameRegister, \"$GMS_CORE_PACKAGE_NAME\"")
        }

        ShowMissingMapServicesFingerprint.method.replaceString(
            PLAY_SERVICES_REQUIRED_MESSAGE,
            GMS_CORE_REQUIRED_MESSAGE,
        )

        MapUnavailableMessageFingerprint.matchSingle().let { match ->
            val (_, setText) = match.instructionMatches
            val setTextCall = setText.getInstruction<FiveRegisterInstruction>()
            match.method.addInstructions(
                setText.index,
                """
                    invoke-static { v${setTextCall.registerC} }, $STYLE_UNAVAILABLE_MESSAGE
                    const-string v${setTextCall.registerD}, "$GMS_CORE_REQUIRED_MESSAGE"
                """,
            )
        }
    }
}
