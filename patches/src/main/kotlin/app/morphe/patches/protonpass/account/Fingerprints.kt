/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.account

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

internal object FreeAccountsLimitCheckFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(resourceLiteral(ResourceType.STRING, "auth_only_1_proton_account_failed")),
)
