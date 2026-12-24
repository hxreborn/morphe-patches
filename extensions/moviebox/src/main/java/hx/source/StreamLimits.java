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
package hx.source;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.net.Uri;
import android.util.Log;
import hx.dash.CdnCookies;
import hx.dash.DashFile;
import hx.util.Logs;
import hx.util.PlayBudget;
import hx.util.Tasks;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class StreamLimits {

    private static final long LOOKUP_TIMEOUT_MS = 3000L;

    private static final Pattern LOW_TIER = Pattern.compile("/low/(\\d+)p/");

    private final DirectFiles directFiles;

    private final EpisodeLengths lengths;

    private final ExecutorService executor = Executors.newCachedThreadPool();

    StreamLimits(DirectFiles directFiles, EpisodeLengths lengths) {
        this.directFiles = directFiles;
        this.lengths = lengths;
    }

    PlayAnswer find(PlayAnswer answer, CdnCookies cookies) {
        if (!answer.namesEpisode()) {
            return answer;
        }
        JSONArray streams = streamsOf(answer.playInfo);
        if (streams.length() == 0) {
            return limited(answer, 0, PlayAnswer.ANY_HEIGHT, true);
        }
        long timeoutMs = PlayBudget.remainingMs(LOOKUP_TIMEOUT_MS, PlayBudget.FILES_RESERVE_MS);
        long deadlineMs = System.currentTimeMillis() + timeoutMs;
        JSONArray previews = Endpoints.previewsIn(streams);
        if (previews.length() > 0) {
            awaitLength(answer, deadlineMs, timeoutMs);
            int seconds = Endpoints.longestSeconds(previews);
            if (this.lengths.isEpisodeLength(answer.key(), seconds)) {
                Log.i(Logs.TAG,
                        "play-info " + answer.key() + ": preview listed with the episode length, " + seconds + " s");
                seconds = EpisodeLengths.shortestFullLength(seconds);
            }
            return limited(answer, seconds, PlayAnswer.ANY_HEIGHT, true);
        }
        JSONObject onlyStream = (streams.length() == 1) ? streams.optJSONObject(0) : null;
        int height = lowTierOf(streams);
        int seconds = Endpoints.longestSeconds(streams);
        Future<Integer> tallest = (onlyStream != null && height == PlayAnswer.ANY_HEIGHT
                && !this.lengths.isShortened(answer.key(), seconds)) ? startManifestRead(onlyStream, cookies) : null;
        awaitLength(answer, deadlineMs, timeoutMs);
        if (tallest != null) {
            int manifestHeight = await(answer.key() + ": manifest heights", tallest, deadlineMs, timeoutMs);
            if (manifestHeight > 0 && manifestHeight < Endpoints.tallestHeight(streams)) {
                height = manifestHeight;
            }
        }
        boolean shortened = this.lengths.isShortened(answer.key(), seconds);
        return shortened ? limited(answer, seconds, PlayAnswer.ANY_HEIGHT, true) : limited(answer, 0, height, false);
    }

    private void awaitLength(PlayAnswer answer, long deadlineMs, long timeoutMs) {
        if (this.lengths.longestOf(answer.key()) == 0) {
            await(answer.key() + ": episode length", this.executor.submit(() -> {
                this.directFiles.recordLengths(answer.subjectId, answer.season, answer.episode);
                return 0;
            }), deadlineMs, timeoutMs);
        }
    }

    private static PlayAnswer limited(PlayAnswer answer, int seconds, int height, boolean shortened) {
        return new PlayAnswer(answer.playInfo, answer.subjectId, answer.season, answer.episode, seconds, height,
                shortened);
    }

    private static JSONArray streamsOf(String playInfo) {
        try {
            return Endpoints.streamsOf(new JSONObject(playInfo).optJSONObject("data"));
        } catch (JSONException ex) {
            return new JSONArray();
        }
    }

    private static int lowTierOf(JSONArray streams) {
        int tallest = PlayAnswer.ANY_HEIGHT;
        for (int i = 0; i < streams.length(); i++) {
            JSONObject stream = streams.optJSONObject(i);
            String url = (stream != null) ? stream.optString("url") : "";
            Matcher tier = LOW_TIER.matcher(String.valueOf(Uri.parse(url).getPath()));
            if (!tier.lookingAt()) {
                return PlayAnswer.ANY_HEIGHT;
            }
            tallest = Math.max(tallest, Integer.parseInt(tier.group(1)));
        }
        return tallest;
    }

    private Future<Integer> startManifestRead(JSONObject stream, CdnCookies cookies) {
        SignedResource signed = SignedResource.fromStream(stream);
        if (signed == null || Endpoints.heightsIn(stream.optString("resolutions")).size() < 2) {
            return null;
        }
        return this.executor.submit(() -> DashFile.readTallestHeight(signed.manifestUrl, cookies));
    }

    private static int await(String subject, Future<Integer> lookup, long deadlineMs, long timeoutMs) {
        try {
            return Tasks.awaitUntil(lookup, deadlineMs);
        } catch (TimeoutException ex) {
            Log.w(Logs.TAG, "play-info " + subject + " not read in " + timeoutMs + " ms");
        } catch (ExecutionException ex) {
            Logs.warn("play-info " + subject + " not read", ex.getCause());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        return 0;
    }

}
