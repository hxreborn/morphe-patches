/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.protonpass.misc.autofill

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

internal object AutofillConfirmationDialogFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "autofill_confirm_dangerous_title"),
        resourceLiteral(ResourceType.STRING, "autofill_confirm_dangerous_body"),
    ),
    custom = { method, _ -> method.parameterTypes.size == 6 },
)
