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
package app.hxreborn.extension.terabox.files;

import android.content.Context;
import android.text.TextUtils;
import android.view.ViewGroup;
import android.widget.TextView;
import app.morphe.extension.shared.Utils;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.terabox.PatchSettings;
import app.hxreborn.extension.terabox.settings.AppliedPatches;
import app.hxreborn.extension.terabox.settings.EveryPatchApplied;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 }, shadows = { EveryPatchApplied.class, MultiLineFileNamesTest.RowLayouts.class })
public final class MultiLineFileNamesTest {

    private static final int SEARCH_ROW = 0x7f0c0001;

    private static final int FILES_ROW = 0x7f0c0002;

    private static final int GRID_ITEM = 0x7f0c0003;

    private static final int MULTI_LINE_SEARCH_ROW = 0x7f0c1001;

    private static final int MULTI_LINE_FILES_ROW = 0x7f0c1002;

    private static final int WRAPPED_LINES = 3;

    private static final int STOCK_ROW_HEIGHT = 180;

    @Before
    public void setContext() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    @After
    public void clearPreferences() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    public void choosesMultiLineRowsByDefault() {
        Assert.assertEquals(MULTI_LINE_SEARCH_ROW, MultiLineFileNames.rowLayout(SEARCH_ROW));
        Assert.assertEquals(MULTI_LINE_FILES_ROW, MultiLineFileNames.rowLayout(FILES_ROW));
    }

    @Test
    public void keepsOtherLayouts() {
        Assert.assertEquals(GRID_ITEM, MultiLineFileNames.rowLayout(GRID_ITEM));
    }

    @Test
    public void keepsStockRowsWhenDisabled() {
        PatchSettings.setEnabled(AppliedPatches.MULTI_LINE_FILE_NAMES, false);

        Assert.assertEquals(SEARCH_ROW, MultiLineFileNames.rowLayout(SEARCH_ROW));
        Assert.assertEquals(FILES_ROW, MultiLineFileNames.rowLayout(FILES_ROW));
    }

    @Test
    public void rowsGrowWithTheNameOnlyWhenEnabled() {
        Assert.assertEquals(ViewGroup.LayoutParams.WRAP_CONTENT, MultiLineFileNames.rowHeight(STOCK_ROW_HEIGHT));

        PatchSettings.setEnabled(AppliedPatches.MULTI_LINE_FILE_NAMES, false);
        Assert.assertEquals(STOCK_ROW_HEIGHT, MultiLineFileNames.rowHeight(STOCK_ROW_HEIGHT));
    }

    @Test
    public void limitsNamesToOneLineOnlyWhenDisabled() {
        TextView fileName = new TextView(RuntimeEnvironment.getApplication());
        fileName.setMaxLines(WRAPPED_LINES);
        fileName.setEllipsize(TextUtils.TruncateAt.END);

        MultiLineFileNames.limitToSingleLine(fileName);
        Assert.assertEquals(WRAPPED_LINES, fileName.getMaxLines());

        PatchSettings.setEnabled(AppliedPatches.MULTI_LINE_FILE_NAMES, false);
        MultiLineFileNames.limitToSingleLine(fileName);
        Assert.assertEquals(1, fileName.getMaxLines());
    }

    @Implements(value = MultiLineFileNames.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static final class RowLayouts {

        @Implementation
        public static int[] stockRowLayouts() {
            return new int[] { SEARCH_ROW, FILES_ROW };
        }

        @Implementation
        public static int[] multiLineRowLayouts() {
            return new int[] { MULTI_LINE_SEARCH_ROW, MULTI_LINE_FILES_ROW };
        }

    }

}
