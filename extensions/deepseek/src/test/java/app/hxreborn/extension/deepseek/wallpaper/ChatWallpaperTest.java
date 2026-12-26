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
package app.hxreborn.extension.deepseek.wallpaper;

import java.io.FileOutputStream;
import java.io.IOException;

import android.app.Activity;
import android.graphics.Bitmap;
import android.view.View;
import android.view.ViewGroup;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(manifest = Config.NONE, sdk = 28, shadows = ChatWallpaperTest.AppliedChatWallpaper.class)
public final class ChatWallpaperTest {

    private static final long LIGHT_PAGE = 0xFFF9FAFB00000000L;

    private static final long DARK_PAGE = 0xFF0F0F0F00000000L;

    private static final long LOW_WORD_MASK = 0xFFFFFFFFL;

    private static final long NON_SRGB_PAGE = 0xFF0F0F0F00000001L;

    @Before
    public void prepare() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
        WallpaperStore.remove(RuntimeEnvironment.getApplication());
        ChatWallpaper.install(Robolectric.buildActivity(Activity.class).create().get());
    }

    @Test
    public void pageTintKeepsBaseRgbAndUsesPageAlpha() {
        Assert.assertEquals(0xB3112233, ChatWallpaper.pageTint(0xFF112233, 30));
        Assert.assertEquals(0x00112233, ChatWallpaper.pageTint(0xFF112233, 100));
    }

    @Test
    public void mapVisibilityToPageAlpha() {
        Assert.assertEquals(179, ChatWallpaper.alphaForVisibility(30));
        Assert.assertEquals(0, ChatWallpaper.alphaForVisibility(100));
        Assert.assertEquals(230, ChatWallpaper.alphaForVisibility(10));
    }

    @Test
    public void clampVisibilityBeforeMappingToAlpha() {
        Assert.assertEquals(ChatWallpaper.alphaForVisibility(10), ChatWallpaper.alphaForVisibility(-40));
        Assert.assertEquals(0, ChatWallpaper.alphaForVisibility(900));
    }

    @Test
    public void replaceOnlyTheAlphaByte() {
        long result = ChatWallpaper.withAlpha(LIGHT_PAGE, 0x40);

        Assert.assertEquals(0x40F9FAFB00000000L, result);
        Assert.assertEquals(LIGHT_PAGE & 0x00FFFFFFFFFFFFFFL, result & 0x00FFFFFFFFFFFFFFL);
    }

    @Test
    public void clearTheAlphaForATransparentPage() {
        long result = ChatWallpaper.withAlpha(DARK_PAGE, 0);

        Assert.assertEquals(0x000F0F0F00000000L, result);
    }

    @Test
    public void readTheOpaqueBaseColorFromAComposeColor() {
        Assert.assertEquals(0xFF0F0F0F, ChatWallpaper.opaqueBase(0x330F0F0F00000000L));
        Assert.assertEquals(0xFFF9FAFB, ChatWallpaper.opaqueBase(LIGHT_PAGE));
    }

    @Test
    public void recognizeOnlySrgbColors() {
        Assert.assertTrue(ChatWallpaper.isSrgb(DARK_PAGE));
        Assert.assertFalse(ChatWallpaper.isSrgb(NON_SRGB_PAGE));
        Assert.assertEquals(0L, DARK_PAGE & LOW_WORD_MASK);
    }

    @Test
    public void keepTheStockColorsBeforeAnyInstall() {
        Assert.assertEquals(DARK_PAGE, ChatWallpaper.pageBackground(DARK_PAGE));
        Assert.assertEquals(DARK_PAGE, ChatWallpaper.transparentBackground(DARK_PAGE));
    }

    @Test
    public void keepStockWhenNoPictureIsChosen() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();

        ChatWallpaper.install(activity);

        Assert.assertNull(ChatWallpaper.layer(activity));
        Assert.assertEquals(DARK_PAGE, ChatWallpaper.pageBackground(DARK_PAGE));
    }

    @Test
    public void addOneLayerBehindTheContentAndBlendThePageColor() throws IOException {
        savePicture();
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        ViewGroup content = activity.findViewById(android.R.id.content);
        content.addView(new View(activity));

        ChatWallpaper.install(activity);
        ChatWallpaper.install(activity);

        Assert.assertSame(content.getChildAt(0), ChatWallpaper.layer(activity));
        Assert.assertEquals(2, content.getChildCount());
        Assert.assertEquals(0xB3F9FAFB00000000L, ChatWallpaper.pageBackground(LIGHT_PAGE));
        Assert.assertEquals(0xFFF9FAFB, ChatWallpaper.baseColor());
        Assert.assertEquals(0x000F0F0F00000000L, ChatWallpaper.transparentBackground(DARK_PAGE));
    }

    @Test
    public void useTheSavedVisibility() throws IOException {
        savePicture();
        PatchSettings.setInteger(PatchSettings.CHAT_WALLPAPER_VISIBILITY, 100);

        ChatWallpaper.install(Robolectric.buildActivity(Activity.class).create().get());

        Assert.assertEquals(0x00F9FAFB00000000L, ChatWallpaper.pageBackground(LIGHT_PAGE));
    }

    @Test
    public void keepNonSrgbColorsStockWhileActive() throws IOException {
        savePicture();

        ChatWallpaper.install(Robolectric.buildActivity(Activity.class).create().get());

        Assert.assertEquals(NON_SRGB_PAGE, ChatWallpaper.pageBackground(NON_SRGB_PAGE));
        Assert.assertEquals(NON_SRGB_PAGE, ChatWallpaper.transparentBackground(NON_SRGB_PAGE));
    }

    @Test
    public void keepStockWhenTheSwitchIsOff() throws IOException {
        savePicture();
        PatchSettings.setEnabled(PatchSettings.CHAT_WALLPAPER, false);
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();

        ChatWallpaper.install(activity);

        Assert.assertNull(ChatWallpaper.layer(activity));
        Assert.assertEquals(LIGHT_PAGE, ChatWallpaper.pageBackground(LIGHT_PAGE));
        Assert.assertEquals(LIGHT_PAGE, ChatWallpaper.transparentBackground(LIGHT_PAGE));
    }

    @Test
    public void keepStockWhenTheSavedFileIsUnreadable() throws IOException {
        PatchSettings.setText(PatchSettings.CHAT_WALLPAPER_PICTURE, "1");
        try (FileOutputStream output = new FileOutputStream(WallpaperStore.file(RuntimeEnvironment.getApplication()))) {
            output.write(new byte[] { 9, 9, 9 });
        }
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();

        ChatWallpaper.install(activity);

        Assert.assertNull(ChatWallpaper.layer(activity));
        Assert.assertEquals(LIGHT_PAGE, ChatWallpaper.pageBackground(LIGHT_PAGE));
    }

    private static void savePicture() throws IOException {
        PatchSettings.setText(PatchSettings.CHAT_WALLPAPER_PICTURE, "1");
        Bitmap bitmap = Bitmap.createBitmap(64, 32, Bitmap.Config.ARGB_8888);
        try (FileOutputStream output = new FileOutputStream(WallpaperStore.file(RuntimeEnvironment.getApplication()))) {
            Assert.assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, 80, output));
        }
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedChatWallpaper {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.CHAT_WALLPAPER.equals(key)) ? key : null;
        }

    }

}
