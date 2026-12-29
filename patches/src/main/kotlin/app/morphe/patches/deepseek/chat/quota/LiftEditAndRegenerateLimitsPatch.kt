/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.quota

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.deepseek.chat.details.MessageRecordFingerprint
import app.morphe.patches.deepseek.chat.menu.MessageTextFingerprint
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekQuotaExtensionPatch
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.argumentRegisters
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MESSAGE_LIMITS_CLASS = "Lapp/hxreborn/extension/deepseek/quota/MessageLimits;"

private const val CONTINUATION_ARGUMENT = 10

private const val OPTIONS_ARGUMENT = 5

private class MessageReads(message: ClassDef) {
    val type = message.type
    val id = MessageRecordFingerprint.instructionMatches[0].methodReference
    val parent = MessageRecordFingerprint.instructionMatches[1].methodReference
    val files = message.reads(LIST).single { AccessFlags.FINAL.isSet(it.accessFlags) }
    val voice = message.reads(STRING).single {
        !AccessFlags.FINAL.isSet(it.accessFlags) && !AccessFlags.ABSTRACT.isSet(it.accessFlags)
    }

    private fun ClassDef.reads(type: String): List<Method> =
        methods.filter { it.parameterTypes.isEmpty() && it.returnType == type }
}

@Suppress("unused")
val liftEditAndRegenerateLimitsPatch: Patch = patch(
    name = "Lift edit and regenerate limits",
    description = "Lets you edit a message and regenerate a reply past six versions. " +
        "From the seventh on, Regenerate sends your question again as a new version of it.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekQuotaExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("liftEditAndRegenerateLimits", liftEditAndRegenerateLimitsPatch)

        liftQuotas()

        val message = MessageReads(MessageTextFingerprint.classDef)
        routeRegenerate(message)
        routeEdit(message)
    }
}

private fun liftQuotas() {
    val versionCount = MessageVersionCountFingerprint.method
    val (_, editQuota, _, regenerateQuota) = VersionQuotasFingerprint.instructionMatches
    val hooks = mapOf(
        editQuota.fieldReference to "editQuota",
        regenerateQuota.fieldReference to "regenerateQuota",
    )
    val lifted = messageVersionCountCallFingerprint(versionCount).matchAll().flatMap {
        it.method.hookQuotaReads(versionCount, hooks)
    }
    if (lifted.toSet() != hooks.values.toSet()) {
        throw PatchException("Lifted only $lifted, expected ${hooks.values}")
    }
}

private fun MutableMethod.hookQuotaReads(
    versionCount: MethodReference,
    hooks: Map<FieldReference, String>,
): List<String> =
    findInstructionIndicesReversedOrThrow { getReference<MethodReference>() == versionCount }.map { countIndex ->
        val quotaIndex = indexOfFirstInstructionOrThrow(countIndex) {
            opcode == Opcode.IGET_OBJECT && getReference<FieldReference>() in hooks
        }
        val quotaRead = getInstruction<TwoRegisterInstruction>(quotaIndex)
        val quota = quotaRead.registerA
        val hook = hooks.getValue(quotaRead.getReference<FieldReference>()!!)
        addInstructions(
            quotaIndex + 1,
            """
                invoke-static/range { v$quota .. v$quota }, $MESSAGE_LIMITS_CLASS->$hook($INTEGER)$INTEGER
                move-result-object v$quota
            """,
        )
        hook
    }

private fun routeRegenerate(message: MessageReads) {
    val request = RegenerateRequestFingerprint.instructionMatches.last().methodReference
    val options = classDefBy(request.parameterTypes[OPTIONS_ARGUMENT].toString())
    val chosenOption = options.instanceFields.joinToString("\n") {
        """
            iget-object v2, v1, ${descriptor(it)}
            if-nez v2, :chosen
        """
    }
    val versionCount = MessageVersionCountFingerprint.method
    val (chatMessages) = MessageVersionCountFingerprint.instructionMatches
    routeRequest(
        RegenerateRequestFingerprint,
        "hxRegenerate",
        """
            invoke-static/range { p3 .. p3 }, $INTEGER->valueOf(I)$INTEGER
            move-result-object v0
            iget-object v1, p1, ${descriptor(chatMessages.fieldReference)}
            invoke-virtual { v1, v0 }, $LINKED_HASH_MAP->get(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, ${message.type}
            if-eqz v0, :stock
            invoke-static { v0, p1 }, ${descriptor(versionCount)}
            move-result v0
            move-object/from16 v1, p6
            if-eqz v1, :unchanged
            $chosenOption
            :unchanged
            const/4 v2, 0x0
            goto :ask
            :chosen
            const/4 v2, 0x1
            :ask
            invoke-static { v0, v2 }, $MESSAGE_LIMITS_CLASS->resendQuestion(IZ)Z
            move-result v0
            if-eqz v0, :stock
            invoke-virtual { p2 }, ${descriptor(MessageTextFingerprint.method)}
            move-result-object v2
            invoke-virtual { p2 }, ${descriptor(message.parent)}
            move-result-object v3
            invoke-virtual { p2 }, ${descriptor(message.files)}
            move-result-object v4
            move/from16 v5, p4
            move/from16 v6, p5
            invoke-virtual { p2 }, ${descriptor(message.voice)}
            move-result-object v7
            move-object/from16 v8, p7
            invoke-virtual { p2 }, ${descriptor(message.id)}
            move-result v9
            move-object/from16 v10, p10
        """,
    )
}

private fun routeEdit(message: MessageReads) {
    val versionCount = MessageVersionCountFingerprint.method
    routeRequest(
        EditRequestFingerprint,
        "hxEdit",
        """
            invoke-static { p3, p1 }, ${descriptor(versionCount)}
            move-result v0
            invoke-static { v0 }, $MESSAGE_LIMITS_CLASS->sendEditAsNewMessage(I)Z
            move-result v0
            if-eqz v0, :stock
            move-object/from16 v2, p4
            move-object v3, p2
            move-object/from16 v4, p5
            move/from16 v5, p6
            move/from16 v6, p7
            const/4 v7, 0x0
            move-object/from16 v8, p8
            invoke-virtual { p3 }, ${descriptor(message.id)}
            move-result v9
            move-object/from16 v10, p9
        """,
    )
}

private fun routeRequest(caller: Fingerprint, name: String, sendArguments: String) {
    val request = caller.instructionMatches.last()
    val stock = request.methodReference
    val send = NormalSendFingerprint.method
    val parameters = listOf(stock.definingClass) + stock.parameterTypes.map(CharSequence::toString)
    val route = mutableClassDefBy(stock.definingClass).addStaticMethod(
        name,
        parameters,
        stock.returnType,
        send.parameterTypes.size + parameters.size,
        """
            $sendArguments
            move-object v0, p0
            move-object v1, p1
            invoke-static { v9 }, $INTEGER->valueOf(I)$INTEGER
            move-result-object v9
            const/4 v11, 0x0
            check-cast v10, ${send.parameterTypes[CONTINUATION_ARGUMENT]}
            invoke-static/range { v0 .. v11 }, ${descriptor(send)}
            move-result-object v0
            return-object v0
            :stock
            invoke-virtual/range { p0 .. p${parameters.lastIndex} }, ${descriptor(stock)}
            move-result-object v0
            return-object v0
        """,
    )
    val arguments = request.instruction.argumentRegisters()
    caller.method.replaceInstruction(
        request.index,
        "invoke-static/range { v${arguments.first()} .. v${arguments.last()} }, $route",
    )
}
