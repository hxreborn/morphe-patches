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
package app.hxreborn.extension.aliexpress.rewards;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.widget.Toast;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

public final class RewardToast {

    private static final String SEPARATOR = " \u00B7 ";

    private static final Map<String, String> lastProblems = new ConcurrentHashMap<>();

    private static final RewardToast rewardCheck = new RewardToast();

    private final List<String> collected = new ArrayList<>();

    private final List<String> unfinished = new ArrayList<>();

    public static RewardToast ofRewardCheck() {
        return rewardCheck;
    }

    public static void forgetProblem(String key) {
        lastProblems.remove(key);
    }

    public void addCollected(String key, String result) {
        this.collected.add(label(key) + ": " + result);
    }

    public void addProblem(String key, String problem) {
        if (!problem.equals(lastProblems.put(key, problem))) {
            this.unfinished.add(label(key));
        }
    }

    public void show() {
        Context context = PatchSettings.applicationContext();
        int duration = this.unfinished.isEmpty() ? Toast.LENGTH_SHORT : Toast.LENGTH_LONG;
        List<String> parts = new ArrayList<>(this.collected);
        if (!this.unfinished.isEmpty()) {
            parts.add(MenuStrings.text(context, "hx_aliexpress_reward_message_unfinished", "Not finished: %1$s",
                    TextUtils.join(", ", this.unfinished)));
        }
        this.collected.clear();
        this.unfinished.clear();
        if (!parts.isEmpty() && PatchSettings.isEnabled(AppliedPatches.SHOW_REWARD_MESSAGES)) {
            String message = TextUtils.join(SEPARATOR, parts);
            new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context, message, duration).show());
        }
    }

    private static String label(String key) {
        Context context = PatchSettings.applicationContext();
        return switch (key) {
            case AppliedPatches.COLLECT_DAILY_COINS ->
                MenuStrings.text(context, "hx_aliexpress_reward_message_coins", "Coins");
            case AppliedPatches.BROWSE_TASKS ->
                MenuStrings.text(context, "hx_aliexpress_reward_message_browse_tasks", "Browse tasks");
            case AppliedPatches.USE_DAILY_SPIN ->
                MenuStrings.text(context, "hx_aliexpress_reward_message_spin", "Spin");
            default -> MenuStrings.text(context, "hx_aliexpress_reward_message_gogo_match", "GoGo Match");
        };
    }

}
