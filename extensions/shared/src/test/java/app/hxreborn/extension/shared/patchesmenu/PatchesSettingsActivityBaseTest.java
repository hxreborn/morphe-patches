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

import java.util.Locale;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Insets;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowToast;
import org.robolectric.util.ReflectionHelpers;

import app.hxreborn.extension.shared.patchesmenu.translation.TranslationService;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public class PatchesSettingsActivityBaseTest {

    private static final int DIALOG_CORNER_DP = 28;

    private static final int LEFT_INSET = 11;

    private static final int TOP_INSET = 22;

    private static final int RIGHT_INSET = 33;

    private static final int BOTTOM_INSET = 44;

    private static final int CUTOUT_LEFT_INSET = 55;

    @Test
    public void renderSectionsAndApplySwitchThenReset() {
        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get();
        View root = activity.getWindow().getDecorView();
        Assertions.assertThat(findText(root, "Appearance")).isNotNull();
        Assertions.assertThat(findText(root, "First patch")).isNotNull();
        Assertions.assertThat(findText(root, "Second patch")).isNotNull();
        View switchTitle = findText(root, "Test setting");
        ((View) switchTitle.getParent().getParent()).performClick();
        Assertions.assertThat(activity.enabled).isFalse();
        AlertDialog restart = (AlertDialog) ShadowAlertDialog.getLatestAlertDialog();
        Assertions.assertThat(restart.isShowing()).isTrue();
        restart.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        View resetTitle = findText(root, "Reset to defaults");
        ((View) resetTitle.getParent().getParent()).performClick();
        AlertDialog reset = (AlertDialog) ShadowAlertDialog.getLatestAlertDialog();
        reset.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        Assertions.assertThat(activity.enabled).isTrue();
        Assertions.assertThat(ShadowAlertDialog.getLatestAlertDialog()).isSameAs(reset);
    }

    @Test
    public void largeTopAppBarOptInAddsTheLargeTitleAboveTheContent() {
        org.robolectric.android.controller.ActivityController<TestPatchesSettingsActivity> controller = Robolectric
            .buildActivity(TestPatchesSettingsActivity.class);
        controller.get().largeTopAppBar = true;

        View root = controller.setup().get().getWindow().getDecorView();

        Assertions.assertThat(countText(root, PatchesMenuText.MENU_TITLE)).isEqualTo(2);
    }

    @Test
    public void smallTopAppBarShowsTheMenuTitleOnce() {
        View root = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get()
            .getWindow()
            .getDecorView();

        Assertions.assertThat(countText(root, PatchesMenuText.MENU_TITLE)).isEqualTo(1);
    }

    @Test
    public void omitOptionalPatchWhenNotApplied() {
        org.robolectric.android.controller.ActivityController<TestPatchesSettingsActivity> controller = Robolectric
            .buildActivity(TestPatchesSettingsActivity.class);
        TestPatchesSettingsActivity activity = controller.get();
        activity.optionalPatch = false;
        controller.setup();
        View root = activity.getWindow().getDecorView();
        Assertions.assertThat(findText(root, "First patch")).isNotNull();
        Assertions.assertThat(findText(root, "Second patch")).isNull();
    }

    @Test
    public void redrawScreenAndSkipRestartPromptWhenResetFailsToSave() {
        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get();
        activity.enabled = false;
        activity.resetSaves = false;
        View screen = installedScreen(activity);

        AlertDialog reset = confirmReset(activity);

        Assertions.assertThat(activity.enabled).isTrue();
        Assertions.assertThat(installedScreen(activity)).isNotSameAs(screen);
        Assertions.assertThat(ShadowAlertDialog.getLatestAlertDialog()).isSameAs(reset);
        Assertions.assertThat(ShadowToast.getTextOfLatestToast()).isEqualTo("Couldn't reset. Try again");
    }

    @Test
    public void skipRestartPromptWhenResetChangesNothing() {
        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get();

        AlertDialog reset = confirmReset(activity);

        Assertions.assertThat(activity.enabled).isTrue();
        Assertions.assertThat(ShadowAlertDialog.getLatestAlertDialog()).isSameAs(reset);
    }

    @Test
    public void askToRestartWhenResetChangesOnlyTheLanguage() {
        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get();
        MenuLanguage.apply(activity);
        MenuLanguage.select(Locale.forLanguageTag("ru"));

        AlertDialog reset = confirmReset(activity);

        Assertions.assertThat(MenuLanguage.selected()).isEqualTo(Locale.ROOT);
        Assertions.assertThat(ShadowAlertDialog.getLatestAlertDialog()).isNotSameAs(reset);
    }

    @Test
    public void resetTurnsChangelogTranslationOff() {
        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get();
        MenuLanguage.setTranslatesChangelog(activity, true);
        MenuLanguage.setChangelogLanguage(activity, Locale.FRENCH);
        MenuLanguage.setTranslationService(activity, TranslationService.YANDEX);

        confirmReset(activity);

        Assertions.assertThat(MenuLanguage.translatesChangelog(activity)).isFalse();
        Assertions.assertThat(MenuLanguage.changelogLanguage(activity)).isEqualTo(Locale.ROOT);
        Assertions.assertThat(MenuLanguage.translationService(activity)).isEqualTo(TranslationService.AUTOMATIC);
    }

    @Test
    public void retainScreenWhenResetRefreshIsDisabledAndDispatchRestartOverride() {
        org.robolectric.android.controller.ActivityController<TestPatchesSettingsActivity> controller = Robolectric
            .buildActivity(TestPatchesSettingsActivity.class);
        TestPatchesSettingsActivity activity = controller.get();
        activity.resetRefreshes = false;
        activity.enabled = false;
        controller.setup();
        View screen = installedScreen(activity);

        confirmReset(activity);

        Assertions.assertThat(activity.enabled).isTrue();
        Assertions.assertThat(installedScreen(activity)).isSameAs(screen);
        AlertDialog restart = (AlertDialog) ShadowAlertDialog.getLatestAlertDialog();
        restart.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        Assertions.assertThat(activity.restarts).isEqualTo(1);
    }

    @Test
    public void useCustomResetDescriptionAndDialogTheme() {
        org.robolectric.android.controller.ActivityController<TestPatchesSettingsActivity> controller = Robolectric
            .buildActivity(TestPatchesSettingsActivity.class);
        TestPatchesSettingsActivity activity = controller.get();
        activity.resetMessage = "Reset custom menu settings.";
        activity.confirmationTheme = android.R.style.Theme_DeviceDefault_Dialog_Alert;
        controller.setup();
        View resetTitle = findText(installedScreen(activity), "Reset to defaults");
        ((View) resetTitle.getParent().getParent()).performClick();

        AlertDialog reset = (AlertDialog) ShadowAlertDialog.getLatestAlertDialog();
        Assertions.assertThat(findText(reset.getWindow().getDecorView(), activity.resetMessage)).isNotNull();
        Assertions.assertThat(activity.themeRequests).isEqualTo(1);
    }

    @Test
    public void resetDialogNamesWhatElseIsDeleted() {
        org.robolectric.android.controller.ActivityController<TestPatchesSettingsActivity> controller = Robolectric
            .buildActivity(TestPatchesSettingsActivity.class);
        TestPatchesSettingsActivity activity = controller.get();
        activity.resetDeletions = "Also deletes your rules";
        controller.setup();

        AlertDialog reset = confirmReset(activity);

        Assertions
            .assertThat(findText(reset.getWindow().getDecorView(),
                    PatchesMenuText.RESET_DESCRIPTION + "\nAlso deletes your rules"))
            .isNotNull();
    }

    @Test
    public void openPageReturnsAfterTheActivityIsRecreated() {
        org.robolectric.android.controller.ActivityController<TestPatchesSettingsActivity> controller = Robolectric
            .buildActivity(TestPatchesSettingsActivity.class)
            .setup();
        View openTitle = findText(installedScreen(controller.get()), "Open page");
        ((View) openTitle.getParent().getParent()).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        controller.recreate();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        View content = controller.get().findViewById(android.R.id.content);
        Assertions.assertThat(findText(content, "Page body")).isNotNull();
    }

    @Test
    public void refreshKeepsTheOpenSectionInPlace() {
        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get();
        activity.sectioned = true;
        activity.largeTopAppBar = true;
        activity.refreshContent();
        ViewGroup content = activity.findViewById(android.R.id.content);
        ((View) findText(content, "Chats").getParent().getParent()).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        activity.refreshContent();

        Assertions.assertThat(content.getChildCount()).isEqualTo(1);
        Assertions.assertThat(content.getChildAt(0).getTranslationX()).isZero();
        Assertions.assertThat(findText(content, "Chat option 0")).isNotNull();
        activity.onBackPressed();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        Assertions.assertThat(findText(content, "Search settings")).isNotNull();
    }

    @Test
    public void openPageNamedByTheLaunchIntent() {
        Intent intent = new Intent().putExtra("hx_menu_routes", new String[] { "test" });

        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class, intent)
            .setup()
            .get();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        View content = activity.findViewById(android.R.id.content);
        Assertions.assertThat(findText(content, "Page body")).isNotNull();
    }

    @Test
    public void ignoreUnknownPageInTheLaunchIntent() {
        Intent intent = new Intent().putExtra("hx_menu_routes", new String[] { "missing" });

        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class, intent)
            .setup()
            .get();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        Assertions.assertThat(findText(installedScreen(activity), "Open page")).isNotNull();
    }

    @Test
    public void openPageReturnsWhenTheScreenIsBuiltOnResume() {
        TestPatchesSettingsActivity.screenShownOnResume = true;
        org.robolectric.android.controller.ActivityController<TestPatchesSettingsActivity> controller = Robolectric
            .buildActivity(TestPatchesSettingsActivity.class)
            .setup();
        View openTitle = findText(installedScreen(controller.get()), "Open page");
        ((View) openTitle.getParent().getParent()).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        controller.recreate();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        View content = controller.get().findViewById(android.R.id.content);
        Assertions.assertThat(findText(content, "Page body")).isNotNull();
    }

    @After
    public void showScreenOnCreateAgain() {
        TestPatchesSettingsActivity.screenShownOnResume = false;
    }

    @Test
    public void showChoiceValueAtRowEndAndOpenChoice() {
        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get();
        LinearLayout card = activity.rows().card();
        RestartSetting setting = activity.setting("choice", RestartPolicy.LIVE, () -> "Dark");
        RestartSetting[] shown = new RestartSetting[1];

        activity.rows().choiceRow(card, 0, "Theme", null, "Dark", setting, (change) -> shown[0] = change);
        View row = card.getChildAt(0);
        TextView value = (TextView) findText(row, "Dark");
        row.performClick();

        Assertions.assertThat(value.getCurrentTextColor()).isEqualTo(activity.style().accent);
        Assertions.assertThat(shown[0]).isSameAs(setting);
    }

    @Test
    @Config(sdk = 30)
    public void styleConfirmationAsMaterialDialog() {
        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get();
        View resetTitle = findText(installedScreen(activity), "Reset to defaults");
        ((View) resetTitle.getParent().getParent()).performClick();

        AlertDialog reset = (AlertDialog) ShadowAlertDialog.getLatestAlertDialog();
        GradientDrawable surface = (GradientDrawable) reset.getWindow().getDecorView().getBackground();
        Button confirm = reset.getButton(AlertDialog.BUTTON_POSITIVE);

        Assertions.assertThat(surface.getCornerRadius()).isEqualTo((float) activity.style().dp(DIALOG_CORNER_DP));
        Assertions.assertThat(surface.getColor().getDefaultColor()).isEqualTo(activity.style().cardSurface);
        Assertions.assertThat(confirm.getCurrentTextColor()).isEqualTo(activity.style().accent);
        Assertions.assertThat(confirm.isAllCaps()).isFalse();
    }

    @Test
    @Config(sdk = 30)
    public void padInstalledScreenBySystemBarsAndCutoutOnApi30() {
        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get();
        WindowInsets insets = new WindowInsets.Builder()
            .setInsets(WindowInsets.Type.systemBars(), Insets.of(LEFT_INSET, TOP_INSET, RIGHT_INSET, BOTTOM_INSET))
            .setInsets(WindowInsets.Type.displayCutout(), Insets.of(CUTOUT_LEFT_INSET, 0, 0, 0))
            .build();

        assertConsumedApi30(installedScreen(activity), insets);
        confirmReset(activity);
        assertConsumedApi30(installedScreen(activity), insets);
    }

    @Test
    @Config(sdk = { 23, 28 })
    public void padInstalledScreenBySystemWindowInsetsBeforeApi30() {
        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get();

        assertConsumedBeforeApi30(installedScreen(activity));
        confirmReset(activity);
        assertConsumedBeforeApi30(installedScreen(activity));
    }

    private void assertConsumedApi30(View screen, WindowInsets insets) {
        WindowInsets remaining = screen.dispatchApplyWindowInsets(insets);

        Assertions.assertThat(screen.getPaddingLeft()).isEqualTo(CUTOUT_LEFT_INSET);
        Assertions.assertThat(screen.getPaddingTop()).isEqualTo(TOP_INSET);
        Assertions.assertThat(screen.getPaddingRight()).isEqualTo(RIGHT_INSET);
        Assertions.assertThat(screen.getPaddingBottom()).isEqualTo(BOTTOM_INSET);
        Assertions.assertThat(remaining.isConsumed()).isTrue();
    }

    private void assertConsumedBeforeApi30(View screen) {
        WindowInsets insets = ReflectionHelpers.callConstructor(WindowInsets.class, ReflectionHelpers.ClassParameter
            .from(Rect.class, new Rect(LEFT_INSET, TOP_INSET, RIGHT_INSET, BOTTOM_INSET)));

        WindowInsets remaining = screen.dispatchApplyWindowInsets(insets);

        assertPadding(screen);
        Assertions.assertThat(remaining.getSystemWindowInsetTop()).isZero();
        Assertions.assertThat(remaining.getSystemWindowInsetBottom()).isZero();
    }

    private View installedScreen(TestPatchesSettingsActivity activity) {
        return ((ViewGroup) activity.findViewById(android.R.id.content)).getChildAt(0);
    }

    private AlertDialog confirmReset(TestPatchesSettingsActivity activity) {
        View resetTitle = findText(installedScreen(activity), "Reset to defaults");
        ((View) resetTitle.getParent().getParent()).performClick();
        AlertDialog reset = (AlertDialog) ShadowAlertDialog.getLatestAlertDialog();
        reset.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        return reset;
    }

    private void assertPadding(View screen) {
        Assertions.assertThat(screen.getPaddingLeft()).isEqualTo(LEFT_INSET);
        Assertions.assertThat(screen.getPaddingTop()).isEqualTo(TOP_INSET);
        Assertions.assertThat(screen.getPaddingRight()).isEqualTo(RIGHT_INSET);
        Assertions.assertThat(screen.getPaddingBottom()).isEqualTo(BOTTOM_INSET);
    }

    private View findText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                View found = findText(group.getChildAt(index), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static int countText(View view, String text) {
        int count = (view instanceof TextView && text.contentEquals(((TextView) view).getText())) ? 1 : 0;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                count += countText(group.getChildAt(index), text);
            }
        }
        return count;
    }

}
