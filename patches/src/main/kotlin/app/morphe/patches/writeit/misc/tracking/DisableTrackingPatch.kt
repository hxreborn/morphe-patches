/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.writeit.misc.tracking

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch
import app.morphe.patches.shared.misc.analytics.putApplicationMetaData
import app.morphe.patches.writeit.misc.bundle.IDENTIFIER
import app.morphe.patches.writeit.misc.bundle.JAVASCRIPT_DIRECTORY
import app.morphe.patches.writeit.misc.bundle.disableLiveUpdatesPatch
import app.morphe.patches.writeit.misc.bundle.uniqueMatch
import java.io.File

private const val ANALYTICS_ENABLE_FAILURE = "Analytics setEnabled failed"
private val CRASH_AND_PERFORMANCE_SDKS = listOf("Crashlytics", "Performance")

private val sentryEnabledByDsn = Regex("""enabled:!!($IDENTIFIER)\.dsn\b""")

private fun sdkEnableCall(sdk: String) = Regex(
    """(\.setEnabled\(\{enabled:)!0(\}\)\.catch\(($IDENTIFIER)=>$IDENTIFIER\.error\(`$sdk setEnabled failed`,\3\)\))""",
)

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Turns off Firebase Analytics, Crashlytics, Performance Monitoring and Sentry, " +
        "and stops sending your user ID, premium state, study language and screens.",
) {
    compatibleWith(AppCompatibilities.WRITE_IT)
    dependsOn(
        disableLiveUpdatesPatch,
        disableAnalyticsCollectionPatch,
        disableCrashlyticsCollectionPatch,
        disableFirebaseSessionsPatch,
    )

    execute {
        document("AndroidManifest.xml").use { document ->
            document.putApplicationMetaData("firebase_performance_collection_enabled", "false")
        }

        decode("$JAVASCRIPT_DIRECTORY/*.js")
        val javascriptFiles = resourceFile(JAVASCRIPT_DIRECTORY).listFiles { file -> file.extension == "js" }
            ?.map { file -> file to file.readText() }
            ?: throw PatchException("Could not read the JavaScript bundle directory")

        val (telemetryChunk, telemetryJavascript) = javascriptFiles.singleChunk("telemetry") { javascript ->
            ANALYTICS_ENABLE_FAILURE in javascript
        }
        telemetryChunk.writeText(disableTelemetryPlugins(telemetryJavascript, telemetryChunk.name))

        val (sentryChunk, sentryJavascript) = javascriptFiles.singleChunk("Sentry setup") { javascript ->
            sentryEnabledByDsn.containsMatchIn(javascript)
        }
        sentryChunk.writeText(disableSentry(sentryJavascript, sentryChunk.name))
    }
}

internal fun disableTelemetryPlugins(javascript: String, fileName: String): String {
    val withoutCrashAndPerformance = CRASH_AND_PERFORMANCE_SDKS.fold(javascript) { source, sdk ->
        val match = sdkEnableCall(sdk).uniqueMatch(source, fileName, "$sdk enable call")
        val (call, options) = match.destructured
        source.replaceRange(match.range, "$call!1$options")
    }
    val analyticsMatch = sdkEnableCall("Analytics").uniqueMatch(
        withoutCrashAndPerformance,
        fileName,
        "Analytics enable call",
    )
    val (call, options) = analyticsMatch.destructured
    val statementEnd = analyticsMatch.range.last + 1
    if (withoutCrashAndPerformance.getOrNull(statementEnd) != ';') {
        throw PatchException("$fileName: Analytics enable call is not a statement")
    }
    return withoutCrashAndPerformance.replaceRange(analyticsMatch.range.first..statementEnd, "$call!1$options;return;")
}

internal fun disableSentry(javascript: String, fileName: String): String {
    val match = sentryEnabledByDsn.uniqueMatch(javascript, fileName, "Sentry enabled option")
    return javascript.replaceRange(match.range, "enabled:!1")
}

private fun List<Pair<File, String>>.singleChunk(label: String, predicate: (String) -> Boolean): Pair<File, String> {
    val chunks = filter { (_, javascript) -> predicate(javascript) }
    return chunks.singleOrNull() ?: throw PatchException("Expected one $label chunk, found ${chunks.size}")
}
