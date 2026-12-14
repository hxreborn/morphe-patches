/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.viber.calls;

import android.app.Activity;
import android.view.View;
import android.widget.TextView;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class GroupCallersTest {

    private static final String ORIGINAL_SUBTITLE = "Missed call";

    @Test
    public void leavesSubtitleAloneOutsideGroupChats() {
        TextView subtitle = subtitle();
        GroupCallers.showCaller(subtitle, "missed_call_group", false, "Alex");
        assertUntouched(subtitle);
    }

    @Test
    public void leavesSubtitleAloneWithoutCallerName() {
        TextView subtitle = subtitle();
        GroupCallers.showCaller(subtitle, "missed_call_group", true, null);
        GroupCallers.showCaller(subtitle, "missed_call_group", true, "");
        assertUntouched(subtitle);
    }

    @Test
    public void leavesSubtitleAloneForOtherCallTypes() {
        TextView subtitle = subtitle();
        GroupCallers.showCaller(subtitle, "outgoing_call_group", true, "Alex");
        GroupCallers.showCaller(subtitle, null, true, "Alex");
        assertUntouched(subtitle);
    }

    private static TextView subtitle() {
        TextView subtitle = new TextView(Robolectric.buildActivity(Activity.class).get());
        subtitle.setText(ORIGINAL_SUBTITLE);
        subtitle.setVisibility(View.GONE);
        return subtitle;
    }

    private static void assertUntouched(TextView subtitle) {
        Assert.assertEquals(ORIGINAL_SUBTITLE, subtitle.getText().toString());
        Assert.assertEquals(View.GONE, subtitle.getVisibility());
    }

}
