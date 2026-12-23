/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.dokuenreader.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object CloudEntitlementFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = entitlementLookup("cloud"),
)

internal object ProEntitlementFingerprint : Fingerprint(
    classFingerprint = CloudEntitlementFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = entitlementLookup("pro"),
)

internal object SupporterEntitlementFingerprint : Fingerprint(
    classFingerprint = CloudEntitlementFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = entitlementLookup("supporter"),
)

internal object SharePluginImageFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lio/github/dokuendev/dokuenreader/plugin/PluginNative;",
            name = "nativeSync",
            parameters = listOf(
                "Landroid/graphics/Bitmap;",
                "Landroid/os/SharedMemory;",
                "I",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
            ),
        ),
    ),
)

internal object RunExtensionScriptFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lio/github/dokuendev/dokuenreader/dictionary/CustomActionExecutor;",
            name = "evaluate",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
        ),
    ),
)

private fun entitlementLookup(entitlement: String) = listOf(
    fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/util/Set;"),
    string(entitlement),
    methodCall(definingClass = "Ljava/util/Set;", name = "contains"),
)
