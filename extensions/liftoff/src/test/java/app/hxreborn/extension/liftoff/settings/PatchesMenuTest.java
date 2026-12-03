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
package app.hxreborn.extension.liftoff.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Build;
import android.view.View;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

import app.hxreborn.extension.liftoff.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = EveryPatchApplied.class, sdk = { 23, 36 })
@SuppressWarnings("DataFlowIssue")
public final class PatchesMenuTest {

    private static final int WINDOW_WIDTH_PX = 1080;

    private static final int WINDOW_HEIGHT_PX = 1920;

    private static final int CONTENT_HEIGHT_PX = WINDOW_HEIGHT_PX * 2;

    private static final int ROW_HEIGHT_PX = 128;

    private static final int HOST_TEXT_COLOR = 0xFFFAFAFA;

    private static final int HOST_BACKGROUND_COLOR = 0xFF0F0A18;

    private static final int HOST_CARD_COLOR = 0xFF1F1A27;

    private static final int LIGHT_HOST_TEXT_COLOR = 0xFF143A49;

    private static final int LIGHT_HOST_BACKGROUND_COLOR = 0xFFEDF7F8;

    private static final int LIGHT_HOST_CARD_COLOR = 0xFFDDE9EB;

    private ActivityController<Activity> controller;

    private Activity activity;

    private ViewGroup root;

    private ScrollView scroll;

    private LinearLayout content;

    private LinearLayout restoreCard;

    private View legalCard;

    @Before
    public void createSettingsScreen() {
        PatchContext.attach(RuntimeEnvironment.getApplication());
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
        this.controller = Robolectric.buildActivity(Activity.class).setup().visible();
        this.activity = this.controller.get();
        this.scroll = new ScrollView(this.activity);
        this.content = new LinearLayout(this.activity);
        this.content.setOrientation(LinearLayout.VERTICAL);
        this.content.setMinimumHeight(CONTENT_HEIGHT_PX);
        addCard("Join Our Discord");
        this.restoreCard = addCard("Website", "Restore Purchases");
        this.legalCard = addCard("Privacy Policy");
        this.scroll.addView(this.content);
        this.activity.setContentView(this.scroll);
        this.root = this.activity.findViewById(android.R.id.content);
        layoutRoot();
    }

