package com.americanproducts.f4dualcontrol.core.customview;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.enums.UnitType;
import com.americanproducts.f4dualcontrol.core.utils.UnitUtil;

import java.util.ArrayList;

public class GaugeView extends View {

    public enum Mode {LEFT, RIGHT, BOTH}

    public class Point {
        private float x;
        private float y;

        public Point(float x, float y) {
            this.x = x;
            this.y = y;
        }

        public Point() {
        }

        public float getX() {
            return x;
        }

        public void setX(float x) {
            this.x = x;
        }

        public float getY() {
            return y;
        }

        public void setY(float y) {
            this.y = y;
        }
    }

    private int PADDING = 25;
    private int tickLength = 25;

    private Context mContext;

    private int DEFAULT_MIN = 0;
    private int DEFAULT_MAX = 160;
    private int DEFAULT_INTERVAL = 20;

    private Paint textColorPaint;
    private Paint gaugeColorPaint;
    private Paint needleColorPaint;
    private Paint lineColorPaint;

    private int minValue = DEFAULT_MIN;
    private int maxValue = DEFAULT_MAX;
    private int intervalValue = DEFAULT_INTERVAL;
    private float alpha = 60; //degrees
    private int radius;
    private int needleLength;

    private float leftProgress = 0f, rightProgress = 0f;

    private Rect drawRect = new Rect();
    private Rect leftRect = new Rect();
    private Rect rightRect = new Rect();
    private Rect textRect = new Rect();
    private Rect textBounds = new Rect();
    int textHeight;
    int count;

    private ArrayList<Point> leftPointList = new ArrayList<>();
    private ArrayList<Point> rightPointList = new ArrayList<>();
    private ArrayList<Point> startTextPointList = new ArrayList<>();
    private ArrayList<Point> endTextPointList = new ArrayList<>();

    private Mode mode = Mode.BOTH;
    private int textColor;
    private int needleColor;
    private int gaugeColor;

    private String unit = UnitType.PSI.getType();

    public GaugeView(Context context) {
        this(context, null);
    }

