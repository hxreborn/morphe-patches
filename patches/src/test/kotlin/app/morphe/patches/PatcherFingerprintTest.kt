/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.StringComparisonType.STARTS_WITH
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.toInstructions
import app.morphe.patches.protonvpn.misc.anchors.resourceField
import app.morphe.patches.protonvpn.misc.anchors.resourceFieldsPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.value.ImmutableIntEncodedValue
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import com.reandroid.arsc.chunk.TableBlock
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val FIXTURE_CLASS = "Lfixture/Matcher;"
private const val FIXTURE_RESOURCE = "spinner"

internal class PatcherFingerprintTest {
    @Test
    fun `validate exact strings prefix matching and retry`() {
        val prefix = "fixture-marker"
        val firstMethod = fixtureMethod(
            "first",
            """
                const-string v0, "$prefix first"
                const/4 v0, 0x1
                nop
                const/4 v0, 0x1
                const/4 v0, 0x2
                return-void
            """,
        )
        val secondMethod = fixtureMethod("second", "const-string v0, \"$prefix second\"\nreturn-void")
        val dex = fixtureDex(listOf(firstMethod, secondMethod))
        val checkMatches = patch(name = "Check fixture matches") {
            execute {
                val exact = Fingerprint(strings = listOf(prefix))
                val prefixed = Fingerprint(filters = listOf(string(prefix, STARTS_WITH)))
                val consecutive = Fingerprint(filters = listOf(literal(1), literal(2, location = MatchAfterImmediately())))

                assertNull(exact.matchOrNull())
                assertEquals(setOf("first", "second"), prefixed.matchAll(2..2).map { it.method.name }.toSet())
                assertEquals(listOf(3, 4), consecutive.match().instructionMatches.map { it.index })
                val failure = assertFailsWith<PatchException> { prefixed.match() }
                assertTrue(failure.message.orEmpty().contains("Expected a single match but found 2 matches"))
            }
        }

        runFixture(checkMatches, dex)
    }

    @Test
    fun `match obfuscated helper by argument order variants and group key literal`() {
        val key = 0x7a5581ca
        val leftToRight = fixtureMethod(
            "leftToRight",
            "const v0, $key\ninvoke-static { v0, v0, v0, v0, v0 }, $FIXTURE_CLASS->lerp(JJF)J\nreturn-void",
        )
        val rightToLeft = fixtureMethod(
            "rightToLeft",
            "invoke-static { v0, v0, v0, v0, v0 }, $FIXTURE_CLASS->lerp(JFJ)J\nreturn-void",
        )
        val dex = fixtureDex(listOf(leftToRight, rightToLeft))
        val checkMatches = patch(name = "Check fixture variants") {
            execute {
                val lerp = Fingerprint(
                    filters = listOf(
                        anyInstruction(
                            methodCall(parameters = listOf("J", "J", "F"), returnType = "J"),
                            methodCall(parameters = listOf("J", "F", "J"), returnType = "J"),
                        ),
                    ),
                )
                val keyed = Fingerprint(filters = listOf(literal(key)))

                assertEquals(setOf("leftToRight", "rightToLeft"), lerp.matchAll(2..2).map { it.method.name }.toSet())
                assertEquals("leftToRight", keyed.match().method.name)
            }
        }

        runFixture(checkMatches, dex)
    }

