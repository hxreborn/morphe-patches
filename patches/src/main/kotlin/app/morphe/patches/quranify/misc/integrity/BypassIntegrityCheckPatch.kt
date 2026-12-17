/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.quranify.misc.integrity

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element
import app.morphe.patches.shared.misc.extension.quranifyUnlockPremiumExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/quranify/premium/LocalApiServer;"
private const val NETWORK_SECURITY_CONFIG_ATTRIBUTE = "android:networkSecurityConfig"
private const val NETWORK_SECURITY_CONFIG_NAME = "hx_quranify_network_security"
private const val LOCAL_CLEARTEXT_CONFIG =
    """<network-security-config><domain-config cleartextTrafficPermitted="true">""" +
        """<domain>127.0.0.1</domain></domain-config></network-security-config>"""

private val allowLocalCleartextPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            if (application.hasAttribute(NETWORK_SECURITY_CONFIG_ATTRIBUTE)) {
                throw PatchException("Quranify already declares a network security configuration")
            }
            application.setAttribute(NETWORK_SECURITY_CONFIG_ATTRIBUTE, "@xml/$NETWORK_SECURITY_CONFIG_NAME")
        }
        resourceFile("res/xml/$NETWORK_SECURITY_CONFIG_NAME.xml").writeText(LOCAL_CLEARTEXT_CONFIG)
    }
}

val bypassIntegrityCheckPatch = patch {
    dependsOn(quranifyUnlockPremiumExtensionPatch)
    compatibleWith(AppCompatibilities.QURANIFY)
    dependsOn(allowLocalCleartextPatch)

    execute {
        ApiEndpointsFingerprint.match().apply {
            val (_, _, decodedBaseUrl) = instructionMatches
            val register = (decodedBaseUrl.instruction as OneRegisterInstruction).registerA
            method.addInstructions(
                decodedBaseUrl.index + 1,
                """
                    invoke-static {}, $EXTENSION_CLASS->baseUrl()Ljava/lang/String;
                    move-result-object v$register
                """,
            )
        }
        FetchSessionTokenFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "morphe"
                return-object v0
            """,
        )
    }
}
