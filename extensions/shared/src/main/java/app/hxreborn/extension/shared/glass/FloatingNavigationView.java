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
package app.hxreborn.extension.shared.glass;

import java.util.List;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.dimensions.Dimensions;

public final class FloatingNavigationView extends FrameLayout implements ViewTreeObserver.OnPreDrawListener {

    private static final int DEFAULT_BLUR_STRENGTH_DP = 7;

    private static final int DEFAULT_TINT_ALPHA = 150;

    private static final int INDICATOR_INSET_DP = 4;

    private static final int INDICATOR_PADDING_DP = 8;

    private static final int BUTTON_SLOT_DP = 40;

    private static final int ITEM_GAP_DP = 24;

    private static final int LABELLED_TAB_WIDTH_DP = 76;

    private static final int LABELLED_BAR_HEIGHT_DP = 64;

    private static final int MINIMUM_TOUCH_DP = 48;

    private static final int MAX_BAR_WIDTH_DP = 480;

    private static final float MIN_INDICATOR_ASPECT = 1.6f;

    private static final int PRESSED_BAR_GROWTH_DP = 8;

    private static final int RUBBER_BAND_DP = 4;

    private static final float LENS_MAGNIFICATION = 1.2f;

    private static final int MATERIAL_INK_ALPHA = 0x3D;

    private static final long SELECTION_WAIT_MS = 300;

    private static final Object ACTION_ITEM = new Object();

    private final GlassSurface surface;

    private final TabIndicator indicator;

    private final TabLens lens;

    private final RectF lensBounds = new RectF();

    private final RectF lensInBar = new RectF();

    private final Paint accentPaint = new Paint();

    private final Paint neutralPaint = new Paint();

    private final float pressedBarGrowth;

    private final float rubberBand;

    private View selected;

    private BarStyle style = BarStyle.LIQUID_GLASS;

    private int accent;

    private int neutral;

    private final NavigationTabs tabs;

    private LabelsMode labelsMode;

    private final float indicatorInset;

    private final float indicatorPadding;

    private final int touchSlop;

    private float heightFraction;

    private float widthFraction;

    private int bottomMargin;

    private float buttonSpacing;

    private final float buttonSlot;

    private final float maxBarWidth;

    private final float itemGap;

    private final Rect itemBounds = new Rect();

    private final TabBadges badges = new TabBadges();

    private final Rect contentBounds = new Rect();

    private final RectF indicatorBounds = new RectF();

    private final ViewTreeObserver.OnScrollChangedListener scrollListener = this::invalidate;

    private final Drawable rippleReceiver = new ColorDrawable(Color.TRANSPARENT);

    private View source;

    private float downX;

    private boolean pressed;

    private boolean dragging;

    private View hoveredItem;

    private View switchedItem;

    private long awaitedUntil;

    private int activePointer = MotionEvent.INVALID_POINTER_ID;

    private final boolean enabled;

    private boolean dragsIndicator;

    private boolean ticksOnTabCrossing;

    private boolean switchesWhileDragging;

    private final float minimumTouch;

    private final float labelledTabWidth;

    private final int labelledBarHeight;

    private int centeringTop;

    private int centeringBottom;

    private int centeredPaddingTop;

    private int centeredPaddingBottom;

    private boolean hiddenByBar;

    public FloatingNavigationView(Context context, AttributeSet attributes) {
        this(context, attributes, isEnabled(context));
    }

    FloatingNavigationView(Context context, AttributeSet attributes, boolean enabled) {
        super(context, attributes);
        this.enabled = enabled;
        this.minimumTouch = Dimensions.dpExact(context, MINIMUM_TOUCH_DP);
        this.labelledTabWidth = Dimensions.dpExact(context, LABELLED_TAB_WIDTH_DP);
        this.labelledBarHeight = Dimensions.dp(context, LABELLED_BAR_HEIGHT_DP);
        setWillNotDraw(!this.enabled);
        this.surface = new GlassSurface(context, blurStrengthDp(context));
        this.indicator = new TabIndicator(this, this.surface.indicatorInk());
        this.lens = new TabLens(context, this.surface.isDark());
        this.pressedBarGrowth = Dimensions.dpExact(context, PRESSED_BAR_GROWTH_DP);
        this.rubberBand = Dimensions.dpExact(context, RUBBER_BAND_DP);
        this.tabs = new NavigationTabs(iconId(), labelId());
        this.indicatorInset = Dimensions.dpExact(context, INDICATOR_INSET_DP);
        this.indicatorPadding = Dimensions.dpExact(context, INDICATOR_PADDING_DP);
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        this.buttonSlot = Dimensions.dpExact(context, BUTTON_SLOT_DP);
        this.maxBarWidth = Dimensions.dpExact(context, MAX_BAR_WIDTH_DP);
        this.itemGap = Dimensions.dpExact(context, ITEM_GAP_DP);
        loadSettings(context);
    }

