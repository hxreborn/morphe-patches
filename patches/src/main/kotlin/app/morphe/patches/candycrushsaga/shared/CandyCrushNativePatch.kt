/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.candycrushsaga.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.sha256Hex
import org.w3c.dom.Element

internal class CandyCrushNativeVersion(
    val sha256Hex: String,
    val extraMovesSha256Hex: String = "",
)

internal class CandyCrushNativeBuild(
    val libraryEntry: String,
    val resourceDirectory: String,
    val versions: List<CandyCrushNativeVersion>,
) {
    fun requireVersion(hash: String): CandyCrushNativeVersion = versions.firstOrNull {
        hash == it.sha256Hex || hash == it.extraMovesSha256Hex
    } ?: throw PatchException(
        "Unsupported Candy Crush native library: SHA-256 $hash, expected " +
            versions.joinToString { it.sha256Hex },
    )
}

internal fun isCandyCrushSodaSaga(packageName: String) =
    packageName == AppCompatibilities.CANDY_CRUSH_SODA_SAGA.packageName

internal fun candyCrushNativeBuild(packageName: String): CandyCrushNativeBuild = when (packageName) {
    AppCompatibilities.CANDY_CRUSH_SAGA.packageName -> CandyCrushNativeBuild(
        "lib/arm64-v8a/libcandycrushsaga.so",
        "candycrushsaga",
        listOf(
            CandyCrushNativeVersion("f658c3ae188b11f10d5547590e1a0172cf95c3255f1e4f5576841acf68fb487e"),
            CandyCrushNativeVersion("2363a46a82e7dddf7360f76d625b0b54b7453d4a7cbf68ae08a699e444438548"),
        ),
    )
    AppCompatibilities.CANDY_CRUSH_SODA_SAGA.packageName -> CandyCrushNativeBuild(
        "lib/arm64-v8a/libstritz.so",
        "candycrushsodasaga",
        listOf(
            CandyCrushNativeVersion(
                "1fd641f801e1e3ed690172ab37034cef2876d4df812aab9700a0c39ec09a5a23",
                "187479e4681064a198aa0a67b5af3456c45fe44765e65aee962ecfd7da789e44",
            ),
            CandyCrushNativeVersion(
                "0e04ef6a541ed79d891bd96b27ff842740fcc808e8f91e36ce97ff50b046c835",
                "aab3090156928db93b65a62b5d7ba893e30a68c41fa6d549ccf8da939d31f2be",
            ),
        ),
    )
    else -> throw PatchException("Unsupported Candy Crush package: $packageName")
}

internal val candyCrushNativePatch = patch {
    execute {
        val build = candyCrushNativeBuild(packageMetadata.packageName)
        val gameLibrary = resourceFile(build.libraryEntry)
        if (!gameLibrary.isFile) throw PatchException("Missing Candy Crush native library")
        build.requireVersion(gameLibrary.sha256Hex())
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Candy Crush manifest has no application element")
            application.setAttributeNS(
                "http://schemas.android.com/apk/res/android",
                "android:extractNativeLibs",
                "true",
            )
        }
    }
}

