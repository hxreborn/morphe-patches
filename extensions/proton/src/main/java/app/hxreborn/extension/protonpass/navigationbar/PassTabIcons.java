/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.protonpass.navigationbar;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;

import app.hxreborn.extension.shared.dimensions.Dimensions;

final class PassTabIcons {

    private static final int PLAN_INDICATOR_DP = 10;

    private static final int[] ICON_IDS = iconIds();

    private static final int[] LABEL_IDS = labelIds();

    private PassTabIcons() {
    }

    static Drawable icon(Context context, PassTabs tabs, PassTab tab, int color) {
        int iconId = (tab == PassTab.SECURITY_CENTER && tabs.securityIcon() != 0) ? tabs.securityIcon()
                : ICON_IDS[tab.ordinal()];
        Drawable icon = tinted(context, iconId, color);
        if (tab == PassTab.SECURITY_CENTER && tabs.hasSecurityBadge()) {
            return layered(icon, context.getDrawable(securityBadgeIcon()), 0, Gravity.FILL);
        }
        if (tab == PassTab.PROFILE && tabs.hasPaidProfile()) {
            return layered(icon, context.getDrawable(planIndicatorIcon()), Dimensions.dp(context, PLAN_INDICATOR_DP),
                    Gravity.TOP | Gravity.END);
        }
        return icon;
    }

    static String label(Context context, PassTab tab) {
        return context.getString(LABEL_IDS[tab.ordinal()]);
    }

    private static Drawable tinted(Context context, int id, int color) {
        Drawable drawable = context.getDrawable(id);
        if (drawable == null) {
            return null;
        }
        Drawable copy = drawable.mutate();
        copy.setTint(color);
        return copy;
    }

    private static Drawable layered(Drawable icon, Drawable mark, int markSize, int gravity) {
        if (icon == null || mark == null) {
            return icon;
        }
        LayerDrawable layers = new LayerDrawable(new Drawable[] { icon, mark });
        layers.setLayerGravity(1, gravity);
        if (markSize > 0) {
            layers.setLayerSize(1, markSize, markSize);
        }
        return layers;
    }

    private static int[] iconIds() {
        return new int[0];
    }

    private static int[] labelIds() {
        return new int[0];
    }

    private static int securityBadgeIcon() {
        return 0;
    }

    private static int planIndicatorIcon() {
        return 0;
    }

}