    void reload() {
        loadSettings(getContext());
        requestLayout();
        invalidate();
    }

    private void loadSettings(Context context) {
        this.labelsMode = LabelsMode.of(labelsMode(context));
        this.dragsIndicator = SelectionSetting.SWIPE.isActive(context);
        this.ticksOnTabCrossing = SelectionSetting.HAPTICS.isActive(context);
        this.switchesWhileDragging = SelectionSetting.SWITCH_WHILE_DRAGGING.isActive(context);
        this.heightFraction = FloatingBarSetting.fraction(FloatingBarSetting.HEIGHT.value(context));
        this.widthFraction = FloatingBarSetting.WIDTH.fractionOfRange(FloatingBarSetting.WIDTH.value(context));
        this.bottomMargin = Math.round(Dimensions.dpExact(context, FloatingBarSetting.BOTTOM_MARGIN.value(context)));
        this.buttonSpacing = Dimensions.dpExact(context, FloatingBarSetting.BUTTON_SPACING.value(context));
        this.surface.applyLook(context);
        final View navigation = getChildAt(0);
        if (navigation != null) {
            navigation.invalidateOutline();
        }
        applyStyle(BarStyleSetting.style(context));
    }

    void applyStyle(BarStyle style) {
        final Context context = getContext();
        final boolean material = style == BarStyle.MATERIAL_3;
        this.style = style;
        this.indicator.setGrowsIntoLens(!material && SelectionSetting.LENS.isActive(context));
        this.surface.setBlurStrengthDp(material ? 0 : blurStrengthDp(context));
        this.surface.setTintAlpha(material ? GlassSurface.FULL_ALPHA : tintAlpha(context));
        this.surface.setMaterial(material);
        updateIndicatorInk();
    }

    private void updateIndicatorInk() {
        if (this.style == BarStyle.MATERIAL_3 && this.accent != 0) {
            this.indicator.setInk(Color.argb(MATERIAL_INK_ALPHA, Color.red(this.accent), Color.green(this.accent),
                    Color.blue(this.accent)));
        } else {
            this.indicator.setInk(this.surface.indicatorInk());
        }
    }

    GlassSurface glassSurface() {
        return this.surface;
    }

    int indicatorInk() {
        return this.indicator.ink();
    }

    private static boolean isEnabled(Context context) {
        return true;
    }

    private static boolean isExpanded(View navigation) {
        return false;
    }

    private static int sourceId() {
        return 0;
    }

    private static int iconId() {
        return 0;
    }

    private static int labelId() {
        return 0;
    }

    private static int badgeId() {
        return 0;
    }

    private static int blurStrengthDp(Context context) {
        return DEFAULT_BLUR_STRENGTH_DP;
    }

    private static int tintAlpha(Context context) {
        return DEFAULT_TINT_ALPHA;
    }

