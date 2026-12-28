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
package app.hxreborn.extension.aliexpress.notifications;

import java.util.Map;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class PromotionalNotificationsTest {

    private static final String WEB = "icbu_ae_web";

    private static final String PROMOTION_SOURCE = "{\"sourceId\":\"usertouch_promotion_notification\","
            + "\"bizType\":\"3033\",\"bizCode\":\"01\"}";

    private static final String OTHER_SOURCE = "{\"sourceId\":\"another_source\"}";

    private static void assertPromotional(PushMessage message) {
        Assert.assertTrue(PromotionalNotifications.isPromotional(message));
    }

    private static void assertShown(PushMessage message) {
        Assert.assertFalse(PromotionalNotifications.isPromotional(message));
    }

    @Test
    public void webMessageFromPromotionSourceIsPromotional() {
        assertPromotional(new FakePushMessage(WEB, PROMOTION_SOURCE));
    }

    @Test
    public void promotionAndTrendTypesArePromotional() {
        assertPromotional(new FakePushMessage("icbu_ae_promotion", null));
        assertPromotional(new FakePushMessage("icbu_ae_trends_alert", null));
    }

    @Test
    public void orderMessagesFromPromotionSourceAreShown() {
        assertShown(new FakePushMessage("icbu_ae_order", PROMOTION_SOURCE));
        assertShown(new FakePushMessage("icbu_ae_order_msg", PROMOTION_SOURCE));
        assertShown(new FakePushMessage(WEB, PROMOTION_SOURCE, Map.of("orderId", "1")));
    }

    @Test
    public void messageFromAnotherSourceIsShown() {
        assertShown(new FakePushMessage(WEB, OTHER_SOURCE));
    }

    @Test
    public void missingOrBrokenTrackingDataIsShown() {
        for (String trackingData : new String[] { null, "", "{", "[]", "{}", "{\"sourceId\":null}",
                "usertouch_promotion_notification" }) {
            assertShown(new FakePushMessage(WEB, trackingData));
        }
    }

    @Test
    public void unappliedPatchKeepsPromotions() {
        Assert.assertFalse(PromotionalNotifications.shouldRemove(new FakePushMessage(WEB, PROMOTION_SOURCE)));
    }

}
