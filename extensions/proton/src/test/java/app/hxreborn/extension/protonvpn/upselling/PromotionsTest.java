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
package app.hxreborn.extension.protonvpn.upselling;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.FrameLayout;

import app.hxreborn.extension.proton.PatchedBuild;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
public final class PromotionsTest {

    static final class Notification {

        private final int type;

        Notification(int type) {
            this.type = type;
        }

        public int getType() {
            return this.type;
        }

    }

    enum UpgradeSource {

        ONBOARDING, STREAMING_ACTIVITY, COUNTRIES

    }

    private Context context;

    @Before
    public void useApplicationContext() {
        this.context = PatchedBuild.useApplicationContext();
    }

    private static List<Notification> notificationsOf(int... types) {
        final List<Notification> notifications = new ArrayList<>();
        for (int type : types) {
            notifications.add(new Notification(type));
        }
        return notifications;
    }

    @SuppressWarnings("resource")
    private static Activity upgradeDialogFrom(UpgradeSource source) {
        final Intent intent = new Intent().putExtra("Upgrade Type", source);
        return Robolectric.buildActivity(Activity.class, intent).get();
    }

    private static List<Integer> typesOf(List<?> notifications) {
        final List<Integer> types = new ArrayList<>();
        for (Object notification : notifications) {
            types.add(((Notification) notification).getType());
        }
        return types;
    }

    @Test
    public void notificationsAreUntouchedWhenUpsellsAreNotHidden() {
        // given
        final List<Notification> promos = notificationsOf(1, 2, 3, 4, 5);

        // when
        final List<?> result = Promotions.withoutPromoNotifications(promos);

        // then
        assertSame(promos, result);
    }

    @Test
    public void itemsAreUntouchedWhenUpsellsAreNotHidden() {
        // given
        final List<Object> items = Arrays.asList("country", "city");

        // when
        final List<?> result = Promotions.withoutUpgradeBanners(items);

        // then
        assertSame(items, result);
    }

    @Test
    public void unpatchedBuildIgnoresAStoredHideSetting() {
        PatchedBuild.setUpgradePromotionsHidden(true);
        final List<Notification> promos = notificationsOf(1, 2, 3);
        final List<Object> items = Arrays.asList("country", "city");
        final View view = new View(this.context);

        assertSame(promos, Promotions.withoutPromoNotifications(promos));
        assertSame(items, Promotions.withoutUpgradeBanners(items));
        assertTrue(Promotions.showsUpsell(true));
        Promotions.hideUpgradeView(view);
        assertEquals(View.VISIBLE, view.getVisibility());
    }

    @Test
    public void upsellIsShownToFreeUsersOnlyWhenNothingIsHidden() {
        assertTrue(Promotions.showsUpsell(true));
        assertFalse(Promotions.showsUpsell(false));
    }

