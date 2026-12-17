/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.castle.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patches.castle.shared.BeanFingerprint
import app.morphe.patches.castle.shared.BeanGetterFingerprint

internal object RewardFlowFingerprint : Fingerprint(strings = listOf(REWARD_FLOW_LOG))

internal object RewardCloseFingerprint : Fingerprint(strings = listOf(REWARD_CLOSE_LOG))

internal object AdLocationFingerprint : BeanFingerprint("AdsStateBean(enable=")

internal object AdLocationEnabledFingerprint : BeanGetterFingerprint(AdLocationFingerprint, "enable", "Z")

internal object AdPlacementFingerprint : BeanFingerprint("AdsMaxStateBean(cancelSeconds=")

internal object AdPlacementStatusFingerprint : BeanGetterFingerprint(AdPlacementFingerprint, "status", "Ljava/lang/Boolean;")
