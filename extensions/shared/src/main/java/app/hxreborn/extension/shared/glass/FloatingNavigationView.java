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
package app.hxreborn.extension.shared.glass;

import java.util.List;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import app.hxreborn.extension.shared.dimensions.Dimensions;

public final class FloatingNavigationView extends FrameLayout implements ViewTreeObserver.OnPreDrawListener {

    private static final int DEFAULT_BLUR_STRENGTH_DP = 7;

    private static final int DEFAULT_TINT_ALPHA = 150;

    private static final int INDICATOR_INSET_DP = 4;

    private static final int INDICATOR_PADDING_DP = 8;

    private static final int BUTTON_SLOT_DP = 40;

    private static final int ITEM_GAP_DP = 8;

    private static final int MINIMUM_TOUCH_DP = 48;

    private static final int MAX_BAR_WIDTH_DP = 480;

    private static final float MIN_INDICATOR_ASPECT = 1.6f;

    private static final Object ACTION_ITEM = new Object();

    private static final long SWITCH_RETRY_MS = 250;

    private final GlassSurface surface;

    private final TabIndicator indicator;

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

    private final Rect contentBounds = new Rect();

    private final RectF indicatorBounds = new RectF();

    private final ViewTreeObserver.OnScrollChangedListener scrollListener = this::invalidate;

    private final Drawable rippleReceiver = new ColorDrawable(Color.TRANSPARENT);

    private View source;

    private float downX;

    private boolean pressed;

    private boolean dragging;

    private View pressedItem;

    private View switchedItem;

    private long switchedAt;

    private int activePointer = MotionEvent.INVALID_POINTER_ID;

    private final boolean enabled;

    private final boolean dragsIndicator;

    private final float minimumTouch;

    private boolean hiddenByBar;

    public FloatingNavigationView(Context context, AttributeSet attributes) {
        this(context, attributes, isEnabled(context));
    }

    FloatingNavigationView(Context context, AttributeSet attributes, boolean enabled) {
        super(context, attributes);
        this.enabled = enabled;
        this.dragsIndicator = dragsIndicator();
        this.minimumTouch = Dimensions.dpExact(context, MINIMUM_TOUCH_DP);
        setWillNotDraw(!this.enabled);
        this.surface = new GlassSurface(context, blurStrengthDp(context));
        this.indicator = new TabIndicator(this, this.surface.indicatorInk());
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
        this.heightFraction = FloatingBarSetting.fraction(FloatingBarSetting.HEIGHT.value(context));
        this.widthFraction = FloatingBarSetting.WIDTH.fractionOfRange(FloatingBarSetting.WIDTH.value(context));
        this.bottomMargin = Math.round(Dimensions.dpExact(context, FloatingBarSetting.BOTTOM_MARGIN.value(context)));
        this.buttonSpacing = Dimensions.dpExact(context, FloatingBarSetting.BUTTON_SPACING.value(context));
        this.surface.setBlurStrengthDp(blurStrengthDp(context));
        this.surface.setEdgeStrength(FloatingBarSetting.fraction(FloatingBarSetting.EDGE.value(context)));
        this.surface.setTintAlpha(tintAlpha(context));
    }

    private static boolean isEnabled(Context context) {
        return true;
    }

