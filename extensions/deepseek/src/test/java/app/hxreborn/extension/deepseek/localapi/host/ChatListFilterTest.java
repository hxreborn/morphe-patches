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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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
public final class ChatListFilterTest {

    private static final String ACCOUNT = "account-1";

    private static final long HIDDEN_AFTER_DELETE_MS = 60_000L;

    private final SharedPreferences preferences = RuntimeEnvironment.getApplication()
        .getSharedPreferences("sessions", Context.MODE_PRIVATE);

    private long nowMs = 1_000L;

    private int idReads;

    private final HiddenSessions hiddenSessions = new HiddenSessions(() -> this.nowMs);

    private final OwnedSessions ownedSessions = new OwnedSessions(this.preferences, this.hiddenSessions);

    private final ChatListFilter filter = new ChatListFilter(this.hiddenSessions, this::idOf);

    @After
    public void clearSessions() {
        this.preferences.edit().clear().commit();
    }

    @Test
    public void returnsSameListUnreadWithoutStoredChat() {
        List<Object> sessions = sessions("a", "b");

        Assert.assertSame(sessions, this.filter.withoutHidden(sessions));
        Assert.assertEquals(0, this.idReads);
    }

    @Test
    public void removesOnlyOwnedChatsAndKeepsOrder() {
        this.ownedSessions.add(ACCOUNT, "b");
        this.ownedSessions.add(ACCOUNT, "d");
        List<Object> sessions = Collections.unmodifiableList(sessions("c", "b", "a", "d", "e"));

        List<?> shown = this.filter.withoutHidden(sessions);

        Assert.assertEquals(sessions("c", "a", "e"), shown);
        Assert.assertEquals(ArrayList.class, shown.getClass());
        Assert.assertEquals(5, sessions.size());
    }

    @Test
    public void returnsSameListWhenItHoldsNoOwnedChat() {
        this.ownedSessions.add(ACCOUNT, "x");
        List<Object> sessions = sessions("a", "b");

        Assert.assertSame(sessions, this.filter.withoutHidden(sessions));
    }

    @Test
    public void removesChatStoredByEarlierProcess() {
        this.preferences.edit().putString(PatchSettings.LOCAL_API_OWNED_SESSIONS, "account-2/a\n").commit();
        HiddenSessions restarted = new HiddenSessions(() -> this.nowMs);
        new OwnedSessions(this.preferences, restarted);

        Assert.assertEquals(sessions("b"), new ChatListFilter(restarted, this::idOf).withoutHidden(sessions("a", "b")));
    }

    @Test
    public void keepsRemovingReleasedChatThatIsStillStored() {
        this.ownedSessions.add(ACCOUNT, "a");
        this.ownedSessions.release("a");
        this.nowMs += 10 * HIDDEN_AFTER_DELETE_MS;

        Assert.assertEquals(sessions("b"), this.filter.withoutHidden(sessions("a", "b")));
    }

    @Test
    public void removesForgottenChatForOneMoreMinute() {
        List<Object> sessions = sessions("a", "b");
        this.ownedSessions.add(ACCOUNT, "a");
        this.nowMs += HIDDEN_AFTER_DELETE_MS;
        this.ownedSessions.forget("a");

        Assert.assertEquals("", this.preferences.getString(PatchSettings.LOCAL_API_OWNED_SESSIONS, ""));
        Assert.assertFalse(this.ownedSessions.hasLeftovers());
        this.nowMs += HIDDEN_AFTER_DELETE_MS - 1;
        Assert.assertEquals(sessions("b"), this.filter.withoutHidden(sessions));
        this.nowMs++;
        Assert.assertSame(sessions, this.filter.withoutHidden(sessions));
    }

    @Test
    public void laterDeleteDropsExpiredIds() {
        this.ownedSessions.add(ACCOUNT, "a");
        this.ownedSessions.forget("a");
        this.nowMs += HIDDEN_AFTER_DELETE_MS;
        this.ownedSessions.add(ACCOUNT, "b");
        this.ownedSessions.forget("b");

        Assert.assertEquals(Collections.singleton("b"), this.hiddenSessions.ids());
    }

    @Test
    public void returnsNullListAsIs() {
        Assert.assertNull(this.filter.withoutHidden(null));
        this.ownedSessions.add(ACCOUNT, "a");

        Assert.assertNull(this.filter.withoutHidden(null));
    }

    @Test
    public void returnsListWithForeignOrNullElementUnchanged() {
        this.ownedSessions.add(ACCOUNT, "a");
        List<Object> foreign = Arrays.asList("a", 7);
        List<Object> withNull = Arrays.asList("a", null);

        Assert.assertSame(foreign, this.filter.withoutHidden(foreign));
        Assert.assertSame(withNull, this.filter.withoutHidden(withNull));
    }

    @Test
    public void returnsListUnchangedWhenIdReadFails() {
        this.ownedSessions.add(ACCOUNT, "a");
        List<Object> sessions = sessions("a", "b");
        ChatListFilter unconnected = new ChatListFilter(this.hiddenSessions, HostCalls::listedSessionId);
        ChatListFilter incompatible = new ChatListFilter(this.hiddenSessions, (session) -> {
            throw new NoSuchFieldError();
        });

        Assert.assertSame(sessions, unconnected.withoutHidden(sessions));
        Assert.assertSame(sessions, incompatible.withoutHidden(sessions));
    }

    @Test
    public void entryPointReturnsListOfAppUnchangedWithoutStoredChat() {
        List<Object> sessions = sessions("a");

        Assert.assertSame(sessions, ChatListFilter.withoutLocalApiChats(sessions));
        Assert.assertNull(ChatListFilter.withoutLocalApiChats(null));
    }

    private String idOf(Object session) {
        this.idReads++;
        return (session instanceof String) ? (String) session : null;
    }

    private static List<Object> sessions(String... sessionIds) {
        return new ArrayList<>(Arrays.asList(sessionIds));
    }

}
