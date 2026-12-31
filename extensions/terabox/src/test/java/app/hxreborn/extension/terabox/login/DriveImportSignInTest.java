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
package app.hxreborn.extension.terabox.login;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class DriveImportSignInTest {

    private static final Uri SIGN_IN_PAGE = Uri.parse("https://accounts.google.com/o/oauth2/auth?client_id=id"
            + "&prompt=consent&redirect_uri=https%3A%2F%2Fwww.terabox.com&scope=a+b");

    private Activity activity;

    @Before
    public void setUp() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
        ShadowDialog.reset();
    }

    @Test
    public void leavesOtherProvidersToTheHost() {
        Assert.assertFalse(DriveImportSignIn.open(this.activity, SIGN_IN_PAGE, "googlePhotos", RedirectActivity.class));
        Assert.assertNull(ShadowDialog.getLatestDialog());
    }

    @Test
    public void asksForTheAccountAndKeepsTheRequest() {
        Uri page = Uri.parse(Shadows.shadowOf(openPage()).getLastLoadedUrl());
        Assert.assertEquals("select_account consent", page.getQueryParameter("prompt"));
        Assert.assertEquals("https://www.terabox.com", page.getQueryParameter("redirect_uri"));
        Assert.assertEquals("a b", page.getQueryParameter("scope"));
        Assert.assertEquals("id", page.getQueryParameter("client_id"));
    }

    @Test
    public void handsTheRedirectToTheHostOnce() {
        WebView page = openPage();
        Uri redirect = Uri.parse("https://www.terabox.com?state=s&code=c");
        Assert.assertTrue(clientOf(page).shouldOverrideUrlLoading(page, redirect.toString()));
        Intent started = Shadows.shadowOf(this.activity).getNextStartedActivity();
        Assert.assertEquals(redirect, started.getData());
        Assert.assertEquals(RedirectActivity.class.getName(), started.getComponent().getClassName());
        Assert.assertFalse(ShadowDialog.getLatestDialog().isShowing());
        ShadowLooper.idleMainLooper();
        Assert.assertNull(Shadows.shadowOf(this.activity).getNextStartedActivity());
    }

    @Test
    public void reportsCancelWhenTheWindowIsClosed() {
        openPage();
        ShadowDialog.getLatestDialog().dismiss();
        ShadowLooper.idleMainLooper();
        Intent started = Shadows.shadowOf(this.activity).getNextStartedActivity();
        Assert.assertEquals("access_denied", started.getData().getQueryParameter("error"));
    }

    @Test
    public void staysOnPagesThatAreNotTheRedirect() {
        WebView page = openPage();
        for (String url : new String[] { "https://accounts.google.com/signin?code=c", "https://www.terabox.com/privacy",
                "http://www.terabox.com?code=c", "mailto:help@example.com" }) {
            Assert.assertFalse(url, clientOf(page).shouldOverrideUrlLoading(page, url));
        }
        Assert.assertTrue(ShadowDialog.getLatestDialog().isShowing());
    }

    private WebView openPage() {
        Assert.assertTrue(DriveImportSignIn.open(this.activity, SIGN_IN_PAGE, "googleDrive", RedirectActivity.class));
        Dialog dialog = ShadowDialog.getLatestDialog();
        ViewGroup content = dialog.findViewById(android.R.id.content);
        return (WebView) ((ViewGroup) content.getChildAt(0)).getChildAt(0);
    }

    private static WebViewClient clientOf(WebView page) {
        return Shadows.shadowOf(page).getWebViewClient();
    }

    private static final class RedirectActivity extends Activity {

    }

}
