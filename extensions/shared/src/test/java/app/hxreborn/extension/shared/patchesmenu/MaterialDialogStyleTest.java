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
package app.hxreborn.extension.shared.patchesmenu;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Looper;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.ListView;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class MaterialDialogStyleTest {

    private static final int ACCENT = Color.RED;

    private static final int SECONDARY_TEXT = Color.GRAY;

    private static final int DISABLED_ALPHA = 97;

    private static final String[] CHOICES = { "Top", "Middle", "Bottom" };

    private static final int[] CHECKED_STATE = { android.R.attr.state_checked };

    private static final int[] UNCHECKED_STATE = {};

    @Test
    public void tintChoiceRadiosWithAccentAndSecondaryText() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        AlertDialog dialog = new AlertDialog.Builder(activity).setSingleChoiceItems(CHOICES, 1, null).show();

        SettingsStyle style = style(activity);
        MaterialDialogStyle.apply(dialog, style);
        ListView list = dialog.getListView();
        list.measure(0, 0);
        list.layout(0, 0, 1000, 1000);
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        Assert.assertTrue(list.getChildCount() > 0);
        for (int index = 0; index < list.getChildCount(); index++) {
            CheckedTextView choice = (CheckedTextView) list.getChildAt(index);
            Assert.assertEquals(ACCENT, choice.getCompoundDrawableTintList().getColorForState(CHECKED_STATE, 0));
            Assert.assertEquals(style.secondaryText,
                    choice.getCompoundDrawableTintList().getColorForState(UNCHECKED_STATE, 0));
        }
    }

    @Test
    public void neutralActionUsesSentenceCaseAndTheAccent() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        AlertDialog dialog = new AlertDialog.Builder(activity).setNeutralButton("Clear log", null).show();

        SettingsStyle style = style(activity);
        MaterialDialogStyle.apply(dialog, style);
        Button neutral = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);

        Assert.assertNull(neutral.getTransformationMethod());
        Assert.assertEquals(style.accentText, neutral.getCurrentTextColor());
    }

    @Test
    public void disabledActionIsDimmedUntilItIsEnabled() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        AlertDialog dialog = new AlertDialog.Builder(activity).setPositiveButton("Save", null).show();

        SettingsStyle style = style(activity);
        MaterialDialogStyle.apply(dialog, style);
        Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);

        save.setEnabled(false);
        Assert.assertEquals(DISABLED_ALPHA, Color.alpha(save.getCurrentTextColor()));
        save.setEnabled(true);
        Assert.assertEquals(style.accentText, save.getCurrentTextColor());
    }

    private static SettingsStyle style(Activity activity) {
        return new SettingsStyle(activity, true, Color.BLACK, Color.DKGRAY, Color.DKGRAY, Color.WHITE, SECONDARY_TEXT,
                ACCENT, Color.WHITE, Typeface.DEFAULT) {
            @Override
            protected int backIconResource() {
                return 0;
            }
        };
    }

}
