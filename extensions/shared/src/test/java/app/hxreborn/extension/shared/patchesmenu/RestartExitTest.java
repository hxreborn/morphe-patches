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
package app.hxreborn.extension.shared.patchesmenu;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public class RestartExitTest {

    private static final long TRANSITION_SETTLE_MS = 400L;

    private static void settleTransition() {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(TRANSITION_SETTLE_MS));
    }

    @Test
    public void backKeepsChangedActivityOpenUntilLater() {
        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get();
        activity.enabled = false;

        activity.onBackPressed();
        AlertDialog prompt = (AlertDialog) ShadowAlertDialog.getLatestAlertDialog();
        activity.finish();

        Assertions.assertThat(activity.isFinishing()).isFalse();
        Assertions.assertThat(ShadowAlertDialog.getLatestAlertDialog()).isSameAs(prompt);
        prompt.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        Assertions.assertThat(activity.isFinishing()).isTrue();
    }

    @Test
    public void unchangedActivityFinishesWithoutPrompting() {
        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get();
        activity.finish();
        Assertions.assertThat(activity.isFinishing()).isTrue();
        Assertions.assertThat(ShadowAlertDialog.getLatestAlertDialog()).isNull();
    }

    @Test
    @SuppressWarnings("deprecation")
    public void activityBackClosesAnOpenPageBeforeLeaving() {
        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get();
        ViewGroup content = activity.findViewById(android.R.id.content);
        View screen = content.getChildAt(0);
        View page = new View(activity);
        activity.openPage(page);

        activity.onBackPressed();
        settleTransition();

        Assertions.assertThat(activity.isFinishing()).isFalse();
        Assertions.assertThat(content.getChildAt(0)).isSameAs(screen);
        activity.onBackPressed();
        Assertions.assertThat(activity.isFinishing()).isTrue();
    }

    @Test
    @SuppressWarnings("deprecation")
    public void dialogBackFromAPageReturnsToTheMenuAndAsksWhenLeaving() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("blur", RestartPolicy.ON_LEAVE, () -> value[0]);
        MenuPages pages = new MenuPages();
        PatchesMenuDialog dialog = new PatchesMenuDialog(activity, android.R.style.Theme_DeviceDefault_Dialog);
        dialog.attach(reminder, pages);
        View screen = new View(activity);
        dialog.setContentView(screen);
        dialog.show();
        ViewGroup content = dialog.findViewById(android.R.id.content);
        pages.open(content, new View(activity));
        value[0] = 1;
        setting.changed();

        dialog.onBackPressed();
        settleTransition();

        Assertions.assertThat(dialog.isShowing()).isTrue();
        Assertions.assertThat(prompts).isEmpty();
        Assertions.assertThat(content.getChildAt(0)).isSameAs(screen);
        dialog.onBackPressed();
        Assertions.assertThat(prompts).hasSize(1);
        prompts.get(0).later();
        Assertions.assertThat(dialog.isShowing()).isFalse();
    }

    @Test
    @SuppressWarnings("deprecation")
    public void activityBackFromASecondLevelPageWalksBackThroughEachLevel() {
        TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
            .setup()
            .get();
        ViewGroup content = activity.findViewById(android.R.id.content);
        View screen = content.getChildAt(0);
        View first = new View(activity);
        View second = new View(activity);
        activity.openPage(first);
        activity.openPage(second);

        activity.onBackPressed();
        settleTransition();

        Assertions.assertThat(activity.isFinishing()).isFalse();
        Assertions.assertThat(content.getChildAt(0)).isSameAs(first);
        activity.onBackPressed();
        settleTransition();
        Assertions.assertThat(activity.isFinishing()).isFalse();
        Assertions.assertThat(content.getChildAt(0)).isSameAs(screen);
        activity.onBackPressed();
        Assertions.assertThat(activity.isFinishing()).isTrue();
    }

    @Test
    @SuppressWarnings("deprecation")
    public void dialogBackFromASecondLevelPageWalksBackThroughEachLevelAndAsksWhenLeaving() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("blur", RestartPolicy.ON_LEAVE, () -> value[0]);
        MenuPages pages = new MenuPages();
        PatchesMenuDialog dialog = new PatchesMenuDialog(activity, android.R.style.Theme_DeviceDefault_Dialog);
        dialog.attach(reminder, pages);
        View screen = new View(activity);
        dialog.setContentView(screen);
        dialog.show();
        ViewGroup content = dialog.findViewById(android.R.id.content);
        View first = new View(activity);
        pages.open(content, first);
        pages.open(content, new View(activity));
        value[0] = 1;
        setting.changed();

        dialog.onBackPressed();
        settleTransition();

        Assertions.assertThat(dialog.isShowing()).isTrue();
        Assertions.assertThat(prompts).isEmpty();
        Assertions.assertThat(content.getChildAt(0)).isSameAs(first);
        dialog.onBackPressed();
        settleTransition();
        Assertions.assertThat(prompts).isEmpty();
        Assertions.assertThat(content.getChildAt(0)).isSameAs(screen);
        dialog.onBackPressed();
        Assertions.assertThat(prompts).hasSize(1);
        prompts.get(0).later();
        Assertions.assertThat(dialog.isShowing()).isFalse();
    }

    @Test
    @SuppressWarnings("deprecation")
    public void dialogBackDefersDismissalUntilTheLeavePromptIsAccepted() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("mode", RestartPolicy.REQUIRED, () -> value[0]);
        PatchesMenuDialog dialog = new PatchesMenuDialog(activity, android.R.style.Theme_DeviceDefault_Dialog);
        dialog.attach(reminder, new MenuPages());
        dialog.show();
        value[0] = 1;
        setting.changed();
        prompts.get(0).later();

        dialog.onBackPressed();

        Assertions.assertThat(dialog.isShowing()).isTrue();
        Assertions.assertThat(prompts).hasSize(2);
        prompts.get(1).later();
        Assertions.assertThat(dialog.isShowing()).isFalse();
    }

}
