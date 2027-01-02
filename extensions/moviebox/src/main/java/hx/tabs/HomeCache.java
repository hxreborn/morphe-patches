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
package hx.tabs;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import hx.laboratory.Laboratory;
import hx.util.Logs;
import org.json.JSONException;
import org.json.JSONObject;

public final class HomeCache {

    private static final String APP_STORE = "kv_app";

    private static final String HOME_STORE = "home_mmkv";

    private static final String SHORT_TV_STORE = "short_tv";

    private static final String TABS_KEY = "app_tab";

    private static final String TRENDING_KEY = "main_operating_data";

    private static final String TRENDING_PAGE_KEY = "main_operating_page_";

    private static final String CATEGORY_PAGE_KEY = "sub_operation_page_";

    private static final String SHORT_TV_KEY = "short_tv_operating_data";

    private static final String SHORT_TV_VERSION_KEY = "key_short_tv_operation_version";

    private final HomeRowsFilter filter;

    private HomeCache(HomeRowsFilter filter) {
        this.filter = filter;
    }

    public static void applyHiddenItems(Context context) {
        try {
            SharedPreferences app = Laboratory.openStore(context.getClassLoader(), APP_STORE);
            SharedPreferences home = Laboratory.openStore(context.getClassLoader(), HOME_STORE);
            SharedPreferences shortTv = Laboratory.openStore(context.getClassLoader(), SHORT_TV_STORE);
            HomeCatalog catalog = new HomeCatalog(context);
            HomeRowsFilter filter = new HomeRowsFilter(HiddenHomeItems.savedRows(context));
            if (!filter.isEmpty()) {
                HomeCache cache = new HomeCache(filter);
                cache.hideRows(app, TRENDING_KEY, HomeRowsFilter.TRENDING_TAB_ID, HomeRowsFilter.FIRST_PAGE);
                cache.hideRowsOfPages(app, TRENDING_PAGE_KEY, HomeRowsFilter.TRENDING_TAB_ID);
                for (HomeCategory category : catalog.categories()) {
                    if (category.isShortTv()
                            && cache.hideRows(shortTv, SHORT_TV_KEY, category.tabId, HomeRowsFilter.FIRST_PAGE)) {
                        shortTv.edit().remove(SHORT_TV_VERSION_KEY).apply();
                    }
                    cache.hideRowsOfPages(home, CATEGORY_PAGE_KEY + category.tabId + "_", category.tabId);
                }
            }
            JSONObject tabs = catalog.tabs();
            if (tabs != null) {
                HomeTabs.hideCategories(tabs, HiddenHomeItems.categories(context));
                HomeTabs.hideBottomTabs(tabs, HiddenHomeItems.bottomTabs(context));
                app.edit().putString(TABS_KEY, tabs.toString()).apply();
            }
        } catch (ReflectiveOperationException | JSONException | RuntimeException ex) {
            Log.w(Logs.TAG, "cached home not updated, the old one shows until the next load", ex);
        }
    }

    private void hideRowsOfPages(SharedPreferences store, String keyPrefix, String tabId) throws JSONException {
        int page = HomeRowsFilter.FIRST_PAGE;
        while (hideRows(store, keyPrefix + page, tabId, page)) {
            page++;
        }
    }

    private boolean hideRows(SharedPreferences store, String key, String tabId, int page) throws JSONException {
        String cached = store.getString(key, "");
        if (cached.isEmpty()) {
            return false;
        }
        JSONObject data = new JSONObject(cached);
        this.filter.hideRows(data, tabId, page);
        store.edit().putString(key, data.toString()).apply();
        return true;
    }

}
