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
package app.hxreborn.extension.showly.notifications;

import android.content.Context;
import android.content.SharedPreferences;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class NewsSubscriptionTest {

    private static final String GENERAL = "general";

    private static final String SHOWS = "shows";

    private static final String TOKEN_KEY = "sender" + NewsSubscription.TOKEN_KEY_MARKER + "sender|*";

    private Context context;

    @Before
    public void attachContext() {
        this.context = RuntimeEnvironment.getApplication();
        NewsSubscription.setContext(this.context);
    }

    @After
    public void clearPreferences() {
        tokenStore().edit().clear().commit();
        this.context.getSharedPreferences(NewsSubscription.PREFERENCES, Context.MODE_PRIVATE).edit().clear().commit();
    }

    @Test
    public void installWithoutTokenSendsNothing() {
        tokenStore().edit().putString("topic_operation_queue", "S!general").commit();

        Assert.assertEquals(NewsSubscription.NO_OPERATION, NewsSubscription.operationFor(GENERAL));
    }

    @Test
    public void registeredInstallUnsubscribesEachTopicOnce() {
        saveToken("first");
        Assert.assertEquals(NewsSubscription.UNSUBSCRIBE, NewsSubscription.operationFor(GENERAL));

        NewsSubscription.saveUnsubscribed(GENERAL);

        Assert.assertEquals(NewsSubscription.NO_OPERATION, NewsSubscription.operationFor(GENERAL));
        Assert.assertEquals(NewsSubscription.UNSUBSCRIBE, NewsSubscription.operationFor(SHOWS));
    }

    @Test
    public void failedUnsubscribeIsRepeated() {
        saveToken("first");
        NewsSubscription.operationFor(GENERAL);

        Assert.assertEquals(NewsSubscription.UNSUBSCRIBE, NewsSubscription.operationFor(GENERAL));
    }

    @Test
    public void newTokenIsUnsubscribedAgain() {
        saveToken("first");
        NewsSubscription.saveUnsubscribed(GENERAL);

        saveToken("second");

        Assert.assertEquals(NewsSubscription.UNSUBSCRIBE, NewsSubscription.operationFor(GENERAL));
    }

    private void saveToken(String token) {
        tokenStore().edit().putString(TOKEN_KEY, token).commit();
    }

    private SharedPreferences tokenStore() {
        return this.context.getSharedPreferences(NewsSubscription.TOKEN_STORE, Context.MODE_PRIVATE);
    }

}
