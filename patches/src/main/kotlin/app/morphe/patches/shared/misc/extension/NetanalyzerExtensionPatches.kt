/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val netanalyzerFeaturesExtensionPatch = patch {
    dependsOn(sharedActivityCallbacksAdapterExtensionPatch, sharedDimensionsExtensionPatch, sharedProxyHandlerExtensionPatch, sharedPatchesMenuExtensionPatch, sharedHostedComponentsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/netanalyzer-features.mpe")
}

internal val netanalyzerChartViewExtensionPatch = patch {
    dependsOn(sharedDimensionsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/netanalyzer-chart-view.mpe")
}

internal val netanalyzerChannelUsageActivityExtensionPatch = patch {
    dependsOn(netanalyzerChartViewExtensionPatch, netanalyzerFeaturesExtensionPatch)
    extendWithLicensed("extensions/hxreborn/netanalyzer-channel-usage-activity.mpe")
}

internal val netanalyzerCommonPortsListExtensionPatch = patch {
    dependsOn(netanalyzerFeaturesExtensionPatch)
    extendWithLicensed("extensions/hxreborn/netanalyzer-common-ports-list.mpe")
}

internal val netanalyzerVisualTracerouteExtensionPatch = patch {
    dependsOn(netanalyzerFeaturesExtensionPatch)
    extendWithLicensed("extensions/hxreborn/netanalyzer-visual-traceroute.mpe")
}

internal val netanalyzerHistoryRowsExtensionPatch = patch {
    dependsOn(netanalyzerFeaturesExtensionPatch)
    extendWithLicensed("extensions/hxreborn/netanalyzer-history-rows.mpe")
}

internal val netanalyzerLanScanHistoryExtensionPatch = patch {
    dependsOn(netanalyzerFeaturesExtensionPatch, netanalyzerHistoryRowsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/netanalyzer-lan-scan-history.mpe")
}

internal val netanalyzerToolOptionsExtensionPatch = patch {
    dependsOn(netanalyzerFeaturesExtensionPatch, sharedDimensionsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/netanalyzer-tool-options.mpe")
}

internal val netanalyzerPingStatisticsExtensionPatch = patch {
    dependsOn(netanalyzerChartViewExtensionPatch, netanalyzerFeaturesExtensionPatch)
    extendWithLicensed("extensions/hxreborn/netanalyzer-ping-statistics.mpe")
}

internal val netanalyzerSpeedTestExtensionPatch = patch {
    dependsOn(netanalyzerChannelUsageActivityExtensionPatch, netanalyzerChartViewExtensionPatch, netanalyzerFeaturesExtensionPatch, sharedDimensionsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/netanalyzer-speed-test.mpe")
}

internal val netanalyzerSettingsExtensionPatch = patch {
    dependsOn(netanalyzerFeaturesExtensionPatch)
    extendWithLicensed("extensions/hxreborn/netanalyzer-settings.mpe")
}

internal val netanalyzerToolsHistoryExtensionPatch = patch {
    dependsOn(netanalyzerFeaturesExtensionPatch, netanalyzerHistoryRowsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/netanalyzer-tools-history.mpe")
}
