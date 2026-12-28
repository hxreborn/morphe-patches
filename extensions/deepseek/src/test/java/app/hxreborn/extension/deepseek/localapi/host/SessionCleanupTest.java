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
package app.hxreborn.extension.deepseek.localapi.host;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import android.content.Context;
import android.content.SharedPreferences;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class SessionCleanupTest {

    private static final long LIMIT_MS = 200L;

    private final SharedPreferences preferences = RuntimeEnvironment.getApplication()
        .getSharedPreferences("sessions", Context.MODE_PRIVATE);

    private final RecordingLog log = new RecordingLog();

    private final FakeHost host = new FakeHost();

    private final SessionCleanup cleanup = cleanupAfterRestart();

    @After
    public void clearSessions() {
        this.preferences.edit().clear().commit();
    }

    @Test
    public void deletesStoredChatsOfSignedInAccountOneByOne() {
        store("account-1/a", "account-2/b", "account-1/c");

        this.cleanup.deleteLeftovers(this.host);

        assertDeleted("a", "c");
        assertStored("account-2/b");
    }

    @Test
    public void deletesNothingWithoutStoredChats() {
        this.cleanup.deleteLeftovers(this.host);

        Assert.assertTrue(this.host.calls.isEmpty());
    }

    @Test
    public void keepsChatInUse() {
        this.cleanup.startUse("account-1", "a");

        this.cleanup.deleteLeftovers(this.host);

        Assert.assertTrue(this.host.calls.isEmpty());
        assertStored("account-1/a");
    }

    @Test
    public void deletesChatOfEarlierProcess() {
        this.cleanup.startUse("account-1", "a");

        cleanupAfterRestart().deleteLeftovers(this.host);

        assertDeleted("a");
        assertStored();
    }

    @Test
    public void forgetsChatTheServerNoLongerHas() {
        store("account-1/a");
        this.host.answer(DeepSeekApi.DELETE_PATH,
                () -> FakeResponse.json("{\"code\":0,\"msg\":\"\",\"data\":{\"biz_code\":1,\"biz_msg\":\"\"}}"));

        this.cleanup.deleteLeftovers(this.host);

        assertStored();
    }

    @Test
    public void refusedDeleteKeepsChatAndGoesOn() {
        store("account-1/a", "account-1/b");
        this.host.answer(DeepSeekApi.DELETE_PATH,
                () -> FakeResponse.json("{\"code\":50000,\"msg\":\"private\",\"data\":null}"),
                () -> FakeResponse.json(FakeHost.DONE));

        this.cleanup.deleteLeftovers(this.host);

        assertStored("account-1/a");
        Assert.assertEquals(List.of("DeepSeek refused to delete a Local API chat"), this.log.warnings);
    }

    @Test
    public void hangingDeleteEndsCleanup() {
        store("account-1/a", "account-1/b");
        this.host.answer(DeepSeekApi.DELETE_PATH, () -> {
            new CountDownLatch(1).await();
            return null;
        });

        this.cleanup.deleteLeftovers(this.host);

        assertDeleted("a");
        assertStored("account-1/a", "account-1/b");
        Assert.assertFalse(Thread.currentThread().isInterrupted());
    }

    @Test
    public void waitsForSignInNetworkAndHost() {
        store("account-1/a");

        this.host.mayUseNetwork = false;
        this.cleanup.deleteLeftovers(this.host);
        this.host.mayUseNetwork = true;
        this.host.signedIn = false;
        this.cleanup.deleteLeftovers(this.host);
        this.host.signedIn = true;
        this.host.connected = false;
        this.cleanup.deleteLeftovers(this.host);

        Assert.assertTrue(this.host.calls.isEmpty());
        assertStored("account-1/a");
    }

    @Test
    public void brokenHostCallKeepsChat() {
        store("account-1/a");
        this.host.answer(DeepSeekApi.DELETE_PATH, () -> {
            throw new NoSuchMethodError("private");
        });

        this.cleanup.deleteLeftovers(this.host);

        assertStored("account-1/a");
        Assert.assertEquals(List.of("Local API could not delete an earlier chat and will try again later"),
                this.log.warnings);
    }

    @Test
    public void stopsBetweenChatsOnceTheNetworkIsBlocked() {
        store("account-1/a", "account-1/b");
        this.host.answer(DeepSeekApi.DELETE_PATH, () -> {
            this.host.mayUseNetwork = false;
            return FakeResponse.json(FakeHost.DONE);
        });

        this.cleanup.deleteLeftovers(this.host);

        assertDeleted("a");
        assertStored("account-1/b");
    }

    private SessionCleanup cleanupAfterRestart() {
        return new SessionCleanup(new OwnedSessions(this.preferences, new HiddenSessions(() -> 0L)),
                new RequestTimer(LIMIT_MS, LIMIT_MS, LIMIT_MS, LIMIT_MS), this.log);
    }

    private void store(String... entries) {
        this.preferences.edit()
            .putString(PatchSettings.LOCAL_API_OWNED_SESSIONS, String.join("\n", entries) + "\n")
            .commit();
    }

    private void assertStored(String... entries) {
        String stored = this.preferences.getString(PatchSettings.LOCAL_API_OWNED_SESSIONS, "");
        Assert.assertEquals((entries.length > 0) ? String.join("\n", entries) + "\n" : "", stored);
    }

    private void assertDeleted(String... sessionIds) {
        List<String> expected = new ArrayList<>();
        for (String sessionId : sessionIds) {
            expected.add(DeepSeekApi.DELETE_PATH + " " + RequestBodies.deleteSession(sessionId));
        }
        Assert.assertEquals(expected, this.host.calls);
    }

}
