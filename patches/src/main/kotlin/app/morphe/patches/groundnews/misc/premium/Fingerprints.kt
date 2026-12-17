/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.groundnews.misc.premium

import app.morphe.patcher.Fingerprint

internal object UserSubscriptionStatusFingerprint : Fingerprint(
    definingClass = "Lcom/ground/multiplatform/ui/core/AuthUser;",
    name = "getSubscriptionStatus",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal object ServerSubscriptionStatusFingerprint : Fingerprint(
    definingClass = "Lcom/ground/multiplatform/repository/dto/UserDTO;",
    name = "getSubscriptionStatus",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal object PaidFeatureEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/ground/multiplatform/repository/dao/objects/PaidFeature;",
    name = "getEnabled",
    returnType = "Z",
    parameters = emptyList(),
)

internal object PaidFeatureLimitFingerprint : Fingerprint(
    definingClass = "Lcom/ground/multiplatform/repository/dao/objects/PaidFeature;",
    name = "getLimit",
    returnType = "I",
    parameters = emptyList(),
)

internal object CoverageFilterLockedFingerprint : Fingerprint(
    definingClass = "Lcom/ground/multiplatform/repository/dto/CoverageFilterDTO;",
    name = "getLocked",
    returnType = "Z",
    parameters = emptyList(),
)
