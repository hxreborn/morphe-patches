/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package app.hxreborn.extension.utorrent.settings;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import hx.testing.ViewTexts;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.shared.torrent.TorrentSettingsStyle;
import app.hxreborn.extension.utorrent.PatchSettings;

import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30,
        shadows = { PatchesMenuTest.HostRow.class, PatchesMenuTest.DarkMode.class, PatchesMenuTest.DarkColors.class })
public final class PatchesMenuTest {

    private static final int DOWNLOAD_FOLDER_ROW_ID = 1;

    private static final int DOWNLOAD_FOLDER_LABEL_ID = 2;

    @Test
    @SuppressWarnings("resource")
    public void darkSettingsScreenShowsThePatchesRow() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        activity.setContentView(settingsScreen(activity));

        PatchesMenu.attach(activity);

        assertTrue(ViewTexts.texts(activity).contains(PatchesMenu.SETTINGS_ROW_TITLE));
    }

    private static View settingsScreen(Context context) {
        TextView label = new TextView(context);
        label.setId(DOWNLOAD_FOLDER_LABEL_ID);
        LinearLayout row = new LinearLayout(context);
        row.setId(DOWNLOAD_FOLDER_ROW_ID);
        row.addView(label);
        LinearLayout screen = new LinearLayout(context);
        screen.addView(row);
        return screen;
    }

    @Implements(PatchesMenu.class)
    @SuppressWarnings("unused")
    public static final class HostRow {

        @Implementation
        protected static int downloadFolderRowId() {
            return DOWNLOAD_FOLDER_ROW_ID;
        }

        @Implementation
        protected static int downloadFolderLabelId() {
            return DOWNLOAD_FOLDER_LABEL_ID;
        }

        @Implementation
        protected static int chevronIconId() {
            return android.R.drawable.ic_media_next;
        }

    }

    @Implements(PatchSettings.class)
    @SuppressWarnings("unused")
    public static final class DarkMode {

        @Implementation
        protected static boolean isDark(Context context) {
            return true;
        }

    }

    @Implements(TorrentSettingsStyle.class)
    @SuppressWarnings("unused")
    public static final class DarkColors {

        @Implementation
        protected static int darkBackgroundId() {
            return android.R.color.black;
        }

        @Implementation
        protected static int darkDividerId() {
            return android.R.color.darker_gray;
        }

        @Implementation
        protected static int darkTitleId() {
            return android.R.color.white;
        }

        @Implementation
        protected static int darkLabelId() {
            return android.R.color.darker_gray;
        }

        @Implementation
        protected static int darkAccentId() {
            return android.R.color.holo_green_light;
        }

    }

}
