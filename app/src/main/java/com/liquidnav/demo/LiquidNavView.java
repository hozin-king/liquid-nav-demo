package com.liquidnav.demo;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/** Self-contained Canvas recreation of the three dialer navigation bars. */
public class LiquidNavView extends View {
    private static final int SECTION_COUNT = 3;
    private static final int ITEM_COUNT = 3;
    private static final String[] TITLES = {"ColorOS 17", "OneUI 9", "iOS 27"};
    private static final String[][] LABELS = {
            {"Calls", "Contacts", "Data services"},
            {"Keypad", "Recents", "Contacts"},
            {"Llamadas", "Contactos", "Teclado"}
    };

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private final RectF[] bars = new RectF[SECTION_COUNT];
    private final RectF[] sideButtons = new RectF[SECTION_COUNT];
    private final int[] selected = {0, 0, 2};
    private final float[] indicator = {0f, 0f, 2f};
    private final float[] indicatorVelocity = new float[SECTION_COUNT];
    private final float[] sideScaleX = {1f, 1f, 1f};
    private final float[] sideScaleY = {1f, 1f, 1f};
    private final float[] sideVelocityX = new float[SECTION_COUNT];
    private final float[] sideVelocityY = new float[SECTION_COUNT];

    private int activeSection = -1;
    private int activeSide = -1;
    private boolean dragging;
    private boolean draggingMoved;
    private long lastTouchTime;
    private long lastFrameTime;

