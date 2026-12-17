/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.castle.misc.update

import app.morphe.patches.castle.shared.BeanFingerprint
import app.morphe.patches.castle.shared.BeanGetterFingerprint

internal object VersionBeanFingerprint : BeanFingerprint("VersionBean(downloadUrl=")

internal object UpdateTypeFingerprint : BeanGetterFingerprint(VersionBeanFingerprint, "updateType", "I")

internal object VersionCodeFingerprint : BeanGetterFingerprint(VersionBeanFingerprint, "versionCode", "Ljava/lang/Integer;")
