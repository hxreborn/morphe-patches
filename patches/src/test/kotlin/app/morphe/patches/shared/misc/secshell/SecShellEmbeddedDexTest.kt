/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.secshell

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.Adler32
import java.util.zip.CRC32
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

private const val CIPHER_HEAD_SIZE = 0x20000
private const val STUB_SIZE = 4096
private const val FIELDS_PER_CLASS = 500
private const val FILE_SIZE_OFFSET = 32

class SecShellEmbeddedDexTest {
    private val keystream = Random(1).nextBytes(CIPHER_HEAD_SIZE)
    private val firstDex = dexWithClasses(80)
    private val secondDex = dexWithClasses(70)
    private val packed = pack(firstDex, secondDex)

    @Test
    fun `reads every embedded dex`() {
        val container = SecShellEmbeddedDex(packed)

        assertEquals(listOf("payload0.dex", "payload1.dex"), container.dexEntries())
        assertContentEquals(firstDex, container.read("payload0.dex"))
        assertContentEquals(secondDex, container.read("payload1.dex"))
    }

    @Test
    fun `smaller replacement keeps the length the shell loads`() {
        val rebuilt = SecShellEmbeddedDex(packed).withEntries(mapOf("payload0.dex" to dexWithClasses(40)))
        val slot = rebuilt.copyOfRange(STUB_SIZE, STUB_SIZE + firstDex.size).cipheredHead()

        assertEquals(firstDex.size, slot.intAt(FILE_SIZE_OFFSET))
        assertEquals(adler32(slot), slot.intAt(8))
        assertEquals(40, DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(slot)).classes.size)
    }

    @Test
    fun `replacement keeps the packed file checksums`() {
        val rebuilt = SecShellEmbeddedDex(packed).withEntries(mapOf("payload0.dex" to dexWithClasses(40)))

        assertEquals(packed.size, rebuilt.size)
        assertEquals(crc32(packed), crc32(rebuilt))
        assertEquals(adler32(rebuilt), rebuilt.intAt(8))
    }

    private fun pack(vararg dexes: ByteArray): ByteArray {
        val stub = ByteArray(STUB_SIZE).also { dexes.first().copyInto(it, endIndex = 8) }
        val footer = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putInt(STUB_SIZE).put("fdex".toByteArray())
        return dexes.fold(stub) { packed, dex -> packed + dex.cipheredHead() } + footer.array()
    }

    private fun ByteArray.cipheredHead() = copyOf().also { bytes ->
        keystream.indices.forEach { bytes[it] = (bytes[it].toInt() xor keystream[it].toInt()).toByte() }
    }

    private fun dexWithClasses(count: Int): ByteArray {
        val pool = DexPool(Opcodes.getDefault())
        repeat(count) { classIndex ->
            val type = "Lpayload/Class$classIndex;"
            val fields = List(FIELDS_PER_CLASS) {
                ImmutableField(type, "field${classIndex}_$it", "I", AccessFlags.PUBLIC.value, null, null, null)
            }
            pool.internClass(
                ImmutableClassDef(type, AccessFlags.PUBLIC.value, "Ljava/lang/Object;", null, null, null, fields, null),
            )
        }
        return MemoryDataStore().also(pool::writeTo).let { it.data.copyOf(it.size) }
    }

    private fun ByteArray.intAt(offset: Int) = ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).getInt(offset)

    private fun adler32(bytes: ByteArray) = Adler32().apply { update(bytes, 12, bytes.size - 12) }.value.toInt()

    private fun crc32(bytes: ByteArray) = CRC32().apply { update(bytes) }.value.toInt()
}
