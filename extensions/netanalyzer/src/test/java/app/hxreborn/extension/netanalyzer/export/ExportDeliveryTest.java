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
package app.hxreborn.extension.netanalyzer.export;

import android.app.Activity;
import android.content.Intent;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class ExportDeliveryTest {

    private static final String SUBJECT = "Ping 'example.org'";

    private static final String NOTICE = "Nothing to export";

    private Activity activity;

    @Before
    public void openScreen() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
    }

    @Test
    public void textOpensTheShareSheet() {
        ExportDelivery.shareText(this.activity, SUBJECT, "Ping\n- #1: 12 ms\n");

        final Intent chooser = Shadows.shadowOf(this.activity).getNextStartedActivity();
        Assert.assertEquals(Intent.ACTION_CHOOSER, chooser.getAction());
        final Intent send = chooser.getParcelableExtra(Intent.EXTRA_INTENT);
        Assert.assertEquals("Ping\n- #1: 12 ms\n", send.getStringExtra(Intent.EXTRA_TEXT));
        Assert.assertNull(ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void missingTextShowsANoticeInsteadOfTheShareSheet() {
        ExportDelivery.shareText(this.activity, SUBJECT, null);

        assertOnlyTheNotice();
    }

    @Test
    public void emptyTextShowsANoticeInsteadOfTheShareSheet() {
        ExportDelivery.shareText(this.activity, SUBJECT, "\n");

        assertOnlyTheNotice();
    }

    @Test
    public void emptyTableShowsANoticeInsteadOfACsvFile() {
        ExportDelivery.shareCsv(this.activity, SUBJECT, "");

        assertOnlyTheNotice();
    }

    private void assertOnlyTheNotice() {
        Assert.assertNull(Shadows.shadowOf(this.activity).getNextStartedActivity());
        Assert.assertEquals(NOTICE, ShadowToast.getTextOfLatestToast());
    }

}
