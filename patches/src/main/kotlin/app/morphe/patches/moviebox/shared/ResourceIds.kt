/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moviebox.shared

import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId

internal fun resourceIdHex(type: ResourceType, name: String) = "0x" + resourceId(type, name).toString(16)

internal fun viewId(name: String) = resourceIdHex(ResourceType.ID, name)
