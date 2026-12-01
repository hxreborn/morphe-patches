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

import java.util.ArrayList;
import java.util.List;

import android.os.Bundle;
import android.widget.SeekBar;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public class RestartReminderTest {

    @Test
    public void changeThenLeaveUsesTheOpenPromptOnce() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        int[] closed = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("mode", RestartPolicy.REQUIRED, () -> value[0]);

        value[0] = 1;
        setting.changed();
        reminder.leave(() -> closed[0]++);

        Assertions.assertThat(prompts).hasSize(1);
        Assertions.assertThat(closed[0]).isZero();
        prompts.get(0).later();
        Assertions.assertThat(closed[0]).isEqualTo(1);
    }

    @Test
    public void laterThenLeaveAsksOnceAndLaterCloses() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        int[] closed = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("mode", RestartPolicy.REQUIRED, () -> value[0]);
        value[0] = 1;
        setting.changed();
        prompts.get(0).later();

        reminder.leave(() -> closed[0]++);

        Assertions.assertThat(prompts).hasSize(2);
        Assertions.assertThat(closed[0]).isZero();
        prompts.get(1).later();
        prompts.get(1).later();
        Assertions.assertThat(closed[0]).isEqualTo(1);
    }

    @Test
    public void revertingTheValueClearsTheLeaveReminder() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        int[] closed = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("mode", RestartPolicy.REQUIRED, () -> value[0]);
        value[0] = 1;
        setting.changed();
        prompts.get(0).later();
        value[0] = 0;
        setting.changed();

        reminder.leave(() -> closed[0]++);

        Assertions.assertThat(prompts).hasSize(1);
        Assertions.assertThat(reminder.requiresRestart()).isFalse();
        Assertions.assertThat(closed[0]).isEqualTo(1);
    }

    @Test
    public void unchangedSettingsLeaveWithoutAPrompt() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] closed = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> closed[0]++);
        RestartSetting setting = reminder.setting("mode", RestartPolicy.REQUIRED, () -> false);
        setting.changed();
        reminder.leave(() -> closed[0]++);
        Assertions.assertThat(prompts).isEmpty();
        Assertions.assertThat(closed[0]).isEqualTo(1);
    }

    @Test
    public void liveRowsNeverAskOnChangeOrLeave() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        int[] closed = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("mode", RestartPolicy.LIVE, () -> value[0]);
        value[0] = 1;
        setting.changed();
        reminder.leave(() -> closed[0]++);
        Assertions.assertThat(prompts).isEmpty();
        Assertions.assertThat(closed[0]).isEqualTo(1);
    }

    @Test
    public void leaveOnlyRowsAskOnceWhenLeaving() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        int[] closed = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("blur", RestartPolicy.ON_LEAVE, () -> value[0]);
        value[0] = 1;
        setting.changed();
        Assertions.assertThat(prompts).isEmpty();

        reminder.leave(() -> closed[0]++);

        Assertions.assertThat(prompts).hasSize(1);
        Assertions.assertThat(closed[0]).isZero();
        prompts.get(0).later();
        Assertions.assertThat(closed[0]).isEqualTo(1);
    }

    @Test
    public void leaveOnlyRowsRestoredToTheOpeningValueLeaveWithoutAPrompt() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        int[] closed = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("blur", RestartPolicy.ON_LEAVE, () -> value[0]);
        value[0] = 1;
        setting.changed();
        value[0] = 0;
        setting.changed();

        reminder.leave(() -> closed[0]++);

        Assertions.assertThat(prompts).isEmpty();
        Assertions.assertThat(closed[0]).isEqualTo(1);
    }

    @Test
    public void leaveOnlySliderAsksNothingOnRelease() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("size", RestartPolicy.ON_LEAVE, () -> value[0]);
        SeekBar bar = new SeekBar(RuntimeEnvironment.getApplication());
        SeekBar.OnSeekBarChangeListener listener = SettingsRows.sliderListener(setting,
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar changed, int progress, boolean fromUser) {
                        value[0] = progress;
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar changed) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar changed) {
                    }
                });

        listener.onStartTrackingTouch(bar);
        listener.onProgressChanged(bar, 3, true);
        listener.onStopTrackingTouch(bar);

        Assertions.assertThat(prompts).isEmpty();
        Assertions.assertThat(reminder.requiresRestart()).isTrue();
    }

    @Test
    public void sliderAsksOnceOnReleaseAfterProgressIsSaved() {
        List<RestartPrompt> prompts = new ArrayList<>();
        List<String> events = new ArrayList<>();
        int[] value = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("size", RestartPolicy.REQUIRED, () -> value[0]);
        SeekBar bar = new SeekBar(RuntimeEnvironment.getApplication());
        SeekBar.OnSeekBarChangeListener listener = SettingsRows.sliderListener(setting,
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar changed, int progress, boolean fromUser) {
                        value[0] = progress;
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar changed) {
                        events.add("start");
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar changed) {
                        events.add("stop");
                    }
                });
        listener.onStartTrackingTouch(bar);
        listener.onProgressChanged(bar, 1, true);
        listener.onProgressChanged(bar, 2, true);
        Assertions.assertThat(prompts).isEmpty();

        listener.onStopTrackingTouch(bar);
        listener.onStopTrackingTouch(bar);

        Assertions.assertThat(prompts).hasSize(1);
        Assertions.assertThat(value[0]).isEqualTo(2);
        Assertions.assertThat(events).containsExactly("start", "stop", "stop");
    }

    @Test
    public void sliderChangedWithoutTouchWaitsForLeaving() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        int[] closed = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("size", RestartPolicy.REQUIRED, () -> value[0]);
        SeekBar bar = new SeekBar(RuntimeEnvironment.getApplication());
        SeekBar.OnSeekBarChangeListener listener = SettingsRows.sliderListener(setting,
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar changed, int progress, boolean fromUser) {
                        value[0] = progress;
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar changed) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar changed) {
                    }
                });

        listener.onProgressChanged(bar, 1, true);
        listener.onProgressChanged(bar, 2, true);
        listener.onStopTrackingTouch(bar);
        Assertions.assertThat(prompts).isEmpty();

        reminder.leave(() -> closed[0]++);

        Assertions.assertThat(prompts).hasSize(1);
        Assertions.assertThat(value[0]).isEqualTo(2);
    }

    @Test
    public void screenRebuildAndSavedStateRetainTheOpeningValue() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        RestartReminder original = new RestartReminder(prompts::add, () -> value[0]++);
        original.setting("mode", RestartPolicy.REQUIRED, () -> value[0]);
        value[0] = 1;
        original.setting("mode", RestartPolicy.REQUIRED, () -> value[0]);
        Bundle state = new Bundle();
        original.save(state);
        RestartReminder restored = new RestartReminder(prompts::add, () -> value[0]++);
        restored.restore(state);
        restored.setting("mode", RestartPolicy.REQUIRED, () -> value[0]);
        Assertions.assertThat(restored.requiresRestart()).isTrue();
        value[0] = 0;
        Assertions.assertThat(restored.requiresRestart()).isFalse();
    }

    @Test
    public void rebuildingAfterUndoAllowsTheSameChangeToPromptAgain() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("mode", RestartPolicy.REQUIRED, () -> value[0]);
        value[0] = 1;
        reminder.setting("mode", RestartPolicy.REQUIRED, () -> value[0]);
        setting.changed();
        prompts.get(0).later();

        value[0] = 0;
        reminder.setting("mode", RestartPolicy.REQUIRED, () -> value[0]);
        value[0] = 1;
        setting.changed();

        Assertions.assertThat(prompts).hasSize(2);
    }

    @Test
    public void resetSynchronizesObservedValuesWithoutReplacingTheOpeningValue() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("mode", RestartPolicy.REQUIRED, () -> value[0]);
        value[0] = 2;
        setting.changed();
        prompts.get(0).later();

        value[0] = 1;
        reminder.requestRestart();
        prompts.get(1).later();
        value[0] = 2;
        setting.changed();

        Assertions.assertThat(prompts).hasSize(3);
        value[0] = 0;
        Assertions.assertThat(reminder.requiresRestart()).isFalse();
    }

    @Test
    public void cancellingAPromptAllowsTheNextLeaveAttempt() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        RestartReminder reminder = new RestartReminder(prompts::add, () -> value[0]++);
        RestartSetting setting = reminder.setting("mode", RestartPolicy.REQUIRED, () -> value[0]);
        value[0] = 1;
        setting.changed();
        prompts.get(0).dismissed();
        reminder.leave(() -> value[0]++);
        Assertions.assertThat(prompts).hasSize(2);
    }

    @Test
    public void reopeningAfterLaterAndRevertingToTheRunningValueLeavesWithoutAPrompt() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        int[] closed = { 0 };
        RunningValues running = new RunningValues();
        RestartReminder first = new RestartReminder(prompts::add, () -> value[0]++);
        first.trackRunningValues(running);
        RestartSetting setting = first.setting("opacity", RestartPolicy.ON_LEAVE, () -> value[0]);
        value[0] = 1;
        setting.changed();
        first.leave(() -> closed[0]++);
        prompts.get(0).later();

        RestartReminder reopened = new RestartReminder(prompts::add, () -> value[0]++);
        reopened.trackRunningValues(running);
        RestartSetting reopenedSetting = reopened.setting("opacity", RestartPolicy.ON_LEAVE, () -> value[0]);
        value[0] = 0;
        reopenedSetting.changed();
        reopened.leave(() -> closed[0]++);

        Assertions.assertThat(prompts).hasSize(1);
        Assertions.assertThat(closed[0]).isEqualTo(2);
    }

    @Test
    public void reopeningAfterLaterWithoutChangesLeavesWithoutAPrompt() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        int[] closed = { 0 };
        RunningValues running = new RunningValues();
        RestartReminder first = new RestartReminder(prompts::add, () -> value[0]++);
        first.trackRunningValues(running);
        RestartSetting setting = first.setting("enabled", RestartPolicy.ON_LEAVE, () -> value[0]);
        value[0] = 1;
        setting.changed();
        first.leave(() -> closed[0]++);
        prompts.get(0).later();

        RestartReminder reopened = new RestartReminder(prompts::add, () -> value[0]++);
        reopened.trackRunningValues(running);
        reopened.setting("enabled", RestartPolicy.ON_LEAVE, () -> value[0]);
        reopened.leave(() -> closed[0]++);

        Assertions.assertThat(prompts).hasSize(1);
        Assertions.assertThat(reopened.requiresRestart()).isTrue();
        Assertions.assertThat(closed[0]).isEqualTo(2);
    }

    @Test
    public void reopeningAfterLaterWithANewValueAsksAgain() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        int[] closed = { 0 };
        RunningValues running = new RunningValues();
        RestartReminder first = new RestartReminder(prompts::add, () -> value[0]++);
        first.trackRunningValues(running);
        RestartSetting setting = first.setting("width", RestartPolicy.ON_LEAVE, () -> value[0]);
        value[0] = 1;
        setting.changed();
        first.leave(() -> closed[0]++);
        prompts.get(0).later();

        RestartReminder reopened = new RestartReminder(prompts::add, () -> value[0]++);
        reopened.trackRunningValues(running);
        RestartSetting reopenedSetting = reopened.setting("width", RestartPolicy.ON_LEAVE, () -> value[0]);
        value[0] = 2;
        reopenedSetting.changed();
        reopened.leave(() -> closed[0]++);

        Assertions.assertThat(prompts).hasSize(2);
        Assertions.assertThat(closed[0]).isEqualTo(1);
    }

    @Test
    public void cancellingALeavePromptAcknowledgesNothing() {
        List<RestartPrompt> prompts = new ArrayList<>();
        int[] value = { 0 };
        RunningValues running = new RunningValues();
        RestartReminder first = new RestartReminder(prompts::add, () -> value[0]++);
        first.trackRunningValues(running);
        RestartSetting setting = first.setting("enabled", RestartPolicy.ON_LEAVE, () -> value[0]);
        value[0] = 1;
        setting.changed();
        first.leave(() -> {
        });
        prompts.get(0).dismissed();

        RestartReminder reopened = new RestartReminder(prompts::add, () -> value[0]++);
        reopened.trackRunningValues(running);
        reopened.setting("enabled", RestartPolicy.ON_LEAVE, () -> value[0]);
        reopened.leave(() -> {
        });

        Assertions.assertThat(prompts).hasSize(2);
    }

}
