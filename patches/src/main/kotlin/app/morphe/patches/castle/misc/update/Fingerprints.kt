/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.castle.misc.update

import app.morphe.patches.castle.shared.BeanFingerprint
import app.morphe.patches.castle.shared.BeanGetterFingerprint

internal object VersionBeanFingerprint : BeanFingerprint("VersionBean(downloadUrl=")

internal object UpdateTypeFingerprint : BeanGetterFingerprint(VersionBeanFingerprint, "updateType", "I")

internal object VersionCodeFingerprint : BeanGetterFingerprint(VersionBeanFingerprint, "versionCode", "Ljava/lang/Integer;")
