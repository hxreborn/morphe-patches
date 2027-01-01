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
import app.morphe.patcher.resource.CpuArchitecture
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.sha256Hex
import app.morphe.util.inputStreamFromBundledResource
import org.w3c.dom.Element

internal class CandyCrushNativeVersion(
    val sha256Hex: String,
    val editedSha256Hex: String = "",
)

internal class CandyCrushNativeEdit(private val offset: Int, original: String, replacement: String) {
    private val original = original.hexToByteArray()
    private val replacement = replacement.hexToByteArray()

    fun applyTo(bytes: ByteArray) {
        val observed = bytes.copyOfRange(offset, offset + original.size)
        if (!observed.contentEquals(original)) {
            throw PatchException(
                "Candy Crush instructions mismatch at 0x${offset.toString(16)}: " +
                    "expected ${original.toHexString()}, got ${observed.toHexString()}",
            )
        }
        replacement.copyInto(bytes, offset)
    }
}

internal class CandyCrushNativeBuild(
    val libraryName: String,
    val resourceDirectory: String,
    val versions: Map<CpuArchitecture, List<CandyCrushNativeVersion>>,
)

internal class CandyCrushNativeLibrary(
    private val build: CandyCrushNativeBuild,
    val architecture: CpuArchitecture,
) {
    private val versions = build.versions.getValue(architecture)

    val gameLibraryEntry = "lib/${architecture.arch}/${build.libraryName}"

    fun addPayload(name: String) {
        val payload = inputStreamFromBundledResource("${build.resourceDirectory}/${architecture.arch}", name)
            ?.use { it.readBytes() }
            ?: throw PatchException("Missing Candy Crush ${architecture.arch} library $name")
        resourceFile("lib/${architecture.arch}/$name", copy = false).writeBytes(payload)
    }

    fun requireVersion(hash: String): CandyCrushNativeVersion = versions.firstOrNull {
        hash == it.sha256Hex || hash == it.editedSha256Hex
    } ?: throw PatchException(
        "Unsupported Candy Crush ${architecture.arch} native library: SHA-256 $hash, expected " +
            versions.joinToString { it.sha256Hex },
    )
}

internal fun isCandyCrushSodaSaga(packageName: String) =
    packageName == AppCompatibilities.CANDY_CRUSH_SODA_SAGA.packageName

private fun candyCrushNativeBuild(packageName: String): CandyCrushNativeBuild = when (packageName) {
    AppCompatibilities.CANDY_CRUSH_SAGA.packageName -> CandyCrushNativeBuild(
        "libcandycrushsaga.so",
        "candycrushsaga",
        mapOf(
            CpuArchitecture.ARM64_V8A to listOf(
                CandyCrushNativeVersion(
                    "f658c3ae188b11f10d5547590e1a0172cf95c3255f1e4f5576841acf68fb487e",
                    "8a2a9c3e217884ef6564d879bf844efd92a39ab92387046ce46f62678148b629",
                ),
                CandyCrushNativeVersion(
                    "2363a46a82e7dddf7360f76d625b0b54b7453d4a7cbf68ae08a699e444438548",
                    "4b3376d298c3a97b3ec762f73f36e1a1687076aaded4d2c666c6528b48e1c98f",
                ),
            ),
            CpuArchitecture.ARMEABI_V7A to listOf(
                CandyCrushNativeVersion(
                    "659e3d7167c7308ec0e64a072e1d9605ed985c28a2b4a35899d25a9b57f84531",
                    "d09aedf89937b18530ce0de7ef45e19f6cccd33847374950e76f08db6fb66ee6",
                ),
                CandyCrushNativeVersion(
                    "bf139c4ac846fac220f1173612688006c9ca9450f6a77123b9a98cfaf63a49d5",
                    "e745d3a409bc909c60e60aa1742bc2d769bf944e271db944f45a9d6ef12c2f0d",
                ),
            ),
        ),
    )
    AppCompatibilities.CANDY_CRUSH_SODA_SAGA.packageName -> CandyCrushNativeBuild(
        "libstritz.so",
        "candycrushsodasaga",
        mapOf(
            CpuArchitecture.ARM64_V8A to listOf(
                CandyCrushNativeVersion(
                    "1fd641f801e1e3ed690172ab37034cef2876d4df812aab9700a0c39ec09a5a23",
                    "187479e4681064a198aa0a67b5af3456c45fe44765e65aee962ecfd7da789e44",
                ),
                CandyCrushNativeVersion(
                    "0e04ef6a541ed79d891bd96b27ff842740fcc808e8f91e36ce97ff50b046c835",
                    "aab3090156928db93b65a62b5d7ba893e30a68c41fa6d549ccf8da939d31f2be",
                ),
            ),
            CpuArchitecture.ARMEABI_V7A to listOf(
                CandyCrushNativeVersion(
                    "0913d9aaace8e2a799f44a346c48221b519eb052fb65ca56f259b43cef415580",
                    "69c43317dfa38584cadb829668cc28d5d82dbc3961a284f06ee7dd617148f1e6",
                ),
                CandyCrushNativeVersion(
                    "380d5726f68dc9a6ddc2988b36664bdd287f2c235b8cc443598f9c55906d5b9c",
                    "c526ddd7a8275454cec9d3bba530ca46bb360b13eaa8773a0579a6260dbda8bd",
                ),
            ),
        ),
    )
    else -> throw PatchException("Unsupported Candy Crush package: $packageName")
}

internal fun candyCrushNativeLibrary(): CandyCrushNativeLibrary {
    val build = candyCrushNativeBuild(packageMetadata.packageName)
    val architecture = build.versions.keys.firstOrNull { resourceFile("lib/${it.arch}/${build.libraryName}").isFile }
        ?: throw PatchException("Missing ${build.libraryName} for ${build.versions.keys.joinToString { it.arch }}")
    return CandyCrushNativeLibrary(build, architecture)
}

internal val candyCrushNativePatch = patch {
    execute {
        val library = candyCrushNativeLibrary()
        library.requireVersion(resourceFile(library.gameLibraryEntry).sha256Hex())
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

