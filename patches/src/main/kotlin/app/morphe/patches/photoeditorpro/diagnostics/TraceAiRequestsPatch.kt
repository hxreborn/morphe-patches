/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.photoeditorpro.diagnostics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patches.photoeditorpro.misc.fix.platform.AiRequestInterceptorFingerprint
import app.morphe.patches.photoeditorpro.misc.fix.platform.spoofIosPlatformPatch
import app.morphe.patches.photoeditorpro.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.photoeditorpro.shared.EXTENSION_PACKAGE
import app.morphe.patches.photoeditorpro.shared.markPatchInstalled
import app.morphe.patches.photoeditorpro.shared.markPatchMetadata
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patches.shared.misc.extension.photoeditorproInspectAiRequestsExtensionPatch

private const val AI_TRACE_CLASS = "$EXTENSION_PACKAGE/trace/AiTrace;"
private const val AI_TRACE_INTERCEPTOR_CLASS = "$EXTENSION_PACKAGE/trace/AiTraceInterceptor;"
private const val OBJECT = "Ljava/lang/Object;"

@Suppress("unused")
val traceAiRequestsPatch: Patch = patch(
    name = "Inspect AI requests",
    description = "Shows the network calls an AI tool makes, such as HTTP requests and " +
        "Firebase uploads. Keeps a log of them.",
) {
    dependsOn(photoeditorproInspectAiRequestsExtensionPatch)
    compatibleWith(AppCompatibilities.PHOTO_EDITOR_PRO)
    dependsOn(spoofIosPlatformPatch, spoofSignaturePatch)

    execute {
        markPatchMetadata("traceAiRequests", traceAiRequestsPatch)
        val appInterceptor = AiRequestInterceptorFingerprint.match()
        val interceptorClass = appInterceptor.classDef.type
        val interceptorInterface = appInterceptor.classDef.interfaces.singleOrNull()
            ?: throw PatchException("$interceptorClass does not implement a single interface")
        val interceptMethod = appInterceptor.method

        mutableClassDefBy(AI_TRACE_INTERCEPTOR_CLASS).apply {
            val intercept = methods.single { it.name == "intercept" && it.parameterTypes == listOf(OBJECT) }
            addPatchInterface(
                interceptorInterface,
                interceptMethod.name,
                intercept,
                interceptMethod.parameterTypes.map(CharSequence::toString),
            )
        }

        requestClientInterceptorFingerprint(interceptorClass).match().let { match ->
            match.method.apply {
                val newIndex = match.instructionMatches.single().index
                val register = getInstruction<OneRegisterInstruction>(newIndex).registerA
                val constructorIndex = indexOfFirstInstructionOrThrow(newIndex) {
                    opcode == Opcode.INVOKE_DIRECT && (this as FiveRegisterInstruction).registerC == register
                }

                addInstructions(
                    constructorIndex + 1,
                    """
                        invoke-static { v$register }, $AI_TRACE_INTERCEPTOR_CLASS->wrap($OBJECT)$OBJECT
                        move-result-object v$register
                        check-cast v$register, $interceptorInterface
                    """,
                )
            }
        }

        StoragePutFileFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $AI_TRACE_CLASS->upload($OBJECT)V",
        )

        markPatchInstalled("pep_log_endpoints")
        markPatchInstalled("pep_overlay_position")
        markPatchInstalled("pep_overlay_linger")
    }
}
