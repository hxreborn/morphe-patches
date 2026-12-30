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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.net.Uri;
import android.util.Log;
import hx.util.Logs;
import hx.util.PlayBudget;
import hx.util.Tasks;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class StreamLimits {

    private static final long LOOKUP_TIMEOUT_MS = 3000L;

    private static final int FULL_HD_HEIGHT = 1080;

    private static final Pattern LOW_TIER = Pattern.compile("/low/(\\d+)p/");

    private final DirectFiles directFiles;

    private final EpisodeLengths lengths;

    private final ExecutorService executor = Executors.newCachedThreadPool();

    StreamLimits(DirectFiles directFiles, EpisodeLengths lengths) {
        this.directFiles = directFiles;
        this.lengths = lengths;
    }

    PlayAnswer find(PlayAnswer answer, ManifestHeights manifestHeights) {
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
        int height = lowTierOf(streams);
        int seconds = Endpoints.longestSeconds(streams);
        Future<Integer> tallest = (height == PlayAnswer.ANY_HEIGHT && !this.lengths.isShortened(answer.key(), seconds))
                ? startManifestReads(streams, manifestHeights) : null;
        awaitLength(answer, deadlineMs, timeoutMs);
        if (tallest != null) {
            int manifestHeight = await(answer.key() + ": manifest heights", tallest, deadlineMs, timeoutMs);
            height = limitOf(Endpoints.tallestHeight(streams), manifestHeight);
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
            int height = lowTierOf(streams.optJSONObject(i));
            if (height == PlayAnswer.ANY_HEIGHT) {
                return PlayAnswer.ANY_HEIGHT;
            }
            tallest = Math.max(tallest, height);
        }
        return tallest;
    }

    private static int lowTierOf(JSONObject stream) {
        String url = (stream != null) ? stream.optString("url") : "";
        Matcher tier = LOW_TIER.matcher(String.valueOf(Uri.parse(url).getPath()));
        return tier.lookingAt() ? Integer.parseInt(tier.group(1)) : PlayAnswer.ANY_HEIGHT;
    }

    private static int limitOf(int listedHeight, int manifestHeight) {
        boolean manifestLimits = manifestHeight > 0 && (listedHeight == 0 || manifestHeight < listedHeight);
        int playableHeight = manifestLimits ? manifestHeight : listedHeight;
        return (playableHeight < listedHeight || playableHeight < FULL_HD_HEIGHT) ? playableHeight
                : PlayAnswer.ANY_HEIGHT;
    }

    private Future<Integer> startManifestReads(JSONArray streams, ManifestHeights manifestHeights) {
        Map<String, SignedResource> manifests = new LinkedHashMap<>();
        int tallestLowTier = PlayAnswer.ANY_HEIGHT;
        for (int i = 0; i < streams.length(); i++) {
            JSONObject stream = streams.optJSONObject(i);
            if (stream == null) {
                return null;
            }
            int lowTier = lowTierOf(stream);
            if (lowTier != PlayAnswer.ANY_HEIGHT) {
                tallestLowTier = Math.max(tallestLowTier, lowTier);
                continue;
            }
            SignedResource signed = SignedResource.fromStream(stream);
            if (signed == null) {
                return null;
            }
            manifests.put(signed.manifestUrl, signed);
        }
        int lowTier = tallestLowTier;
        return this.executor.submit(() -> {
            int tallest = lowTier;
            for (SignedResource manifest : manifests.values()) {
                tallest = Math.max(tallest, manifestHeights.readTallest(manifest));
            }
            return tallest;
        });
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
