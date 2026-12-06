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
package app.hxreborn.extension.shared.patchesmenu.storage;

import android.app.AlertDialog;
import android.content.Intent;
import android.text.format.Formatter;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import app.hxreborn.extension.shared.patchesmenu.TestPatchesSettingsActivity;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 30 })
public final class SavedDataPageTest {

    private static final long SAVED_BYTES = 2048L;

    private static final String TITLE = "Edit history";

    private static final String NOTE = "Local SQLite database.";

    private static final String ICON_PREFIX = "hx_test_ic_";

    private TestPatchesSettingsActivity activity;

    private FakeSavedData data;

    @Before
    public void openPage() {
        this.activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class).setup().get();
        this.data = new FakeSavedData(SAVED_BYTES);
        new SavedDataPage(this.activity, this.data, new SavedDataLabels(TITLE, NOTE, ICON_PREFIX)).open();
        ShadowLooper.idleMainLooper();
    }

    @Test
    public void pageShowsSavedSizeAndNote() {
        // then
        Assert.assertNotNull(shown(Formatter.formatShortFileSize(this.activity, SAVED_BYTES)));
        Assert.assertNotNull(shown(NOTE));
    }

    @Test
    public void confirmedClearEmptiesDataAndShowsNewSize() {
        // when
        click("Clear database");
        ShadowAlertDialog.getLatestAlertDialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        // then
        Assert.assertEquals(0, this.data.sizeBytes());
        Assert.assertNotNull(shown(Formatter.formatShortFileSize(this.activity, 0)));
        Assert.assertEquals("Cleared.", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void cancelledClearKeepsData() {
        // when
        click("Clear database");
        ShadowAlertDialog.getLatestAlertDialog().getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        ShadowLooper.idleMainLooper();

        // then
        Assert.assertEquals(SAVED_BYTES, this.data.sizeBytes());
    }

    @Test
    public void exportAsksForNewDocumentWithFileName() {
        // when
        click("Export database");
        ShadowLooper.idleMainLooper();

        // then
        Intent request = Shadows.shadowOf(this.activity).getNextStartedActivityForResult().intent;
        Assert.assertEquals(Intent.ACTION_CREATE_DOCUMENT, request.getAction());
        Assert.assertEquals(FakeSavedData.MIME_TYPE, request.getType());
        Assert.assertEquals(FakeSavedData.FILE_NAME, request.getStringExtra(Intent.EXTRA_TITLE));
    }

    @Test
    public void importAsksForExistingDocument() {
        // when
        click("Import database");
        ShadowLooper.idleMainLooper();

        // then
        Intent request = Shadows.shadowOf(this.activity).getNextStartedActivityForResult().intent;
        Assert.assertEquals(Intent.ACTION_OPEN_DOCUMENT, request.getAction());
    }

    private void click(String title) {
        View row = shown(title);
        Assert.assertNotNull(title, row);
        while (!row.hasOnClickListeners()) {
            row = (View) row.getParent();
        }
        row.performClick();
    }

    private View shown(String text) {
        return find(this.activity.findViewById(android.R.id.content), text);
    }

    private static View find(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return view;
        }
        if (!(view instanceof ViewGroup)) {
            return null;
        }
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            View found = find(group.getChildAt(index), text);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

}
