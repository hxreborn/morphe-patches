/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.Patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.runBlocking

internal fun fixtureDex(type: String, methods: List<ImmutableMethod>, fields: List<ImmutableField> = emptyList()): ByteArray {
    val pool = DexPool(Opcodes.getDefault())
    pool.internClass(
        ImmutableClassDef(
            type, AccessFlags.PUBLIC.value, "Ljava/lang/Object;",
            emptyList(), null, null, fields, methods,
        ),
    )
    return MemoryDataStore().also(pool::writeTo).data
}

internal fun runFixture(patch: Patch, dex: ByteArray, resources: ByteArray? = null) {
    val directory = Files.createTempDirectory("patcher-fixture").toFile()
    try {
        val apk = directory.resolve("fixture.apk")
        ZipOutputStream(apk.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
            checkNotNull(object {}.javaClass.getResourceAsStream("/metadata/AndroidManifest.axml")).use { it.copyTo(zip) }
            zip.putNextEntry(ZipEntry("classes.dex"))
            zip.write(dex)
            if (resources != null) {
                zip.putNextEntry(ZipEntry("resources.arsc"))
                zip.write(resources)
            }
        }
        Patcher(PatcherConfig(apk, directory.resolve("work"), targetPatcherVersion = "2.5.0", validate = true))
            .use { patcher ->
                patcher += setOf(patch)
                runBlocking { patcher().collect { it.exception?.let { failure -> throw failure } } }
            }
    } finally {
        directory.deleteRecursively()
    }
}
