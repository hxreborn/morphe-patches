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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.view.KeyEvent;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.LinearLayout;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class TvHumanVerificationKeysTest {

    private LinearLayout root;

    private Button closeButton;

    private RecordingWebView webView;

    @Before
    public void createPuzzleScreen() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        this.webView = new RecordingWebView(activity);
        this.closeButton = new Button(activity);
        this.root = new LinearLayout(activity);
        this.root.addView(this.closeButton);
        this.root.addView(this.webView);
    }

    @Test
    public void keysStayWithTheHostOutsideTheGuestFlow() {
        Dialog dialog = new Dialog(this.root.getContext());
        dialog.setContentView(this.root);

        assertFalse(TvHumanVerificationKeys.dispatchKeyEvent(dialog,
                key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT)));
        assertTrue(this.webView.received.isEmpty());
    }

    @Test
    public void arrowPressSendsItsScanCode() {
        assertTrue(
                TvHumanVerificationKeys.movePiece(this.root, key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT)));

        assertKey(this.webView.received.get(0), KeyEvent.KEYCODE_UNKNOWN, 106);
    }

    @Test
    public void firstArrowPressAlsoSendsDpadDown() {
        TvHumanVerificationKeys.movePiece(this.root, key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN));

        assertEquals(2, this.webView.received.size());
        assertKey(this.webView.received.get(1), KeyEvent.KEYCODE_DPAD_DOWN, 0);
    }

    @Test
    public void laterArrowPressSendsOnlyItsScanCode() {
        TvHumanVerificationKeys.movePiece(this.root, key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN));
        this.webView.received.clear();

        TvHumanVerificationKeys.movePiece(this.root, key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT));

        assertEquals(1, this.webView.received.size());
        assertKey(this.webView.received.get(0), KeyEvent.KEYCODE_UNKNOWN, 106);
    }

    @Test
    public void heldArrowSendsFiveScanCodes() {
        TvHumanVerificationKeys.movePiece(this.root, key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT));
        this.webView.received.clear();

        TvHumanVerificationKeys.movePiece(this.root,
                new KeyEvent(0, 0, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT, 3));

        assertEquals(5, this.webView.received.size());
        for (KeyEvent event : this.webView.received) {
            assertKey(event, KeyEvent.KEYCODE_UNKNOWN, 106);
        }
    }

    @Test
    public void arrowPressAfterCenterSendsDpadDownAgain() {
        TvHumanVerificationKeys.movePiece(this.root, key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT));
        TvHumanVerificationKeys.movePiece(this.root, key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_CENTER));
        this.webView.received.clear();

        TvHumanVerificationKeys.movePiece(this.root, key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN));

        assertEquals(2, this.webView.received.size());
    }

    @Test
    public void arrowPressMakesToolbarButtonsUnfocusable() {
        TvHumanVerificationKeys.movePiece(this.root, key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_UP));

        assertFalse(this.closeButton.isFocusable());
        assertTrue(this.webView.isFocusable());
    }

    @Test
    public void releaseCenterAndBackAreLeftToTheHost() {
        TvHumanVerificationKeys.movePiece(this.root, key(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DPAD_LEFT));
        TvHumanVerificationKeys.movePiece(this.root, key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_CENTER));
        TvHumanVerificationKeys.movePiece(this.root, key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK));

        assertTrue(this.webView.received.isEmpty());
    }

    private static void assertKey(KeyEvent event, int keyCode, int scanCode) {
        assertEquals(keyCode, event.getKeyCode());
        assertEquals(scanCode, event.getScanCode());
    }

    private static KeyEvent key(int action, int keyCode) {
        return new KeyEvent(action, keyCode);
    }

    private static final class RecordingWebView extends WebView {

        private final List<KeyEvent> received = new ArrayList<>();

        RecordingWebView(Context context) {
            super(context);
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            this.received.add(event);
            return true;
        }

    }

}
