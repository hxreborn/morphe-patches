/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.networkflow.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patches.networkflow.shared.APPLICATION_CLASS

internal const val PRO_STATUS_PROOF_METHOD = "ps"

internal object ProStatusToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("ProStatus(source="),
)

internal object ProStatusDefaultConstructorFingerprint : Fingerprint(
    classFingerprint = ProStatusToStringFingerprint,
    name = "<init>",
    returnType = "V",
    parameters = listOf("I"),
)

internal object ProvenProStatusFactoryFingerprint : Fingerprint(
    parameters = listOf("L", "J"),
    filters = listOf(methodCall(definingClass = APPLICATION_CLASS, name = PRO_STATUS_PROOF_METHOD)),
)

internal fun provenProStatusConstructorFingerprint(proStatusClass: String, sourceClass: String) = Fingerprint(
    definingClass = proStatusClass,
    name = "<init>",
    parameters = listOf(sourceClass, "J", "J"),
)
