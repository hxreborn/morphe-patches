/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.baiduprotect

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.util.getNode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.function.Supplier

private const val REAL_APPLICATION_FIELD = "APPNAME"
private const val PACKER_LIBRARY = "libbaiduprotect.so"
private const val PACKER_ASSET_PREFIX = "baiduprotect"
private const val PACKER_X86_LIBRARY_PREFIX = "libbaiduprotect_"

private val decryptedDexSuppliers = mutableListOf<Supplier<InputStream>>()

internal var isBaiduProtectBuild = false
    private set

private val decryptBaiduProtectDexPatch = patch {
    execute {
        decryptedDexSuppliers.clear()
        val metadataFile = resourceFile(BAIDU_PROTECT_METADATA)
        isBaiduProtectBuild = metadataFile.exists()
        if (!isBaiduProtectBuild) return@execute

        val metadata = BaiduProtectMetadata.decrypt(metadataFile.readBytes())
        metadata.dexSizes.indices.mapTo(decryptedDexSuppliers) { position ->
            val index = position + 1
            val bundle = resourceFile(baiduProtectBundle(index))
            if (!bundle.exists()) throw PatchException("${baiduProtectBundle(index)} is missing")
            Supplier { ByteArrayInputStream(metadata.decryptBundle(index, bundle.readBytes())) }
        }
    }
}

private val mergeBaiduProtectDexPatch = patch {
    dependsOn(decryptBaiduProtectDexPatch)

    extendWithAll { decryptedDexSuppliers.toList() }
}

internal val unpackBaiduProtectPatch = patch {
    dependsOn(mergeBaiduProtectDexPatch)

    execute {
        if (!isBaiduProtectBuild) return@execute
        decryptedDexSuppliers.clear()

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getNode("application") as? Element
                ?: throw PatchException("AndroidManifest.xml declares no application")
            val stubApplication = application.getAttribute("android:name")
            application.setAttribute("android:name", realApplicationOf(stubApplication))
        }

        listApkEntries("assets/$PACKER_ASSET_PREFIX").forEach(::deleteResource)
        listApkEntries("assets/$PACKER_X86_LIBRARY_PREFIX").forEach(::deleteResource)
        listApkEntries("lib/").filter { it.endsWith("/$PACKER_LIBRARY") }.forEach(::deleteResource)
    }
}

private fun realApplicationOf(stubApplication: String): String {
    val stubPackage = "L" + stubApplication.substringBeforeLast('.').replace('.', '/') + "/"
    fun ClassDef.realApplication() = takeIf { it.type.startsWith(stubPackage) }
        ?.staticFields?.firstOrNull { it.name == REAL_APPLICATION_FIELD }
        ?.let { (it.initialValue as? StringEncodedValue)?.value }
        ?.takeIf { it.isNotEmpty() }

    return classDefByOrNull { it.realApplication() != null }?.realApplication()
        ?: throw PatchException("The Baidu Protect stub $stubApplication names no application in $REAL_APPLICATION_FIELD")
}
