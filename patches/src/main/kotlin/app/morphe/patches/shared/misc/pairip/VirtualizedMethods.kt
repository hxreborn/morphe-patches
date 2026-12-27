/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pairip

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceMethod
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val VM_RUNNER = "Lcom/pairip/VMRunner;"
private const val PAIRIP_PACKAGE = "Lcom/pairip/"

private fun Method.callsVmRunner() = implementation?.instructions?.any {
    it.getReference<MethodReference>()?.definingClass == VM_RUNNER
} == true

internal fun ClassDef.virtualizedMethods() =
    if (type.startsWith(PAIRIP_PACKAGE)) emptyList() else methods.filter { it.callsVmRunner() }

private fun Method.requireVirtualized() = check(callsVmRunner()) {
    "${descriptor(this)} is not a PairIP stub in this build"
}

internal fun MutableClass.replaceVirtualizedMethod(name: String, registers: Int, smali: String) {
    methods.single { it.name == name }.requireVirtualized()
    replaceMethod(name, registers, smali)
}

internal class RestoredMethod(val type: String, val name: String, val registers: Int, val smali: String)

internal fun restoreVirtualizedMethods(methods: List<RestoredMethod>) = methods.forEach { restored ->
    mutableClassDefBy(restored.type).replaceVirtualizedMethod(restored.name, restored.registers, restored.smali)
}

internal fun MutableMethod.replaceVirtualizedBody(smali: String) {
    requireVirtualized()
    removeInstructions(0, instructions.size)
    addInstructions(0, smali)
}
