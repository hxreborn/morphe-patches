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
package app.hxreborn.extension.keepa.settings;

import java.util.List;
import java.util.Map;
import java.util.Set;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowActivity;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

import app.hxreborn.extension.keepa.PatchSettings;
import app.hxreborn.extension.keepa.theme.StockWindowColor;
import app.hxreborn.extension.keepa.wishlist.WishlistBridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30,
        shadows = { PatchesSettingsActivityTest.AppliedPatchMetadata.class, StockWindowColor.class })
public final class PatchesSettingsActivityTest {

    private static final Map<String, String> PATCH_NAMES = Map.of("amoledTheme", "AMOLED dark theme", "offerCounts",
            "Show offer counts", "priceIncrease", "Unlock price increase tracking", "disableTracking",
            "Disable tracking", "multipleAccounts", "Multiple accounts", "wishlistSync", "Amazon wishlist sync");

    private static Set<String> applied = PATCH_NAMES.keySet();

    @After
    public void restoreDefaults() {
        applied = PATCH_NAMES.keySet();
        PatchSettings.resetToDefaults(RuntimeEnvironment.getApplication());
    }

    @Test
    public void showsEveryRowWhenEveryPatchIsApplied() {
        List<String> texts = ViewTexts.texts(activity());

        assertTrue(
                texts.containsAll(List.of("Tracking", "Accounts", "Amazon wishlist", "Appearance", "AMOLED dark theme",
                        "Products", "Show offer counts", "Unlock price increase tracking", "Reset to defaults")));
        assertFalse(texts.contains("Disable tracking"));
        assertTrue(texts.indexOf("Tracking") < texts.indexOf("Accounts"));
        assertTrue(texts.indexOf("Accounts") < texts.indexOf("Appearance"));
        assertTrue(texts.indexOf("Appearance") < texts.indexOf("Products"));
    }

    @Test
    public void hidesRowsAndSectionsOfPatchesThatAreNotApplied() {
        // given
        applied = Set.of("offerCounts");

        // when
        List<String> texts = ViewTexts.texts(activity());

        // then
        assertTrue(texts.containsAll(List.of("Products", "Show offer counts")));
        assertFalse(texts.contains("Tracking"));
        assertFalse(texts.contains("Accounts"));
        assertFalse(texts.contains("Amazon wishlist"));
        assertFalse(texts.contains("Appearance"));
        assertFalse(texts.contains("Unlock price increase tracking"));
    }

    @Test
    public void listsPatchesWithoutASwitchAsApplied() {
        assertEquals(Set.copyOf(PATCH_NAMES.values()), activity().appliedPatchNames());
    }

    @Test
    public void wishlistRowOpensTheWishlistScreen() {
        // given
        applied = Set.of("wishlistSync");
        PatchesSettingsActivity activity = activity();

        // when
        row(activity.findViewById(android.R.id.content), "Amazon wishlist").performClick();

        // then
        Intent started = Shadows.shadowOf(activity).getNextStartedActivityForResult().intent;
        assertEquals("app.hxreborn.extension.keepa.wishlist.WishlistActivity", started.getComponent().getClassName());
    }

    @Test
    public void closesAfterAccountsQueuedAnOperation() {
        // given
        PatchesSettingsActivity activity = activity();
        ShadowActivity shadow = Shadows.shadowOf(activity);
        Intent accounts = openAccounts(activity, shadow);

        // when
        shadow.receiveResult(accounts, Activity.RESULT_OK, null);

        // then
        assertTrue(activity.isFinishing());
    }

    @Test
    public void staysOpenWhenAccountsIsOnlyClosed() {
        // given
        PatchesSettingsActivity activity = activity();
        ShadowActivity shadow = Shadows.shadowOf(activity);
        Intent accounts = openAccounts(activity, shadow);

        // when
        shadow.receiveResult(accounts, Activity.RESULT_CANCELED, null);

        // then
        assertFalse(activity.isFinishing());
    }

    @Test
    @Config(shadows = WishlistDeselection.class)
    public void resetClearsEverySettingAndKeepsTheProductsTheSyncAdded() {
        // given
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences settings = PatchSettings.preferences(context);
        settings.edit()
            .putBoolean(PatchSettings.AMOLED_THEME, false)
            .putBoolean(PatchSettings.OFFER_COUNTS, false)
            .putBoolean(PatchSettings.PRICE_INCREASE, false)
            .putInt("wishlist_drop_percent", 25)
            .putBoolean("wishlist_remove_deleted", true)
            .putBoolean("wishlist_sync_weekly", true)
            .commit();
        SharedPreferences wishlist = context.getSharedPreferences("hx_keepa_wishlist", Context.MODE_PRIVATE);
        wishlist.edit().putString("list", "{}").putString("last_sync", "{}").putString("added", "[]").commit();

        // when
        row(activity().findViewById(android.R.id.content), "Reset to defaults").performClick();
        ((AlertDialog) ShadowDialog.getLatestDialog()).getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        // then
        assertEquals(Set.of(), settings.getAll().keySet());
        assertEquals(Set.of("added"), wishlist.getAll().keySet());
    }

    private static Intent openAccounts(PatchesSettingsActivity activity, ShadowActivity shadow) {
        row(activity.findViewById(android.R.id.content), "Accounts").performClick();
        return shadow.getNextStartedActivityForResult().intent;
    }

    private static View row(View view, String title) {
        if (view instanceof TextView && title.contentEquals(((TextView) view).getText())) {
            View row = view;
            while (!row.hasOnClickListeners()) {
                row = (View) row.getParent();
            }
            return row;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                View found = row(group.getChildAt(index), title);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @SuppressWarnings("resource")
    private static PatchesSettingsActivity activity() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
    }

    @Implements(PatchesSettingsActivity.class)
    @SuppressWarnings("unused")
    public static final class WishlistDeselection extends ShadowActivity {

        @Implementation
        protected static void deselectWishlist(Context context) {
            WishlistBridge.deselect(context);
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedPatchMetadata {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return applied.contains(key) ? PATCH_NAMES.get(key) : null;
        }

    }

}
