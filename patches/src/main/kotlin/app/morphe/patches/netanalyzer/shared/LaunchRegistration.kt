/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions

internal fun registerAtLaunch(receiver: String, registration: String, classes: List<String> = emptyList()) {
    val onCreate = MainActivityOnCreateFingerprint.method
    val registers = (0..classes.size).map { "t$it" }
    onCreate.addInstructions(
        0,
        buildString {
            classes.zip(registers).forEach { (type, register) -> appendLine("const-class $register, $type") }
            appendLine("const-string ${registers.last()}, \"$registration\"")
            appendLine("invoke-static { ${registers.joinToString()} }, $receiver")
        },
    )
}