    @Test
    public void upgradeViewIsLeftAloneWhenUpsellsAreNotHidden() {
        final View view = new View(this.context);
        view.setVisibility(View.INVISIBLE);

        Promotions.hideUpgradeView(view);
        Promotions.hideUpgradeView(null);

        assertEquals(View.INVISIBLE, view.getVisibility());
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void everyPromoNotificationTypeIsRemoved() {
        // given
        final List<Notification> promos = notificationsOf(1, 2, 3, 5, 6, 7, 1_000_000);

        // when
        final List<?> kept = Promotions.withoutPromoNotifications(promos);

        // then
        assertTrue(kept.isEmpty());
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void otherNotificationTypesAreKeptInOrder() {
        // given
        final List<Notification> notifications = notificationsOf(8, 1, 4, 0, 2, 999_999, 1_000_001, -1, 7, 4);

        // when
        final List<?> kept = Promotions.withoutPromoNotifications(notifications);

        // then
        assertEquals(Arrays.asList(8, 4, 0, 999_999, 1_000_001, -1, 4), typesOf(kept));
        assertEquals(10, notifications.size());
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void filteredNotificationsAreANewList() {
        final List<Notification> notifications = notificationsOf(4);
        assertNotSame(notifications, Promotions.withoutPromoNotifications(notifications));
        assertTrue(Promotions.withoutPromoNotifications(Collections.<Notification>emptyList()).isEmpty());
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void notificationsAreUntouchedOnceUpsellsAreShownAgain() {
        // given
        PatchedBuild.setUpgradePromotionsHidden(false);
        final List<Notification> promos = notificationsOf(1, 2, 3, 4, 5);

        // when
        final List<?> result = Promotions.withoutPromoNotifications(promos);

        // then
        assertSame(promos, result);
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void itemsThatAreNotUpgradeBannersAreKeptInOrder() {
        // given
        final List<Object> items = Arrays.asList("country", 3, new Object(), "city");

        // when
        final List<?> kept = Promotions.withoutUpgradeBanners(items);

        // then
        assertEquals(items, kept);
        assertNotSame(items, kept);
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void itemsAreUntouchedOnceUpsellsAreShownAgain() {
        // given
        PatchedBuild.setUpgradePromotionsHidden(false);
        final List<Object> items = Arrays.asList("country", "city");

        // when
        final List<?> result = Promotions.withoutUpgradeBanners(items);

        // then
        assertSame(items, result);
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void hiddenUpsellIsShownToNobody() {
        assertFalse(Promotions.showsUpsell(true));
        assertFalse(Promotions.showsUpsell(false));
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void upsellIsShownToFreeUsersOnlyOnceUpsellsAreShownAgain() {
        PatchedBuild.setUpgradePromotionsHidden(false);

        assertTrue(Promotions.showsUpsell(true));
        assertFalse(Promotions.showsUpsell(false));
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void upgradeViewIsRemovedFromTheLayout() {
        final View visible = new View(this.context);
        final View invisible = new View(this.context);
        invisible.setVisibility(View.INVISIBLE);

        Promotions.hideUpgradeView(visible);
        Promotions.hideUpgradeView(invisible);

        assertEquals(View.GONE, visible.getVisibility());
        assertEquals(View.GONE, invisible.getVisibility());
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void upgradeViewIsLeftAloneOnceUpsellsAreShownAgain() {
        // given
        PatchedBuild.setUpgradePromotionsHidden(false);
        final View view = new View(this.context);

        // when
        Promotions.hideUpgradeView(view);

        // then
        assertEquals(View.VISIBLE, view.getVisibility());
    }

    @Test
    public void onboardingUpgradeDialogStaysWhenUpsellsAreNotHidden() {
        assertFalse(Promotions.hidesAutomaticUpgrade(upgradeDialogFrom(UpgradeSource.ONBOARDING)));
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void hidesTheOnboardingUpgradeDialog() {
        assertTrue(Promotions.hidesAutomaticUpgrade(upgradeDialogFrom(UpgradeSource.ONBOARDING)));
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void hidesTheStreamingRestrictionUpgradeDialog() {
        assertTrue(Promotions.hidesAutomaticUpgrade(upgradeDialogFrom(UpgradeSource.STREAMING_ACTIVITY)));
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void keepsAnUpgradeDialogFromAnotherSource() {
        assertFalse(Promotions.hidesAutomaticUpgrade(upgradeDialogFrom(UpgradeSource.COUNTRIES)));
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    @SuppressWarnings("resource")
    public void keepsAnActivityWithoutAnUpgradeSource() {
        assertFalse(Promotions.hidesAutomaticUpgrade(Robolectric.buildActivity(Activity.class).get()));
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void onboardingUpgradeDialogStaysOnceUpsellsAreShownAgain() {
        // given
        PatchedBuild.setUpgradePromotionsHidden(false);

        // when
        final boolean hidden = Promotions.hidesAutomaticUpgrade(upgradeDialogFrom(UpgradeSource.ONBOARDING));

        // then
        assertFalse(hidden);
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void tvPlanAdvertsAreHiddenOnFreeCountries() {
        // given
        final View logos = logosInContainer();
        final View description = new View(this.context);

        // when
        Promotions.hideTvPlanDescription(description, true, false);
        Promotions.hideTvStreamingLogos(logos, true, false);

        // then
        assertFalse(Promotions.showsTvStreamingButton(true, true, false));
        assertEquals(View.INVISIBLE, description.getVisibility());
        assertEquals(View.INVISIBLE, ((View) logos.getParent()).getVisibility());
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void lockedCountryAndPlusUserKeepTheTvPlanAdverts() {
        // given
        final View logos = logosInContainer();
        final View description = new View(this.context);

        // when
        Promotions.hideTvPlanDescription(description, false, false);
        Promotions.hideTvPlanDescription(description, true, true);
        Promotions.hideTvStreamingLogos(logos, false, false);
        Promotions.hideTvStreamingLogos(logos, true, true);

        // then
        assertTrue(Promotions.showsTvStreamingButton(true, false, false));
        assertTrue(Promotions.showsTvStreamingButton(true, true, true));
        assertFalse(Promotions.showsTvStreamingButton(false, true, true));
        assertEquals(View.VISIBLE, description.getVisibility());
        assertEquals(View.VISIBLE, ((View) logos.getParent()).getVisibility());
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void tvPlanAdvertsStayOnceUpsellsAreShownAgain() {
        // given
        PatchedBuild.setUpgradePromotionsHidden(false);
        final View logos = logosInContainer();
        final View description = new View(this.context);

        // when
        Promotions.hideTvPlanDescription(description, true, false);
        Promotions.hideTvStreamingLogos(logos, true, false);

        // then
        assertTrue(Promotions.showsTvStreamingButton(true, true, false));
        assertEquals(View.VISIBLE, description.getVisibility());
        assertEquals(View.VISIBLE, ((View) logos.getParent()).getVisibility());
    }

    private View logosInContainer() {
        View logos = new View(this.context);
        new FrameLayout(this.context).addView(logos);
        return logos;
    }

}
