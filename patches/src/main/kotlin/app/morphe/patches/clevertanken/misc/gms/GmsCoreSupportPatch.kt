/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clevertanken.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.all.misc.gms.gmsCorePackageQueriesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.GMS_CORE_PACKAGE_NAME
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.shared.misc.signature.replaceString
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val PLAY_SERVICES_REQUIRED_MESSAGE =
    "Bitte installieren Sie für diese Funktion Google Play Services."

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Shows the map and its price markers through GmsCore. Requires GmsCore to be installed. " +
        "Price alerts keep using Google Play Services.",
    default = true,
) {
    compatibleWith(AppCompatibilities.CLEVER_TANKEN)

    availability(requireStandardInstall)

    dependsOn(gmsCorePackageQueriesPatch)

    execute {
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
        }

        CheckMapServicesFingerprint.match().let { match ->
            val index = match.instructionMatches.single().index
            val availabilityCall = match.method.getInstruction<FiveRegisterInstruction>(index)
            val managerRegister = availabilityCall.registerC
            val nameRegister = availabilityCall.registerD
            match.method.replaceInstruction(
                index,
                "invoke-virtual { v$managerRegister, v$nameRegister, v$nameRegister }, " +
                    "Landroid/content/pm/PackageManager;->checkSignatures(Ljava/lang/String;Ljava/lang/String;)I",
            )
            match.method.addInstructions(
                index,
                """
                    invoke-virtual { v$nameRegister }, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
                    move-result-object v$managerRegister
                    const-string v$nameRegister, "$GMS_CORE_PACKAGE_NAME"
                """,
            )
        }

        ShowMissingMapServicesFingerprint.method.replaceString(
            PLAY_SERVICES_REQUIRED_MESSAGE,
            "Bitte installieren Sie für die Karte GmsCore.",
        )
    }
}
