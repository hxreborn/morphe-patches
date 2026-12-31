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
import app.morphe.patches.shared.misc.secshell.SecShellPayload

internal open class BeanFingerprint(val toStringPrefix: String) : Fingerprint(
    name = "toString",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
    strings = listOf(toStringPrefix),
)

internal const val RETURN_BOXED_FALSE = """
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    return-object v0
"""

internal open class BeanGetterFingerprint(
    val bean: BeanFingerprint,
    val field: String,
    returnType: String? = null,
) : Fingerprint(
    classFingerprint = bean,
    parameters = listOf(),
    returnType = returnType,
    filters = listOf(fieldAccess(name = field, location = InstructionLocation.MatchFirst())),
    custom = { method, _ -> method.implementation?.instructions?.count() == 2 },
)

internal fun SecShellPayload.classOf(bean: BeanFingerprint) = methodUsingString(bean.toStringPrefix).definingClass

internal fun SecShellPayload.method(getter: BeanGetterFingerprint) = fieldGetter(classOf(getter.bean), getter.field)

internal object DeviceReportFingerprint : BeanFingerprint("InitAinitBean(guid=")

internal object IsDeviceFlaggedFingerprint :
    BeanGetterFingerprint(DeviceReportFingerprint, "inBlacklist", "Ljava/lang/Boolean;")
