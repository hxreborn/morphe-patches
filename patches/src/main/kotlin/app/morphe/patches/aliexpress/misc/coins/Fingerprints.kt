/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.coins

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val API_VERSION = Regex("\\d+\\.\\d+")

private class ApiVersionFilter : InstructionFilter {
    override val location: InstructionLocation = InstructionLocation.MatchAfterImmediately()

    override fun matches(enclosingMethod: Method, instruction: Instruction) =
        instruction.getReference<StringReference>()?.string?.let(API_VERSION::matches) == true
}

internal object TaskRequestFingerprint : Fingerprint(
    filters = listOf(
        string("mtop.aliexpress.social.interactive.taskplatform.icon.query"),
        ApiVersionFilter(),
    ),
)

internal object CompleteRequestFingerprint : Fingerprint(
    filters = listOf(
        string("mtop.aliexpress.interactive.task.process.complete"),
        ApiVersionFilter(),
    ),
)
