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
import android.graphics.Color;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 }, manifest = Config.NONE, qualifiers = "w360dp-h640dp")
public final class RiskMarkTest {

    private static final String KEY = "row_key";

    private static final double MARK_CONTRAST = 4.4;

    private static final String RISK = "The app may refuse the files or restrict your account";

    private Activity activity;

    private SettingsRows rows;

    private LinearLayout card;

    private LinearLayout row;

    private int switched;

    private int opened;

    @Before
    public void showMarkedRow() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
        this.rows = new SettingsRows(this.activity, SettingsRowsTest.style(this.activity));
        this.card = this.rows.card();
        this.row = this.rows.createSwitchRow(this.card, KEY, 0, "Lift limits", "Raises file caps", true,
                (enabled) -> this.switched++);
        mark(this.row);
        ScrollView scroll = new ScrollView(this.activity);
        scroll.addView(this.card);
        this.activity.setContentView(scroll);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    @Test
    public void iconOpensTheTextAndLeavesTheSwitch() {
        this.row.getChildAt(0).performClick();

        Assert.assertEquals(RISK, shownText());
        Assert.assertEquals(0, this.switched);
    }

    @Test
    public void longPressOpensTheTextAndLeavesTheSwitch() {
        Assert.assertTrue(this.row.performLongClick());

        Assert.assertEquals(RISK, shownText());
        Assert.assertEquals(0, this.switched);
    }

    @Test
    public void rowStillFlipsTheSwitch() {
        this.row.performClick();

        Assert.assertEquals(1, this.switched);
        Assert.assertNull(bubble());
    }

    @Test
    public void rowWithAPageOpensTheTextOnLongPress() {
        LinearLayout page = this.rows.pageRow(this.card, KEY, "", "Local API", "Lets apps chat", () -> this.opened++);
        mark(page);

        Assert.assertTrue(page.performLongClick());

        Assert.assertEquals(RISK, shownText());
        Assert.assertEquals(0, this.opened);
    }

    @Test
    public void choiceRowOpensTheTextOnLongPressAndNotThePicker() {
        RestartSetting checks = new RestartReminder((prompt) -> {
        }, () -> {
        }).setting("checks", RestartPolicy.LIVE, () -> 1);
        this.rows.choiceRow(this.card, 0, "Check for rewards", "Sets how often rewards are checked", "Every minute",
                checks, (setting) -> this.opened++);
        LinearLayout choice = (LinearLayout) SettingsRows.lastRow(this.card);
        this.rows.addRiskMark(choice, RISK);

        Assert.assertTrue(choice.performLongClick());

        Assert.assertEquals(RISK, shownText());
        Assert.assertEquals(0, this.opened);
    }

    @Test
    public void rowWithoutATextHasNoMark() {
        LinearLayout plain = this.rows.patchSwitchRow(this.card, 0, "Hide ads", "Hides banners", true,
                SettingsRowsTest.liveSetting(), (enabled) -> {
                });

        Assert.assertFalse(plain.isLongClickable());
        Assert.assertFalse(plain.getChildAt(0) instanceof RiskIcon);
    }

    @Test
    public void scrollingClosesTheText() {
        this.row.performLongClick();
        PopupWindow bubble = bubble();

        ReflectionHelpers.callInstanceMethod(this.row.getViewTreeObserver(), "dispatchOnScrollChanged");

        Assert.assertFalse(bubble.isShowing());
    }

    @Test
    public void removingTheRowClosesTheText() {
        this.row.performLongClick();
        PopupWindow bubble = bubble();

        this.card.removeAllViews();

        Assert.assertFalse(bubble.isShowing());
    }

    @Test
    public void backClosesTheText() {
        this.row.performLongClick();
        PopupWindow bubble = bubble();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        View window = bubble.getContentView().getRootView();

        window.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK));
        window.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK));

        Assert.assertFalse(bubble.isShowing());
    }

    @Test
    public void iconSideFillsTheRow() {
        View icon = this.row.getChildAt(0);

        Assert.assertTrue(icon.getWidth() >= SettingsRowsTest.style(this.activity).dp(RiskIcon.MIN_WIDTH_DP));
        Assert.assertEquals(this.row.getHeight(), icon.getHeight());
    }

    @Test
    public void screenReadersGetAButtonAndANamedLongPress() {
        AccessibilityNodeInfo icon = this.row.getChildAt(0).createAccessibilityNodeInfo();
        AccessibilityNodeInfo info = this.row.createAccessibilityNodeInfo();

        Assert.assertEquals(Button.class.getName(), icon.getClassName().toString());
        Assert.assertEquals("Risk of Lift limits", icon.getContentDescription().toString());
        Assert.assertTrue(info.isCheckable());
        Assert.assertTrue(info.getActionList()
            .stream()
            .anyMatch((action) -> action.getId() == AccessibilityNodeInfo.ACTION_LONG_CLICK
                    && "Show risk".contentEquals(String.valueOf(action.getLabel()))));
    }

    @Test
    public void markStandsOutOnEveryCard() {
        for (int card : new int[] { Color.WHITE, 0xFFF2F2F2 }) {
            Assert.assertTrue(SettingsStyle.contrastRatio(RiskIcon.markColor(false), card) >= MARK_CONTRAST);
        }
        for (int card : new int[] { Color.BLACK, 0xFF292929, 0xFF2A2D32 }) {
            Assert.assertTrue(SettingsStyle.contrastRatio(RiskIcon.markColor(true), card) >= MARK_CONTRAST);
        }
    }

    private void mark(LinearLayout marked) {
        new RiskMark(this.activity, SettingsRowsTest.style(this.activity), RISK).addTo(marked);
    }

    private static PopupWindow bubble() {
        return Shadows.shadowOf(RuntimeEnvironment.getApplication()).getLatestPopupWindow();
    }

    private static String shownText() {
        Assert.assertTrue(bubble().isShowing());
        return ((TextView) bubble().getContentView()).getText().toString();
    }

}
