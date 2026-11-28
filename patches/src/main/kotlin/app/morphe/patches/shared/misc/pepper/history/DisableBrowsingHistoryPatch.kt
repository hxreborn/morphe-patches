/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.history

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.analytics.WorkSuccessFingerprint
import app.morphe.patches.shared.misc.pepper.analytics.returnWorkSuccess
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.registerWidth
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MINIMUM_SEEN_TRACKED_REQUEST_COUNT = 5

private val historyWorkerTypes = listOf(
    "Lcom/pepper/backroundjobs/worker/PostVisitThreadWorker;",
    "Lcom/pepper/backroundjobs/worker/PostShareThreadWorker;",
    "Lcom/pepper/backroundjobs/worker/SendPressedNotificationOcularEventWorker;",
)

private fun Instruction.argumentRegister(position: Int) = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG)[position]
    is RegisterRangeInstruction -> startRegister + position
    else -> error("Unexpected call instruction $opcode")
}

@Suppress("unused")
val disableBrowsingHistoryPatch = patch(
    name = "Disable browsing history",
    description = "Stops visited, shared and seen deals from being recorded on your account.",
) {
    compatibleWith(AppCompatibilities.CHOLLOMETRO, AppCompatibilities.PEPPER)

    execute {
        val successType = WorkSuccessFingerprint.match().classDef.type
        historyWorkerTypes.forEach { workerType ->
            historyWorkerFingerprint(workerType).match().method.returnWorkSuccess(successType)
        }

        val requests = SeenTrackedRequestFingerprint.matchAll().map { it.method }
        check(requests.size >= MINIMUM_SEEN_TRACKED_REQUEST_COUNT) {
            "Expected at least $MINIMUM_SEEN_TRACKED_REQUEST_COUNT seen-tracked requests, got ${requests.size}"
        }
        requests.forEach { request ->
            val requestDescriptor = descriptor(request)
            val parameterIndex = request.markAsSeenParameterIndex()
            val position = 1 + request.parameterTypes.take(parameterIndex).sumOf { it.registerWidth() }
            requestCallFingerprint(request).matchAll().forEach { call ->
                call.method.implementation!!.instructions.withIndex().filter { (_, instruction) ->
                    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                        ?.let(::descriptor) == requestDescriptor
                }.reversed().forEach { (index, instruction) ->
                    call.method.addInstruction(index, "const/16 v${instruction.argumentRegister(position)}, 0x0")
                }
            }
        }
    }
}
