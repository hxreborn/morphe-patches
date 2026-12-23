/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc

import org.junit.jupiter.api.Assumptions.assumeTrue
import java.io.File

internal object KeepaScripts {

    private val stockDir: File? = System.getenv("KEEPA_STOCK_DIR")?.let(::File)

    private val nodeBinary: File? = System.getenv("PATH").orEmpty().split(File.pathSeparator)
        .map { File(it, "node") }.firstOrNull { it.canExecute() }

    fun resource(name: String): File = File(KeepaScripts::class.java.getResource("/keepa/$name")!!.toURI())

    fun stockFile(name: String): File {
        assumeTrue(stockDir != null, "KEEPA_STOCK_DIR not set")
        return File(stockDir, name)
    }

    fun node(vararg args: String): Pair<Int, String> {
        assumeTrue(nodeBinary != null, "node not on PATH")
        val process = ProcessBuilder(nodeBinary!!.absolutePath, *args).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        return process.waitFor() to output.trim()
    }

    fun temp(text: String): String =
        File.createTempFile("keepa-edited", ".mjs").apply { deleteOnExit(); writeText(text) }.absolutePath
}
