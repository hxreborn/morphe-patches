/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.castle.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess

internal open class BeanFingerprint(toStringPrefix: String) : Fingerprint(
    name = "toString",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
    strings = listOf(toStringPrefix),
)

internal open class BeanGetterFingerprint(bean: BeanFingerprint, field: String, returnType: String? = null) : Fingerprint(
    classFingerprint = bean,
    parameters = listOf(),
    returnType = returnType,
    filters = listOf(fieldAccess(name = field, location = InstructionLocation.MatchFirst())),
    custom = { method, _ -> method.implementation?.instructions?.count() == 2 },
)
