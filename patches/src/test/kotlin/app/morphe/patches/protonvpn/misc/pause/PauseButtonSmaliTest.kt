/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.pause

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

internal class PauseButtonSmaliTest {
    private val fourBitOpcodes = setOf("invoke-static", "move-object", "const/4", "int-to-float")
    private val maxFourBitRegister = 15

    private fun smali(start: Int, spacerArguments: (PauseButtonRegisters) -> List<String>): String {
        fun register(offset: Int) = "v${start + offset}"
        val registers = PauseButtonRegisters(
            changed = register(0),
            defaults = register(1),
            text = register(5),
            onClick = register(3),
            enabled = register(6),
            modifier = register(4),
            last = register(6),
        )
        return pauseButtonSmali(
            registers,
            spacerArguments(registers),
            PauseButtonCalls("Lheight;->h(LL;F)LL;", "Lspacer;->s(LL;LC;)V", "Lbutton;->b()V", "LClick;", "LL;"),
        )
    }

    private fun lines(smali: String) = smali.lines().map(String::trim).filter(String::isNotEmpty)

    private fun registerNumbers(line: String) = Regex("""\bv(\d+)\b""").findAll(line).map { it.groupValues[1].toInt() }

    @Test
    fun `high registers only use instructions that address them`() {
        for (start in listOf(0, 8, 15, 40)) {
            val offenders = lines(smali(start) { listOf("v${start + 2}", it.text) })
                .filter { line ->
                    val opcode = line.substringBefore(" ")
                    opcode in fourBitOpcodes && registerNumbers(line).any { it > maxFourBitRegister }
                }

            assertEquals(emptyList(), offenders, "start register v$start")
        }
    }

    @Test
    fun `spacer arguments keep the order of the spacer parameters`() {
        val lines = lines(smali(15) { listOf("v17", it.text) })

        val spacerIndex = lines.indexOfFirst { it.contains("Lspacer;") }

        assertEquals("move-object/from16 v15, v17", lines[spacerIndex - 2])
        assertEquals("move-object/from16 v16, v20", lines[spacerIndex - 1])
    }

    @Test
    fun `button call covers the whole register range`() {
        val last = lines(smali(15) { listOf("v17", it.text) }).last()

        assertTrue(last.startsWith("invoke-static/range { v15 .. v21 }"), last)
    }
}
