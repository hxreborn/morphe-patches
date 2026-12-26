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
package app.hxreborn.extension.shared.torrent;

import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30,
        shadows = { TorrentSettingsRowsTest.HostColors.class, TorrentSettingsRowsTest.HostSwitchView.class })
public final class TorrentSettingsRowsTest {

    private static final int TRACK_COLOR = 0xFF37802B;

    @Test
    public void hostSwitchTakesTheTrackColorAndReportsRowClicks() {
        // given
        Context context = RuntimeEnvironment.getApplication();
        TorrentSettingsStyle style = new TorrentSettingsStyle(context, false, 0);
        TorrentSettingsRows rows = new TorrentSettingsRows(context, style, TRACK_COLOR);
        LinearLayout row = new LinearLayout(context);
        List<Boolean> changes = new ArrayList<>();

        // when
        rows.addSwitch(row, false, style.accent, changes::add, new LinearLayout.LayoutParams(0, 0));
        row.performClick();

        // then
        assertEquals(Integer.valueOf(TRACK_COLOR), row.getChildAt(0).getTag());
        assertEquals(List.of(true), changes);
    }

    @Implements(TorrentSettingsStyle.class)
    @SuppressWarnings("unused")
    public static final class HostColors {

        @Implementation
        protected static int lightDividerId() {
            return android.R.color.darker_gray;
        }

        @Implementation
        protected static int lightTitleId() {
            return android.R.color.black;
        }

        @Implementation
        protected static int lightLabelId() {
            return android.R.color.darker_gray;
        }

        @Implementation
        protected static int lightAccentId() {
            return android.R.color.holo_blue_dark;
        }

    }

    @Implements(HostSwitch.class)
    @SuppressWarnings("unused")
    public static final class HostSwitchView {

        @Implementation
        protected static View create(Context context, int accent) {
            View view = new View(context);
            view.setTag(accent);
            return view;
        }

    }

}
