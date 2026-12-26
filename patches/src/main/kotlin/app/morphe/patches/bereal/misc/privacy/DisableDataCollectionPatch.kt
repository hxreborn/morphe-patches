/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.bereal.misc.base.beRealBasePatch
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.instructionMatch
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch
import app.morphe.patches.shared.misc.analytics.putApplicationMetaData
import app.morphe.util.asSequence
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element
import app.morphe.patches.shared.misc.extension.berealDataCollectionExtensionPatch

private val removedPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.amazon.privacypass.ATTEST",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

private val removePermissionsAndCollectionFlagsPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val declared = manifest.childNodes.asSequence().filterIsInstance<Element>()
                .filter { it.tagName == "uses-permission" && it.getAttribute("android:name") in removedPermissions }
                .toList()
            val missing = removedPermissions - declared.map { it.getAttribute("android:name") }.toSet()
            if (missing.isNotEmpty()) throw PatchException("Permissions not declared: $missing")
            declared.forEach { manifest.removeChild(it) }

            document.putApplicationMetaData("delivery_metrics_exported_to_big_query_enabled", "false")
        }
    }
}

@Suppress("unused")
val disableDataCollectionPatch: Patch = patch(
    name = "Disable data collection",
    description = "Turns off ad tracking, Firebase crash reports and sessions, Amplitude and Datadog analytics, Adjust " +
        "attribution and the Shake bug reporter.",
) {
    dependsOn(berealDataCollectionExtensionPatch)
    compatibleWith(AppCompatibilities.BEREAL)

    dependsOn(
        removePermissionsAndCollectionFlagsPatch,
        disableCrashlyticsCollectionPatch,
        disableFirebaseSessionsPatch,
        beRealBasePatch,
    )

    execute {
        markFeaturePatched("${BEREAL_EXTENSION_PACKAGE}privacy/DataCollection;", disableDataCollectionPatch)

        ShakeStartCallFingerprint.matchOrNull()?.let { start ->
            start.method.removeInstruction(start.instructionMatches.single().index)
        }

        val upload = AmplitudeUploadFingerprint.match()
        val factory = amplitudeResponseFactoryFingerprint(upload.method.returnType).method
        upload.method.addInstructions(
            0,
            """
                const/16 v0, 0xc8
                const/4 v1, 0x0
                invoke-static { v0, v1 }, ${factory.definingClass}->${factory.name}(ILjava/lang/String;)${factory.returnType}
                move-result-object v0
                return-object v0
            """,
        )

        val consent = TrackingConsentEnumFingerprint.match()
        val consentType = consent.classDef.type
        val notGranted = consent.instructionMatch(Opcode.SPUT_OBJECT).fieldReference
        val consentSetter = trackingConsentSetterFingerprint(consentType).matchOrNull()
        if (consentSetter != null) {
            consentSetter.method.addInstruction(0, "sget-object p1, $notGranted")
        } else {
            val grantedSetter = grantedConsentSetterFingerprint(consentType).match()
            grantedSetter.instructionMatches.filter { it.instruction.opcode == Opcode.SGET_OBJECT }.forEach { granted ->
                val register = granted.getInstruction<OneRegisterInstruction>().registerA
                grantedSetter.method.replaceInstruction(granted.index, "sget-object v$register, $notGranted")
            }
        }

        val datadogUpload = DatadogUploadRequestFingerprint.match()
        val (successAllocation, successInit) = datadogUpload.instructionMatches
        val successType = successAllocation
            .getInstruction<ReferenceInstruction>().getReference<TypeReference>()!!.type
        val successConstructor = successInit
            .methodReference
        datadogUpload.method.addInstructions(
            0,
            """
                new-instance v0, $successType
                const/4 v1, 0x0
                const/16 v2, 0xca
                const/4 v3, 0x0
                const/4 v4, 0x4
                invoke-direct { v0, v1, v2, v3, v4 }, $successConstructor
                return-object v0
            """,
        )

        AdjustInitFingerprint.method.returnEarly()

        listOf(CrashlyticsManifestFlagFingerprint, FirebaseSessionsManifestFlagFingerprint).forEach {
            it.method.addInstructions(
                0,
                """
                    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    return-object v0
                """,
            )
        }
        BigQueryMetricsManifestFlagFingerprint.method.returnEarly(false)
    }
}
