/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.smali

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.nio.ByteBuffer
import kotlin.test.Test
import kotlin.test.assertEquals

internal class SmaliMethodsTest {
    private val stub = """
        .class public Lexample/Stub;
        .super Ljava/lang/Object;
        .method static text()Ljava/lang/String;
        .registers 1
        const/4 v0, 0x0
        return-object v0
        .end method
    """.trimIndent()

    private fun returnedText(value: String): String {
        val dex = DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(assembleDex(listOf(stub))))
        val method = MutableClass(dex.classes.single()).methods.single()
        method.returnString(value)
        val constant = method.implementation!!.instructions.first() as ReferenceInstruction
        return (constant.reference as StringReference).string
    }

    @Test
    fun `returned text keeps line breaks, tabs, quotes and backslashes`() {
        listOf(
            "First patch\tIts description\nSecond patch\tIts description",
            """{"token":"value"}""",
            "Shows the app's menu",
            """C:\new\table""",
            "µTorrent 日本語",
        ).forEach { text -> assertEquals(text, returnedText(text)) }
    }
}
