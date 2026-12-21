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
package app.hxreborn.extension.protonvpn.guest.signin;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.Log;
import android.view.View;

import app.hxreborn.extension.proton.theme.PatchesTheme;
import app.hxreborn.extension.protonvpn.settings.VpnSettings;

@SuppressWarnings("unused")
public final class TvWelcomeScreen {

    private static final int FOCUS_RING_DP = 3;

    private static final int FOCUS_RING_RADIUS_DP = 12;

    private TvWelcomeScreen() {
    }

    public static void showOnlyGuestButton(View root) {
        if (!TvGuestSignIn.isOpen()) {
            return;
        }
        View guest = root.findViewById(guestButtonId());
        if (guest == null) {
            Log.w(VpnSettings.LOG_TAG, "The guest welcome screen has no guest button");
            return;
        }
        hide(root.findViewById(signInButtonId()));
        hide(root.findViewById(noLogsButtonId()));
        guest.setForeground(focusRing(root.getContext()));
        guest.post(guest::requestFocus);
    }

    private static void hide(View view) {
        if (view != null) {
            view.setVisibility(View.GONE);
        }
    }

    private static StateListDrawable focusRing(Context context) {
        GradientDrawable ring = PatchesTheme.createRoundedRectangle(context, Color.TRANSPARENT, FOCUS_RING_RADIUS_DP);
        ring.setStroke(PatchesTheme.dpToPx(context, FOCUS_RING_DP), Color.WHITE);
        StateListDrawable foreground = new StateListDrawable();
        foreground.addState(new int[] { android.R.attr.state_focused }, ring);
        return foreground;
    }

    static int guestButtonId() {
        return 0;
    }

    static int signInButtonId() {
        return 0;
    }

    static int noLogsButtonId() {
        return 0;
    }

}
