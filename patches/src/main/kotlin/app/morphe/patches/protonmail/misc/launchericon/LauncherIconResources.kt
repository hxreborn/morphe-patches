/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.launchericon

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile

private const val HOST_ENVELOPE = "\$ic_launcher_foreground__0"
private const val HOST_FOLD = "\$ic_launcher_foreground__1"
private const val HOST_SIDE = "\$ic_launcher_foreground__2"
private const val HOST_BODY_COLOR = "@color/cornflower_blue"
private const val HOST_SHADE_COLOR = "#ffe2dbff"

internal class EnvelopeColors(val name: String, val body: String, val shade: String)

private val envelopes = listOf(
    EnvelopeColors("hx_protonmail_ic_launcher_envelope_purple", body = "#ffffffff", shade = "#ffb9a8ff"),
    EnvelopeColors("hx_protonmail_ic_launcher_envelope_black", body = "#ffffffff", shade = "#ff8c8c8c"),
)

private fun drawable(name: String) = resourceFile("res/drawable/$name.xml")

internal fun String.replaceOnce(old: String, new: String): String {
    val occurrences = windowed(old.length).count { it == old }
    if (occurrences != 1) {
        throw PatchException("The launcher envelope has $occurrences uses of $old, expected 1")
    }
    return replace(old, new)
}

internal fun recolorGradient(gradient: String, colors: EnvelopeColors) =
    gradient.replaceOnce("\"$HOST_SHADE_COLOR\"", "\"${colors.shade}\"")
        .replaceOnce("\"$HOST_BODY_COLOR\"", "\"${colors.body}\"")

internal fun recolorEnvelope(envelope: String, colors: EnvelopeColors) =
    envelope.replaceOnce("\"$HOST_BODY_COLOR\"", "\"${colors.body}\"")
        .replaceOnce("@drawable/$HOST_FOLD", "@drawable/${colors.name}_fold")
        .replaceOnce("@drawable/$HOST_SIDE", "@drawable/${colors.name}_side")

internal fun addRecoloredEnvelopes() {
    val envelope = drawable(HOST_ENVELOPE).readText()
    val fold = drawable(HOST_FOLD).readText()
    val side = drawable(HOST_SIDE).readText()
    envelopes.forEach { colors ->
        drawable(colors.name).writeText(recolorEnvelope(envelope, colors))
        drawable("${colors.name}_fold").writeText(recolorGradient(fold, colors))
        drawable("${colors.name}_side").writeText(recolorGradient(side, colors))
    }
}
