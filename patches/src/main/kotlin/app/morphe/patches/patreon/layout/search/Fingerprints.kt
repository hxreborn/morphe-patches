/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.patreon.layout.search

import app.morphe.patcher.Fingerprint

private object ExploreSectionToStringFingerprint : Fingerprint(
    strings = listOf("ExploreSectionVO(id="),
)

internal object ExploreSectionConstructorFingerprint : Fingerprint(
    classFingerprint = ExploreSectionToStringFingerprint,
    name = "<init>",
    parameters = listOf(
        "Lcom/patreon/android/database/model/ids/ExploreSectionId;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "L",
        "L",
        "Ljava/util/List;",
        "L",
        "L",
    ),
)
