/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.networkflow.misc.fix.signature

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.networkflow.shared.APPLICATION_CLASS
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofSignature
import app.morphe.patches.shared.misc.extension.sharedSignatureExtensionPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val ORIGINAL_CREATOR_FIELD =
    "Landroid/content/pm/ApplicationInfo;->CREATOR:Landroid/os/Parcelable\$Creator;"

val spoofSignaturePatch = patch {
    dependsOn(sharedSignatureExtensionPatch)
    compatibleWith(AppCompatibilities.NETWORKFLOW)

    execute {
        spoofSignature(APPLICATION_CLASS)

        if (SignatureSpoofCheckFingerprint.matchAllOrNull() == null) return@execute

        DeniedClassLookupFingerprint.matchAll(3..3).forEach { match ->
            val (_, deniedClassName) = match.instructionMatches
            val nameRegister = deniedClassName.getInstruction<ThreeRegisterInstruction>().registerA
            match.method.replaceInstruction(deniedClassName.index, "const/16 v$nameRegister, 0x0")
        }

        SignatureSpoofCheckFingerprint.matchAll(3..3).forEach { match ->
            val (binderCheck, _, _, superclass, packageInfoCreator) = match.instructionMatches
            val creatorRegister = packageInfoCreator.getInstruction<OneRegisterInstruction>().registerA
            val superclassRegister = superclass.getInstruction<OneRegisterInstruction>().registerA
            val binderCheckRegister = binderCheck.getInstruction<TwoRegisterInstruction>().registerA

            match.method.apply {
                replaceInstruction(packageInfoCreator.index, "sget-object v$creatorRegister, $ORIGINAL_CREATOR_FIELD")
                addInstruction(superclass.index + 1, "const-class v$superclassRegister, Landroid/app/Application;")
                replaceInstruction(binderCheck.index, "const/4 v$binderCheckRegister, 0x0")
            }
        }
    }
}
