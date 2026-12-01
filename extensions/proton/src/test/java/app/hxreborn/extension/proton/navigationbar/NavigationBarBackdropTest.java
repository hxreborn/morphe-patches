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
package app.hxreborn.extension.proton.navigationbar;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.RenderNode;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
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
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowActivity;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowViewGroup;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.proton.PatchesSettingsActivity;
import app.hxreborn.extension.proton.glass.GlassBackdrop;

@RunWith(RobolectricTestRunner.class)
@SuppressWarnings("deprecation")
@Config(manifest = Config.NONE, sdk = 31,
        shadows = { FloatingNavigationBarTest.Patched.class, NavigationBarBackdropTest.PreviewResources.class,
                NavigationBarBackdropTest.NavigationRowsShown.class })
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public final class NavigationBarBackdropTest {

    private static final String GLASS_SWITCH_TITLE = "Glass navigation bar";

    private static final String FLOATING_SWITCH_SUMMARY = "Uses Proton Mail's floating toolbar style.";

    private static final long SURFACE = 0xff2b2b3800000000L;

    private ActivityController<? extends Activity> controller;

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @After
    public void clearState() {
        if (this.controller != null) {
            this.controller.pause().stop().destroy();
        }
        PatchedBuild.useApplicationContext()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    @Config(sdk = { 26, 30 })
    public void retainSolidNavigationBelowAndroid12WithGlassAndBlurSelected() {
        PatchSettings.setEnabled(FloatingNavigationBar.KEY, true);
        NavigationBarBackdrop.setBlurStrengthDp(7);
        PatchSettings.setEnabled(NavigationBarBackdrop.GLASS_KEY, true);
        this.controller = Robolectric.buildActivity(Activity.class).setup();
        NavigationBarBackdrop.watch(this.controller.get());
        Object original = new Object();
        Assert.assertFalse(NavigationBarBackdrop.isSupported());
        Assert.assertSame(original, GlassBackdrop.source(original));
        Assert.assertSame(original, NavigationBarBackdrop.bar(original));
        Assert.assertEquals(SURFACE, NavigationBarBackdrop.background(SURFACE));
    }

    @Test
    public void disableEffectRowsWithoutDiscardingSelectionsWhenFloatingIsOff() {
        NavigationBarBackdrop.setBlurStrengthDp(12);
        PatchSettings.setEnabled(NavigationBarBackdrop.GLASS_KEY, true);
        Activity activity = settings();
        Switch glass = glassSwitch(activity);
        Assert.assertFalse(glass.isEnabled());
        Assert.assertTrue(glass.isChecked());
        Assert.assertFalse(((View) glass.getParent()).isEnabled());
        Assert.assertFalse(blurStrengthRow(activity).isEnabled());
        Assert.assertFalse(findSlider(activity.findViewById(android.R.id.content)).isEnabled());
        Assert.assertFalse(findPreview(activity.findViewById(android.R.id.content)).isEnabled());
        Assert.assertFalse(findText(activity.findViewById(android.R.id.content), "Scroll content").isEnabled());
        Assert.assertEquals(12, NavigationBarBackdrop.blurStrengthDp());
        Assert.assertTrue(PatchSettings.isEnabled(NavigationBarBackdrop.GLASS_KEY, false));
    }

    @Test
    @Config(sdk = { 26, 30 })
    public void explainDisabledEffectRowsBelowAndroid12() {
        PatchSettings.setEnabled(FloatingNavigationBar.KEY, true);
        Activity activity = settings();
        Switch glass = glassSwitch(activity);
        Assert.assertFalse(glass.isEnabled());
        Assert.assertFalse(blurStrengthRow(activity).isEnabled());
        Assert.assertEquals("Glass navigation bar. Requires Android 12 or later.", glass.getContentDescription());
        Assert.assertTrue(containsText(blurStrengthRow(activity), "Requires Android 12 or later."));
        Assert.assertFalse(containsText(activity.findViewById(android.R.id.content), "Restart to apply changes."));
    }

    @Test
    public void requireNonzeroBlurWhenGlassIsEnabled() {
        NavigationBarBackdrop.setBlurStrengthDp(0);
        Assert.assertEquals(0, NavigationBarBackdrop.blurStrengthDp());
        PatchSettings.setEnabled(NavigationBarBackdrop.GLASS_KEY, true);
        Assert.assertEquals(7, NavigationBarBackdrop.blurStrengthDp());
        NavigationBarBackdrop.setBlurStrengthDp(0);
        Assert.assertEquals(1, NavigationBarBackdrop.blurStrengthDp());
    }

    @Test
    public void migrateLegacyBlurChoiceToDefaultStrength() {
        PatchSettings.setEnabled("floating_navigation_bar_blur", true);
        Assert.assertEquals(7, NavigationBarBackdrop.blurStrengthDp());
    }

    @Test
    public void useLegacyDefaultWhenSavedStrengthIsMalformed() {
        PatchSettings.setEnabled("floating_navigation_bar_blur", true);
        PatchSettings.setString(NavigationBarBackdrop.BLUR_STRENGTH_KEY, "invalid");
        Assert.assertEquals(7, NavigationBarBackdrop.blurStrengthDp());
    }

    @Test
    public void clampSavedStrengthToSupportedRange() {
        PatchSettings.setString(NavigationBarBackdrop.BLUR_STRENGTH_KEY, "-10");
        Assert.assertEquals(0, NavigationBarBackdrop.blurStrengthDp());
        PatchSettings.setString(NavigationBarBackdrop.BLUR_STRENGTH_KEY, "40");
        Assert.assertEquals(25, NavigationBarBackdrop.blurStrengthDp());
    }

    @Test
    public void retainExplicitOffDespiteLegacyBlurSelection() {
        PatchSettings.setEnabled("floating_navigation_bar_blur", true);
        PatchSettings.setString(NavigationBarBackdrop.BLUR_STRENGTH_KEY, "0");
        Assert.assertEquals(0, NavigationBarBackdrop.blurStrengthDp());
    }

    @Test
    public void persistInlineSliderChangesAndRefreshPreviewWithoutDialog() {
        PatchSettings.setEnabled(FloatingNavigationBar.KEY, true);
        NavigationBarBackdrop.setBlurStrengthDp(12);
        Activity activity = settings();
        View content = activity.findViewById(android.R.id.content);
        SeekBar slider = findSlider(content);
        Assert.assertNotNull(slider);
        Assert.assertEquals(0, slider.getMin());
        Assert.assertEquals(25, slider.getMax());
        Assert.assertEquals(12, slider.getProgress());
        NavigationBarPreview preview = findPreview(content);
        Assert.assertNotNull(preview);
        Assert.assertEquals("Navigation bar preview. Blur strength 12 of 25. Glass off.",
                preview.getContentDescription());
        changeStrength(slider, 0);
        Assert.assertTrue(containsText(content, "Off"));
        Assert.assertEquals(0, NavigationBarBackdrop.blurStrengthDp());
        Assert.assertEquals("Navigation bar preview. Blur strength 0 of 25. Glass off.",
                preview.getContentDescription());
        Assert.assertFalse(PatchSettings.isEnabled(NavigationBarBackdrop.GLASS_KEY, false));
        Assert.assertNull(ShadowDialog.getLatestDialog());
    }

    @Test
    public void exposeGlassSliderRangeAndPersistUserChanges() {
        PatchSettings.setEnabled(FloatingNavigationBar.KEY, true);
        PatchSettings.setEnabled(NavigationBarBackdrop.GLASS_KEY, true);
        NavigationBarBackdrop.setBlurStrengthDp(7);
        Activity activity = settings();
        View content = activity.findViewById(android.R.id.content);
        SeekBar slider = findSlider(content);
        Assert.assertNotNull(slider);
        Assert.assertEquals(0, slider.getMin());
        Assert.assertEquals(24, slider.getMax());
        Assert.assertEquals(6, slider.getProgress());
        AccessibilityNodeInfo.RangeInfo range = slider.createAccessibilityNodeInfo().getRangeInfo();
        Assert.assertNotNull(range);
        Assert.assertEquals(0f, range.getMin(), 0f);
        Assert.assertEquals(24f, range.getMax(), 0f);
        Assert.assertEquals(6f, range.getCurrent(), 0f);
        changeStrength(slider, 19);
        Assert.assertEquals(20, NavigationBarBackdrop.blurStrengthDp());
        Assert.assertTrue(containsText(content, "20 / 25"));
        Assert.assertEquals("Navigation bar preview. Blur strength 20 of 25. Glass on.",
                findPreview(content).getContentDescription());
        Assert.assertNull(ShadowDialog.getLatestDialog());
    }

    @Test
    public void refreshEffectiveStrengthWhenGlassIsEnabled() {
        PatchSettings.setEnabled(FloatingNavigationBar.KEY, true);
        NavigationBarBackdrop.setBlurStrengthDp(0);
        Activity activity = settings();
        Assert.assertTrue(containsText(blurStrengthRow(activity), "Off"));
        glassSwitch(activity).performClick();
        Assert.assertTrue(PatchSettings.isEnabled(NavigationBarBackdrop.GLASS_KEY, false));
        Assert.assertTrue(containsText(blurStrengthRow(activity), "7 / 25"));
        SeekBar slider = findSlider(activity.findViewById(android.R.id.content));
        Assert.assertEquals(0, slider.getMin());
        Assert.assertEquals(6, slider.getProgress());
        Assert.assertEquals("Navigation bar preview. Blur strength 7 of 25. Glass on.",
                findPreview(activity.findViewById(android.R.id.content)).getContentDescription());
    }

    @Test
    public void showNoInlineRestartRow() {
        PatchSettings.setEnabled(FloatingNavigationBar.KEY, true);
        Activity activity = settings();
        Assert.assertFalse(containsText(activity.findViewById(android.R.id.content), "Restart to apply changes."));
        Assert.assertNull(ShadowDialog.getLatestDialog());
    }

    @Test
    public void askToRestartWhenFloatingNavigationBarIsToggled() {
        Activity activity = settings();
        floatingSwitch(activity.findViewById(android.R.id.content)).performClick();
        Assert.assertTrue(PatchSettings.isEnabled(FloatingNavigationBar.KEY, false));
        assertRestartDialogShown();
    }

    @Test
    public void askToRestartWhenGlassIsToggled() {
        PatchSettings.setEnabled(FloatingNavigationBar.KEY, true);
        Activity activity = settings();
        glassSwitch(activity).performClick();
        Assert.assertTrue(PatchSettings.isEnabled(NavigationBarBackdrop.GLASS_KEY, false));
        assertRestartDialogShown();
    }

    @Test
    public void askToRestartOnceWhenBlurSliderIsReleasedAfterChange() {
        PatchSettings.setEnabled(FloatingNavigationBar.KEY, true);
        NavigationBarBackdrop.setBlurStrengthDp(7);
        SeekBar slider = findSlider(settings().findViewById(android.R.id.content));
        SeekBar.OnSeekBarChangeListener listener = Shadows.shadowOf(slider).getOnSeekBarChangeListener();
        listener.onStartTrackingTouch(slider);
        changeStrength(slider, 12);
        changeStrength(slider, 20);
        Assert.assertNull(ShadowDialog.getLatestDialog());
        listener.onStopTrackingTouch(slider);
        Assert.assertEquals(20, NavigationBarBackdrop.blurStrengthDp());
        assertRestartDialogShown();
        Assert.assertEquals(1, ShadowDialog.getShownDialogs().size());
    }

    @Test
    public void releaseBlurSliderAtItsStartingValueWithoutAsking() {
        PatchSettings.setEnabled(FloatingNavigationBar.KEY, true);
        NavigationBarBackdrop.setBlurStrengthDp(7);
        SeekBar slider = findSlider(settings().findViewById(android.R.id.content));
        SeekBar.OnSeekBarChangeListener listener = Shadows.shadowOf(slider).getOnSeekBarChangeListener();
        listener.onStartTrackingTouch(slider);
        changeStrength(slider, 12);
        changeStrength(slider, 7);
        listener.onStopTrackingTouch(slider);
        Assert.assertNull(ShadowDialog.getLatestDialog());
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void releaseCoordinatesAndActiveRendererWhenActivityIsDestroyed() throws ReflectiveOperationException {
        PatchSettings.setEnabled(FloatingNavigationBar.KEY, true);
        NavigationBarBackdrop.setBlurStrengthDp(7);
        this.controller = Robolectric.buildActivity(Activity.class).setup();
        NavigationBarBackdrop.watch(this.controller.get());
        Object renderer = field(GlassBackdrop.class, "current").get(null);
        Assert.assertNotNull(renderer);
        Object source = new Object();
        field(renderer.getClass(), "sourceCoordinates").set(renderer, source);
        @SuppressWarnings("unchecked")
        Map<Object, RenderNode> crops = (Map<Object, RenderNode>) field(renderer.getClass(), "crops").get(renderer);
        crops.put(new Object(), new RenderNode("bar"));
        Assert.assertSame(source, field(renderer.getClass(), "sourceCoordinates").get(renderer));
        this.controller.pause().stop().destroy();
        this.controller = null;
        Assert.assertNull(field(renderer.getClass(), "sourceCoordinates").get(renderer));
        Assert.assertTrue(crops.isEmpty());
        Assert.assertNull(field(GlassBackdrop.class, "current").get(null));
        Assert.assertEquals(SURFACE, NavigationBarBackdrop.background(SURFACE));
    }

    private Activity settings() {
        this.controller = Robolectric.buildActivity(PatchesSettingsActivity.class).setup();
        return this.controller.get();
    }

    private static Switch glassSwitch(Activity activity) {
        Switch control = findSwitch(activity.findViewById(android.R.id.content), GLASS_SWITCH_TITLE);
        Assert.assertNotNull(GLASS_SWITCH_TITLE, control);
        return control;
    }

    private static Switch findSwitch(View view, String title) {
        if (view instanceof Switch && view.getContentDescription() != null
                && view.getContentDescription().toString().startsWith(title + ". ")) {
            return (Switch) view;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                Switch control = findSwitch(group.getChildAt(index), title);
                if (control != null) {
                    return control;
                }
            }
        }
        return null;
    }

    private static View blurStrengthRow(Activity activity) {
        TextView title = findText(activity.findViewById(android.R.id.content), "Blur strength");
        Assert.assertNotNull(title);
        View parent = (View) title.getParent();
        return containsText(parent, "Requires Android 12 or later.") ? parent : (View) parent.getParent();
    }

    private static Switch floatingSwitch(View view) {
        if (view instanceof Switch && view.getContentDescription() != null
                && view.getContentDescription().toString().endsWith(". " + FLOATING_SWITCH_SUMMARY)) {
            return (Switch) view;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                Switch control = floatingSwitch(group.getChildAt(index));
                if (control != null) {
                    return control;
                }
            }
        }
        return null;
    }

    private static void assertRestartDialogShown() {
        Dialog dialog = ShadowDialog.getLatestDialog();
        Assert.assertNotNull(dialog);
        Assert.assertTrue(dialog.isShowing());
        View content = dialog.getWindow().getDecorView();
        Assert.assertTrue(containsText(content, "Restart required"));
        Assert.assertTrue(containsText(content, "Later"));
        Assert.assertTrue(containsText(content, "Restart"));
    }

    private static SeekBar findSlider(View view) {
        if (view instanceof SeekBar) {
            return (SeekBar) view;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                SeekBar slider = findSlider(group.getChildAt(index));
                if (slider != null) {
                    return slider;
                }
            }
        }
        return null;
    }

    private static TextView findText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                TextView label = findText(group.getChildAt(index), text);
                if (label != null) {
                    return label;
                }
            }
        }
        return null;
    }

    private static void changeStrength(SeekBar slider, int progress) {
        slider.setProgress(progress);
        Shadows.shadowOf(slider).getOnSeekBarChangeListener().onProgressChanged(slider, slider.getProgress(), true);
    }

    private static NavigationBarPreview findPreview(View view) {
        if (view instanceof NavigationBarPreview) {
            return (NavigationBarPreview) view;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                NavigationBarPreview preview = findPreview(group.getChildAt(index));
                if (preview != null) {
                    return preview;
                }
            }
        }
        return null;
    }

    private static boolean containsText(View view, String text) {
        return findText(view, text) != null;
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    @Implements(PatchesSettingsActivity.class)
    public static final class NavigationRowsShown extends ShadowActivity {

        @Implementation
        public static void addNavigationRows(PatchesSettingsActivity activity, List<View> rows) {
            NavigationBarRows.add(activity, rows);
        }

    }

    @Implements(NavigationBarPreview.class)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class PreviewResources extends ShadowViewGroup {

        @Implementation
        protected static int[] iconResources() {
            return new int[] { android.R.drawable.ic_menu_view, android.R.drawable.ic_input_add,
                    android.R.drawable.ic_lock_lock, android.R.drawable.ic_menu_preferences };
        }

        @Implementation
        protected static int[] labelResources() {
            return new int[] { android.R.string.copy, android.R.string.paste, android.R.string.cut,
                    android.R.string.selectAll };
        }

        @Implementation
        protected static boolean showLabels() {
            return true;
        }

    }

}
