/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.atvlauncher.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object LicenceStateSetterFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("L", "Z"),
    strings = listOf("Licence: %s", "trial-ran"),
)

internal object LicenceConstructorFingerprint : Fingerprint(
    classFingerprint = LicenceStateSetterFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/app/Application;", "L"),
    strings = listOf("licence", "android_id", "latest-seen"),
    filters = listOf(opcode(Opcode.RETURN_VOID)),
)

internal fun proLicenceToStringFingerprint(licenceStateType: String) = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Pro(order=", ", devices=", ", places=", ", play="),
    custom = { _, classDef -> licenceStateType in classDef.interfaces },
)

internal fun proLicenceConstructorFingerprint(proLicenceType: String) = Fingerprint(
    definingClass = proLicenceType,
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "I", "I", "Z"),
)
