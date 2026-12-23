/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc

import app.morphe.patcher.patch.document
import app.morphe.patches.shared.misc.hostedcomponents.CORE_COMPONENT_FACTORY
import app.morphe.patches.shared.misc.hostedcomponents.HostedComponents
import org.w3c.dom.Element

internal val keepaHostedComponents = HostedComponents(CORE_COMPONENT_FACTORY)

internal fun addPrivateActivity(name: String, theme: String) {
    document("AndroidManifest.xml").use { document ->
        val application = document.getElementsByTagName("application").item(0) as Element
        val activity = document.createElement("activity")
        activity.setAttribute("android:name", name)
        activity.setAttribute("android:exported", "false")
        activity.setAttribute("android:theme", theme)
        application.appendChild(activity)
    }
}
