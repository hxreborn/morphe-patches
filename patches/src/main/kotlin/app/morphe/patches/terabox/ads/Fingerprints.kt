/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

internal object HasPrivilegeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(definingClass = "Lcom/dubox/drive/vip/model/VipInfo;", name = "getPrivileges"),
        methodCall(definingClass = "Lcom/dubox/drive/vip/domain/job/server/response/PrivilegeInfo;", name = "getType"),
        methodCall(definingClass = "Lcom/dubox/drive/vip/domain/job/server/response/PrivilegeInfo;", name = "isValid"),
    ),
)

internal object HiddenAdPageStartFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/mars/united/international/ads/init/H5InterstitialAdConfig;",
            name = "getH5RefreshAdSwitch",
        ),
    ),
)
