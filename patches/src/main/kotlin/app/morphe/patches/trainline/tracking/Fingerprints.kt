/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.trainline.tracking

import app.morphe.patcher.Fingerprint

internal object BranchHandleNewRequestFingerprint : Fingerprint(
    definingClass = "Lio/branch/referral/ServerRequestQueue;",
    returnType = "V",
    parameters = listOf("Lio/branch/referral/ServerRequest;"),
    strings = listOf("handleNewRequest "),
)

internal object BranchInsertRequestFingerprint : Fingerprint(
    definingClass = "Lio/branch/referral/ServerRequestQueue;",
    returnType = "V",
    parameters = listOf("Lio/branch/referral/ServerRequest;", "I"),
    strings = listOf("Caught IndexOutOfBoundsException "),
)

internal object CrashlyticsCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;",
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("ENABLED", "DISABLED"),
)
