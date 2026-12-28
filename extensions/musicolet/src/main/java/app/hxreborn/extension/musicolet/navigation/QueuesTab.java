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
package app.hxreborn.extension.musicolet.navigation;

import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import org.json.JSONArray;
import org.json.JSONException;

@SuppressWarnings("unused")
public final class QueuesTab {

    private static final String LOG_TAG = "hxMusicolet";

    private static final int QUEUES_OFF_TAG_KEY = 0x7e000001;

    private QueuesTab() {

    }

    public static String withQueuesFirst(String savedOrder, View pager) {
        try {
            JSONArray saved = new JSONArray(savedOrder);
            JSONArray order = new JSONArray();
            order.put(TabOrder.QUEUES);
            boolean queuesSaved = false;
            for (int i = 0; i < saved.length(); i++) {
                int tab = saved.getInt(i);
                if (tab == TabOrder.QUEUES) {
                    queuesSaved = true;
                } else {
                    order.put(tab);
                }
            }
            if (!queuesSaved) {
                pager.setTag(QUEUES_OFF_TAG_KEY, Boolean.TRUE);
            }
            return order.toString();
        } catch (JSONException ex) {
            Log.w(LOG_TAG, "Tab order could not be read", ex);
            return savedOrder;
        }
    }

    public static void hideIfTurnedOff(ViewGroup tabBar, View pager) {
        if (!isQueuesTurnedOff(pager)) {
            return;
        }
        ViewGroup tabs = (ViewGroup) tabBar.getChildAt(0);
        View queuesTab = tabs.getChildAt(TabOrder.QUEUES);
        queuesTab.setTag(QUEUES_OFF_TAG_KEY, Boolean.TRUE);
        queuesTab.setVisibility(View.GONE);
    }

    public static int tabVisibility(View tab, int requested) {
        return isQueuesTurnedOff(tab) ? View.GONE : requested;
    }

    public static float firstPageOffset(View pager, float queuesOffset, float pageStep) {
        return isQueuesTurnedOff(pager) ? queuesOffset + pageStep : queuesOffset;
    }

    public static int pagesToTheLeft(View pager, int currentPage) {
        return (isQueuesTurnedOff(pager) && currentPage == TabOrder.NOW_PLAYING) ? 0 : currentPage;
    }

    private static boolean isQueuesTurnedOff(View view) {
        return view.getTag(QUEUES_OFF_TAG_KEY) != null;
    }

}
