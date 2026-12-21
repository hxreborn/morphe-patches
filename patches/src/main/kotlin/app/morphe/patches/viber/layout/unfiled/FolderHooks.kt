/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.unfiled

import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal fun Method.fieldWrittenFromParameter(parameterIndex: Int, type: String): FieldReference {
    val register = p0Register + 1 + parameterIndex
    return implementation!!.instructions.single {
        (it.opcode == Opcode.IPUT_OBJECT || it.opcode == Opcode.IPUT) &&
            (it as TwoRegisterInstruction).registerA == register &&
            it.registerB == p0Register &&
            it.getReference<FieldReference>()!!.type == type
    }.getReference<FieldReference>()!!
}

internal fun folderQueryDispatcher(): MutableMethod {
    val folderQuery = FolderQueryFingerprint.method
    val dispatcher = if (folderQuery.parameterTypes.isEmpty()) {
        folderQueryDispatcherFingerprint(folderQuery).method
    } else {
        folderQuery
    }
    check(AccessFlags.STATIC.isSet(dispatcher.accessFlags)) { "Folder query dispatcher ${dispatcher.name} is not static" }
    check(dispatcher.parameterTypes.size == 2) {
        "Folder query dispatcher ${dispatcher.name} takes ${dispatcher.parameterTypes}, expected two parameters"
    }
    return dispatcher
}
