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
package app.hxreborn.extension.deepseek.localapi.settings;

import java.util.List;
import java.util.concurrent.TimeUnit;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.PersistableBundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.service.LocalApiStatus;
import app.hxreborn.extension.deepseek.localapi.service.ServerState;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = AppliedLocalApi.class)
public final class LocalApiPageTest {

    private static final int OTHER_PORT = 51234;

    private static final int CHANGED_PORT = 9000;

    private static final int POLLS = 3;

    private static final int MARSHMALLOW = 23;

    private static final int NOUGAT_MR1 = 25;

    private static final int PIE = 28;

    private static final int TIRAMISU = 33;

    private static final String SENSITIVE = "android.content.extra.IS_SENSITIVE";

    private final LocalApiSettings settings = new LocalApiSettings();

    private final RecordingControl control = new RecordingControl();

    private ActivityController<Activity> controller;

    private RecordingMenuScreen menu;

    @Before
    public void createMenu() {
        this.controller = Robolectric.buildActivity(Activity.class).setup();
        Activity activity = this.controller.get();
        PatchSettings.initialize(activity);
        LocalApiControls.set(this.control);
        this.menu = new RecordingMenuScreen(activity);
    }

    @After
    public void restoreDefaults() {
        LocalApiControls.set(new StoppedControl());
        this.menu.activity()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    private void openPage() {
        LinearLayout card = this.menu.rows().card();
        LocalApiRow.add(card, this.menu);
        card.getChildAt(0).performClick();
        ShadowLooper.idleMainLooper();
    }

    private List<String> texts() {
        return ViewTexts.texts(this.menu.page);
    }

    private void click(String title) {
        View view = ViewTexts.find(this.menu.page, title);
        while (!view.hasOnClickListeners()) {
            view = (View) view.getParent();
        }
        view.performClick();
        ShadowLooper.idleMainLooper();
    }

    private void toggleSwitch() {
        click(AppliedLocalApi.DESCRIPTION);
    }

    private ClipData copied() {
        return ((ClipboardManager) this.menu.activity().getSystemService(Context.CLIPBOARD_SERVICE)).getPrimaryClip();
    }

    private String copiedText() {
        return copied().getItemAt(0).getText().toString();
    }

    private AlertDialog typePort(String typed) {
        click("Port");
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        editor(dialog.getWindow().getDecorView()).setText(typed);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();
        return dialog;
    }

    private static EditText editor(View root) {
        if (root instanceof EditText) {
            return (EditText) root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int index = 0; index < group.getChildCount(); index++) {
                EditText found = editor(group.getChildAt(index));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Test
    public void showsEveryRow() {
        openPage();

        Assert.assertTrue(texts().containsAll(List.of("Local API", AppliedLocalApi.DESCRIPTION, "Status", "Off",
                "Address", "http://127.0.0.1:8765/v1", "Key", MaskedKey.of(this.settings.currentKey()), "Replace key",
                "Port", "8765",
                "In the other app, choose an OpenAI-compatible provider and enter this address and key. "
                        + "The model is deepseek-default",
                "Requests count toward your account's limits. A few dozen requests in a day can trigger a captcha, "
                        + "and DeepSeek may restrict accounts for automated use")));
    }

    @Test
    public void showsAHeaderAboveEachCard() {
        openPage();

        List<String> texts = texts();
        Assert.assertTrue(texts.indexOf("Server") < texts.indexOf("Status"));
        Assert.assertTrue(texts.indexOf("Status") < texts.indexOf("Connection"));
        Assert.assertTrue(texts.indexOf("Connection") < texts.indexOf("Address"));
        Assert.assertTrue(texts.contains("Server"));
    }

    @Test
    public void neverShowsTheWholeKey() {
        openPage();

        for (String text : texts()) {
            Assert.assertFalse(text.contains(this.settings.currentKey()));
        }
    }

    @Test
    public void savesTheSwitchBeforeApplyingIt() {
        openPage();

        toggleSwitch();

        Assert.assertEquals(1, this.control.applies);
        Assert.assertTrue(this.control.switchedOnWhenApplied);
    }

    @Test
    public void appliesAgainWhenSwitchedOff() {
        this.settings.saveSwitch(true);
        openPage();

        toggleSwitch();

        Assert.assertEquals(1, this.control.applies);
        Assert.assertFalse(this.control.switchedOnWhenApplied);
    }

    @Test
    @Config(sdk = TIRAMISU)
    public void asksForNotificationAccessWhenSwitchedOn() {
        openPage();

        toggleSwitch();

        Assert.assertArrayEquals(new String[] { Manifest.permission.POST_NOTIFICATIONS },
                Shadows.shadowOf(this.menu.activity()).getLastRequestedPermission().requestedPermissions);
    }

    @Test
    @Config(sdk = TIRAMISU)
    public void asksForNoNotificationAccessWhenSwitchedOff() {
        this.settings.saveSwitch(true);
        openPage();

        toggleSwitch();

        Assert.assertNull(Shadows.shadowOf(this.menu.activity()).getLastRequestedPermission());
    }

    @Test
    public void saysThatAndroidStoppedTheServer() {
        this.control.status = new LocalApiStatus(ServerState.LISTENING, LocalApiSettings.DEFAULT_PORT, null, true);

        openPage();

        Assert.assertTrue(texts().contains("Android stopped it in the background. Open DeepSeek to start it again"));
    }

    @Test
    public void opensThePageWithoutTheMenuRow() {
        LocalApiRow.openPage(this.menu);
        ShadowLooper.idleMainLooper();

        Assert.assertTrue(texts().contains("Address"));
    }

    @Test
    public void asksForNoRestartWhenSwitchedOn() {
        openPage();

        toggleSwitch();

        Assert.assertEquals(0, this.menu.restartPrompts);
    }

    @Test
    public void reportsTheSwitchAsThePatchState() {
        openPage();

        toggleSwitch();

        Assert.assertEquals(Boolean.TRUE, this.menu.rows().patchStates().state(AppliedLocalApi.NAME));
    }

    @Test
    public void copiesTheAddress() {
        openPage();

        click("Address");

        Assert.assertEquals("http://127.0.0.1:8765/v1", copiedText());
    }

    @Test
    public void copiesTheAddressWithThePortInUse() {
        this.control.status = new LocalApiStatus(ServerState.LISTENING, OTHER_PORT, null, false);
        openPage();

        click("Address");

        Assert.assertEquals("http://127.0.0.1:51234/v1", copiedText());
    }

    @Test
    @Config(sdk = { MARSHMALLOW, PIE })
    public void copiesTheWholeKey() {
        openPage();

        click("Key");

        Assert.assertEquals(this.settings.currentKey(), copiedText());
    }

    @Test
    @Config(sdk = { NOUGAT_MR1, TIRAMISU })
    public void marksTheCopiedKeyAsSensitive() {
        openPage();

        click("Key");

        PersistableBundle extras = copied().getDescription().getExtras();
        Assert.assertTrue(extras.getBoolean(SENSITIVE));
    }

    @Test
    public void confirmsTheCopy() {
        openPage();

        click("Key");

        Assert.assertEquals("Copied", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void replacesTheKeyAfterConfirmation() {
        openPage();
        String before = this.settings.currentKey();

        click("Replace key");
        this.menu.confirmation.confirm();

        Assert.assertNotEquals(before, this.settings.currentKey());
        Assert.assertTrue(texts().contains(MaskedKey.of(this.settings.currentKey())));
    }

    @Test
    public void keepsTheKeyAfterCancel() {
        openPage();
        String before = this.settings.currentKey();

        click("Replace key");
        this.menu.confirmation.cancel();

        Assert.assertEquals(before, this.settings.currentKey());
    }

    @Test
    public void namesWhatStopsWorkingBeforeReplacingTheKey() {
        openPage();

        click("Replace key");

        Assert.assertEquals("Replace key?", this.menu.confirmation.title);
        Assert.assertEquals("Apps that use the current key stop working until you give them the new one",
                this.menu.confirmation.message);
        Assert.assertEquals("Replace", this.menu.confirmation.confirmLabel);
    }

    @Test
    public void savesThePortBeforeApplyingIt() {
        openPage();

        AlertDialog dialog = typePort(String.valueOf(CHANGED_PORT));

        Assert.assertFalse(dialog.isShowing());
        Assert.assertEquals(1, this.control.applies);
        Assert.assertEquals(CHANGED_PORT, this.control.portWhenApplied);
        Assert.assertTrue(texts().containsAll(List.of("9000", "http://127.0.0.1:9000/v1")));
    }

    @Test
    public void keepsTheDialogOpenForAPortOutOfRange() {
        openPage();

        AlertDialog dialog = typePort("80");

        Assert.assertTrue(dialog.isShowing());
        Assert.assertEquals("Use a port from 1024 to 65535", ShadowToast.getTextOfLatestToast());
        Assert.assertEquals(LocalApiSettings.DEFAULT_PORT, this.settings.port());
        Assert.assertEquals(0, this.control.applies);
    }

    @Test
    public void showsAFailureThatHappensWhileThePageIsOpen() {
        this.control.status = new LocalApiStatus(ServerState.LISTENING, LocalApiSettings.DEFAULT_PORT, null, false);
        openPage();

        this.control.status = new LocalApiStatus(ServerState.LISTENING, LocalApiSettings.DEFAULT_PORT,
                FailureKind.NO_NETWORK, false);
        ShadowLooper.idleMainLooper(1, TimeUnit.SECONDS);

        Assert.assertTrue(texts().contains("No network"));
    }

    @Test
    public void stopsReadingTheStatusOnceClosed() {
        openPage();
        this.menu.closePage();

        assertStatusReads(0);
    }

    @Test
    public void stopsReadingTheStatusWhilePaused() {
        openPage();
        this.controller.pause();

        assertStatusReads(0);
    }

    @Test
    public void readsTheStatusAgainAfterResume() {
        openPage();
        this.controller.pause();
        this.control.status = new LocalApiStatus(ServerState.LISTENING, LocalApiSettings.DEFAULT_PORT,
                FailureKind.NO_NETWORK, false);

        this.controller.resume();

        Assert.assertTrue(texts().contains("No network"));
        assertStatusReads(POLLS);
    }

    @Test
    public void staysQuietWhenResumedAfterClosing() {
        openPage();
        this.menu.closePage();

        this.controller.pause().resume();

        assertStatusReads(0);
    }

    @Test
    public void keepsReadingTheStatusWhenAnotherActivityPauses() {
        openPage();

        Robolectric.buildActivity(Activity.class).setup().pause();

        assertStatusReads(POLLS);
    }

    private void assertStatusReads(int expected) {
        ShadowLooper.idleMainLooper();
        int before = this.control.statusReads;

        ShadowLooper.idleMainLooper(POLLS, TimeUnit.SECONDS);

        Assert.assertEquals(expected, this.control.statusReads - before);
    }

    @Test
    public void showsOffUntilTheServiceProvidesAControl() {
        LocalApiControls.set(new StoppedControl());

        openPage();

        Assert.assertTrue(texts().contains("Off"));
    }

}
