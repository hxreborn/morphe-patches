/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.gms

import app.morphe.patcher.patch.stringOption

internal const val MICROG_REQUIREMENT = "Requires MicroG 7, or MicroG 8 if selected in the options."

internal const val MICROG_SIGN_IN_DESCRIPTION =
    "Signs in through MicroG instead of Google Play Services. $MICROG_REQUIREMENT"

internal const val FIREBASE_TOKEN_STORE = "com.google.android.gms.appid"

internal enum class MicroG(
    val version: String,
    val vendorGroupId: String,
    val pushTokenStore: String,
    val downloadUrl: String,
) {
    MICROG_7("7", "app.revanced", FIREBASE_TOKEN_STORE, "https://github.com/MorpheApp/MicroG-RE/releases"),
    MICROG_8("8", "app.morphe", "app.morphe.android.gms.appid", "https://morphe.software/microg"),
    ;

    val label = "MicroG $version"

    val packageName = "$vendorGroupId.android.gms"

    val other get() = entries.single { it != this }

    val missingNotice
        get() = "Google features and notifications won't work until you install $label. " + when (this) {
            MICROG_7 -> "It installs next to ${other.label}. To use only ${other.label}, patch this app again with " +
                "${other.label} selected."
            MICROG_8 -> "It installs next to ${other.label} and copies your accounts, so keep ${other.label} until " +
                "that's done."
        }
}

internal val microGVersionOption = stringOption(
    key = "microGVersion",
    default = MicroG.MICROG_7.version,
    values = MicroG.entries.associate { it.label to it.version },
    title = "MicroG version",
    description = "The MicroG that must be installed. " +
        MicroG.entries.joinToString(" ") { "${it.label} is ${it.packageName}." },
    required = true,
) { version -> MicroG.entries.any { it.version == version } }

internal val selectedMicroG: MicroG
    get() = MicroG.entries.single { it.version == microGVersionOption.value }
