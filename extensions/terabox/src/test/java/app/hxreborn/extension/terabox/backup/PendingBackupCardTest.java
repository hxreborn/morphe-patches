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
package app.hxreborn.extension.terabox.backup;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import app.morphe.extension.shared.Utils;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.terabox.PatchSettings;
import app.hxreborn.extension.terabox.settings.AppliedPatches;
import app.hxreborn.extension.terabox.settings.EveryPatchApplied;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 }, shadows = EveryPatchApplied.class)
public final class PendingBackupCardTest {

    private static final int CARD_HEIGHT = 120;

    private static final int CARD_SPACING = 12;

    private Activity activity;

    private FrameLayout card;

    @Before
    @SuppressWarnings("resource")
    public void createCard() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
        Utils.setContext(this.activity.getApplication());
        this.card = new FrameLayout(this.activity);
        this.card.setPadding(CARD_SPACING, CARD_SPACING, CARD_SPACING, CARD_SPACING);
        this.card.setVisibility(View.GONE);
        this.card.addView(new PendingBackupCard(this.activity, null));
    }

    @After
    public void clearPreferences() {
        this.activity.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    private LinearLayout.LayoutParams showTransferList() {
        LinearLayout transferList = new LinearLayout(this.activity);
        LinearLayout.LayoutParams parameters = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                CARD_HEIGHT);
        parameters.topMargin = CARD_SPACING;
        parameters.bottomMargin = CARD_SPACING;
        transferList.addView(this.card, parameters);
        this.activity.setContentView(transferList);
        this.card.setVisibility(View.VISIBLE);
        return (LinearLayout.LayoutParams) this.card.getLayoutParams();
    }

    @Test
    public void leavesNoSpaceForTheCard() {
        LinearLayout.LayoutParams parameters = showTransferList();

        Assert.assertEquals(0, parameters.height);
        Assert.assertEquals(0, parameters.topMargin);
        Assert.assertEquals(0, parameters.bottomMargin);
        Assert.assertEquals(0, this.card.getPaddingTop());
        Assert.assertEquals(0, this.card.getPaddingBottom());
    }

    @Test
    public void keepsTheStockCardWhenDisabled() {
        PatchSettings.setEnabled(AppliedPatches.HIDE_PENDING_BACKUP_CARD, false);

        LinearLayout.LayoutParams parameters = showTransferList();

        Assert.assertEquals(CARD_HEIGHT, parameters.height);
        Assert.assertEquals(CARD_SPACING, parameters.topMargin);
        Assert.assertEquals(CARD_SPACING, parameters.bottomMargin);
        Assert.assertEquals(CARD_SPACING, this.card.getPaddingTop());
    }

}
