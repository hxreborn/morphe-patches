/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.util.asSequence
import org.w3c.dom.Document
import org.w3c.dom.Element

private val disabledCollectionFlags = listOf(
    "firebase_analytics_collection_enabled",
    "google_analytics_adid_collection_enabled",
    "google_analytics_ssaid_collection_enabled",
    "com.facebook.sdk.AutoLogAppEventsEnabled",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled",
)

internal fun Document.putApplicationMetaData(name: String, value: String) {
    val application = getElementsByTagName("application").item(0) as Element
    val declared = application.childNodes.asSequence().filterIsInstance<Element>().firstOrNull {
        it.tagName == "meta-data" && it.getAttribute("android:name") == name
    }
    val metadata = declared ?: createElement("meta-data").also {
        it.setAttribute("android:name", name)
        application.appendChild(it)
    }
    metadata.removeAttribute("android:resource")
    metadata.setAttribute("android:value", value)
}

val disableAnalyticsCollectionPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            disabledCollectionFlags.forEach { document.putApplicationMetaData(it, "false") }
        }
    }
}

val disableCrashlyticsCollectionPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            document.putApplicationMetaData("firebase_crashlytics_collection_enabled", "false")
        }
    }
}

val deactivateFirebaseAnalyticsPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            document.putApplicationMetaData("firebase_analytics_collection_deactivated", "true")
        }
    }
}

val disableFirebaseSessionsPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            document.putApplicationMetaData("firebase_sessions_enabled", "false")
        }
    }
}

val disableFirebaseCollectionPatch = patch {
    dependsOn(
        disableAnalyticsCollectionPatch,
        deactivateFirebaseAnalyticsPatch,
        disableCrashlyticsCollectionPatch,
        disableFirebaseSessionsPatch,
    )
}

val disableAdjustPatch = patch {
    execute {
        AdjustInitFingerprint.method.returnEarly()
    }
}

val disableAppsFlyerPatch = patch {
    execute {
        AppsFlyerInitFingerprint.method.addInstruction(0, "return-object p0")
        AppsFlyerStartFingerprint.matchAll(3..3).forEach { it.method.returnEarly() }
        AppsFlyerLogEventFingerprint.matchAll(2..2).forEach { it.method.returnEarly() }
    }
}

val disableComScorePatch = patch {
    execute {
        ComScoreStartFingerprint.method.returnEarly()
    }
}

val disableBranchPatch = patch {
    execute {
        BranchKeyFingerprint.method.returnEarly(null)
    }
}
