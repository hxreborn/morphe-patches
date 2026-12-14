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
package app.hxreborn.extension.deepseek.settings;

import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.widget.ListView;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class SpeedChoiceDialogTest {

    private static final String[] LABELS = { "Slow", "Medium", "Fast" };

    private static final int SELECTED = 1;

    private static final int CHOSEN = 2;

    private final List<Integer> saved = new ArrayList<>();

    private int refreshes;

    private AlertDialog show(boolean succeeds) {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        new SpeedChoiceDialog(activity, style(activity)).show("Speed", LABELS, SELECTED, (index) -> {
            this.saved.add(index);
            return succeeds;
        }, () -> this.refreshes++);
        return ShadowAlertDialog.getLatestAlertDialog();
    }

    private static SettingsStyle style(Activity activity) {
        return new SettingsStyle(activity, false, Color.WHITE, Color.WHITE, Color.GRAY, Color.BLACK, Color.DKGRAY,
                Color.BLUE) {
            @Override
            protected int backIconResource() {
                return 0;
            }
        };
    }

    private static void choose(AlertDialog dialog, int index) {
        ListView list = dialog.getListView();
        list.performItemClick(list.getChildAt(index), index, list.getItemIdAtPosition(index));
    }

    @Test
    public void dismissAndRefreshAfterASuccessfulSave() {
        AlertDialog dialog = show(true);

        choose(dialog, CHOSEN);

        Assert.assertFalse(dialog.isShowing());
        Assert.assertEquals(1, this.refreshes);
        Assert.assertEquals(List.of(CHOSEN), this.saved);
    }

    @Test
    public void keepTheDialogOpenAndRestoreThePreviousChoiceWhenSavingFails() {
        AlertDialog dialog = show(false);

        choose(dialog, CHOSEN);

        Assert.assertTrue(dialog.isShowing());
        Assert.assertEquals(0, this.refreshes);
        Assert.assertEquals(List.of(CHOSEN, SELECTED), this.saved);
        Assert.assertEquals(SELECTED, dialog.getListView().getCheckedItemPosition());
    }

}
