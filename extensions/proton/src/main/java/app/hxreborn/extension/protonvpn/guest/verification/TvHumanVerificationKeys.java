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
package app.hxreborn.extension.protonvpn.guest.verification;

import java.lang.ref.WeakReference;

import android.app.Dialog;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;

import app.hxreborn.extension.protonvpn.guest.signin.TvGuestSignIn;

@SuppressWarnings("unused")
public final class TvHumanVerificationKeys {

    private static final int TAP_STEPS = 1;

    private static final int HOLD_STEPS = 5;

    private static final int NO_SCAN_CODE = 0;

    private static final int SCAN_CODE_UP = 103;

    private static final int SCAN_CODE_LEFT = 105;

    private static final int SCAN_CODE_RIGHT = 106;

    private static final int SCAN_CODE_DOWN = 108;

    private static WeakReference<WebView> focusedWebView = new WeakReference<>(null);

    private TvHumanVerificationKeys() {
    }

    public static boolean dispatchKeyEvent(Dialog dialog, KeyEvent event) {
        return TvGuestSignIn.isOpen() && movePiece(dialog.getWindow().getDecorView(), event);
    }

    static boolean movePiece(View root, KeyEvent event) {
        if (event.getAction() != KeyEvent.ACTION_DOWN) {
            return false;
        }
        if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_CENTER || event.getKeyCode() == KeyEvent.KEYCODE_ENTER) {
            focusedWebView.clear();
            return false;
        }
        int scanCode = scanCode(event.getKeyCode());
        WebView webView = (scanCode != NO_SCAN_CODE) ? findWebView(root) : null;
        if (webView == null) {
            return false;
        }
        int steps = (event.getRepeatCount() == 0) ? TAP_STEPS : HOLD_STEPS;
        for (int step = 0; step < steps; step++) {
            webView.dispatchKeyEvent(keyPress(event, KeyEvent.KEYCODE_UNKNOWN, scanCode));
        }
        if (focusedWebView.get() != webView) {
            focusedWebView = new WeakReference<>(webView);
            disableFocusOutside(root, webView);
            webView.requestFocus();
            webView.dispatchKeyEvent(keyPress(event, KeyEvent.KEYCODE_DPAD_DOWN, NO_SCAN_CODE));
        }
        return true;
    }

    private static KeyEvent keyPress(KeyEvent source, int keyCode, int scanCode) {
        return new KeyEvent(source.getDownTime(), source.getEventTime(), KeyEvent.ACTION_DOWN, keyCode, 0,
                source.getMetaState(), source.getDeviceId(), scanCode);
    }

    private static void disableFocusOutside(View view, WebView webView) {
        if (view == webView) {
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                disableFocusOutside(group.getChildAt(index), webView);
            }
            return;
        }
        view.setFocusable(false);
    }

    private static int scanCode(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_UP:
                return SCAN_CODE_UP;
            case KeyEvent.KEYCODE_DPAD_LEFT:
                return SCAN_CODE_LEFT;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                return SCAN_CODE_RIGHT;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                return SCAN_CODE_DOWN;
            default:
                return NO_SCAN_CODE;
        }
    }

    private static WebView findWebView(View view) {
        if (view instanceof WebView) {
            return (WebView) view;
        }
        if (!(view instanceof ViewGroup)) {
            return null;
        }
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            WebView found = findWebView(group.getChildAt(index));
            if (found != null) {
                return found;
            }
        }
        return null;
    }

}
