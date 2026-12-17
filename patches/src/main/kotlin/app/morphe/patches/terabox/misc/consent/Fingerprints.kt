/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.consent

import app.morphe.patcher.Fingerprint

internal const val CONSENT_REQUEST_URL = "https://fundingchoicesmessages.google.com/a/consent"

internal object ConsentRequestFingerprint : Fingerprint(
    strings = listOf(CONSENT_REQUEST_URL),
)
