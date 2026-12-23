/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.ijiami

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.nio.ByteBuffer

internal class ExtensionDex(payloads: List<ByteArray>) {
    private val classes = LinkedHashMap<String, MutableClass>()

    init {
        payloads.forEach { payload ->
            DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(payload)).classes.forEach { classDef ->
                if (classes.put(classDef.type, MutableClass(classDef)) != null) {
                    throw PatchException("Two extension payloads define ${classDef.type}")
                }
            }
        }
    }

    fun classDef(type: String): MutableClass =
        classes[type] ?: throw PatchException("The extension payloads define no class $type")

    fun toBytes(): ByteArray {
        val pool = DexPool(Opcodes.getDefault())
        classes.values.forEach(pool::internClass)
        val store = MemoryDataStore()
        pool.writeTo(store)
        return store.data.copyOf(store.size)
    }
}
