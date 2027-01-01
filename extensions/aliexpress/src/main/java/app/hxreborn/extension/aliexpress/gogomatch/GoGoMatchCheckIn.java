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
package app.hxreborn.extension.aliexpress.gogomatch;

import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import android.util.Log;
import org.json.JSONObject;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.rewards.RequestFailure;
import app.hxreborn.extension.aliexpress.rewards.RewardRequests;
import app.hxreborn.extension.aliexpress.rewards.RewardToast;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;

@SuppressWarnings("unused")
public final class GoGoMatchCheckIn {

    static final String UNKNOWN_REGION = "Failed: language or country unknown";

    static final String ALREADY_CHECKED_IN = "Already checked in today";

    private static final String LIST_API = "mtop.aliexpress.interactive.gogomatch.sign.list";

    private static final String CHECK_IN_API = "mtop.aliexpress.interactive.gogomatch.sign.execute";

    private static final String API_VERSION = "1.0";

    private static final String GAME_CODE = "happy_erase";

    private static final String SESSION_USER_ID = "0";

    private static final int LANGUAGE_AND_COUNTRY_PARTS = 2;

    private static final AtomicBoolean checkInStarted = new AtomicBoolean();

    private GoGoMatchCheckIn() {
    }

    public static void checkIn() {
        if (!PatchSettings.claimGoGoMatchCheckIn()
                || PatchSettings.confirmedToday(AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN)
                || !checkInStarted.compareAndSet(false, true)) {
            return;
        }
        try {
            String result = checkInUnlessDone(RewardRequests.languageAndCountry());
            Log.i(PatchSettings.LOG_TAG, "GoGo Match check-in: " + result);
            boolean stopped = RequestFailure.isStop(result);
            boolean confirmed = ALREADY_CHECKED_IN.equals(result) || GoGoMatchResponses.CHECKED_IN.equals(result);
            PatchSettings.saveLastResult(AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN, result, confirmed);
            if (confirmed) {
                RewardToast.forgetProblem(AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN);
            }
            if (GoGoMatchResponses.CHECKED_IN.equals(result)) {
                RewardToast.ofRewardCheck().addCollected(AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN, result);
            } else if (!confirmed && !RequestFailure.SIGN_IN_NEEDED.summary.equals(result) && !stopped) {
                RewardToast.ofRewardCheck().addProblem(AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN, result);
            }
        } finally {
            checkInStarted.set(false);
        }
    }

    private static String checkInUnlessDone(String languageAndCountry) {
        HashMap<String, String> parameters = parameters(languageAndCountry);
        if (parameters == null) {
            return UNKNOWN_REGION;
        }
        Object listResponse = RewardRequests.request(AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN, LIST_API, API_VERSION,
                parameters, null);
        if (listResponse instanceof RequestFailure) {
            return ((RequestFailure) listResponse).summary;
        }
        JSONObject state = GoGoMatchResponses.checkInState(GoGoMatchResponses.parse(listResponse));
        if (state == null) {
            return GoGoMatchResponses.NOT_CONFIRMED;
        }
        if (GoGoMatchResponses.checkedInToday(state)) {
            return ALREADY_CHECKED_IN;
        }
        parameters.put("idemId", UUID.randomUUID().toString());
        Object checkInResponse = RewardRequests.requestOnce(AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN, CHECK_IN_API,
                API_VERSION, parameters, null);
        if (checkInResponse instanceof RequestFailure) {
            return ((RequestFailure) checkInResponse).summary;
        }
        return GoGoMatchResponses.checkInSummary(GoGoMatchResponses.parse(checkInResponse));
    }

    static HashMap<String, String> parameters(String languageAndCountry) {
        if (languageAndCountry == null) {
            return null;
        }
        String[] parts = languageAndCountry.split("_");
        if (parts.length != LANGUAGE_AND_COUNTRY_PARTS) {
            return null;
        }
        HashMap<String, String> parameters = new HashMap<>();
        parameters.put("userId", SESSION_USER_ID);
        parameters.put("gameCode", GAME_CODE);
        parameters.put("language", parts[0]);
        parameters.put("country", parts[1]);
        parameters.put("currency", "");
        return parameters;
    }

}