    public GaugeView(Context context, @Nullable @org.jetbrains.annotations.Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public GaugeView(Context context, @Nullable @org.jetbrains.annotations.Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        mContext = context;
        init(attrs);
    }

    private void init(AttributeSet attrs) {

        textColor = mContext.getResources().getColor(R.color.divider);
        gaugeColor = mContext.getResources().getColor(R.color.black);
        needleColor = mContext.getResources().getColor(R.color.colorPrimaryDark);

        if (attrs != null) {
            TypedArray a = mContext.getTheme().obtainStyledAttributes(
                    attrs, R.styleable.GaugeView, 0, 0);
            try {
                textColor = a.getColor(R.styleable.GaugeView_gaugeTextColor, textColor);
                gaugeColor = a.getColor(R.styleable.GaugeView_gaugeColor, gaugeColor);
                needleColor = a.getColor(R.styleable.GaugeView_needleColor, needleColor);
                mode = Mode.values()[a.getInt(R.styleable.GaugeView_mode,2)];

            } catch (Exception e) {
            } finally {
                a.recycle();
            }
        }

        PADDING = mContext.getResources().getDimensionPixelOffset(R.dimen.w_10);
        tickLength = PADDING;

        textColorPaint = new Paint();
        textColorPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        textColorPaint.setColor(textColor);
        textColorPaint.setStrokeWidth(mContext.getResources().getDimensionPixelSize(R.dimen.w_1));
        textColorPaint.setAntiAlias(true);
        textColorPaint.setTextSize(mContext.getResources().getDimensionPixelSize(R.dimen.ts_18));

        lineColorPaint = new Paint();
        lineColorPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        lineColorPaint.setColor(textColor);
        lineColorPaint.setStrokeWidth(mContext.getResources().getDimensionPixelSize(R.dimen.w_2));
        lineColorPaint.setAntiAlias(true);

        gaugeColorPaint = new Paint();
        gaugeColorPaint.setStyle(Paint.Style.STROKE);
        gaugeColorPaint.setStrokeWidth(mContext.getResources().getDimensionPixelSize(R.dimen.w_3));
        gaugeColorPaint.setColor(gaugeColor);
        gaugeColorPaint.setAntiAlias(true);


        needleColorPaint = new Paint();
        needleColorPaint.setStyle(Paint.Style.STROKE);
        needleColorPaint.setStrokeWidth(mContext.getResources().getDimensionPixelSize(R.dimen.w_2));
        needleColorPaint.setColor(needleColor);
        needleColorPaint.setAntiAlias(true);

        updateUnit();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        getDrawingRect(drawRect);
        int width = drawRect.width();
        int sideWidth = (int)(width * 0.37f);
        int textWidth = width - 2 * sideWidth;

        calculateTextHeight();
        count = (maxValue - minValue) / intervalValue + 1;

        leftRect.left = drawRect.left;
        leftRect.top = drawRect.top + textHeight ;
        leftRect.right = drawRect.left + sideWidth;
        leftRect.bottom = drawRect.bottom - textHeight ;

        rightRect.left = drawRect.right - sideWidth;
        rightRect.top = drawRect.top + textHeight;
        rightRect.right = drawRect.right;
        rightRect.bottom = drawRect.bottom - textHeight;

        textRect.left = drawRect.left + sideWidth;
        textRect.top = drawRect.top;
        textRect.right = drawRect.right - sideWidth;
        textRect.bottom = drawRect.bottom;

        calculateRadius();
        drawText(canvas);
        drawLeft(canvas);
        drawRight(canvas);
        drawExtra(canvas);
    }

    private void calculateRadius() {
        int height = leftRect.height() / 2;
        radius = (int)(height / Math.sin(Math.toRadians(alpha/2)));
        int centerX = leftRect.right - radius;
        float endPointX =(float) (centerX + radius * Math.cos(Math.toRadians(alpha / 2f)));
        needleLength = (int)((endPointX - 80) / Math.cos(Math.toRadians(alpha / 2f)));
    }

    private void calculateTextHeight() {
        String text = String.valueOf(maxValue);
        textColorPaint.getTextBounds(text, 0, 1, textBounds);
        textHeight = textBounds.bottom - textBounds.top;
    }

    private void drawText(Canvas canvas) {
        int actualHeight = textRect.height() - textHeight;
        int subHeight = actualHeight / (count - 1);
        Rect rect = new Rect();

        startTextPointList.clear();
        endTextPointList.clear();

        for (int i = 0; i < count; i++) {
            int value = maxValue - i * intervalValue;
            int pointY = textHeight / 2 + subHeight * i;
            String label = String.valueOf(value);
            textColorPaint.getTextBounds(label, 0, label.length(), textBounds);
            float textX = textRect.left + ( textRect.width() - textBounds.width()) / 2.0f;
            float textY =  pointY + textHeight / 2f ;
            if (i == 0) {
                textY += 3;
            }else if (i == count - 1){
                textY -= 3;
            }
            rect.left = textRect.left;
            rect.right = textRect.right;
            rect.top = (int)(textY - textHeight / 2 - subHeight / 2);
            rect.bottom = (int)(textY - textHeight / 2 + subHeight / 2);

            startTextPointList.add(new Point(textX - PADDING, textY - textHeight / 2f));
            endTextPointList.add(new Point(textX + textBounds.width() + PADDING, textY - textHeight / 2f));

            canvas.drawText(label, textX, textY , textColorPaint);
        }
    }

    private void drawLeft(Canvas canvas) {
        if (mode == Mode.RIGHT)
            return;

        int centerX = leftRect.right - radius;
        int centerY = leftRect.top + leftRect.height() / 2;

        drawLeftTicks(canvas, centerX, centerY);
        drawLeftProgress(canvas, centerX, centerY);
    }

    private void drawRight(Canvas canvas) {
        if (mode == Mode.LEFT)
            return;

        int centerX = rightRect.left + radius;
        int centerY = rightRect.top + rightRect.height() / 2;

        drawRightTicks(canvas, centerX, centerY);
        drawRightProgress(canvas, centerX, centerY);
    }

    private void drawLeftTicks(Canvas canvas, int centerX, int centerY) {
        int tickCount = count * 2 - 1;
        float deltaAlpha = alpha / (tickCount - 1);
        leftPointList.clear();

        for (int i = 0; i < tickCount; i++) {
            int length = i % 2 == 0? 2 * tickLength : tickLength;
            float tempAlpha = alpha / 2 - deltaAlpha * i;
            float endPointX =(float) (centerX + radius * Math.cos(Math.toRadians(tempAlpha)));
            float endPointY = (float) (centerY - radius * Math.sin(Math.toRadians(tempAlpha)));
            float startPointX =(float) (centerX + (radius - length) * Math.cos(Math.toRadians(tempAlpha)));
            float startPointY = (float) (centerY - (radius - length) * Math.sin(Math.toRadians(tempAlpha)));

            if (i %2 == 0) {
                float pointX = (float) (centerX + (radius + PADDING) * Math.cos(Math.toRadians(tempAlpha)));
                float pointY = (float) (centerY - (radius + PADDING) * Math.sin(Math.toRadians(tempAlpha)));
                leftPointList.add(new Point(pointX, pointY));
            }

            canvas.drawLine(startPointX, startPointY, endPointX, endPointY, gaugeColorPaint);
        }
    }

    private void drawRightTicks(Canvas canvas, int centerX, int centerY) {
        int tickCount = count * 2 - 1;
        float deltaAlpha = alpha / (tickCount - 1);
        rightPointList.clear();

        for (int i = 0; i < tickCount; i++) {
            int length = i % 2 == 0? 2 * tickLength : tickLength;
            float tempAlpha = alpha / 2 - deltaAlpha * i;
            float endPointX =(float) (centerX - radius * Math.cos(Math.toRadians(tempAlpha)));
            float endPointY = (float) (centerY - radius * Math.sin(Math.toRadians(tempAlpha)));
            float startPointX =(float) (centerX - (radius - length) * Math.cos(Math.toRadians(tempAlpha)));
            float startPointY = (float) (centerY - (radius - length) * Math.sin(Math.toRadians(tempAlpha)));

            if (i % 2 == 0) {
                float pointX = (float) (centerX - (radius + PADDING) * Math.cos(Math.toRadians(tempAlpha)));
                float pointY = (float) (centerY - (radius + PADDING) * Math.sin(Math.toRadians(tempAlpha)));
                rightPointList.add(new Point(pointX, pointY));
            }
            canvas.drawLine(startPointX, startPointY, endPointX, endPointY, gaugeColorPaint);
        }
    }

    private void drawLeftProgress(Canvas canvas, int centerX, int centerY) {
        float tempAlpha = alpha / 2 - alpha / (maxValue - minValue) * ( maxValue - leftProgress);

        float endPointX =(float) (centerX + radius * Math.cos(Math.toRadians(tempAlpha)));
        float endPointY = (float) (centerY - radius * Math.sin(Math.toRadians(tempAlpha)));
        float startPointX =(float) (centerX + (radius - needleLength) * Math.cos(Math.toRadians(tempAlpha)));
        float startPointY = (float) (centerY - (radius - needleLength) * Math.sin(Math.toRadians(tempAlpha)));

        canvas.drawLine(startPointX, startPointY, endPointX, endPointY, needleColorPaint);
    }

    private void drawRightProgress(Canvas canvas, int centerX, int centerY) {
        float tempAlpha = alpha / 2 - alpha / (maxValue - minValue) * ( maxValue - rightProgress);

        float endPointX =(float) (centerX - radius * Math.cos(Math.toRadians(tempAlpha)));
        float endPointY = (float) (centerY - radius * Math.sin(Math.toRadians(tempAlpha)));
        float startPointX =(float) (centerX - (radius - needleLength) * Math.cos(Math.toRadians(tempAlpha)));
        float startPointY = (float) (centerY - (radius - needleLength) * Math.sin(Math.toRadians(tempAlpha)));

        canvas.drawLine(startPointX, startPointY, endPointX, endPointY, needleColorPaint);
    }

    private void drawExtra(Canvas canvas) {

        if (startTextPointList.size() > 0 && startTextPointList.size() == leftPointList.size()) {
            for (int i = 0; i < startTextPointList.size(); i++) {
                canvas.drawLine(leftPointList.get(i).getX(), leftPointList.get(i).getY(), startTextPointList.get(i).getX(), startTextPointList.get(i).getY(), lineColorPaint);
            }
        }

        if (endTextPointList.size() > 0 && endTextPointList.size() == rightPointList.size()) {
            for (int i = 0; i < endTextPointList.size(); i++) {
                canvas.drawLine(rightPointList.get(i).getX(), rightPointList.get(i).getY(), endTextPointList.get(i).getX(), endTextPointList.get(i).getY(), lineColorPaint);
            }
        }
    }

    public void setMode(Mode mode) {
        this.mode = mode;
        invalidate();
    }

    public void setLeftProgress(float value, boolean anim) {
        value = UnitUtil.convertPSItoOther(value, unit);

        if (value < minValue)
            value = minValue;

        if (value > maxValue) {
            value = maxValue;
        }

        if (this.leftProgress == value)
            return;

        if (anim) {
            ValueAnimator animator = ValueAnimator.ofFloat(leftProgress, value).setDuration(500);
            animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    setLeftProgress((float) animation.getAnimatedValue());
                }
            });
            animator.start();
        }else {
            setLeftProgress(value);
        }
    }

    private void setLeftProgress(float value) {
        this.leftProgress = value;
        invalidate();
    }

    public void setRightProgress(float value, boolean anim) {
        value = UnitUtil.convertPSItoOther(value, unit);

        if (value < minValue)
            value = minValue;

        if (value > maxValue) {
            value = maxValue;
        }

        if (rightProgress == value)
            return;

        if (anim) {
            ValueAnimator animator = ValueAnimator.ofFloat(rightProgress, value).setDuration(500);
            animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    setRightProgress((float)animation.getAnimatedValue());
                }
            });
            animator.start();
        }else {
            setRightProgress(value);
        }
    }

    private void setRightProgress(float value) {
        this.rightProgress = value;
        invalidate();
    }

    public int getMinValue() {
        return minValue;
    }

    public void setMinValue(int minValue) {
        this.minValue = minValue;
    }

    public int getMaxValue() {
        return maxValue;
    }

    public void setMaxValue(int maxValue) {
        this.maxValue = maxValue;
    }

    public int getIntervalValue() {
        return intervalValue;
    }

    public void setIntervalValue(int intervalValue) {
        this.intervalValue = intervalValue;
    }

    public void setUnit(String unit1) {
        leftProgress = UnitUtil.convertValueToPSI(leftProgress, this.unit);
        rightProgress = UnitUtil.convertValueToPSI(rightProgress, this.unit);

        this.unit = unit1;

        updateUnit();
    }

    private void updateUnit() {
        if (unit.equals(UnitType.PSI.getType())) {
            minValue = 0;
            maxValue = 160;
            intervalValue = 20;
        }else if (unit.equals(UnitType.BAR.getType())) {
            minValue = 0;
            maxValue = 12;
            intervalValue = 3;
        }else {
            minValue = 0;
            maxValue = 1200;
            intervalValue = 300;
        }

        count = (maxValue - minValue) / intervalValue + 1;

        leftProgress = UnitUtil.convertPSItoOther(leftProgress, unit);
        rightProgress = UnitUtil.convertPSItoOther(rightProgress, unit);
        leftProgress = Math.max(minValue, Math.min(maxValue, leftProgress));
        rightProgress = Math.max(minValue, Math.min(maxValue, rightProgress));
        invalidate();
    }

    @Override
    public float getAlpha() {
        return alpha;
    }

    @Override
    public void setAlpha(float alpha) {
        this.alpha = alpha;
    }
}
