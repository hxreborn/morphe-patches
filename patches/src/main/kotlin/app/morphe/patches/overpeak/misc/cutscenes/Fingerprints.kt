/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.overpeak.misc.cutscenes

import app.morphe.patcher.Fingerprint

internal object UnityActivityCreateFingerprint : Fingerprint(
    definingClass = "Lcom/unity3d/player/UnityPlayerGameActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)