    @Test
    fun `match range constructor then call and result by shape`() {
        val selector = "invoke-direct/range { v0 .. v5 }, Lfixture/Lambda;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;B)V"
        val select = "invoke-virtual { v0, v1, v2, v3 }, Lfixture/Manager;->select(Ljava/lang/Object;Ljava/lang/Object;Lfixture/Excluded;Ljava/lang/Object;)Ljava/lang/Object;"
        val selection = fixtureMethod("selection", "$selector\n$select\nmove-result-object v0\nreturn-void", registers = 6)
        val withoutSelector = fixtureMethod("withoutSelector", "$select\nmove-result-object v0\nreturn-void", registers = 6)
        val dex = fixtureDex(listOf(selection, withoutSelector))
        val checkMatches = patch(name = "Check fixture selection") {
            execute {
                val fingerprint = Fingerprint(
                    filters = listOf(
                        anyInstruction(
                            methodCall(
                                name = "<init>",
                                parameters = List(4) { "Ljava/lang/Object;" } + "B",
                                opcodes = listOf(Opcode.INVOKE_DIRECT_RANGE),
                            ),
                            methodCall(
                                name = "<init>",
                                parameters = List(4) { "Ljava/lang/Object;" } + "I",
                                opcodes = listOf(Opcode.INVOKE_DIRECT_RANGE),
                            ),
                        ),
                        methodCall(
                            definingClass = "Lfixture/Manager;",
                            parameters = listOf("L", "Ljava/lang/Object;", "Lfixture/Excluded;", "L"),
                            returnType = "Ljava/lang/Object;",
                        ),
                        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
                    ),
                )

                val match = fingerprint.match()
                assertEquals("selection", match.method.name)
                assertEquals(listOf(0, 1, 2), match.instructionMatches.map { it.index })
            }
        }

        runFixture(checkMatches, dex)
    }

    @Test
    fun `refresh resource field and literal matches for the next APK`() {
        val fingerprint = Fingerprint(filters = listOf(resourceField(ResourceType.ID, FIXTURE_RESOURCE)))
        val results = mutableListOf<Set<String>>()
        val checkMatches = patch(name = "Check fixture resource") {
            dependsOn(resourceFieldsPatch)
            execute {
                results += fingerprint.matchAll(2..2).map { it.method.name }.toSet()
            }
        }

        val resourceIds = mutableSetOf<Int>()
        for (extraEntry in listOf(false, true)) {
            val table = TableBlock()
            val pkg = table.newPackage(0x7f, "fixture.app")
            if (extraEntry) pkg.getOrCreate("", "id", "placeholder").setDataAsBoolean(false)
            val entry = pkg.getOrCreate("", "id", FIXTURE_RESOURCE)
            entry.setDataAsBoolean(false)
            table.refresh()
            val id = entry.resourceId
            assertTrue(resourceIds.add(id), "Fixture APKs must use different resource IDs")
            val field = ImmutableField(
                FIXTURE_CLASS, "spinner", "I", AccessFlags.STATIC.value,
                ImmutableIntEncodedValue(id), emptyList(), emptySet(),
            )
            val dex = fixtureDex(
                listOf(
                    fixtureMethod("byField", "sget v0, $FIXTURE_CLASS->spinner:I\nreturn-void"),
                    fixtureMethod("byLiteral", "const v0, $id\nreturn-void"),
                ),
                listOf(field),
            )
            runFixture(checkMatches, dex, table.bytes)
        }

        assertEquals(List(2) { setOf("byField", "byLiteral") }, results)
    }

    private fun fixtureMethod(name: String, smali: String, registers: Int = 1) = ImmutableMethod(
        FIXTURE_CLASS, name, emptyList(), "V",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null, null, ImmutableMethodImplementation(registers, smali.trimIndent().toInstructions(), null, null),
    )

    private fun fixtureDex(methods: List<ImmutableMethod>, fields: List<ImmutableField> = emptyList()): ByteArray {
        val pool = DexPool(Opcodes.getDefault())
        pool.internClass(
            ImmutableClassDef(
                FIXTURE_CLASS, AccessFlags.PUBLIC.value, "Ljava/lang/Object;",
                emptyList(), null, null, fields, methods,
            ),
        )
        return MemoryDataStore().also(pool::writeTo).data
    }

    private fun runFixture(patch: Patch, dex: ByteArray, resources: ByteArray? = null) {
        val directory = Files.createTempDirectory("patcher-fingerprint").toFile()
        try {
            val apk = directory.resolve("fixture.apk")
            ZipOutputStream(apk.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
                checkNotNull(javaClass.getResourceAsStream("/metadata/AndroidManifest.axml")).use { it.copyTo(zip) }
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
}
