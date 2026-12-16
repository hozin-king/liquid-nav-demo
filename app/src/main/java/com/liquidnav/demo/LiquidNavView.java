package com.liquidnav.demo;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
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
        float side = dp(62), gap = dp(12), barHeight = dp(72);
        float maxGroup = Math.min(dp(500), width - dp(28));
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
        canvas.drawColor(Color.rgb(247, 247, 248));
        for (int section = 0; section < SECTION_COUNT; section++) {
            drawTitle(canvas, section);
            drawBar(canvas, section);
            if (section != 1) drawSideButton(canvas, section);
        }
        if (needsAnimation()) postInvalidateOnAnimation();
    }

    private void drawTitle(Canvas canvas, int section) {
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextSize(dp(25));
        textPaint.setColor(Color.rgb(17, 17, 18));
        canvas.drawText(TITLES[section], getWidth() / 2f, bars[section].top - dp(22), textPaint);
    }

    private void drawBar(Canvas canvas, int section) {
        RectF bar = bars[section];
        float radius = bar.height() / 2f;
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(null);
        paint.setColor(Color.argb(24, 0, 0, 0));
        rect.set(bar.left, bar.top + dp(5), bar.right, bar.bottom + dp(5));
        canvas.drawRoundRect(rect, radius, radius, paint);
        paint.setShader(new LinearGradient(bar.left, bar.top, bar.left, bar.bottom,
                Color.argb(246, 255, 255, 255), Color.argb(232, 244, 244, 247),
                Shader.TileMode.CLAMP));
        canvas.drawRoundRect(bar, radius, radius, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1));
        paint.setColor(Color.argb(28, 0, 0, 0));
        canvas.drawRoundRect(bar, radius, radius, paint);
        paint.setStyle(Paint.Style.FILL);

        drawIndicator(canvas, section);
        float segment = bar.width() / ITEM_COUNT;
        for (int item = 0; item < ITEM_COUNT; item++) {
            float cx = bar.left + segment * (item + 0.5f);
            float distance = Math.abs(indicator[section] - item);
            float magnification = 1f + 0.30f * (float) Math.exp(-2.4f * distance * distance);
            boolean isSelected = selected[section] == item;
            int color = section == 2 && isSelected ? Color.rgb(0, 122, 255)
                    : isSelected ? Color.rgb(18, 18, 20) : Color.rgb(55, 55, 60);
            canvas.save();
            canvas.translate(cx, bar.centerY());
            canvas.scale(magnification, magnification);
            canvas.translate(-cx, -bar.centerY());
            drawIcon(canvas, section, item, cx, bar.top + dp(27), color);
            textPaint.setTypeface(Typeface.create(Typeface.DEFAULT,
                    isSelected ? Typeface.BOLD : Typeface.NORMAL));
            textPaint.setTextSize(dp(section == 0 && item == 2 ? 12.5f : 13.5f));
            textPaint.setColor(color);
            canvas.drawText(LABELS[section][item], cx, bar.bottom - dp(12), textPaint);
            canvas.restore();
            if (section == 2 && item == 0) drawBadge(canvas, cx + dp(19), bar.top + dp(15));
        }
    }

    private void drawIndicator(Canvas canvas, int section) {
        RectF bar = bars[section];
        float segment = bar.width() / ITEM_COUNT;
        float speed = Math.abs(indicatorVelocity[section]);
        float stretch = dragging && activeSection == section
                ? 1f + Math.min(0.58f, speed * 0.16f)
                : 1f + Math.min(0.34f, speed * 0.10f);
        float width = (segment - dp(10)) * stretch;
        float height = (bar.height() - dp(10)) / (1f + (stretch - 1f) * 0.38f);
        float cx = clamp(bar.left + segment * (indicator[section] + 0.5f),
                bar.left + width / 2f + dp(4), bar.right - width / 2f - dp(4));
        rect.set(cx - width / 2f, bar.centerY() - height / 2f,
                cx + width / 2f, bar.centerY() + height / 2f);
        float radius = height / 2f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(26, 30, 35, 55));
        RectF shadow = new RectF(rect);
        shadow.offset(0, dp(3));
        canvas.drawRoundRect(shadow, radius, radius, paint);
        paint.setShader(new LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
                new int[]{Color.argb(218, 255, 255, 255),
                        Color.argb(178, 218, 222, 232),
                        Color.argb(205, 238, 241, 248)}, null, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect, radius, radius, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1.2f));
        paint.setColor(Color.argb(190, 255, 255, 255));
        canvas.drawRoundRect(rect, radius, radius, paint);
        paint.setStrokeWidth(dp(2));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(Color.argb(150, 255, 255, 255));
        canvas.drawLine(rect.left + width * 0.18f, rect.top + dp(7),
                rect.left + width * 0.58f, rect.top + dp(7), paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawSideButton(Canvas canvas, int section) {
        RectF button = sideButtons[section];
        canvas.save();
        canvas.translate(button.centerX(), button.centerY());
        canvas.scale(sideScaleX[section], sideScaleY[section]);
        canvas.translate(-button.centerX(), -button.centerY());
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(28, 0, 0, 0));
        canvas.drawCircle(button.centerX(), button.centerY() + dp(4), button.width() / 2f, paint);
        if (section == 0) {
            paint.setShader(new LinearGradient(button.left, button.top, button.right, button.bottom,
                    Color.rgb(255, 145, 64), Color.rgb(255, 102, 20), Shader.TileMode.CLAMP));
            canvas.drawCircle(button.centerX(), button.centerY(), button.width() / 2f, paint);
            paint.setShader(null);
            drawKeypadDots(canvas, button.centerX(), button.centerY(), dp(18), Color.WHITE);
        } else {
            paint.setShader(new LinearGradient(button.left, button.top, button.left, button.bottom,
                    Color.WHITE, Color.rgb(241, 242, 246), Shader.TileMode.CLAMP));
            canvas.drawCircle(button.centerX(), button.centerY(), button.width() / 2f, paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            paint.setColor(Color.argb(30, 0, 0, 0));
            canvas.drawCircle(button.centerX(), button.centerY(), button.width() / 2f, paint);
            drawSearch(canvas, button.centerX(), button.centerY(), Color.rgb(25, 25, 28));
        }
        canvas.restore();
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawBadge(Canvas canvas, float cx, float cy) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(255, 59, 48));
        canvas.drawCircle(cx, cy, dp(9), paint);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextSize(dp(11));
        textPaint.setColor(Color.WHITE);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        canvas.drawText("1", cx, cy - (fm.ascent + fm.descent) / 2f, textPaint);
    }

    private void drawIcon(Canvas canvas, int section, int item, float cx, float cy, int color) {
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
        paint.setStyle(Paint.Style.FILL);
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
