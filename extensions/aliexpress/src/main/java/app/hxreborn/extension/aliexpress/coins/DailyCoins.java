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
package app.hxreborn.extension.aliexpress.coins;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import android.util.Log;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.rewards.RequestFailure;
import app.hxreborn.extension.aliexpress.rewards.RewardRequests;
import app.hxreborn.extension.aliexpress.rewards.RewardToast;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;

@SuppressWarnings("unused")
public final class DailyCoins {

    static final String COINS_EMOJI = "\uD83E\uDE99";

    private static final String CHECK_IN_API = "mtop.aliexpress.coin.channel.sign.execute";

    private static final String CHECK_IN_API_VERSION = "1.0";

    private static final String CHECK_IN_PLAY_CODE = "productSignInCoinChannel";

    private static final String CHECK_IN_ASAC = "2E2280406IM61M8MG1F2FB";

    private static final String SIGN_LIST_API = "mtop.aliexpress.coin.channel.sign.list";

    private static final String BROWSE_TASKS_THREAD = "hxBrowseTasks";

    private static final AtomicBoolean checkInStarted = new AtomicBoolean();

    private static final AtomicBoolean browseStarted = new AtomicBoolean();

    private DailyCoins() {
    }

    public static void checkIn() {
        if (!PatchSettings.collectDailyCoins() || !checkInStarted.compareAndSet(false, true)) {
            return;
        }
        try {
            if (!PatchSettings.confirmedToday(AppliedPatches.COLLECT_DAILY_COINS)) {
                CheckInOutcome outcome = collectCheckIn();
                if (outcome.stopped() || outcome == CheckInOutcome.NOT_SIGNED_IN) {
                    return;
                }
            }
            startBrowseTasks();
        } finally {
            checkInStarted.set(false);
        }
    }

    private static void startBrowseTasks() {
        if (!PatchSettings.confirmedToday(AppliedPatches.BROWSE_TASKS) && browseStarted.compareAndSet(false, true)) {
            new Thread(DailyCoins::completeBrowseTasks, BROWSE_TASKS_THREAD).start();
        }
    }

    private static void completeBrowseTasks() {
        try {
            BrowseTasks.startNewTotal();
            RequestFailure stop;
            do {
                stop = BrowseTasks.completeAll();
            }
            while (stop == RequestFailure.PAUSED && RewardRequests.awaitForeground()
                    && PatchSettings.collectDailyCoins());
        } finally {
            browseStarted.set(false);
        }
    }

    private static CheckInOutcome collectCheckIn() {
        Object response = RewardRequests.request(AppliedPatches.COLLECT_DAILY_COINS, CHECK_IN_API, CHECK_IN_API_VERSION,
                checkInParameters(System.currentTimeMillis()), CHECK_IN_ASAC);
        CheckInOutcome outcome = CheckInOutcome.of(response);
        Log.i(PatchSettings.LOG_TAG, "Daily coins check-in: " + outcome);
        boolean confirmed = outcome == CheckInOutcome.COLLECTED || outcome == CheckInOutcome.ALREADY_COLLECTED;
        String summary = outcome.summary;
        String collected = summary;
        long nextDayTime = 0;
        if (outcome == CheckInOutcome.COLLECTED) {
            Object signList = RewardRequests.request(AppliedPatches.COLLECT_DAILY_COINS, SIGN_LIST_API,
                    CHECK_IN_API_VERSION, signListParameters(RewardRequests.currency()), CHECK_IN_ASAC);
            nextDayTime = CheckInRewards.nextDayTime(signList);
            int coins = CheckInRewards.collectedCoins(signList);
            if (coins > 0) {
                summary = CheckInRewards.collectedSummary(coins, signList);
                collected = coins + " " + COINS_EMOJI;
            }
        }
        PatchSettings.saveLastResult(AppliedPatches.COLLECT_DAILY_COINS, summary, confirmed, nextDayTime);
        if (confirmed) {
            RewardToast.forgetProblem(AppliedPatches.COLLECT_DAILY_COINS);
        }
        if (outcome == CheckInOutcome.COLLECTED) {
            RewardToast.ofRewardCheck().addCollected(AppliedPatches.COLLECT_DAILY_COINS, collected);
        } else if (!confirmed && outcome != CheckInOutcome.NOT_SIGNED_IN && !outcome.stopped()) {
            RewardToast.ofRewardCheck().addProblem(AppliedPatches.COLLECT_DAILY_COINS, summary);
        }
        return outcome;
    }

    static HashMap<String, String> signListParameters(String currency) {
        HashMap<String, String> parameters = new HashMap<>();
        parameters.put("playCode", CHECK_IN_PLAY_CODE);
        parameters.put("asac", CHECK_IN_ASAC);
        parameters.put("from", "");
        if (currency != null) {
            parameters.put("currency", currency);
        }
        return parameters;
    }

    static HashMap<String, String> checkInParameters(long timeMillis) {
        HashMap<String, String> parameters = new HashMap<>();
        parameters.put("playCode", CHECK_IN_PLAY_CODE);
        parameters.put("signTimeMills", String.valueOf(timeMillis));
        parameters.put("asac", CHECK_IN_ASAC);
        return parameters;
    }

}
