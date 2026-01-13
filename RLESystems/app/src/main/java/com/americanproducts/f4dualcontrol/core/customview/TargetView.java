package com.americanproducts.f4dualcontrol.core.customview;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.americanproducts.f4dualcontrol.core.enums.UnitType;
import com.americanproducts.f4dualcontrol.core.utils.UnitUtil;
import com.americanproducts.f4dualcontrol.databinding.ChildPressureTargetBinding;

import java.util.Timer;
import java.util.TimerTask;

public class TargetView extends FrameLayout{
    private static float MAX_VALUE = 150;
    private static float MIN_VALUE = 5;

    private ChildPressureTargetBinding binding;
    private float targetValue;
    private BothButtonCallback bothButtonCallback;
    private SideButtonCallback sideButtonCallback;

    private Handler handler = new Handler();
    private Timer timer;
    private TimerTask timerTask;
    private long buttonDownTime, buttonUpTime;
    private boolean isIncrease = true;
    private String unit = UnitType.PSI.getType();

    private float delta = 1f;

    public TargetView(@NonNull Context context) {
        this(context, null);
    }

    public TargetView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TargetView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        LayoutInflater inflater = (LayoutInflater)
                context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        binding = ChildPressureTargetBinding.inflate(inflater, this, true);

        init();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void init(){
        binding.increase.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        isIncrease = true;

                        stopTimer();
                        buttonDownTime = System.currentTimeMillis();
                        buttonUpTime = 0;

                        handler.removeCallbacks(buttonHoldRunnable);
                        handler.postDelayed(buttonHoldRunnable, 2000);
                        break;

                    case MotionEvent.ACTION_MOVE:
                        break;

                    case MotionEvent.ACTION_UP:
                        buttonUpTime = System.currentTimeMillis();
                        stopTimer();
                        if ((buttonUpTime - buttonDownTime) < 2000) {
                            handler.removeCallbacks(buttonHoldRunnable);
                            if (sideButtonCallback != null) {
                                sideButtonCallback.onClick();
                            }

                            if (bothButtonCallback != null) {
                                bothButtonCallback.increase();
                            }
                            increaseValue();
                        }
                        break;
                }
                return false;
            }
        });

        binding.decrease.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        isIncrease = false;
                        stopTimer();
                        buttonDownTime = System.currentTimeMillis();
                        buttonUpTime = 0;

                        handler.removeCallbacks(buttonHoldRunnable);
                        handler.postDelayed(buttonHoldRunnable, 2000);
                        break;

                    case MotionEvent.ACTION_MOVE:
                        break;

                    case MotionEvent.ACTION_UP:
                        buttonUpTime = System.currentTimeMillis();
                        stopTimer();

                        if ((buttonUpTime - buttonDownTime) < 2000) {
                            handler.removeCallbacks(buttonHoldRunnable);
                            if (sideButtonCallback != null) {
                                sideButtonCallback.onClick();
                            }

                            if (bothButtonCallback != null) {
                                bothButtonCallback.decrease();
                            }
                            decreaseValue();
                        }
                        break;
                }
                return false;
            }
        });

        binding.targetValue.setOnClickListener(v -> {
            stopTimer();
            if (sideButtonCallback != null) {
                sideButtonCallback.onTargetClick();
            }
        });
    }

    private void checkButtonIsHeld() {
        if (buttonUpTime == 0) {
            startTimer();
        }
    }

    public void setUnit(String unit1) {
        targetValue = UnitUtil.convertValueToPSI(targetValue, unit);
        this.unit = unit1;

        updateUnit();
    }

    public String getUnit() {
        return unit;
    }

    private void updateUnit() {
        if (unit.equals(UnitType.PSI.getType())) {
            delta = 1f;
            MAX_VALUE = 150;
            MIN_VALUE = 5;
        }else if (unit.equals(UnitType.BAR.getType())) {
            delta = 0.1f;
            MAX_VALUE = 12;
            MIN_VALUE = 0.3f;
        }else {
            delta = 10f;
            MAX_VALUE = 1200;
            MIN_VALUE = 34;
        }

        targetValue = UnitUtil.convertPSItoOther(targetValue, unit);
        targetValue = Math.max(MIN_VALUE, Math.min(MAX_VALUE, targetValue));
        binding.targetValue.setText(UnitUtil.showTwoDigit(targetValue, unit.equals(UnitType.PSI.getType())));
    }

    public void increaseValue() {
        if (targetValue == MAX_VALUE) {
            return;
        }

        targetValue += delta;
        binding.targetValue.setText(UnitUtil.showTwoDigit(targetValue, unit.equals(UnitType.PSI.getType())));
        handler.removeCallbacks(autoUpdate);
        handler.postDelayed(autoUpdate, 2000);
    }

    public void decreaseValue() {
        if (targetValue <= MIN_VALUE) {
            targetValue = MIN_VALUE;
            binding.targetValue.setText(UnitUtil.showTwoDigit(targetValue, unit.equals(UnitType.PSI.getType())));
            return;
        }

        targetValue-= delta;
        binding.targetValue.setText(UnitUtil.showTwoDigit(targetValue, unit.equals(UnitType.PSI.getType())));

        handler.removeCallbacks(autoUpdate);
        handler.postDelayed(autoUpdate, 2000);
    }

    public void setSideButtonCallback(SideButtonCallback callback) {
        this.sideButtonCallback = callback;
    }

    public void setBothButtonCallback(BothButtonCallback callback) {
        this.bothButtonCallback = callback;
    }

    public void setLabel(String label) {
        binding.label.setText(label);
    }

    public void showTargetView(boolean show) {
        binding.targetParent.setVisibility(show ? VISIBLE : INVISIBLE);
    }

    public void setTargetValue(float targetValue) {
        float value = Math.max(MIN_VALUE, Math.min(MAX_VALUE, targetValue));
        this.targetValue = value;
        binding.targetValue.setText(UnitUtil.showTwoDigit(this.targetValue, unit.equals(UnitType.PSI.getType())));
    }

    public float getTargetValue() {
        return targetValue;
    }

    public interface BothButtonCallback {
        void increase();
        void decrease();
    }

    public interface SideButtonCallback {
        void onClick();
        void onValueSet(float value);
        void onTargetClick();
    }

    private Runnable autoUpdate  = new Runnable() {
        @Override
        public void run() {
            if (sideButtonCallback != null) {
                sideButtonCallback.onValueSet(targetValue);
            }
        }
    };

    private Runnable buttonHoldRunnable = new Runnable() {
        @Override
        public void run() {
            checkButtonIsHeld();
        }
    };

    public void stopTimer(){
        if (timer != null){
            timer.cancel();
            timer = null;
        }
    }

    private void startTimer(){
        timer = new Timer();
        initializeTimerTask();
        timer.schedule(timerTask, 0, 100);
    }

    private void initializeTimerTask(){
        timerTask = new TimerTask() {
            @Override
            public void run() {
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (bothButtonCallback != null) {
                            if (isIncrease)
                                bothButtonCallback.increase();
                            else
                                bothButtonCallback.decrease();
                        }

                        if (isIncrease)
                            increaseValue();
                        else
                            decreaseValue();
                    }
                });
            }
        };
    }
}
