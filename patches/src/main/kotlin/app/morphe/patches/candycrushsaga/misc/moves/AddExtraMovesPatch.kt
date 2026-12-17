/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.candycrushsaga.misc.moves

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.candycrushsaga.shared.candyCrushModifiersPatch
import app.morphe.patches.candycrushsaga.shared.candyCrushNativeBuild
import app.morphe.patches.candycrushsaga.shared.candyCrushNativePatch
import app.morphe.patches.candycrushsaga.shared.isCandyCrushSodaSaga
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64StandardInstall
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.shared.sha256Hex
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val MODIFIERS = "Lapp/hxreborn/extension/candycrushsaga/modifiers/GameModifiers;"

private const val DISPLAY_MOVES_CODE = 0x2a0103f3
private val FINISH_DISPLAY_CODE = intArrayOf(0x7100003f, 0x1a81c273, 0xd65f03c0.toInt())
private val INITIALIZE_MOVES_CODE = intArrayOf(0x29000401, 0x29017c01, 0xb9001001.toInt(), 0xd65f03c0.toInt())
private const val BRANCH_RANGE = 1 shl 27

private class SodaMovesBuild(
    val initializeMoves: Int,
    val adjustMoves: Int,
    val storeMoves: Int,
    val displayMoves: Int,
    val adjustDisplay: Int,
    val finishDisplay: Int,
)

private val SODA_MOVES_BUILDS = mapOf(
    "1fd641f801e1e3ed690172ab37034cef2876d4df812aab9700a0c39ec09a5a23" to SodaMovesBuild(
        0x32a8d28,
        0x7889b0,
        0x1a95334,
        0x27c04a0,
        0x4dcde74,
        0x4dcdeb4,
    ),
    "0e04ef6a541ed79d891bd96b27ff842740fcc808e8f91e36ce97ff50b046c835" to SodaMovesBuild(
        0x3407e9c,
        0x7af8b0,
        0x1b40664,
        0x289f104,
        0x4f5eb04,
        0x4f5eb44,
    ),
)

private fun branch(from: Int, to: Int, link: Boolean = false): Int {
    val difference = to - from
    if (difference % Int.SIZE_BYTES != 0 || difference !in -BRANCH_RANGE until BRANCH_RANGE) {
        throw PatchException("Soda extra moves branch out of range: 0x${from.toString(16)} to 0x${to.toString(16)}")
    }
    return (if (link) 0x94000000.toInt() else 0x14000000) or
        ((difference / Int.SIZE_BYTES) and 0x03ffffff)
}

private val addSodaExtraMovesPatch = patch {
    dependsOn(candyCrushNativePatch)

    execute {
        if (!isCandyCrushSodaSaga(packageMetadata.packageName)) return@execute
        val nativeBuild = candyCrushNativeBuild(packageMetadata.packageName)
        val library = resourceFile(nativeBuild.libraryEntry)
        val bytes = library.readBytes()
        val version = nativeBuild.requireVersion(library.sha256Hex())
        val build = SODA_MOVES_BUILDS[version.sha256Hex]
            ?: throw PatchException("Missing Soda extra moves profile for SHA-256 ${version.sha256Hex}")
        val words = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        fun requireInstructions(offset: Int, expected: IntArray) {
            expected.forEachIndexed { index, instruction ->
                val address = offset + index * Int.SIZE_BYTES
                val observed = words.getInt(address)
                if (observed != instruction) {
                    throw PatchException(
                        "Soda extra moves instructions mismatch at 0x${address.toString(16)}: " +
                            "expected 0x${instruction.toUInt().toString(16)}, got 0x${observed.toUInt().toString(16)}",
                    )
                }
            }
        }
        val adjustMovesCode = intArrayOf(
            0x31001428,
            0x1a886028,
            0x7100003f,
            branch(build.adjustMoves + 3 * Int.SIZE_BYTES, build.storeMoves),
        )
        val storeMovesCode = intArrayOf(
            0x1a81c101,
            0x29000401,
            branch(build.storeMoves + 2 * Int.SIZE_BYTES, build.initializeMoves + Int.SIZE_BYTES),
        )
        val adjustDisplayCode = intArrayOf(
            0x31001433,
            0x1a936033,
            branch(build.adjustDisplay + 2 * Int.SIZE_BYTES, build.finishDisplay),
        )
        requireInstructions(build.initializeMoves, INITIALIZE_MOVES_CODE)
        requireInstructions(build.displayMoves, intArrayOf(DISPLAY_MOVES_CODE))
        requireInstructions(build.adjustDisplay, IntArray(adjustDisplayCode.size))
        requireInstructions(build.finishDisplay, IntArray(FINISH_DISPLAY_CODE.size))
        requireInstructions(build.adjustMoves, IntArray(adjustMovesCode.size))
        requireInstructions(build.storeMoves, IntArray(storeMovesCode.size))
        fun writeInstructions(offset: Int, instructions: IntArray) {
            instructions.forEachIndexed { index, instruction ->
                words.putInt(offset + index * Int.SIZE_BYTES, instruction)
            }
        }
        writeInstructions(build.initializeMoves, intArrayOf(branch(build.initializeMoves, build.adjustMoves)))
        writeInstructions(build.adjustMoves, adjustMovesCode)
        writeInstructions(build.storeMoves, storeMovesCode)
        writeInstructions(build.displayMoves, intArrayOf(branch(build.displayMoves, build.adjustDisplay, link = true)))
        writeInstructions(build.adjustDisplay, adjustDisplayCode)
        writeInstructions(build.finishDisplay, FINISH_DISPLAY_CODE)
        library.writeBytes(bytes)
    }
}

@Suppress("unused")
val addExtraMovesPatch = patch(
    name = "Add extra moves",
    description = "Starts every level with five extra moves.",
) {
    compatibleWith(AppCompatibilities.CANDY_CRUSH_SAGA, AppCompatibilities.CANDY_CRUSH_SODA_SAGA)
    availability(requireArm64StandardInstall)
    dependsOn(candyCrushModifiersPatch, addSodaExtraMovesPatch)

    execute {
        mutableClassDefBy(MODIFIERS).replaceStub("extraMovesEnabled", 1, """
            const/4 v0, 0x1
            return v0
        """)
    }
}