    private static boolean dragsIndicator() {
        return true;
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
        this.indicator.cancel();
        this.source = null;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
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
        if (navigation == null) {
            return true;
        }
        moveBackgroundToTint(navigation);
        if (hideWithNavigation(navigation)) {
            return true;
        }
        final View selected = this.tabs.refresh(navigation);
        if (this.tabs.showSelection(this.labelsMode, selected)) {
            return false;
        }
        if (!this.pressed && !this.dragging) {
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
        if (hide && getVisibility() == View.VISIBLE) {
            this.hiddenByBar = true;
            setVisibility(View.INVISIBLE);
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
        if (!this.enabled || navigation == null) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            return;
        }
        int baseHeight = MeasureSpec.getSize(heightMeasureSpec);
        if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.EXACTLY) {
            measureChild(navigation, widthMeasureSpec, heightMeasureSpec);
            baseHeight = navigation.getMeasuredHeight();
        }
        final int width = MeasureSpec.getSize(widthMeasureSpec);
        this.tabs.refresh(navigation);
        final int count = this.tabs.items().size();
        final int minimumWidth = Math.min(width,
                Math.round(count * Math.max(this.minimumTouch, widestItem() + this.itemGap) + 2 * this.indicatorInset));
        final int fullWidth = Math.max(minimumWidth, Math.min(width, Math.round(this.maxBarWidth)));
        int barWidth = minimumWidth + Math.round((fullWidth - minimumWidth) * this.widthFraction);
        if (this.buttonSpacing > 0 && count > 0) {
            barWidth = Math.min(barWidth, Math.round(count * (this.buttonSlot + this.buttonSpacing)));
        }
        barWidth = Math.max(barWidth, minimumWidth);
        navigation.measure(MeasureSpec.makeMeasureSpec(barWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        final int contentHeight = Math.max(Math.min(navigation.getMeasuredHeight(), baseHeight),
                Math.round(this.minimumTouch));
        final int barHeight = Math.max(Math.round(baseHeight * this.heightFraction), contentHeight);
        navigation.measure(MeasureSpec.makeMeasureSpec(barWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(barHeight, MeasureSpec.EXACTLY));
        int height = barHeight + this.bottomMargin;
        if (MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.AT_MOST) {
            height = Math.min(height, MeasureSpec.getSize(heightMeasureSpec));
        }
        setMeasuredDimension(width, height);
    }

    private int widestItem() {
        final int unspecified = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
        int widest = 0;
        for (View item : this.tabs.items()) {
            if (item.getVisibility() != View.GONE) {
                item.measure(unspecified, unspecified);
                widest = Math.max(widest, item.getMeasuredWidth());
            }
        }
        return widest;
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        final View navigation = getChildAt(0);
        if (!this.enabled || navigation == null) {
            super.onLayout(changed, left, top, right, bottom);
            return;
        }
        final int barLeft = (getMeasuredWidth() - navigation.getMeasuredWidth()) / 2;
        navigation.layout(barLeft, 0, barLeft + navigation.getMeasuredWidth(), navigation.getMeasuredHeight());
        this.surface.setSize(navigation.getWidth(), navigation.getHeight());
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        final View navigation = getChildAt(0);
        if (!this.enabled || navigation == null || navigation.getWidth() <= 0 || navigation.getHeight() <= 0) {
            super.dispatchDraw(canvas);
            return;
        }
        int save = canvas.save();
        canvas.translate(navigation.getLeft(), navigation.getTop());
        this.surface.drawBehind(canvas, source(), navigation);
        canvas.restoreToCount(save);
        this.indicator.draw(canvas);
        super.dispatchDraw(canvas);
        save = canvas.save();
        canvas.translate(navigation.getLeft(), navigation.getTop());
        this.surface.drawEdge(canvas);
        canvas.restoreToCount(save);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        if (!this.enabled || !this.dragsIndicator) {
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
                if (index < 0 || this.dragging || Math.abs(event.getX(index) - this.downX) <= this.touchSlop) {
                    return false;
                }
                this.dragging = true;
                getParent().requestDisallowInterceptTouchEvent(true);
                follow(event.getX(index));
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                this.pressed = false;
                this.activePointer = MotionEvent.INVALID_POINTER_ID;
                return false;
            default:
                return false;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!this.enabled || !this.dragsIndicator) {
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
                if (index >= 0) {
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
                final View item = tracked ? releasedItem(event.getX(), event.getY()) : null;
                final boolean shown = item != null && item == this.switchedItem && item == selectedItem();
                release();
                if (item != null && !shown) {
                    item.performClick();
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                release();
                return true;
            default:
                return super.onTouchEvent(event);
        }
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
        this.switchedItem = null;
        final View item = itemAt(x);
        this.pressedItem = item;
        if (item != null) {
            this.indicator.slideTo(boundsOf(item));
        }
    }

    private void follow(float x) {
        final RectF target = this.indicator.target();
        final float half = target.width() / 2f;
        final View navigation = getChildAt(0);
        final float center = Math.max(navigation.getLeft() + this.indicatorInset + half,
                Math.min(navigation.getRight() - this.indicatorInset - half, x));
        this.indicatorBounds.set(center - half, target.top, center + half, target.bottom);
        this.indicator.jumpTo(this.indicatorBounds);
        if (this.dragging) {
            switchTo(nearestItem(x));
        }
    }

    private void switchTo(View item) {
        if (item == null || item.getTag() == ACTION_ITEM || item == selectedItem()) {
            return;
        }
        if (this.switchedItem == null && item == this.pressedItem) {
            return;
        }
        final long now = SystemClock.uptimeMillis();
        if (item == this.switchedItem && now - this.switchedAt < SWITCH_RETRY_MS) {
            return;
        }
        this.switchedItem = item;
        this.switchedAt = now;
        item.performClick();
    }

    private View selectedItem() {
        final View navigation = getChildAt(0);
        return (navigation != null) ? this.tabs.refresh(navigation) : null;
    }

    private void release() {
        this.activePointer = MotionEvent.INVALID_POINTER_ID;
        this.pressed = false;
        this.dragging = false;
        this.pressedItem = null;
        this.switchedItem = null;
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
