/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.atvtools.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object BillingHelperConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Ldev/vodik7/atvtools/App;", "Ljava/util/List;"),
    strings = listOf(
        "Please provide a valid listener for purchases updates.",
        "Pending purchases for one-time products must be supported.",
    ),
    filters = listOf(
        fieldAccess(type = "Ljava/util/List;", opcode = Opcode.IPUT_OBJECT),
        fieldAccess(type = "Lkotlinx/coroutines/flow/MutableStateFlow;", opcode = Opcode.IPUT_OBJECT),
        fieldAccess(type = "Lkotlinx/coroutines/flow/StateFlow;", opcode = Opcode.IPUT_OBJECT),
    ),
)

internal object PurchaseToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Purchase. Json: "),
)

internal object PremiumActivityOnCreateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(methodCall(name = "onCreate", opcode = Opcode.INVOKE_SUPER)),
    custom = { _, classDef -> classDef.type == "Ldev/vodik7/atvtools/PremiumActivity;" },
)