    private static int labelsMode(Context context) {
        return LabelsMode.ALWAYS.ordinal();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!this.enabled) {
            return;
        }
        if (getParent() instanceof ViewGroup parent) {
            parent.setClipChildren(false);
        }
        this.surface.resolveBackdropColor(this);
        getViewTreeObserver().addOnScrollChangedListener(this.scrollListener);
        getViewTreeObserver().addOnPreDrawListener(this);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnScrollChangedListener(this.scrollListener);
        getViewTreeObserver().removeOnPreDrawListener(this);
        this.indicator.jumpToTarget();
        this.source = null;
        super.onDetachedFromWindow();
    }

    @Override
    public void onWindowFocusChanged(boolean hasWindowFocus) {
        super.onWindowFocusChanged(hasWindowFocus);
        if (!hasWindowFocus && this.pressed) {
            release();
        }
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        clipNavigation();
    }

    private void clipNavigation() {
        final View navigation = getChildAt(0);
        if (!this.enabled || navigation == null) {
            return;
        }
        navigation.setOutlineProvider(this.surface);
        navigation.setClipToOutline(true);
        if (!this.surface.isDark()) {
            navigation.setElevation(0f);
        }
    }

    @Override
    public boolean onPreDraw() {
        final View navigation = getChildAt(0);
        if (navigation == null || isExpanded(navigation)) {
            return true;
        }
        moveBackgroundToTint(navigation);
        if (hideWithNavigation(navigation)) {
            return true;
        }
        final View selected = this.tabs.refresh(navigation);
        this.tabs.makeRipplesTransparent();
        this.selected = selected;
        if (this.tabs.showLabels(this.labelsMode)) {
            return false;
        }
        if (!this.indicator.isLens()) {
            readTabColors(selected);
        }
        if (!this.pressed && !this.dragging && SystemClock.uptimeMillis() >= this.awaitedUntil) {
            if (selected == null) {
                this.indicator.hide();
            } else {
                this.indicator.slideTo(boundsOf(selected));
            }
        }
        if (this.surface.backdropNeedsRedraw(source(), navigation)) {
            invalidate();
        }
        return true;
    }

    private boolean hideWithNavigation(View navigation) {
        final boolean hide = navigation.getVisibility() != View.VISIBLE || isKeyboardVisible();
        if (hide && (getVisibility() == View.VISIBLE || this.hiddenByBar)) {
            this.hiddenByBar = true;
            setVisibility((navigation.getVisibility() == View.GONE) ? View.GONE : View.INVISIBLE);
        } else if (!hide && this.hiddenByBar) {
            this.hiddenByBar = false;
            setVisibility(View.VISIBLE);
        }
        return hide;
    }

    @SuppressWarnings("deprecation")
    private boolean isKeyboardVisible() {
        final WindowInsets insets = getRootWindowInsets();
        if (insets == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return insets.isVisible(WindowInsets.Type.ime());
        }
        return insets.getSystemWindowInsetBottom() > insets.getStableInsetBottom();
    }

    public static int selectedTab(View root) {
        if (root instanceof FloatingNavigationView bar) {
            return bar.selectedTab();
        }
        if (root instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                final int selected = selectedTab(group.getChildAt(index));
                if (selected >= 0) {
                    return selected;
                }
            }
        }
        return -1;
    }

    public static FloatingNavigationView wrap(View navigation) {
        final FloatingNavigationView glass = new FloatingNavigationView(navigation.getContext(), null);
        glass.addView(navigation);
        glass.clipNavigation();
        return glass;
    }

    public static void markAction(View item, boolean action) {
        item.setTag(action ? ACTION_ITEM : null);
    }

    public static List<Boolean> tabVisibility(View root) {
        if (root instanceof FloatingNavigationView bar) {
            final View navigation = bar.getChildAt(0);
            return (navigation != null) ? bar.tabs.visibility(navigation) : List.of();
        }
        if (root instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                final List<Boolean> visibility = tabVisibility(group.getChildAt(index));
                if (!visibility.isEmpty()) {
                    return visibility;
                }
            }
        }
        return List.of();
    }

    int selectedTab() {
        final View navigation = getChildAt(0);
        if (navigation == null) {
            return -1;
        }
        return this.tabs.items().indexOf(this.tabs.refresh(navigation));
    }

    void selectTab(int index) {
        final View navigation = getChildAt(0);
        if (navigation == null) {
            return;
        }
        this.tabs.refresh(navigation);
        final List<View> items = this.tabs.items();
        if (index >= 0 && index < items.size()) {
            items.get(index).performClick();
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        final View navigation = getChildAt(0);
        if (!this.enabled || navigation == null || isExpanded(navigation)) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            return;
        }
        forgetCenteringIfRowPaddingChanged(navigation);
        int baseHeight = MeasureSpec.getSize(heightMeasureSpec);
        if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.EXACTLY) {
            measureChild(navigation, widthMeasureSpec, heightMeasureSpec);
            baseHeight = rowHeight(navigation);
            if (this.labelsMode.showsLabels()) {
                baseHeight = Math.max(baseHeight, this.labelledBarHeight);
            }
        }
        final int width = MeasureSpec.getSize(widthMeasureSpec);
        this.tabs.refresh(navigation);
        final int count = this.tabs.items().size();
        final float roundPill = Math.round(baseHeight * this.heightFraction) - 2 * this.indicatorInset;
        final float narrowestTab = this.labelsMode.showsLabels() ? this.labelledTabWidth : this.minimumTouch;
        final int minimumWidth = (count == 0) ? width : Math.min(width,
                Math.round(narrowestFit(Math.max(narrowestTab, roundPill)) + 2 * this.indicatorInset));
        final int fullWidth = Math.max(minimumWidth, Math.min(width, Math.round(this.maxBarWidth)));
        int barWidth = minimumWidth + Math.round((fullWidth - minimumWidth) * this.widthFraction);
        if (this.buttonSpacing > 0 && count > 0) {
            barWidth = Math.min(barWidth, Math.round(count * (this.buttonSlot + this.buttonSpacing)));
        }
        barWidth = Math.max(barWidth, minimumWidth);
        navigation.measure(MeasureSpec.makeMeasureSpec(barWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        final int rowHeight = rowHeight(navigation);
        final int contentHeight = Math.max(Math.min(rowHeight, baseHeight), Math.round(this.minimumTouch));
        final int barHeight = Math.max(Math.round(baseHeight * this.heightFraction), contentHeight);
        centerRow(navigation, Math.max(0, barHeight - Math.max(rowHeight, Math.round(this.minimumTouch))));
        navigation.measure(MeasureSpec.makeMeasureSpec(barWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(barHeight, MeasureSpec.EXACTLY));
        int height = barHeight + this.bottomMargin;
        if (MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.AT_MOST) {
            height = Math.min(height, MeasureSpec.getSize(heightMeasureSpec));
        }
        setMeasuredDimension(width, height);
    }

    private void forgetCenteringIfRowPaddingChanged(View navigation) {
        if (navigation.getPaddingTop() != this.centeredPaddingTop) {
            this.centeringTop = 0;
        }
        if (navigation.getPaddingBottom() != this.centeredPaddingBottom) {
            this.centeringBottom = 0;
        }
    }

    private int rowHeight(View navigation) {
        final ViewGroup.LayoutParams params = navigation.getLayoutParams();
        if (params != null && params.height >= 0) {
            return params.height;
        }
        return navigation.getMeasuredHeight() - this.centeringTop - this.centeringBottom;
    }

    private void centerRow(View navigation, int spare) {
        final int top = spare / 2;
        final int bottom = spare - top;
        if (top == this.centeringTop && bottom == this.centeringBottom) {
            return;
        }
        this.centeredPaddingTop = navigation.getPaddingTop() - this.centeringTop + top;
        this.centeredPaddingBottom = navigation.getPaddingBottom() - this.centeringBottom + bottom;
        this.centeringTop = top;
        this.centeringBottom = bottom;
        navigation.setPadding(navigation.getPaddingLeft(), this.centeredPaddingTop, navigation.getPaddingRight(),
                this.centeredPaddingBottom);
    }

    private float narrowestFit(float narrowestSlot) {
        final boolean weighted = sharesWidthByWeight();
        float widest = narrowestSlot;
        float total = 0f;
        for (View item : this.tabs.items()) {
            final float slot = Math.max(narrowestSlot, tabWidth(item) + this.itemGap);
            widest = Math.max(widest, slot);
            total += slot;
            if (weighted) {
                ((LinearLayout.LayoutParams) item.getLayoutParams()).weight = slot;
            }
        }
        return weighted ? total : this.tabs.items().size() * widest;
    }

    static int tabWidth(View item) {
        return widthWithoutBadge(item, measuresTabsWithoutBadge() ? badgeId() : 0);
    }

    private static boolean measuresTabsWithoutBadge() {
        return false;
    }

    static int widthWithoutBadge(View item, int badgeId) {
        final int unspecified = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
        item.measure(unspecified, unspecified);
        final View badge = (badgeId != 0) ? item.findViewById(badgeId) : null;
        if (badge == null || badge.getParent() != item || !(item instanceof FrameLayout group)) {
            return item.getMeasuredWidth();
        }
        int content = 0;
        for (int index = 0; index < group.getChildCount(); index++) {
            final View child = group.getChildAt(index);
            if (child == badge || child.getVisibility() == View.GONE) {
                continue;
            }
            int margins = 0;
            if (child.getLayoutParams() instanceof MarginLayoutParams params) {
                margins = params.leftMargin + params.rightMargin;
            }
            content = Math.max(content, child.getMeasuredWidth() + margins);
        }
        return Math.max(group.getMinimumWidth(), content + group.getPaddingLeft() + group.getPaddingRight());
    }

    private boolean sharesWidthByWeight() {
        final List<View> items = this.tabs.items();
        if (items.isEmpty() || !(items.get(0).getParent() instanceof LinearLayout row) || row.getWeightSum() > 0f) {
            return false;
        }
        int shown = 0;
        for (int index = 0; index < row.getChildCount(); index++) {
            if (row.getChildAt(index).getVisibility() != View.GONE) {
                shown++;
            }
        }
        if (shown != items.size()) {
            return false;
        }
        for (View item : items) {
            if (!(item.getLayoutParams() instanceof LinearLayout.LayoutParams params) || params.width != 0
                    || params.weight <= 0f) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        final View navigation = getChildAt(0);
        if (!this.enabled || navigation == null || isExpanded(navigation)) {
            super.onLayout(changed, left, top, right, bottom);
            return;
        }
        final int barLeft = (getMeasuredWidth() - navigation.getMeasuredWidth()) / 2;
        navigation.layout(barLeft, 0, barLeft + navigation.getMeasuredWidth(), navigation.getMeasuredHeight());
        this.surface.setSize(navigation.getWidth(), navigation.getHeight());
        this.indicator.setBarWidth(navigation.getWidth());
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        final View navigation = getChildAt(0);
        if (!this.enabled || navigation == null || isExpanded(navigation) || navigation.getWidth() <= 0
                || navigation.getHeight() <= 0) {
            super.dispatchDraw(canvas);
            return;
        }
        final boolean lensed = this.indicator.isLens();
        final float press = this.indicator.pressProgress();
        this.lensBounds.set(this.indicator.bounds());
        final int shifted = canvas.save();
        canvas.translate(barShift(navigation), 0f);
        final int bar = canvas.save();
        if (lensed) {
            this.lens.clipOut(canvas, this.lensBounds);
        }
        scaleBar(canvas, navigation, press);
        drawSurface(canvas, navigation, press);
        if (!lensed) {
            this.indicator.draw(canvas);
        }
        final int tabs = canvas.save();
        clipToBar(canvas, navigation);
        if (lensed && this.neutral != 0) {
            drawTabs(canvas, navigation);
        } else {
            super.dispatchDraw(canvas);
        }
        canvas.restoreToCount(tabs);
        drawEdge(canvas, navigation);
        canvas.restoreToCount(bar);
        if (lensed) {
            final Canvas content = this.lens.beginContent(canvas, this.lensBounds);
            try {
                drawUnderLens(content, navigation, press);
            } finally {
                this.lens.endContent(canvas, this.lensBounds, press);
            }
        }
        canvas.restoreToCount(shifted);
    }

    private void drawUnderLens(Canvas canvas, View navigation, float press) {
        final int surface = canvas.save();
        canvas.translate(navigation.getLeft(), navigation.getTop());
        this.lensInBar.set(this.lensBounds);
        this.lensInBar.offset(-navigation.getLeft(), -navigation.getTop());
        this.surface.drawInLens(canvas, this.lensInBar, press);
        canvas.restoreToCount(surface);
        this.indicator.draw(canvas);
        final int tabs = (this.accent != 0) ? canvas.saveLayer(null, this.accentPaint) : canvas.save();
        for (View item : this.tabs.items()) {
            final int save = canvas.save();
            if (magnifyUnderLens(canvas, item, press)) {
                canvas.translate(this.itemBounds.left, this.itemBounds.top);
                item.draw(canvas);
            }
            canvas.restoreToCount(save);
        }
        canvas.restoreToCount(tabs);
        if (badgeId() == 0 || this.accent == 0) {
            return;
        }
        for (View item : this.tabs.items()) {
            final int save = canvas.save();
            if (magnifyUnderLens(canvas, item, press)) {
                this.badges.draw(canvas, this, item, badgeId());
            }
            canvas.restoreToCount(save);
        }
    }

    private boolean magnifyUnderLens(Canvas canvas, View item, float press) {
        final Rect bounds = itemRect(item);
        if (item.getVisibility() != View.VISIBLE || bounds.right <= this.lensBounds.left
                || bounds.left >= this.lensBounds.right) {
            return false;
        }
        final float centred = Math.max(0f,
                1f - Math.abs(this.lensBounds.centerX() - bounds.exactCenterX()) / (bounds.width() / 2f));
        final float magnification = 1f + (LENS_MAGNIFICATION - 1f) * press * centred;
        canvas.scale(magnification, magnification, bounds.exactCenterX(), bounds.exactCenterY());
        return true;
    }

    private void drawSurface(Canvas canvas, View navigation, float press) {
        final int save = canvas.save();
        canvas.translate(navigation.getLeft(), navigation.getTop());
        this.surface.drawBehind(canvas, source(), navigation);
        this.surface.drawGlow(canvas, this.lensBounds.centerX() - navigation.getLeft(), press);
        canvas.restoreToCount(save);
    }

    private void drawEdge(Canvas canvas, View navigation) {
        final int save = canvas.save();
        canvas.translate(navigation.getLeft(), navigation.getTop());
        this.surface.drawEdge(canvas);
        canvas.restoreToCount(save);
    }

    private void clipToBar(Canvas canvas, View navigation) {
        canvas.translate(navigation.getLeft(), navigation.getTop());
        this.surface.clipToCapsule(canvas);
        canvas.translate(-navigation.getLeft(), -navigation.getTop());
    }

    private void drawTabs(Canvas canvas, View navigation) {
        final int save = canvas.saveLayer(navigation.getLeft(), navigation.getTop(), navigation.getRight(),
                navigation.getBottom(), this.neutralPaint);
        canvas.translate(navigation.getLeft(), navigation.getTop());
        navigation.draw(canvas);
        canvas.restoreToCount(save);
        if (badgeId() == 0) {
            return;
        }
        for (View item : this.tabs.items()) {
            this.badges.draw(canvas, this, item, badgeId());
        }
    }

    private void scaleBar(Canvas canvas, View navigation, float press) {
        final float scale = 1f + this.pressedBarGrowth / navigation.getWidth() * press;
        canvas.scale(scale, scale, (navigation.getLeft() + navigation.getRight()) / 2f,
                (navigation.getTop() + navigation.getBottom()) / 2f);
    }

    private float barShift(View navigation) {
        final float fraction = Math.max(-1f, Math.min(1f, this.indicator.dragOffset() / navigation.getWidth()));
        final float remaining = 1f - Math.abs(fraction);
        return this.rubberBand * Math.signum(fraction) * (1f - remaining * remaining);
    }

    private void readTabColors(View selected) {
        final View other = this.tabs.firstUnselected(selected);
        final int accent = (selected != null) ? this.tabs.labelColor(selected) : 0;
        final int neutral = (other != null) ? this.tabs.labelColor(other) : 0;
        setTabColors(accent, neutral);
    }

    void setTabColors(int accent, int neutral) {
        if (accent != this.accent) {
            this.accent = accent;
            this.accentPaint.setColorFilter(tabTint(accent));
            this.surface.setAccent(accent);
            updateIndicatorInk();
        }
        if (neutral != this.neutral) {
            this.neutral = neutral;
            this.neutralPaint.setColorFilter(tabTint(neutral));
        }
    }

    public float capsuleRadius() {
        return this.surface.cornerRadius();
    }

    public int accentTabColor() {
        return this.accent;
    }

    static ColorFilter tabTint(int color) {
        if (tintsTabsWithColorMatrix()) {
            return new ColorMatrixColorFilter(new float[] { 0f, 0f, 0f, 0f, Color.red(color), 0f, 0f, 0f, 0f,
                    Color.green(color), 0f, 0f, 0f, 0f, Color.blue(color), 0f, 0f, 0f, 1f, 0f });
        }
        return new PorterDuffColorFilter(color | Color.BLACK, PorterDuff.Mode.SRC_IN);
    }

    private static boolean tintsTabsWithColorMatrix() {
        return false;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        if (!this.enabled || isExpanded(getChildAt(0))) {
            return false;
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (!insideBar(event.getX(), event.getY())) {
                    this.activePointer = MotionEvent.INVALID_POINTER_ID;
                    return false;
                }
                this.activePointer = event.getPointerId(0);
                press(event.getX());
                return false;
            case MotionEvent.ACTION_MOVE:
                final int index = event.findPointerIndex(this.activePointer);
                if (index < 0 || this.dragging || !this.dragsIndicator
                        || Math.abs(event.getX(index) - this.downX) <= this.touchSlop) {
                    return false;
                }
                this.dragging = true;
                getParent().requestDisallowInterceptTouchEvent(true);
                follow(event.getX(index));
                return true;
            case MotionEvent.ACTION_UP:
                final View tapped = this.hoveredItem;
                release();
                if (tapped != null && insideBar(event.getX(), event.getY()) && tapped == itemAt(event.getX())
                        && !longPressed(tapped, event)) {
                    await(tapped);
                }
                return false;
            case MotionEvent.ACTION_CANCEL:
                release();
                return false;
            default:
                return false;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!this.enabled || isExpanded(getChildAt(0))) {
            return super.onTouchEvent(event);
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (!insideBar(event.getX(), event.getY())) {
                    return false;
                }
                this.activePointer = event.getPointerId(0);
                press(event.getX());
                return true;
            case MotionEvent.ACTION_MOVE:
                final int index = event.findPointerIndex(this.activePointer);
                if (index >= 0 && this.dragsIndicator) {
                    this.dragging |= Math.abs(event.getX(index) - this.downX) > this.touchSlop;
                    follow(event.getX(index));
                }
                return true;
            case MotionEvent.ACTION_POINTER_UP:
                if (event.getPointerId(event.getActionIndex()) == this.activePointer) {
                    release();
                }
                return true;
            case MotionEvent.ACTION_UP:
                final boolean tracked = event.getPointerId(event.getActionIndex()) == this.activePointer;
                final boolean dragged = this.dragging;
                final View switched = this.switchedItem;
                final View item = tracked ? releasedItem(event.getX(), event.getY()) : null;
                release();
                if (item != null && !(dragged && (item == this.selected || item == switched))) {
                    open(item);
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                release();
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    private static boolean longPressed(View item, MotionEvent event) {
        return item.isLongClickable()
                && event.getEventTime() - event.getDownTime() >= ViewConfiguration.getLongPressTimeout();
    }

    private View releasedItem(float x, float y) {
        if (this.dragging) {
            return nearestItem(x);
        }
        return insideBar(x, y) ? itemAt(x) : null;
    }

    private boolean insideBar(float x, float y) {
        final View navigation = getChildAt(0);
        return navigation != null && x >= navigation.getLeft() && x < navigation.getRight() && y >= navigation.getTop()
                && y < navigation.getBottom();
    }

    private void press(float x) {
        this.downX = x;
        this.pressed = true;
        this.dragging = false;
        final View item = itemAt(x);
        this.hoveredItem = item;
        if (item != null) {
            this.indicator.slideTo(boundsOf(item));
        }
        this.indicator.press();
    }

    private void follow(float x) {
        final RectF target = this.indicator.target();
        final float half = target.width() / 2f;
        final View navigation = getChildAt(0);
        final float center = Math.max(navigation.getLeft() + this.indicatorInset + half,
                Math.min(navigation.getRight() - this.indicatorInset - half, x));
        this.indicatorBounds.set(center - half, target.top, center + half, target.bottom);
        this.indicator.slideTo(this.indicatorBounds);
        if (this.dragging) {
            this.indicator.dragBy(x - this.downX);
            hoverOver(nearestItem(x));
        }
    }

    RectF indicatorTarget() {
        return this.indicator.target();
    }

    void setSwitchesWhileDragging(boolean switchesWhileDragging) {
        this.switchesWhileDragging = switchesWhileDragging;
    }

    private void open(View item) {
        await(item);
        item.performClick();
    }

    private void await(View item) {
        if (item.getTag() == ACTION_ITEM) {
            return;
        }
        this.awaitedUntil = SystemClock.uptimeMillis() + SELECTION_WAIT_MS;
        postInvalidateDelayed(SELECTION_WAIT_MS);
    }

    private void hoverOver(View item) {
        if (item == null || item == this.hoveredItem) {
            return;
        }
        this.hoveredItem = item;
        if (this.ticksOnTabCrossing) {
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
        if (this.switchesWhileDragging) {
            switchTo(item);
        }
    }

    private void switchTo(View item) {
        final View current = (this.switchedItem != null) ? this.switchedItem : this.selected;
        if (item == current || item.getTag() == ACTION_ITEM) {
            return;
        }
        this.switchedItem = item;
        open(item);
    }

    private void release() {
        this.activePointer = MotionEvent.INVALID_POINTER_ID;
        this.pressed = false;
        this.dragging = false;
        this.hoveredItem = null;
        this.switchedItem = null;
        this.indicator.release();
        invalidate();
    }

    private View itemAt(float x) {
        for (View item : this.tabs.items()) {
            final Rect bounds = itemRect(item);
            if (x >= bounds.left && x < bounds.right) {
                return item;
            }
        }
        return null;
    }

    private View nearestItem(float x) {
        View nearest = null;
        float nearestDistance = Float.MAX_VALUE;
        for (View item : this.tabs.items()) {
            final Rect bounds = itemRect(item);
            final float distance = Math.max(0f, Math.max(bounds.left - x, x - (bounds.right - 1)));
            if (distance < nearestDistance) {
                nearest = item;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    private RectF boundsOf(View item) {
        final Rect bounds = itemRect(item);
        final View navigation = getChildAt(0);
        final float top = navigation.getTop() + this.indicatorInset;
        final float bottom = navigation.getBottom() - this.indicatorInset;
        final float radius = (bottom - top) / 2f;
        final float centerX = bounds.exactCenterX();
        final float centerY = (top + bottom) / 2f;
        float halfWidth = radius * MIN_INDICATOR_ASPECT;
        halfWidth = Math.max(halfWidth, halfWidthFor(this.tabs.icon(item), centerX, centerY, radius));
        halfWidth = Math.max(halfWidth, halfWidthFor(this.tabs.label(item), centerX, centerY, radius));
        halfWidth = Math.min(halfWidth, bounds.width() / 2f);
        final float left = Math.max(navigation.getLeft() + this.indicatorInset, centerX - halfWidth);
        final float right = Math.min(navigation.getRight() - this.indicatorInset, centerX + halfWidth);
        this.indicatorBounds.set(left, top, right, bottom);
        return this.indicatorBounds;
    }

    private float halfWidthFor(View content, float centerX, float centerY, float radius) {
        if (content == null) {
            return 0f;
        }
        content.getDrawingRect(this.contentBounds);
        offsetDescendantRectToMyCoords(content, this.contentBounds);
        final float reach = Math.max(Math.abs(this.contentBounds.left - centerX),
                Math.abs(this.contentBounds.right - centerX)) + this.indicatorPadding;
        final float rise = Math.min(radius,
                Math.max(Math.abs(this.contentBounds.top - centerY), Math.abs(this.contentBounds.bottom - centerY)));
        return reach + radius - (float) Math.sqrt(radius * radius - rise * rise);
    }

    void setSource(View source) {
        this.source = source;
    }

    private Rect itemRect(View item) {
        item.getDrawingRect(this.itemBounds);
        offsetDescendantRectToMyCoords(item, this.itemBounds);
        return this.itemBounds;
    }

    private View source() {
        if (this.source == null || !this.source.isAttachedToWindow()) {
            this.source = getRootView().findViewById(sourceId());
        }
        return this.source;
    }

    private void moveBackgroundToTint(View navigation) {
        final Drawable background = navigation.getBackground();
        if (background != null && background != this.rippleReceiver) {
            final Drawable fill = background.mutate();
            if (fill instanceof GradientDrawable shape) {
                shape.setStroke(0, Color.TRANSPARENT);
            }
            this.surface.setTint(fill);
            navigation.setBackground(this.rippleReceiver);
        }
    }

}