    @After
    public void closeActivity() {
        for (Dialog dialog : ShadowDialog.getShownDialogs()) {
            dialog.dismiss();
        }
        this.controller.pause().stop().destroy();
        ShadowLooper.idleMainLooper();
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    public void keepsNativeScrollChildrenWhenAddingEntry() {
        attachEntry();

        Assert.assertSame(this.content, this.scroll.getChildAt(0));
        Assert.assertEquals(1, this.scroll.getChildCount());
        Assert.assertNotNull(this.root.findViewWithTag(this.scroll));
        Assert.assertTrue(this.scroll.getPaddingBottom() > 0);
    }

    @Test
    public void addsOnlyOneEntryWhenLayoutRepeats() {
        attachEntry();
        int children = this.restoreCard.getChildCount();

        attachEntry();

        Assert.assertEquals(children, this.restoreCard.getChildCount());
    }

    @Test
    public void placesEntryInsideRestoreCardAfterRestoreRow() {
        View restoreRow = this.restoreCard.getChildAt(1);
        int cardBottom = this.restoreCard.getBottom();

        attachEntry();
        View entry = this.root.findViewWithTag(this.scroll);

        Assert.assertSame(this.restoreCard, entry.getParent());
        Assert.assertEquals(restoreRow.getBottom(), entry.getTop());
        Assert.assertEquals(ROW_HEIGHT_PX, entry.getHeight());
        Assert.assertEquals(cardBottom + ROW_HEIGHT_PX, this.restoreCard.getBottom());
        Assert.assertEquals(ROW_HEIGHT_PX, this.legalCard.getTranslationY(), 0);
        Assert.assertNotNull(text(entry, PatchesMenu.SETTINGS_ROW_TITLE));
        Assert.assertNull(text(entry, "Restore Purchases"));
    }

    @Test
    public void removesEntryWhenNativeScreenDetaches() {
        attachEntry();

        this.root.removeView(this.scroll);
        ShadowLooper.idleMainLooper();

        Assert.assertNull(this.root.findViewWithTag(this.scroll));
        Assert.assertEquals(0, this.scroll.getPaddingBottom());
    }

    @Test
    public void restoresEntryWhenNativeScreenReattaches() {
        attachEntry();
        this.root.removeView(this.scroll);
        ShadowLooper.idleMainLooper();

        this.root.addView(this.scroll);
        layoutRoot();
        ShadowLooper.idleMainLooper();
        View entry = this.root.findViewWithTag(this.scroll);

        Assert.assertSame(this.restoreCard, entry.getParent());
        Assert.assertEquals(View.VISIBLE, entry.getVisibility());
        Assert.assertEquals(ROW_HEIGHT_PX, this.legalCard.getTranslationY(), 0);
    }

    @Test
    public void showsAppliedSwitchesAndReset() {
        attachEntry();
        clickEntry();
        Dialog menu = ShadowDialog.getLatestDialog();

        Assert.assertTrue(menu.isShowing());
        Assert.assertNotNull(description(menu.getWindow().getDecorView(), AppliedPatches.UNLOCK_PREMIUM));
        Assert.assertNotNull(description(menu.getWindow().getDecorView(), AppliedPatches.UNLOCK_CUSTOMIZATIONS));
        Assert.assertNotNull(text(menu.getWindow().getDecorView(), "Reset to defaults"));
    }

    @Test
    public void confirmsRestartAfterSwitchChange() {
        attachEntry();
        clickEntry();
        Dialog menu = ShadowDialog.getLatestDialog();
        Switch toggle = (Switch) description(menu.getWindow().getDecorView(), AppliedPatches.UNLOCK_CUSTOMIZATIONS);

        toggle.performClick();
        Dialog confirmation = ShadowDialog.getLatestDialog();

        Assert.assertFalse(PatchSettings.areCustomizationsUnlocked());
        Assert.assertNotNull(text(confirmation.getWindow().getDecorView(), "Restart required"));
        Assert
            .assertNotNull(text(confirmation.getWindow().getDecorView(), "Liftoff must restart to apply the change."));
        Assert.assertNotNull(text(confirmation.getWindow().getDecorView(), "Later"));
        Assert.assertNotNull(text(confirmation.getWindow().getDecorView(), "Restart"));
    }

    @Test
    public void usesHostColorForActiveSwitchThumb() {
        this.root.setBackgroundColor(HOST_BACKGROUND_COLOR);
        attachEntry();
        clickEntry();
        Dialog menu = ShadowDialog.getLatestDialog();
        Switch toggle = (Switch) description(menu.getWindow().getDecorView(), AppliedPatches.UNLOCK_PREMIUM);

        Assert.assertEquals(HOST_TEXT_COLOR,
                toggle.getThumbTintList().getColorForState(new int[] { android.R.attr.state_checked }, 0));
    }

    @Test
    @Config(qualifiers = "night")
    public void usesLightHostColorsInSystemDarkMode() {
        assertHostColors(LIGHT_HOST_TEXT_COLOR, LIGHT_HOST_BACKGROUND_COLOR, LIGHT_HOST_CARD_COLOR);
    }

    @Test
    @Config(qualifiers = "notnight")
    public void usesDarkHostColorsInSystemLightMode() {
        assertHostColors(HOST_TEXT_COLOR, HOST_BACKGROUND_COLOR, HOST_CARD_COLOR);
    }

    @Test
    @Config(qualifiers = "notnight")
    public void darkMenuUsesLightStatusBarIconsInSystemLightMode() {
        this.activity.setTheme(android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        attachEntry();

        clickEntry();
        Window window = ShadowDialog.getLatestDialog().getWindow();

        Assert.assertFalse(lightStatusBarIcons(window));
    }

    @Test
    public void lightMenuUsesDarkStatusBarIcons() {
        this.root.setBackgroundColor(LIGHT_HOST_BACKGROUND_COLOR);
        text(this.root, "Restore Purchases").setTextColor(LIGHT_HOST_TEXT_COLOR);
        attachEntry();

        clickEntry();
        Window window = ShadowDialog.getLatestDialog().getWindow();

        Assert.assertTrue(lightStatusBarIcons(window));
    }

    @Test
    public void readsNativeTextSpansForEntryAndMenu() {
        TextView template = text(this.root, "Restore Purchases");
        SpannableString label = new SpannableString("Restore Purchases");
        label.setSpan(new ForegroundColorSpan(LIGHT_HOST_TEXT_COLOR), 0, label.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        template.setText(label);
        attachEntry();

        TextView entry = text(this.root.findViewWithTag(this.scroll), PatchesMenu.SETTINGS_ROW_TITLE);
        SettingsStyle style = new SettingsStyle(this.activity, template);

        Assert.assertEquals(LIGHT_HOST_TEXT_COLOR, entry.getCurrentTextColor());
        Assert.assertEquals(LIGHT_HOST_TEXT_COLOR, style.primaryText);
    }

    @Test
    public void resetsSwitchesBeforeRequestingRestart() {
        PatchSettings.setEnabled(AppliedPatches.UNLOCK_PREMIUM, false);
        PatchSettings.setEnabled(AppliedPatches.UNLOCK_CUSTOMIZATIONS, false);
        attachEntry();
        clickEntry();
        Dialog menu = ShadowDialog.getLatestDialog();
        View resetRow = text(menu.getWindow().getDecorView(), "Reset to defaults");
        while (!resetRow.isClickable()) {
            resetRow = (View) resetRow.getParent();
        }
        resetRow.performClick();
        Dialog reset = ShadowDialog.getLatestDialog();
        Assert.assertNotNull(text(reset.getWindow().getDecorView(), "Reset to defaults?"));
        Assert.assertNotNull(text(reset.getWindow().getDecorView(), "Restores every switch to its default."));
        Assert.assertNotNull(text(reset.getWindow().getDecorView(), "Cancel"));

        text(reset.getWindow().getDecorView(), "Reset").performClick();
        Dialog restart = ShadowDialog.getLatestDialog();

        Assert.assertTrue(PatchSettings.isPremiumUnlocked());
        Assert.assertTrue(PatchSettings.areCustomizationsUnlocked());
        Assert.assertNotNull(text(restart.getWindow().getDecorView(), "Restart required"));
    }

    private void assertHostColors(int textColor, int backgroundColor, int cardColor) {
        this.root.setBackgroundColor(backgroundColor);
        TextView template = text(this.root, "Restore Purchases");
        template.setTextColor(textColor);

        SettingsStyle style = new SettingsStyle(this.activity, template);

        Assert.assertEquals(backgroundColor, style.screenBackground);
        Assert.assertEquals(cardColor, style.cardSurface);
        Assert.assertEquals(textColor, style.primaryText);
        Assert.assertEquals(backgroundColor, style.divider);
    }

    private static boolean lightStatusBarIcons(Window window) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return (window.getInsetsController().getSystemBarsAppearance()
                    & WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS) != 0;
        }
        return (window.getDecorView().getSystemUiVisibility() & View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR) != 0;
    }

    private void layoutRoot() {
        this.root.measure(View.MeasureSpec.makeMeasureSpec(WINDOW_WIDTH_PX, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(WINDOW_HEIGHT_PX, View.MeasureSpec.EXACTLY));
        this.root.layout(0, 0, WINDOW_WIDTH_PX, WINDOW_HEIGHT_PX);
    }

    private void attachEntry() {
        PatchesMenu.onScrollLayout(this.scroll);
        ShadowLooper.idleMainLooper();
    }

    private void clickEntry() {
        TextView title = text(this.root.findViewWithTag(this.scroll), PatchesMenu.SETTINGS_ROW_TITLE);
        ((View) title.getParent()).performClick();
    }

    private LinearLayout addCard(String... titles) {
        LinearLayout card = new LinearLayout(this.activity);
        card.setOrientation(LinearLayout.VERTICAL);
        for (String title : titles) {
            TextView label = new TextView(this.activity);
            label.setText(title);
            label.setTextColor(HOST_TEXT_COLOR);
            FrameLayout row = new FrameLayout(this.activity);
            row.addView(new View(this.activity));
            row.addView(label);
            row.addView(new View(this.activity));
            card.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ROW_HEIGHT_PX));
        }
        this.content.addView(card, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return card;
    }

    private static TextView text(View view, String value) {
        if (view instanceof TextView && value.contentEquals(((TextView) view).getText())) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                TextView found = text(group.getChildAt(index), value);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static View description(View view, String value) {
        if (view.getContentDescription() != null && value.contentEquals(view.getContentDescription())) {
            return view;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                View found = description(group.getChildAt(index), value);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

}
