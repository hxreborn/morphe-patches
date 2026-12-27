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
package app.hxreborn.extension.shared.glass;

import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Switch;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

import app.hxreborn.extension.shared.patchesmenu.MaterialSwitch;
import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartReminder;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingValue;
import app.hxreborn.extension.shared.patchesmenu.SettingsMenu;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.SliderSetting;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public class NavigationBarPageTest {

    private static final String PREFERENCES = "navigation_bar_page_test";

    private static final String BLUR_KEY = "floating_navigation_bar_blur_radius";

    private static final String OPACITY_KEY = "floating_navigation_bar_surface_tint";

    private static final String UNRELATED_KEY = "material_you";

    private static final int BLUR_DEFAULT = 7;

    private static final int CHANGED_BLUR = 20;

    private static final int BAR_HEIGHT = 120;

    @Test
    public void resetRestoresBarValuesAndKeepsOtherSettings() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        preferences.edit().putInt(BLUR_KEY, CHANGED_BLUR).putBoolean(UNRELATED_KEY, true).commit();
        RecordingSettingsMenu menu = new RecordingSettingsMenu();
        SettingsStyle style = style(activity);
        new NavigationBarPage.Builder(menu).style(style)
            .rows(rows(activity, style))
            .preview(preview(activity))
            .glassSettings(List.of(new PreferenceSlider(preferences, BLUR_KEY, BLUR_DEFAULT)))
            .open();

        clickableParent(viewWithText(menu.page, "Reset navigation bar")).performClick();

        Assertions.assertThat(menu.confirmations).hasSize(1);
        Assertions.assertThat(menu.confirmations.get(0).title).isEqualTo("Reset navigation bar settings?");
        Assertions.assertThat(preferences.getInt(BLUR_KEY, 0)).isEqualTo(CHANGED_BLUR);
        menu.confirmations.get(0).confirm();
        Assertions.assertThat(preferences.getInt(BLUR_KEY, 0)).isEqualTo(BLUR_DEFAULT);
        Assertions.assertThat(preferences.getBoolean(UNRELATED_KEY, false)).isTrue();
    }

    @Test
    public void everyBarRowWaitsForLeavingBeforeAskingToRestart() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        RecordingSettingsMenu menu = new RecordingSettingsMenu();
        SettingsStyle style = style(activity);

        new NavigationBarPage.Builder(menu).style(style)
            .rows(rows(activity, style))
            .preview(preview(activity))
            .glassSettings(List.of(new PreferenceSlider(preferences, BLUR_KEY, BLUR_DEFAULT)))
            .open();

        Assertions.assertThat(menu.policies).isNotEmpty().containsOnly(RestartPolicy.ON_LEAVE);
    }

    @Test
    public void labelsRowIsAShowLabelsSwitch() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        RecordingSettingsMenu menu = new RecordingSettingsMenu();
        SettingsStyle style = style(activity);

        new NavigationBarPage.Builder(menu).style(style)
            .rows(rows(activity, style))
            .preview(preview(activity))
            .glassSettings(List.of(new PreferenceSlider(preferences, BLUR_KEY, BLUR_DEFAULT)))
            .open();

        Assertions.assertThat(viewsWithText(menu.page, "Show labels")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Selected")).isEmpty();
    }

    @Test
    public void switchRowsUseTheHostMenuSwitch() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SettingsStyle style = style(activity);
        RecordingSettingsMenu menu = openPage(activity, style, hostSwitchRows(activity, style));
        LinearLayout row = (LinearLayout) clickableParent(viewWithText(menu.page, "Show labels"));
        View toggle = row.getChildAt(row.getChildCount() - 1);
        Assertions.assertThat(toggle).isInstanceOf(Switch.class);
        boolean checked = ((Switch) toggle).isChecked();

        row.performClick();

        Assertions.assertThat(toggle.getImportantForAccessibility()).isEqualTo(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        Assertions.assertThat(((Switch) toggle).isChecked()).isEqualTo(!checked);
    }

    @Test
    public void swipeAndHapticRowsAreShown() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        RecordingSettingsMenu menu = openPage(activity);

        Assertions.assertThat(viewsWithText(menu.page, "Swipe between tabs")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Haptic feedback")).hasSize(1);
    }

    @Test
    public void switchWhileDraggingRowIsShownOff() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        RecordingSettingsMenu menu = openPage(activity);

        View row = clickableParent(viewWithText(menu.page, "Switch tabs while dragging"));
        Assertions.assertThat(viewsWithText(row, SelectionSetting.SWITCH_WHILE_DRAGGING.description())).hasSize(1);
        Assertions.assertThat(row.isEnabled()).isTrue();
        Assertions.assertThat(switchIn(row).isChecked()).isFalse();
    }

    @Test
    public void switchWhileDraggingRowIsDisabledWithTheRequirementWhenSwipeIsTurnedOff() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        RecordingSettingsMenu menu = openPage(activity);
        View row = clickableParent(viewWithText(menu.page, "Switch tabs while dragging"));
        MaterialSwitch toggle = switchIn(row);

        clickableParent(viewWithText(menu.page, "Swipe between tabs")).performClick();
        toggle.performClick();
        row.performClick();

        Assertions.assertThat(viewsWithText(row, "Requires Swipe between tabs")).hasSize(1);
        Assertions.assertThat(viewsWithText(row, SelectionSetting.SWITCH_WHILE_DRAGGING.description())).isEmpty();
        Assertions.assertThat(row.isEnabled()).isFalse();
        Assertions.assertThat(toggle.isEnabled()).isFalse();
        Assertions.assertThat(toggle.isChecked()).isFalse();
    }

    @Test
    public void switchWhileDraggingRowIsEnabledAgainWhenSwipeIsTurnedBackOn() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        RecordingSettingsMenu menu = openPage(activity);
        View swipe = clickableParent(viewWithText(menu.page, "Swipe between tabs"));
        View row = clickableParent(viewWithText(menu.page, "Switch tabs while dragging"));

        swipe.performClick();
        swipe.performClick();

        Assertions.assertThat(viewsWithText(row, SelectionSetting.SWITCH_WHILE_DRAGGING.description())).hasSize(1);
        Assertions.assertThat(viewsWithText(row, "Requires Swipe between tabs")).isEmpty();
        Assertions.assertThat(row.isEnabled()).isTrue();
        Assertions.assertThat(switchIn(row).isEnabled()).isTrue();
    }

    @Test
    public void swipeToggleKeepsTheSwitchWhileDraggingValue() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        RecordingSettingsMenu menu = openPage(activity);
        View swipe = clickableParent(viewWithText(menu.page, "Swipe between tabs"));
        View row = clickableParent(viewWithText(menu.page, "Switch tabs while dragging"));
        row.performClick();

        swipe.performClick();
        Assertions.assertThat(switchIn(row).isChecked()).isTrue();
        swipe.performClick();

        Assertions.assertThat(switchIn(row).isChecked()).isTrue();
        Assertions.assertThat(SelectionSetting.SWITCH_WHILE_DRAGGING.isEnabled(activity))
            .isEqualTo(SelectionSetting.SWITCH_WHILE_DRAGGING.isEnabledByDefault());
    }

    @Test
    public void resetLeavesSwitchWhileDraggingEnabledUnderSwipe() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        RecordingSettingsMenu menu = openPage(activity);
        clickableParent(viewWithText(menu.page, "Swipe between tabs")).performClick();

        clickableParent(viewWithText(menu.page, "Reset navigation bar")).performClick();
        menu.confirmations.get(0).confirm();

        View swipe = clickableParent(viewWithText(menu.page, "Swipe between tabs"));
        View row = clickableParent(viewWithText(menu.page, "Switch tabs while dragging"));
        Assertions.assertThat(switchIn(swipe).isChecked()).isTrue();
        Assertions.assertThat(row.isEnabled()).isTrue();
        Assertions.assertThat(switchIn(row).isChecked()).isFalse();
        Assertions.assertThat(viewsWithText(row, SelectionSetting.SWITCH_WHILE_DRAGGING.description())).hasSize(1);
    }

    @Test
    public void lensRowIsDisabledOffAndIgnoresTapsBelowAndroid13() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        RecordingSettingsMenu menu = openPage(activity);
        View row = clickableParent(viewWithText(menu.page, "Glass lens"));
        MaterialSwitch toggle = switchIn(row);

        toggle.performClick();
        row.performClick();

        Assertions.assertThat(SelectionSetting.LENS.isEnabled(activity)).isTrue();
        Assertions.assertThat(viewsWithText(row, "Requires Android 13 or later")).hasSize(1);
        Assertions.assertThat(row.isEnabled()).isFalse();
        Assertions.assertThat(toggle.isEnabled()).isFalse();
        Assertions.assertThat(toggle.isChecked()).isFalse();
    }

    @Test
    @Config(sdk = { 33, 34 })
    public void lensRowIsEnabledAndOnFromAndroid13() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        RecordingSettingsMenu menu = openPage(activity);

        View row = clickableParent(viewWithText(menu.page, "Glass lens"));
        Assertions.assertThat(viewsWithText(row, SelectionSetting.LENS.description())).hasSize(1);
        Assertions.assertThat(row.isEnabled()).isTrue();
        Assertions.assertThat(switchIn(row).isChecked()).isTrue();
    }

    @Test
    public void rowResetRestoresItsDefaultWithoutAskingAndThenDisables() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        preferences.edit().putInt(BLUR_KEY, CHANGED_BLUR).commit();
        RecordingSettingsMenu menu = new RecordingSettingsMenu();
        SettingsStyle style = style(activity);
        new NavigationBarPage.Builder(menu).style(style)
            .rows(rows(activity, style))
            .preview(preview(activity))
            .glassSettings(List.of(new PreferenceSlider(preferences, BLUR_KEY, BLUR_DEFAULT)))
            .open();
        View reset = viewWithDescription(menu.page, "Reset Blur radius");
        Assertions.assertThat(reset.isEnabled()).isTrue();

        reset.performClick();

        Assertions.assertThat(preferences.getInt(BLUR_KEY, 0)).isEqualTo(BLUR_DEFAULT);
        Assertions.assertThat(reset.isEnabled()).isFalse();
        Assertions.assertThat(menu.confirmations).isEmpty();
    }

    @Test
    public void unofferedStyleShowsNoStyleRowAndTheGlassGroup() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        RecordingSettingsMenu menu = openStyledPage(activity, preferences(activity), false);

        Assertions.assertThat(viewsWithText(menu.page, "Navigation bar style")).isEmpty();
        Assertions.assertThat(viewsWithText(menu.page, "Blur radius")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Border")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Glass lens")).hasSize(1);
    }

    @Test
    public void unofferedStyleIgnoresAStoredMaterialStyle() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = preferences(activity);
        BarStyleSetting.setStyle(preferences, BarStyle.MATERIAL_3);

        RecordingSettingsMenu menu = openStyledPage(activity, preferences, false);

        Assertions.assertThat(viewsWithText(menu.page, "Blur radius")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Glass lens")).hasSize(1);
    }

    @Test
    public void offeredStyleShowsTheStyleRowWithLiquidGlassAndTheGlassGroup() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        RecordingSettingsMenu menu = openStyledPage(activity, preferences(activity), true);

        Assertions.assertThat(viewsWithText(menu.page, "Navigation bar style")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Liquid glass")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Blur radius")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Border")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Glass lens")).hasSize(1);
    }

    @Test
    public void materialStyleShowsTheStyleRowAndHidesEveryGlassRow() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = preferences(activity);
        BarStyleSetting.setStyle(preferences, BarStyle.MATERIAL_3);

        RecordingSettingsMenu menu = openStyledPage(activity, preferences, true);

        Assertions.assertThat(viewsWithText(menu.page, "Navigation bar style")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Material 3")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Blur radius")).isEmpty();
        Assertions.assertThat(viewsWithText(menu.page, "Bar opacity")).isEmpty();
        Assertions.assertThat(viewsWithText(menu.page, "Border")).isEmpty();
        Assertions.assertThat(viewsWithText(menu.page, "Glass lens")).isEmpty();
        Assertions.assertThat(viewsWithText(menu.page, "Requires")).isEmpty();
    }

    @Test
    public void materialStyleKeepsTheSwipeAndHapticRows() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = preferences(activity);
        BarStyleSetting.setStyle(preferences, BarStyle.MATERIAL_3);

        RecordingSettingsMenu menu = openStyledPage(activity, preferences, true);

        Assertions.assertThat(viewsWithText(menu.page, "Swipe between tabs")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Switch tabs while dragging")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Haptic feedback")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Show labels")).hasSize(1);
    }

    @Test
    public void styleRowOpensAChoiceWithTheCurrentStyleChecked() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        RecordingSettingsMenu menu = openStyledPage(activity, preferences(activity), true);

        clickableParent(viewWithText(menu.page, "Navigation bar style")).performClick();

        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        Assertions.assertThat(dialog.isShowing()).isTrue();
        Assertions.assertThat(dialog.getListView().getCount()).isEqualTo(2);
        Assertions.assertThat(dialog.getListView().getCheckedItemPosition()).isEqualTo(BarStyle.LIQUID_GLASS.ordinal());
        Assertions.assertThat(dialog.getButton(AlertDialog.BUTTON_NEGATIVE).getText().toString()).isEqualTo("Cancel");
    }

    @Test
    public void choicesUseTheHostDialogStyle() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        List<AlertDialog> styled = new ArrayList<>();
        SettingsStyle style = new TestStyle(activity) {
            @Override
            public void styleDialog(AlertDialog dialog) {
                styled.add(dialog);
            }
        };
        RecordingSettingsMenu menu = new RecordingSettingsMenu();
        new NavigationBarPage.Builder(menu).style(style)
            .rows(rows(activity, style))
            .preview(preview(activity))
            .glassSettings(List.of(new PreferenceSlider(preferences(activity), BLUR_KEY, BLUR_DEFAULT)))
            .styleSource(preferences(activity), true)
            .open();

        clickableParent(viewWithText(menu.page, "Navigation bar style")).performClick();

        Assertions.assertThat(styled).containsExactly(ShadowAlertDialog.getLatestAlertDialog());
    }

    @Test
    public void choosingMaterialSavesHidesTheGlassRowsAndWaitsForLeaving() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = preferences(activity);
        RecordingSettingsMenu menu = openStyledPage(activity, preferences, true);
        clickableParent(viewWithText(menu.page, "Navigation bar style")).performClick();
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();

        pick(dialog, BarStyle.MATERIAL_3);

        Assertions.assertThat(dialog.isShowing()).isFalse();
        Assertions.assertThat(preferences.getString(BarStyleSetting.key(), null)).isEqualTo("material_3");
        Assertions.assertThat(viewsWithText(menu.page, "Material 3")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Blur radius")).isEmpty();
        Assertions.assertThat(viewsWithText(menu.page, "Glass lens")).isEmpty();
        Assertions.assertThat(menu.policies).isNotEmpty().containsOnly(RestartPolicy.ON_LEAVE);
    }

    @Test
    public void choosingLiquidGlassBringsTheGlassRowsBack() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = preferences(activity);
        BarStyleSetting.setStyle(preferences, BarStyle.MATERIAL_3);
        RecordingSettingsMenu menu = openStyledPage(activity, preferences, true);
        clickableParent(viewWithText(menu.page, "Navigation bar style")).performClick();

        pick(ShadowAlertDialog.getLatestAlertDialog(), BarStyle.LIQUID_GLASS);

        Assertions.assertThat(preferences.getString(BarStyleSetting.key(), null)).isEqualTo("liquid_glass");
        Assertions.assertThat(viewsWithText(menu.page, "Blur radius")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Glass lens")).hasSize(1);
    }

    @Test
    public void choosingTheCurrentStyleChangesNothing() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = preferences(activity);
        RecordingSettingsMenu menu = openStyledPage(activity, preferences, true);
        int policiesBefore = menu.policies.size();
        clickableParent(viewWithText(menu.page, "Navigation bar style")).performClick();
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();

        pick(dialog, BarStyle.LIQUID_GLASS);

        Assertions.assertThat(dialog.isShowing()).isFalse();
        Assertions.assertThat(preferences.contains(BarStyleSetting.key())).isFalse();
        Assertions.assertThat(menu.policies).hasSize(policiesBefore);
    }

    @Test
    public void resetReturnsTheStyleToLiquidGlass() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = preferences(activity);
        BarStyleSetting.setStyle(preferences, BarStyle.MATERIAL_3);
        RecordingSettingsMenu menu = openStyledPage(activity, preferences, true);

        clickableParent(viewWithText(menu.page, "Reset navigation bar")).performClick();
        menu.confirmations.get(0).confirm();

        Assertions.assertThat(BarStyleSetting.style(preferences, true)).isEqualTo(BarStyle.LIQUID_GLASS);
        Assertions.assertThat(viewsWithText(menu.page, "Liquid glass")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Blur radius")).hasSize(1);
    }

    @Test
    public void unofferedResetLeavesTheStyleKeyAlone() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = preferences(activity);
        RecordingSettingsMenu menu = openStyledPage(activity, preferences, false);

        clickableParent(viewWithText(menu.page, "Reset navigation bar")).performClick();
        menu.confirmations.get(0).confirm();

        Assertions.assertThat(preferences.contains(BarStyleSetting.key())).isFalse();
    }

    @Test
    public void summaryIsTheGlassSummaryWhenNotOffered() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        Assertions.assertThat(NavigationBarPage.summary(activity)).isEqualTo(NavigationBarPage.SUMMARY);
    }

    @Test
    public void defaultGlassValuesShowTheDefaultPreset() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        RecordingSettingsMenu menu = openPresetPage(activity, preferences(activity));

        View row = clickableParent(viewWithText(menu.page, "Preset"));
        Assertions.assertThat(viewsWithText(row, "Default")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Tint color")).hasSize(1);
        Assertions.assertThat(viewsWithText(menu.page, "Roundness")).hasSize(1);
    }

    @Test
    public void choosingAPresetWritesTheGlassValues() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = preferences(activity);
        RecordingSettingsMenu menu = openPresetPage(activity, preferences);
        clickableParent(viewWithText(menu.page, "Preset")).performClick();
        ListView list = ShadowAlertDialog.getLatestAlertDialog().getListView();

        list.performItemClick(list.getAdapter().getView(GlassPreset.CLEAR.ordinal(), null, list),
                GlassPreset.CLEAR.ordinal(), 0);

        Assertions.assertThat(preferences.getInt(BLUR_KEY, 0)).isEqualTo(2);
        Assertions.assertThat(preferences.getInt(OPACITY_KEY, 0)).isEqualTo(15);
    }

    @Test
    public void unmatchedGlassValuesShowACustomPreset() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = preferences(activity);
        preferences.edit().putInt(BLUR_KEY, CHANGED_BLUR).commit();

        RecordingSettingsMenu menu = openPresetPage(activity, preferences);

        Assertions.assertThat(viewsWithText(menu.page, "Custom")).hasSize(1);
    }

    @Test
    public void registeredBarSettingsAskForARestartWithoutOpeningThePage() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SharedPreferences preferences = preferences(activity);
        preferences.edit().putInt(BLUR_KEY, CHANGED_BLUR).commit();
        RecordingSettingsMenu menu = new RecordingSettingsMenu();
        NavigationBarPage.register(menu, activity, List.of(new PreferenceSlider(preferences, BLUR_KEY, BLUR_DEFAULT)));
        Assertions.assertThat(menu.reminder.requiresRestart()).isFalse();

        preferences.edit().clear().commit();

        Assertions.assertThat(menu.reminder.requiresRestart()).isTrue();
    }

    private static RecordingSettingsMenu openPresetPage(Activity activity, SharedPreferences preferences) {
        SettingsStyle style = style(activity);
        RecordingSettingsMenu menu = new RecordingSettingsMenu();
        new NavigationBarPage.Builder(menu).style(style)
            .rows(rows(activity, style))
            .preview(preview(activity))
            .glassSettings(List.of(new PreferenceSlider(preferences, BLUR_KEY, 4),
                    new PreferenceSlider(preferences, OPACITY_KEY, 40)))
            .open();
        return menu;
    }

    private static void pick(AlertDialog dialog, BarStyle selected) {
        ListView list = dialog.getListView();
        View item = list.getAdapter().getView(selected.ordinal(), null, list);
        list.performItemClick(item, selected.ordinal(), 0);
    }

    private static SharedPreferences preferences(Activity activity) {
        SharedPreferences preferences = activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        preferences.edit().clear().commit();
        return preferences;
    }

    private static RecordingSettingsMenu openStyledPage(Activity activity, SharedPreferences preferences,
            boolean offered) {
        SettingsStyle style = style(activity);
        RecordingSettingsMenu menu = new RecordingSettingsMenu();
        new NavigationBarPage.Builder(menu).style(style)
            .rows(rows(activity, style))
            .preview(preview(activity))
            .glassSettings(List.of(new PreferenceSlider(preferences, BLUR_KEY, BLUR_DEFAULT)))
            .styleSource(preferences, offered)
            .open();
        return menu;
    }

    private static RecordingSettingsMenu openPage(Activity activity) {
        SettingsStyle style = style(activity);
        return openPage(activity, style, rows(activity, style));
    }

    private static RecordingSettingsMenu openPage(Activity activity, SettingsStyle style, SettingsRows rows) {
        SharedPreferences preferences = activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        RecordingSettingsMenu menu = new RecordingSettingsMenu();
        new NavigationBarPage.Builder(menu).style(style)
            .rows(rows)
            .preview(preview(activity))
            .glassSettings(List.of(new PreferenceSlider(preferences, BLUR_KEY, BLUR_DEFAULT)))
            .open();
        return menu;
    }

    private static SettingsRows rows(Activity activity, SettingsStyle style) {
        return new SettingsRows(activity, style) {
        };
    }

    private static SettingsRows hostSwitchRows(Activity activity, SettingsStyle style) {
        return new SettingsRows(activity, style) {
            @Override
            protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
                    LinearLayout.LayoutParams params) {
                Switch toggle = new Switch(row.getContext());
                toggle.setChecked(checked);
                toggle.setOnCheckedChangeListener((button, enabled) -> listener.onChanged(enabled));
                row.addView(toggle, params);
                row.setOnClickListener((view) -> toggle.toggle());
            }
        };
    }

    private static GlassPreview preview(Activity activity) {
        return new GlassPreview(activity, 0, LinearLayout::new, BAR_HEIGHT);
    }

    private static SettingsStyle style(Activity activity) {
        return new TestStyle(activity);
    }

    private static View viewWithText(View root, String text) {
        List<View> found = viewsWithText(root, text);
        Assertions.assertThat(found).hasSize(1);
        return found.get(0);
    }

    private static List<View> viewsWithText(View root, String text) {
        ArrayList<View> found = new ArrayList<>();
        root.findViewsWithText(found, text, View.FIND_VIEWS_WITH_TEXT);
        return found;
    }

    private static View viewWithDescription(View root, String description) {
        ArrayList<View> found = new ArrayList<>();
        root.findViewsWithText(found, description, View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
        Assertions.assertThat(found).hasSize(1);
        return found.get(0);
    }

    private static MaterialSwitch switchIn(View row) {
        LinearLayout group = (LinearLayout) row;
        for (int index = 0; index < group.getChildCount(); index++) {
            if (group.getChildAt(index) instanceof MaterialSwitch toggle) {
                return toggle;
            }
        }
        throw new AssertionError("No switch in row");
    }

    private static View clickableParent(View view) {
        View current = view;
        while (current != null && !current.hasOnClickListeners()) {
            current = (View) current.getParent();
        }
        return current;
    }

    private static final class RecordingSettingsMenu implements SettingsMenu {

        final List<RestartPolicy> policies = new ArrayList<>();

        final List<MenuConfirmation> confirmations = new ArrayList<>();

        View page;

        private final RestartReminder reminder = new RestartReminder((prompt) -> {
        }, () -> {
        });

        @Override
        public RestartSetting setting(String key, RestartPolicy policy, SettingValue value) {
            this.policies.add(policy);
            return this.reminder.setting(key, policy, value);
        }

        @Override
        public void openPage(View page) {
            this.page = page;
        }

        @Override
        public void closePage() {
            this.page = null;
        }

        @Override
        public void confirm(MenuConfirmation confirmation) {
            this.confirmations.add(confirmation);
        }

    }

    private static final class PreferenceSlider implements SliderSetting {

        private static final int MAX = 25;

        private final SharedPreferences preferences;

        private final String key;

        private final int defaultValue;

        PreferenceSlider(SharedPreferences preferences, String key, int defaultValue) {
            this.preferences = preferences;
            this.key = key;
            this.defaultValue = defaultValue;
        }

        @Override
        public String key() {
            return this.key;
        }

        @Override
        public String iconName() {
            return "";
        }

        @Override
        public String title() {
            return "Blur radius";
        }

        @Override
        public String title(Context context) {
            return title();
        }

        @Override
        public String description() {
            return "";
        }

        @Override
        public String description(Context context) {
            return description();
        }

        @Override
        public int max() {
            return MAX;
        }

        @Override
        public int defaultValue() {
            return this.defaultValue;
        }

        @Override
        public int read(Context context) {
            return this.preferences.getInt(this.key, this.defaultValue);
        }

        @Override
        public void write(Context context, int value) {
            this.preferences.edit().putInt(this.key, value).commit();
        }

        @Override
        public String label(int value) {
            return String.valueOf(value);
        }

        @Override
        public String label(Context context, int value) {
            return label(value);
        }

        @Override
        public boolean isSupported() {
            return true;
        }

    }

    private static class TestStyle extends SettingsStyle {

        TestStyle(Activity activity) {
            super(activity, false, 0, android.R.color.black, android.R.color.black, android.R.color.black,
                    android.R.color.black);
        }

        @Override
        protected int backIconResource() {
            return 0;
        }

        @Override
        public Drawable hostIcon(int identifier, int tint) {
            return new ColorDrawable(tint);
        }

    }

}
