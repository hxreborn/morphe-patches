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

import java.util.Arrays;
import java.util.Collections;

import android.app.Activity;
import android.content.Context;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 }, manifest = Config.NONE)
public final class SettingsRowsTest {

    private static final String KEY = "row_key";

    private static final int TEXT_COLOR = android.R.color.black;

    private static final String LONG_VALUE = "Answer in short sentences. ".repeat(40);

    @Test
    public void addAboutSectionGroupsTheAboutRowsInOneCard() {
        SettingsRows rows = rows();
        Context context = RuntimeEnvironment.getApplication();
        LinearLayout column = new LinearLayout(context);
        View first = new View(context);
        View second = new View(context);

        rows.addAboutSection(column, Arrays.asList(first, second));

        Assert.assertEquals(1, column.getChildCount());
        LinearLayout card = (LinearLayout) column.getChildAt(0);
        Assert.assertSame(first, card.getChildAt(0));
        Assert.assertSame(second, card.getChildAt(1));
        Assert.assertTrue(((LinearLayout.LayoutParams) card.getLayoutParams()).topMargin > 0);
    }

    @Test
    public void addAboutSectionAddsNothingWithoutAboutRows() {
        LinearLayout column = new LinearLayout(RuntimeEnvironment.getApplication());

        rows().addAboutSection(column, Collections.emptyList());

        Assert.assertEquals(0, column.getChildCount());
    }

    @Test
    public void rowWaitingForAnotherSettingIsHiddenUntilItApplies() {
        SettingsRows rows = rows();
        LinearLayout card = rows.card();
        rows.actionRow(card, KEY, 0, "Wave", "", () -> {
        });
        rows.actionRow(card, KEY, 0, "Wave speed", "", () -> {
        });
        View dependent = card.getChildAt(1);

        rows.requires(dependent, "Wave", false);
        Assert.assertEquals(View.GONE, dependent.getVisibility());
        Assert.assertEquals("Requires Wave", RowLabels.of(dependent).requirement());

        rows.requires(dependent, "Wave", true);
        Assert.assertEquals(View.VISIBLE, dependent.getVisibility());
        Assert.assertNull(RowLabels.of(dependent).requirement());
    }

    @Test
    public void patchDescriptionShowsItsFirstSentence() {
        SettingsRows rows = rows();
        LinearLayout card = rows.card();
        rows.patchRow(card, KEY, 0, "Hide ads", "Hides banners. Needs a restart.");

        RowLabels labels = RowLabels.of(card);
        Assert.assertEquals("Hides banners", ((TextView) labels.getChildAt(1)).getText().toString());
        Assert.assertEquals("Hides banners. Needs a restart.", labels.description());
    }

    @Test
    public void textWrittenForARowStaysWhole() {
        SettingsRows rows = rows();
        LinearLayout card = rows.card();
        rows.actionRow(card, KEY, 0, "Account", "Can't be opened. Sign in again.", () -> {
        });

        TextView shown = (TextView) RowLabels.of(card).getChildAt(1);
        Assert.assertEquals("Can't be opened. Sign in again", shown.getText().toString());
    }

    @Test
    public void switchRowTellsScreenReadersItsState() {
        SettingsRows rows = rows();
        LinearLayout row = rows.createSwitchRow(rows.card(), KEY, 0, "Hide ads", "", true, (enabled) -> {
        });

        Assert.assertTrue(row.createAccessibilityNodeInfo().isCheckable());
        Assert.assertTrue(row.createAccessibilityNodeInfo().isChecked());
        row.performClick();
        Assert.assertFalse(row.createAccessibilityNodeInfo().isChecked());
    }

    @Test
    public void switchRowKeepsTheStateReportedByAHostSwitch() {
        Context context = RuntimeEnvironment.getApplication();
        SettingsRows rows = new SettingsRows(context, style(context)) {
            @Override
            protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
                    LinearLayout.LayoutParams params) {
                row.addView(new View(context), params);
                row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                    @Override
                    public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                        super.onInitializeAccessibilityNodeInfo(host, info);
                        info.setCheckable(true);
                    }
                });
            }
        };

        LinearLayout row = rows.createSwitchRow(rows.card(), KEY, 0, "Hide ads", "", true, (enabled) -> {
        });

        Assert.assertTrue(row.createAccessibilityNodeInfo().isCheckable());
    }

    @Test
    public void switchReturnsToItsStateWhenSavingFails() {
        SettingsRows rows = rows();
        int[] saves = new int[1];
        LinearLayout row = rows.savedPatchSwitchRow(rows.card(), "", "Hide ads", "", true, liveSetting(), (enabled) -> {
            saves[0]++;
            return false;
        });
        Robolectric.buildActivity(Activity.class).setup().get().setContentView((View) row.getParent());

        row.performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        Assert.assertTrue(SwitchRowAccessibility.toggleOf(row).isChecked());
        Assert.assertEquals(1, saves[0]);
    }

    @Test
    @Config(fontScale = 2f)
    public void valueMovesBelowTheDescriptionAtLargeText() {
        SettingsRows rows = rows();
        LinearLayout card = rows.card();

        TextView value = rows.valueActionRow(card, KEY, 0, "Start folder", "Opens first", () -> {
        });

        Assert.assertSame(RowLabels.of(card), value.getParent());
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp")
    public void longValueKeepsOneLineAndLeavesRoomForTheTitle() {
        TextView value = laidOutValue(LONG_VALUE);

        int screenWidth = value.getResources().getDisplayMetrics().widthPixels;
        Assert.assertEquals(1, value.getLineCount());
        Assert.assertEquals(TextUtils.TruncateAt.END, value.getEllipsize());
        Assert.assertTrue(value.getWidth() < screenWidth * 0.4f);
        Assert.assertTrue(RowLabels.of((View) value.getParent()).getWidth() > screenWidth * 0.4f);
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp")
    public void shortValueTakesOnlyItsOwnWidth() {
        Assert.assertTrue(laidOutValue("Off").getWidth() < laidOutValue(LONG_VALUE).getWidth());
    }

    @Test
    @Config(fontScale = 2f, qualifiers = "w360dp-h640dp")
    public void longValueKeepsOneLineBelowTheDescriptionAtLargeText() {
        TextView value = laidOutValue(LONG_VALUE);

        Assert.assertEquals(1, value.getLineCount());
        Assert.assertEquals(((View) value.getParent()).getWidth(), value.getWidth());
    }

    private static TextView laidOutValue(String text) {
        SettingsRows rows = rows();
        LinearLayout card = rows.card();
        TextView value = rows.valueActionRow(card, KEY, 0, "Custom instructions", "Adds your text to new chats", () -> {
        });
        value.setText(text);
        int width = card.getResources().getDisplayMetrics().widthPixels;
        card.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        card.layout(0, 0, width, card.getMeasuredHeight());
        return value;
    }

    private static SettingsRows rows() {
        Context context = RuntimeEnvironment.getApplication();
        return new SettingsRows(context, style(context)) {
        };
    }

    static SettingsStyle style(Context context) {
        return new SettingsStyle(context, false, TEXT_COLOR, TEXT_COLOR, TEXT_COLOR, TEXT_COLOR, TEXT_COLOR) {
            @Override
            protected int backIconResource() {
                return 0;
            }
        };
    }

    static RestartSetting liveSetting() {
        return new RestartReminder((prompt) -> {
        }, () -> {
        }).setting("theme", RestartPolicy.LIVE, () -> true);
    }

}
