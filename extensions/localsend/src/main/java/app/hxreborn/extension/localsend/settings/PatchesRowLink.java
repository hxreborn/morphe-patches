/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hxreborn.extension.localsend.settings;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;

@SuppressWarnings("unused")
public final class PatchesRowLink {

    private static final String TERMS_OF_USE_URL = "https://www.apple.com/legal/internet-services/itunes/dev/stdeula/";

    private PatchesRowLink() {
    }

    public static void startActivity(Activity activity, Intent intent) {
        Uri data = intent.getData();
        if (data != null && TERMS_OF_USE_URL.equals(data.toString())) {
            activity.startActivity(new Intent(activity, PatchesSettingsActivity.class));
            return;
        }
        activity.startActivity(intent);
    }

}
