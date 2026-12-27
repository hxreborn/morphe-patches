/*
 * Copyright (C) 2026 Morphe
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from MorpheApp/morphe-patches:
 * https://github.com/MorpheApp/morphe-patches/commit/7ae360fd3ee25cf05c530329a179f82b1678c19a
 * Commit 7ae360fd3ee25cf05c530329a179f82b1678c19a (2026-08-10),
 * patches/src/main/kotlin/app/morphe/patches/shared/misc/gms/GmsCoreSupportPatch.kt
 */
package app.morphe.patches.shared.misc.gms

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.misc.analytics.putApplicationMetaData
import app.morphe.patches.shared.misc.extension.sharedGmsSignInExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedMicroGExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedMicroGStartupExtensionPatch
import app.morphe.patches.shared.misc.manifest.queryPackage
import app.morphe.patches.shared.misc.signature.digest
import app.morphe.patches.shared.misc.signature.replaceString
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.patches.shared.misc.signature.stockSigningCertificate
import app.morphe.patches.shared.misc.smali.toJavaClassName
import app.morphe.util.adoptChild
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val GMS_CORE_SIGN_IN_CLASS = "Lapp/hxreborn/extension/shared/gms/GmsCoreSignIn;"

private const val MICROG_CLASS = "Lapp/hxreborn/extension/shared/gms/MicroG;"

private const val MICROG_STARTUP_PROVIDER = "app.hxreborn.extension.shared.gms.MicroGStartupProvider"

private const val GMS_PACKAGE_NAME = "com.google.android.gms"

private const val USED_MICROG_META_DATA = "app.revanced.MICROG_PACKAGE_NAME"

internal fun Document.declareMicroG(microG: MicroG) {
    putApplicationMetaData(USED_MICROG_META_DATA, microG.packageName)
    queryPackage(microG.packageName)
}

internal val microGDeclarationPatch = patch {
    execute {
        document("AndroidManifest.xml").use { it.declareMicroG(selectedMicroG) }
    }
}

internal val microGExtensionPatch = patch {
    dependsOn(sharedMicroGExtensionPatch)

    execute {
        val microG = selectedMicroG
        val methods = mutableClassDefBy(MICROG_CLASS).methods
        mapOf(
            "accountType" to microG.vendorGroupId,
            "label" to microG.label,
            "packageName" to microG.packageName,
            "pushTokenStore" to microG.pushTokenStore,
            "otherAccountType" to microG.other.vendorGroupId,
            "sideBySideNotice" to microG.sideBySideNotice,
            "downloadUrl" to microG.downloadUrl,
        ).forEach { (name, value) -> methods.single { it.name == name }.returnEarly(value) }
    }
}

internal fun Document.declareMicroGStartup() {
    val application = getElementsByTagName("application").item(0) as Element
    application.adoptChild("provider") {
        setAttribute("android:name", MICROG_STARTUP_PROVIDER)
        setAttribute("android:authorities", "${documentElement.getAttribute("package")}.hxreborn.microg")
        setAttribute("android:exported", "false")
        setAttribute("android:initOrder", Int.MAX_VALUE.toString())
    }
    MicroG.entries.forEach { queryPackage(it.packageName) }
}

internal val microGStartupPatch = patch {
    dependsOn(microGExtensionPatch, sharedMicroGStartupExtensionPatch)

    execute {
        document("AndroidManifest.xml").use { it.declareMicroGStartup() }
    }
}

internal val microGSignInExtensionPatch = patch {
    dependsOn(sharedGmsSignInExtensionPatch, microGExtensionPatch)
}

internal val gmsCoreSpoofedSignaturePatch = patch {
    dependsOn(spoofCertificateHeaderPatch, microGDeclarationPatch)

    execute {
        val certificateSha1 = packageMetadata.stockSigningCertificate().digest("SHA-1")
            .toHexString()

        val microGPackage = selectedMicroG.packageName

        document("AndroidManifest.xml").use { document ->
            document.putApplicationMetaData("$microGPackage.SPOOFED_PACKAGE_SIGNATURE", certificateSha1)
            document.putApplicationMetaData("$microGPackage.SPOOFED_PACKAGE_NAME", packageMetadata.packageName)
        }
    }
}

internal fun bindGmsCoreSignInTypes() {
    val resultClass = ObfuscatedResultToStringFingerprint.matchAllOrNull()
        ?.map { it.classDef.type }
        ?.distinct()
        ?.let { types -> types.singleOrNull() ?: throw PatchException("Found several Result classes: $types") }
        ?: KOTLIN_RESULT_CLASS

    val placeholderTypes = mapOf(
        "<success-class>" to GetCredentialSuccessToStringFingerprint.match().classDef.type,
        "<failure-class>" to GetCredentialFailureToStringFingerprint.match().classDef.type,
        "<result-class>" to resultClass,
    ).mapValues { (_, type) -> type.toJavaClassName() }

    val signInClass = mutableClassDefBy(GMS_CORE_SIGN_IN_CLASS)
    placeholderTypes.forEach { (placeholder, className) ->
        signInClass.methods
            .single { method -> method.implementation?.instructions?.any { it.isString(placeholder) } == true }
            .replaceString(placeholder, className)
    }
}

internal fun redirectGmsPackageToGmsCore() {
    replaceStrings(string(GMS_PACKAGE_NAME) to selectedMicroG.packageName)
}

private fun Instruction.isString(value: String) =
    (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) &&
        getReference<StringReference>()?.string == value

