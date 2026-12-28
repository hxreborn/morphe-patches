/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.layout.actionbar

import app.morphe.patcher.Fingerprint

internal const val FEATURE_CLASS = "Lcom/microsoft/office/outlook/feature/FeatureManager\$Feature;"
internal const val COMPOSE_VIEW_CLASS = "Landroidx/compose/ui/platform/ComposeView;"

internal object FeatureSnapshotCheckFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/office/outlook/feature/FeatureSnapshot;",
    name = "isFeatureOn",
    isStatic = true,
    returnType = "Z",
    parameters = listOf(FEATURE_CLASS),
)

internal object ReadingPaneActionBarFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/office/outlook/conversation/v3/ReadingPaneFloatingToolbarContributionComposer;",
    name = "initializeContributions",
    isStatic = false,
    returnType = "V",
    parameters = listOf("L", COMPOSE_VIEW_CLASS),
)
