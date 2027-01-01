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
package app.hxreborn.extension.aliexpress.spin;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import android.util.Log;
import org.json.JSONObject;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.rewards.RequestFailure;
import app.hxreborn.extension.aliexpress.rewards.RewardRequests;
import app.hxreborn.extension.aliexpress.rewards.RewardToast;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;

@SuppressWarnings("unused")
public final class DailySpin {

    static final String UNKNOWN_REGION = "Failed: language or currency unknown";

    static final String NO_SPIN_LEFT = "No spin left today";

    private static final String HOME_API = "mtop.aliexpress.interactive.gamecenter.queryhome";

    private static final String HOME_API_VERSION = "1.1";

    private static final String HOME_ASAC = "2E24830Z8X97216OCPJ4DL";

    private static final String SPIN_API = "mtop.aliexpress.interactive.gamecenter.lottery";

    private static final String SPIN_API_VERSION = "1.0";

    private static final String SPIN_ASAC = "2E248307SAK521T42BMOEB";

    private static final String PLAY_CODE = "GAME_CENTER_NEW_1.0";

    private static final int LANGUAGE_AND_COUNTRY_PARTS = 2;

    private static final AtomicBoolean spinStarted = new AtomicBoolean();

    private DailySpin() {
    }

    public static void spin() {
        if (!PatchSettings.useDailySpin() || PatchSettings.confirmedToday(AppliedPatches.USE_DAILY_SPIN)
                || !spinStarted.compareAndSet(false, true)) {
            return;
        }
        try {
            String result = spinWhenAvailable(RewardRequests.languageAndCountry(), RewardRequests.currency());
            Log.i(PatchSettings.LOG_TAG, "Daily spin: " + result);
            boolean stopped = RequestFailure.isStop(result);
            boolean confirmed = NO_SPIN_LEFT.equals(result) || SpinResponses.isPrize(result);
            PatchSettings.saveLastResult(AppliedPatches.USE_DAILY_SPIN, result, confirmed);
            if (confirmed) {
                RewardToast.forgetProblem(AppliedPatches.USE_DAILY_SPIN);
            }
            if (SpinResponses.isPrize(result)) {
                RewardToast.ofRewardCheck().addCollected(AppliedPatches.USE_DAILY_SPIN, result);
            } else if (!confirmed && !RequestFailure.SIGN_IN_NEEDED.summary.equals(result) && !stopped) {
                RewardToast.ofRewardCheck().addProblem(AppliedPatches.USE_DAILY_SPIN, result);
            }
        } finally {
            spinStarted.set(false);
        }
    }

    private static String spinWhenAvailable(String languageAndCountry, String currency) {
        HashMap<String, String> homeParameters = parameters(languageAndCountry, currency, HOME_ASAC);
        if (homeParameters == null) {
            return UNKNOWN_REGION;
        }
        Object homeResponse = RewardRequests.request(AppliedPatches.USE_DAILY_SPIN, HOME_API, HOME_API_VERSION,
                homeParameters, HOME_ASAC);
        if (homeResponse instanceof RequestFailure) {
            return ((RequestFailure) homeResponse).summary;
        }
        JSONObject home = SpinResponses.result(homeResponse);
        if (home == null) {
            return SpinResponses.NOT_CONFIRMED;
        }
        if (!SpinResponses.spinAvailable(home)) {
            return NO_SPIN_LEFT;
        }
        Object prizeResponse = RewardRequests.requestOnce(AppliedPatches.USE_DAILY_SPIN, SPIN_API, SPIN_API_VERSION,
                parameters(languageAndCountry, currency, SPIN_ASAC), SPIN_ASAC);
        if (prizeResponse instanceof RequestFailure) {
            return ((RequestFailure) prizeResponse).summary;
        }
        JSONObject prize = SpinResponses.result(prizeResponse);
        if (prize == null) {
            return SpinResponses.NOT_CONFIRMED;
        }
        return SpinResponses.prizeSummary(home, prize);
    }

    static HashMap<String, String> parameters(String languageAndCountry, String currency, String asac) {
        if (languageAndCountry == null || currency == null) {
            return null;
        }
        String[] parts = languageAndCountry.split("_");
        if (parts.length != LANGUAGE_AND_COUNTRY_PARTS) {
            return null;
        }
        HashMap<String, String> parameters = new HashMap<>();
        parameters.put("playCode", PLAY_CODE);
        parameters.put("lang", parts[0]);
        parameters.put("country", parts[1]);
        parameters.put("currency", currency);
        parameters.put("asac", asac);
        return parameters;
    }

}