    public LiquidNavView(Context context) { super(context); init(); }
    public LiquidNavView(Context context, AttributeSet attrs) { super(context, attrs); init(); }
    public LiquidNavView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr); init();
    }

    private void init() {
        setClickable(true);
        setFocusable(true);
        textPaint.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < SECTION_COUNT; i++) {
            bars[i] = new RectF();
            sideButtons[i] = new RectF();
        }
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(resolveSize(Math.round(dp(430)), widthMeasureSpec),
                resolveSize(Math.round(dp(590)), heightMeasureSpec));
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        layoutBars(w, h);
    }

    private void layoutBars(int width, int height) {
        float side = dp(56), gap = dp(10), barHeight = dp(66);
        float maxGroup = Math.min(dp(500), width - dp(24));
        float barWidth = Math.max(dp(230), maxGroup - side - gap);
        float groupLeft = (width - (barWidth + gap + side)) / 2f;
        float top = Math.max(dp(8), (height - dp(590)) / 2f);
        for (int i = 0; i < SECTION_COUNT; i++) {
            float barTop = top + i * dp(196) + dp(58);
            if (i == 1) {
                float oneWidth = Math.min(maxGroup, barWidth + dp(34));
                bars[i].set((width - oneWidth) / 2f, barTop,
                        (width + oneWidth) / 2f, barTop + barHeight);
                sideButtons[i].setEmpty();
            } else {
                bars[i].set(groupLeft, barTop, groupLeft + barWidth, barTop + barHeight);
                sideButtons[i].set(groupLeft + barWidth + gap, barTop + dp(5),
                        groupLeft + barWidth + gap + side, barTop + dp(5) + side);
            }
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (bars[0].isEmpty()) layoutBars(getWidth(), getHeight());
        stepPhysics();
        drawBackground(canvas);
        for (int section = 0; section < SECTION_COUNT; section++) {
            drawTitle(canvas, section);
            drawBar(canvas, section);
            if (section != 1) drawSideButton(canvas, section);
        }
        if (needsAnimation()) postInvalidateOnAnimation();
    }

    private void resetPaint() {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setAlpha(255);
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawBackground(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        resetPaint();
        paint.setShader(new LinearGradient(0, 0, w, h,
                new int[]{Color.rgb(238, 246, 255), Color.rgb(250, 243, 255),
                        Color.rgb(255, 244, 235)}, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        // Large soft colour fields behind the glass so translucency/refraction reads.
        blob(canvas, w * 0.16f, h * 0.24f, dp(190), Color.argb(150, 125, 190, 255));
        blob(canvas, w * 0.88f, h * 0.34f, dp(175), Color.argb(145, 255, 170, 120));
        blob(canvas, w * 0.22f, h * 0.55f, dp(180), Color.argb(130, 170, 150, 255));
        blob(canvas, w * 0.84f, h * 0.68f, dp(190), Color.argb(135, 120, 225, 205));
        blob(canvas, w * 0.30f, h * 0.88f, dp(175), Color.argb(125, 255, 155, 190));
        blob(canvas, w * 0.90f, h * 0.94f, dp(160), Color.argb(120, 130, 175, 255));
        // Saturated ribbons crossing behind each bar: visible through the glass.
        int[][] ribbon = {{70, 150, 255}, {150, 110, 255}, {0, 170, 220}};
        for (int i = 0; i < SECTION_COUNT; i++) {
            RectF bar = bars[i];
            resetPaint();
            paint.setShader(new LinearGradient(bar.left - dp(30), 0, bar.right + dp(70), 0,
                    new int[]{Color.argb(0, ribbon[i][0], ribbon[i][1], ribbon[i][2]),
                            Color.argb(165, ribbon[i][0], ribbon[i][1], ribbon[i][2]),
                            Color.argb(150, 255, 140, 90),
                            Color.argb(0, 255, 140, 90)}, null, Shader.TileMode.CLAMP));
            rect.set(bar.left - dp(34), bar.top + dp(16), bar.right + dp(74), bar.bottom - dp(8));
            canvas.drawRoundRect(rect, dp(28), dp(28), paint);
        }
        resetPaint();
    }

    private void blob(Canvas canvas, float cx, float cy, float radius, int color) {
        resetPaint();
        int transparent = Color.argb(0, Color.red(color), Color.green(color), Color.blue(color));
        paint.setShader(new RadialGradient(cx, cy, radius,
                new int[]{color, transparent}, new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, radius, paint);
        resetPaint();
    }

    private void drawTitle(Canvas canvas, int section) {
        textPaint.setAlpha(255);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextSize(dp(24));
        textPaint.setColor(Color.rgb(17, 17, 18));
        canvas.drawText(TITLES[section], getWidth() / 2f, bars[section].top - dp(22), textPaint);
    }

    private void drawBar(Canvas canvas, int section) {
        RectF bar = bars[section];
        float radius = bar.height() / 2f;
        // Layered soft drop shadow.
        for (int i = 5; i >= 1; i--) {
            resetPaint();
            paint.setColor(Color.argb(10 + (5 - i) * 7, 35, 45, 80));
            rect.set(bar.left - dp(i * 0.7f), bar.top + dp(4 + i * 1.6f),
                    bar.right + dp(i * 0.7f), bar.bottom + dp(4 + i * 1.6f));
            canvas.drawRoundRect(rect, radius, radius, paint);
        }
        // Frosted translucent body: colour behind shows through.
        resetPaint();
        paint.setShader(new LinearGradient(bar.left, bar.top, bar.right, bar.bottom,
                new int[]{Color.argb(168, 255, 255, 255), Color.argb(104, 255, 255, 255),
                        Color.argb(128, 225, 238, 255), Color.argb(150, 255, 255, 255)},
                new float[]{0f, 0.38f, 0.72f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(bar, radius, radius, paint);
        // Pseudo-blur frost: stacked translucent veils.
        for (int i = 0; i < 3; i++) {
            resetPaint();
            paint.setColor(Color.argb(26, 255, 255, 255));
            rect.set(bar.left + dp(2 + i), bar.top + dp(2 + i),
                    bar.right - dp(2 + i), bar.bottom - dp(2 + i));
            canvas.drawRoundRect(rect, radius - dp(2 + i), radius - dp(2 + i), paint);
        }
        // Specular highlight across the upper half, clipped to the capsule.
        canvas.save();
        path.reset(); path.addRoundRect(bar, radius, radius, Path.Direction.CW);
        canvas.clipPath(path);
        resetPaint();
        paint.setShader(new LinearGradient(0, bar.top, 0, bar.centerY() + dp(8),
                Color.argb(190, 255, 255, 255), Color.argb(0, 255, 255, 255),
                Shader.TileMode.CLAMP));
        rect.set(bar.left, bar.top, bar.right, bar.centerY() + dp(8));
        canvas.drawRect(rect, paint);
        // Inner shadow along the bottom.
        resetPaint();
        paint.setShader(new LinearGradient(0, bar.bottom - dp(22), 0, bar.bottom,
                Color.argb(0, 40, 55, 90), Color.argb(74, 40, 55, 90),
                Shader.TileMode.CLAMP));
        rect.set(bar.left, bar.bottom - dp(22), bar.right, bar.bottom);
        canvas.drawRect(rect, paint);
        // Diagonal sheen.
        resetPaint();
        paint.setShader(new LinearGradient(bar.left, bar.bottom, bar.right, bar.top,
                new int[]{Color.argb(0, 255, 255, 255), Color.argb(52, 255, 255, 255),
                        Color.argb(0, 255, 255, 255)}, new float[]{0.25f, 0.5f, 0.75f},
                Shader.TileMode.CLAMP));
        canvas.drawRect(bar, paint);
        canvas.restore();
        // Refraction rim: bright outer edge + faint chromatic inner edges.
        resetPaint();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1.4f));
        paint.setColor(Color.argb(225, 255, 255, 255));
        canvas.drawRoundRect(bar, radius, radius, paint);
        paint.setStrokeWidth(dp(1f));
        paint.setColor(Color.argb(90, 120, 220, 255));
        rect.set(bar.left + dp(1.6f), bar.top + dp(1.6f), bar.right - dp(1.6f), bar.bottom - dp(1.6f));
        canvas.drawRoundRect(rect, radius - dp(1.6f), radius - dp(1.6f), paint);
        paint.setColor(Color.argb(70, 255, 150, 200));
        rect.set(bar.left + dp(3f), bar.top + dp(3f), bar.right - dp(3f), bar.bottom - dp(3f));
        canvas.drawRoundRect(rect, radius - dp(3f), radius - dp(3f), paint);

        drawIndicator(canvas, section);
        float segment = bar.width() / ITEM_COUNT;
        for (int item = 0; item < ITEM_COUNT; item++) {
            float cx = bar.left + segment * (item + 0.5f);
            float distance = Math.abs(indicator[section] - item);
            float magnification = 1f + 0.13f * (float) Math.exp(-2.6f * distance * distance);
            boolean isSelected = selected[section] == item;
            int color = section == 2 && isSelected ? Color.rgb(0, 110, 240)
                    : isSelected ? Color.rgb(12, 14, 20) : Color.rgb(48, 52, 62);
            canvas.save();
            canvas.translate(cx, bar.centerY() - dp(2));
            canvas.scale(magnification, magnification);
            canvas.translate(-cx, -(bar.centerY() - dp(2)));
            drawIcon(canvas, section, item, cx, bar.top + dp(23), color);
            textPaint.setAlpha(255);
            textPaint.setTypeface(Typeface.create(Typeface.DEFAULT,
                    isSelected ? Typeface.BOLD : Typeface.NORMAL));
            float size = dp(12f);
            textPaint.setTextSize(size);
            String label = LABELS[section][item];
            float maxWidth = segment - dp(10);
            float measured = textPaint.measureText(label);
            if (measured > maxWidth) textPaint.setTextSize(size * maxWidth / measured);
            textPaint.setColor(color);
            canvas.drawText(label, cx, bar.bottom - dp(10), textPaint);
            canvas.restore();
            if (section == 2 && item == 0) drawBadge(canvas, cx + dp(15), bar.top + dp(13));
        }
        resetPaint();
    }

    private void drawIndicator(Canvas canvas, int section) {
        RectF bar = bars[section];
        float segment = bar.width() / ITEM_COUNT;
        float speed = Math.abs(indicatorVelocity[section]);
        float stretch = dragging && activeSection == section
                ? 1f + Math.min(0.52f, speed * 0.15f)
                : 1f + Math.min(0.30f, speed * 0.09f);
        float width = (segment - dp(8)) * stretch;
        float height = (bar.height() - dp(8)) / (1f + (stretch - 1f) * 0.36f);
        float cx = clamp(bar.left + segment * (indicator[section] + 0.5f),
                bar.left + width / 2f + dp(3), bar.right - width / 2f - dp(3));
        RectF lens = new RectF(cx - width / 2f, bar.centerY() - height / 2f,
                cx + width / 2f, bar.centerY() + height / 2f);
        float radius = height / 2f;
        // Contact shadow under the lens.
        for (int i = 3; i >= 1; i--) {
            resetPaint();
            paint.setColor(Color.argb(16 + (3 - i) * 12, 30, 40, 75));
            rect.set(lens.left - dp(i * 0.6f), lens.top + dp(3 + i * 1.4f),
                    lens.right + dp(i * 0.6f), lens.bottom + dp(3 + i * 1.4f));
            canvas.drawRoundRect(rect, radius, radius, paint);
        }
        // Convex lens body: bright core upper-left, deeper translucent edges.
        resetPaint();
        paint.setShader(new RadialGradient(lens.left + width * 0.34f, lens.top + height * 0.22f,
                Math.max(width, height) * 0.85f,
                new int[]{Color.argb(196, 255, 255, 255), Color.argb(118, 235, 245, 255),
                        Color.argb(92, 180, 205, 235), Color.argb(132, 255, 255, 255)},
                new float[]{0f, 0.42f, 0.78f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(lens, radius, radius, paint);
        canvas.save();
        path.reset(); path.addRoundRect(lens, radius, radius, Path.Direction.CW);
        canvas.clipPath(path);
        // Top specular dome.
        resetPaint();
        paint.setShader(new RadialGradient(cx - width * 0.16f, lens.top + dp(2), width * 0.55f,
                Color.argb(215, 255, 255, 255), Color.argb(0, 255, 255, 255),
                Shader.TileMode.CLAMP));
        rect.set(lens.left, lens.top, lens.right, lens.centerY() + dp(4));
        canvas.drawRect(rect, paint);
        // Bottom inner shadow + caustic bounce light.
        resetPaint();
        paint.setShader(new LinearGradient(0, lens.bottom - dp(18), 0, lens.bottom,
                Color.argb(0, 45, 65, 110), Color.argb(66, 45, 65, 110),
                Shader.TileMode.CLAMP));
        rect.set(lens.left, lens.bottom - dp(18), lens.right, lens.bottom);
        canvas.drawRect(rect, paint);
        resetPaint();
        paint.setColor(Color.argb(120, 255, 255, 255));
        rect.set(lens.left + width * 0.22f, lens.bottom - dp(6),
                lens.left + width * 0.78f, lens.bottom - dp(3.4f));
        canvas.drawRoundRect(rect, dp(2), dp(2), paint);
        canvas.restore();
        // Bright refraction rim and chromatic fringe.
        resetPaint();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1.5f));
        paint.setColor(Color.argb(235, 255, 255, 255));
        canvas.drawRoundRect(lens, radius, radius, paint);
        paint.setStrokeWidth(dp(1f));
        paint.setColor(Color.argb(105, 110, 215, 255));
        rect.set(lens.left + dp(1.8f), lens.top + dp(1.8f),
                lens.right - dp(1.8f), lens.bottom - dp(1.8f));
        canvas.drawRoundRect(rect, radius - dp(1.8f), radius - dp(1.8f), paint);
        // Specular streak.
        paint.setStrokeWidth(dp(2.4f));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(Color.argb(190, 255, 255, 255));
        canvas.drawLine(lens.left + width * 0.20f, lens.top + dp(6),
                lens.left + width * 0.52f, lens.top + dp(6), paint);
        resetPaint();
    }

    private void drawSideButton(Canvas canvas, int section) {
        RectF button = sideButtons[section];
        canvas.save();
        canvas.translate(button.centerX(), button.centerY());
        canvas.scale(sideScaleX[section], sideScaleY[section]);
        canvas.translate(-button.centerX(), -button.centerY());
        float r = button.width() / 2f;
        for (int i = 4; i >= 1; i--) {
            resetPaint();
            paint.setColor(Color.argb(12 + (4 - i) * 9, 35, 45, 80));
            canvas.drawCircle(button.centerX(), button.centerY() + dp(3 + i * 1.5f),
                    r + dp(i * 0.6f), paint);
        }
        if (section == 0) {
            resetPaint();
            paint.setShader(new RadialGradient(button.left + r * 0.65f, button.top + r * 0.45f,
                    r * 1.55f,
                    new int[]{Color.rgb(255, 178, 84), Color.rgb(255, 116, 18),
                            Color.rgb(242, 82, 0)},
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(button.centerX(), button.centerY(), r, paint);
            // Gloss dome + rim.
            resetPaint();
            paint.setShader(new RadialGradient(button.centerX() - r * 0.3f,
                    button.top + dp(3), r * 0.95f,
                    Color.argb(170, 255, 255, 255), Color.argb(0, 255, 255, 255),
                    Shader.TileMode.CLAMP));
            rect.set(button.left, button.top, button.right, button.centerY() + dp(3));
            canvas.save();
            path.reset(); path.addCircle(button.centerX(), button.centerY(), r, Path.Direction.CW);
            canvas.clipPath(path);
            canvas.drawRect(rect, paint);
            canvas.restore();
            resetPaint();
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1.3f));
            paint.setColor(Color.argb(150, 255, 220, 180));
            canvas.drawCircle(button.centerX(), button.centerY(), r - dp(0.7f), paint);
            drawKeypadDots(canvas, button.centerX(), button.centerY(), dp(16), Color.WHITE);
        } else {
            resetPaint();
            paint.setShader(new RadialGradient(button.left + r * 0.6f, button.top + r * 0.4f,
                    r * 1.6f,
                    new int[]{Color.argb(190, 255, 255, 255), Color.argb(112, 240, 248, 255),
                            Color.argb(140, 205, 225, 245)},
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(button.centerX(), button.centerY(), r, paint);
            resetPaint();
            paint.setShader(new RadialGradient(button.centerX() - r * 0.3f,
                    button.top + dp(3), r * 0.95f,
                    Color.argb(200, 255, 255, 255), Color.argb(0, 255, 255, 255),
                    Shader.TileMode.CLAMP));
            rect.set(button.left, button.top, button.right, button.centerY() + dp(3));
            canvas.save();
            path.reset(); path.addCircle(button.centerX(), button.centerY(), r, Path.Direction.CW);
            canvas.clipPath(path);
            canvas.drawRect(rect, paint);
            canvas.restore();
            resetPaint();
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1.4f));
            paint.setColor(Color.argb(230, 255, 255, 255));
            canvas.drawCircle(button.centerX(), button.centerY(), r - dp(0.7f), paint);
            paint.setStrokeWidth(dp(1f));
            paint.setColor(Color.argb(90, 120, 220, 255));
            canvas.drawCircle(button.centerX(), button.centerY(), r - dp(2.2f), paint);
            drawSearch(canvas, button.centerX(), button.centerY(), Color.rgb(20, 24, 34));
        }
        canvas.restore();
        resetPaint();
    }

    private void drawBadge(Canvas canvas, float cx, float cy) {
        resetPaint();
        paint.setColor(Color.rgb(255, 59, 48));
        canvas.drawCircle(cx, cy, dp(8), paint);
        textPaint.setAlpha(255);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextSize(dp(10));
        textPaint.setColor(Color.WHITE);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        canvas.drawText("1", cx, cy - (fm.ascent + fm.descent) / 2f, textPaint);
    }

    private void drawIcon(Canvas canvas, int section, int item, float cx, float cy, int color) {
        resetPaint();
        canvas.save();
        canvas.translate(cx, cy);
        canvas.scale(0.74f, 0.74f);
        canvas.translate(-cx, -cy);
        paint.setColor(color);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        if (section == 0) {
            if (item == 0) drawPhone(canvas, cx, cy, color, false);
            else if (item == 1) drawContacts(canvas, cx, cy, color, true);
            else drawHome(canvas, cx, cy, color);
        } else if (section == 1) {
            if (item == 0) drawKeypadDots(canvas, cx, cy, dp(19), color);
            else if (item == 1) drawPhone(canvas, cx, cy, color, true);
            else drawContacts(canvas, cx, cy, color, false);
        } else {
            if (item == 0) drawHistory(canvas, cx, cy, color);
            else if (item == 1) drawContacts(canvas, cx, cy, color, false);
            else drawKeypadDots(canvas, cx, cy, dp(19), color);
        }
        canvas.restore();
        resetPaint();
    }

    private void drawPhone(Canvas canvas, float cx, float cy, int color, boolean outgoing) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2.5f));
        paint.setColor(color);
        path.reset();
        path.moveTo(cx - dp(10), cy - dp(8));
        path.cubicTo(cx - dp(5), cy - dp(13), cx - dp(1), cy - dp(10), cx + dp(1), cy - dp(4));
        path.cubicTo(cx + dp(2), cy, cx - dp(1), cy + dp(2), cx - dp(4), cy + dp(3));
        path.cubicTo(cx - dp(1), cy + dp(8), cx + dp(4), cy + dp(11), cx + dp(8), cy + dp(8));
        path.cubicTo(cx + dp(13), cy + dp(5), cx + dp(14), cy + dp(10), cx + dp(10), cy + dp(13));
        path.cubicTo(cx + dp(3), cy + dp(16), cx - dp(11), cy + dp(7), cx - dp(13), cy - dp(2));
        path.cubicTo(cx - dp(14), cy - dp(6), cx - dp(12), cy - dp(7), cx - dp(10), cy - dp(8));
        canvas.drawPath(path, paint);
        if (outgoing) {
            canvas.drawLine(cx + dp(5), cy - dp(12), cx + dp(14), cy - dp(12), paint);
            canvas.drawLine(cx + dp(14), cy - dp(12), cx + dp(14), cy - dp(3), paint);
            canvas.drawLine(cx + dp(14), cy - dp(12), cx + dp(6), cy - dp(4), paint);
        }
    }

    private void drawContacts(Canvas canvas, float cx, float cy, int color, boolean pair) {
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2.4f));
        float mainX = pair ? cx - dp(4) : cx;
        canvas.drawCircle(mainX, cy - dp(6), dp(6), paint);
        path.reset();
        path.moveTo(mainX - dp(11), cy + dp(13));
        path.cubicTo(mainX - dp(10), cy + dp(4), mainX + dp(10), cy + dp(4),
                mainX + dp(11), cy + dp(13));
        canvas.drawPath(path, paint);
        if (pair) {
            canvas.drawCircle(cx + dp(9), cy - dp(4), dp(5), paint);
            path.reset();
            path.moveTo(cx + dp(5), cy + dp(5));
            path.cubicTo(cx + dp(11), cy + dp(5), cx + dp(15), cy + dp(8),
                    cx + dp(16), cy + dp(13));
            canvas.drawPath(path, paint);
        }
    }

    private void drawHome(Canvas canvas, float cx, float cy, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2.5f));
        paint.setColor(color);
        path.reset();
        path.moveTo(cx - dp(13), cy + dp(1));
        path.lineTo(cx, cy - dp(12));
        path.lineTo(cx + dp(13), cy + dp(1));
        path.moveTo(cx - dp(9), cy - dp(2));
        path.lineTo(cx - dp(9), cy + dp(13));
        path.lineTo(cx + dp(9), cy + dp(13));
        path.lineTo(cx + dp(9), cy - dp(2));
        canvas.drawPath(path, paint);
        canvas.drawCircle(cx, cy + dp(6), dp(2.2f), paint);
    }

    private void drawHistory(Canvas canvas, float cx, float cy, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2.5f));
        paint.setColor(color);
        rect.set(cx - dp(12), cy - dp(12), cx + dp(12), cy + dp(12));
        canvas.drawArc(rect, -35, 305, false, paint);
        path.reset();
        path.moveTo(cx + dp(12), cy - dp(12));
        path.lineTo(cx + dp(12), cy - dp(4));
        path.lineTo(cx + dp(5), cy - dp(8));
        canvas.drawPath(path, paint);
        canvas.drawLine(cx, cy - dp(7), cx, cy + dp(1), paint);
        canvas.drawLine(cx, cy + dp(1), cx + dp(6), cy + dp(5), paint);
    }

    private void drawKeypadDots(Canvas canvas, float cx, float cy, float size, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        float step = size / 2.35f;
        float r = Math.max(dp(2.2f), size * 0.13f);
        for (int row = -1; row <= 1; row++)
            for (int col = -1; col <= 1; col++)
                canvas.drawCircle(cx + col * step, cy + row * step, r, paint);
    }

    private void drawSearch(Canvas canvas, float cx, float cy, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2.7f));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(color);
        canvas.drawCircle(cx - dp(3), cy - dp(3), dp(10), paint);
        canvas.drawLine(cx + dp(5), cy + dp(5), cx + dp(13), cy + dp(13), paint);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX(), y = event.getY();
        long now = event.getEventTime();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                activeSide = findSide(x, y);
                if (activeSide >= 0) {
                    sideScaleX[activeSide] = 0.84f;
                    sideScaleY[activeSide] = 1.10f;
                    sideVelocityX[activeSide] = 0f;
                    sideVelocityY[activeSide] = 0f;
                    invalidate();
                    return true;
                }
                activeSection = findBar(x, y);
                if (activeSection >= 0) {
                    dragging = true;
                    draggingMoved = false;
                    lastTouchTime = now;
                    moveIndicatorToTouch(activeSection, x, now, true);
                    invalidate();
                    return true;
                }
                return false;
            case MotionEvent.ACTION_MOVE:
                if (dragging && activeSection >= 0) {
                    draggingMoved = true;
                    moveIndicatorToTouch(activeSection, x, now, false);
                    invalidate();
                    return true;
                }
                if (activeSide >= 0) {
                    float dx = clamp((x - sideButtons[activeSide].centerX()) / dp(70), -0.5f, 0.5f);
                    sideScaleX[activeSide] = 0.84f + Math.abs(dx) * 0.22f;
                    sideScaleY[activeSide] = 1.10f - Math.abs(dx) * 0.16f;
                    invalidate();
                    return true;
                }
                return false;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (dragging && activeSection >= 0) {
                    if (draggingMoved) selected[activeSection] = Math.round(clamp(indicator[activeSection], 0f, 2f));
                    dragging = false;
                    activeSection = -1;
                    performClick();
                    invalidate();
                    return true;
                }
                if (activeSide >= 0) {
                    sideVelocityX[activeSide] = 2.8f;
                    sideVelocityY[activeSide] = -2.2f;
                    activeSide = -1;
                    performClick();
                    invalidate();
                    return true;
                }
                return false;
            default:
                return super.onTouchEvent(event);
        }
    }

    private void moveIndicatorToTouch(int section, float x, long eventTime, boolean first) {
        RectF bar = bars[section];
        float segment = bar.width() / ITEM_COUNT;
        float target = clamp((x - bar.left) / segment - 0.5f, 0f, ITEM_COUNT - 1f);
        if (first) {
            indicatorVelocity[section] = (target - indicator[section]) * 7f;
        } else {
            float dt = Math.max(0.008f, (eventTime - lastTouchTime) / 1000f);
            float instantVelocity = (target - indicator[section]) / dt;
            indicatorVelocity[section] = indicatorVelocity[section] * 0.45f
                    + clamp(instantVelocity, -9f, 9f) * 0.55f;
            indicator[section] = target;
        }
        selected[section] = Math.round(clamp(target, 0f, 2f));
        lastTouchTime = eventTime;
    }

    private int findBar(float x, float y) {
        for (int i = 0; i < SECTION_COUNT; i++) {
            RectF hit = new RectF(bars[i]);
            hit.inset(-dp(4), -dp(10));
            if (hit.contains(x, y)) return i;
        }
        return -1;
    }

    private int findSide(float x, float y) {
        for (int i = 0; i < SECTION_COUNT; i++) {
            if (sideButtons[i].isEmpty()) continue;
            float dx = x - sideButtons[i].centerX();
            float dy = y - sideButtons[i].centerY();
            float radius = sideButtons[i].width() / 2f + dp(8);
            if (dx * dx + dy * dy <= radius * radius) return i;
        }
        return -1;
    }

    private void stepPhysics() {
        long now = System.nanoTime();
        if (lastFrameTime == 0L) { lastFrameTime = now; return; }
        float dt = clamp((now - lastFrameTime) / 1_000_000_000f, 0.001f, 0.033f);
        lastFrameTime = now;
        for (int i = 0; i < SECTION_COUNT; i++) {
            if (!(dragging && draggingMoved && activeSection == i)) {
                float displacement = indicator[i] - selected[i];
                float acceleration = -210f * displacement - 19f * indicatorVelocity[i];
                indicatorVelocity[i] += acceleration * dt;
                indicator[i] += indicatorVelocity[i] * dt;
                if (Math.abs(displacement) < 0.001f && Math.abs(indicatorVelocity[i]) < 0.01f) {
                    indicator[i] = selected[i];
                    indicatorVelocity[i] = 0f;
                }
            }
            if (activeSide != i) {
                sideVelocityX[i] += (-260f * (sideScaleX[i] - 1f) - 17f * sideVelocityX[i]) * dt;
                sideVelocityY[i] += (-260f * (sideScaleY[i] - 1f) - 17f * sideVelocityY[i]) * dt;
                sideScaleX[i] += sideVelocityX[i] * dt;
                sideScaleY[i] += sideVelocityY[i] * dt;
                if (Math.abs(sideScaleX[i] - 1f) < 0.001f && Math.abs(sideVelocityX[i]) < 0.01f) {
                    sideScaleX[i] = 1f; sideVelocityX[i] = 0f;
                }
                if (Math.abs(sideScaleY[i] - 1f) < 0.001f && Math.abs(sideVelocityY[i]) < 0.01f) {
                    sideScaleY[i] = 1f; sideVelocityY[i] = 0f;
                }
            }
        }
    }

    private boolean needsAnimation() {
        if (dragging || activeSide >= 0) return true;
        for (int i = 0; i < SECTION_COUNT; i++) {
            if (Math.abs(indicator[i] - selected[i]) > 0.001f
                    || Math.abs(indicatorVelocity[i]) > 0.01f
                    || Math.abs(sideScaleX[i] - 1f) > 0.001f
                    || Math.abs(sideScaleY[i] - 1f) > 0.001f
                    || Math.abs(sideVelocityX[i]) > 0.01f
                    || Math.abs(sideVelocityY[i]) > 0.01f) return true;
        }
        return false;
    }

    @Override public boolean performClick() {
        super.performClick();
        return true;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
