package com.americanproducts.f4dualcontrol.core.customview;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.databinding.LayoutVerticalSwitchBinding;

public class VerticalThreeStateSwitch extends FrameLayout implements GestureDetector.OnGestureListener , View.OnTouchListener {

    public enum State {MANUAL, OFF, AUTO}

    private Context context;

    private State state = State.OFF;

    private int thumbWidth, viewHeight;
    private int bgColor;

    private GestureDetector mGestureDetector;
    public OnStateChangeListener onStateChangeListener;

    private LayoutVerticalSwitchBinding binding;

    public VerticalThreeStateSwitch(Context context) {
        this(context, null);
    }

    public VerticalThreeStateSwitch(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VerticalThreeStateSwitch(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        this.context = context;

        LayoutInflater inflater = (LayoutInflater)
                context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        binding = LayoutVerticalSwitchBinding.inflate(inflater, this, true);

        mGestureDetector = new GestureDetector(context, this);

        init();
    }

    public void init(){
        binding.getRoot().getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                binding.getRoot().getViewTreeObserver().removeOnGlobalLayoutListener(this);

                viewHeight = getHeight();
                thumbWidth = binding.thumb.getWidth();

                setState(State.OFF);
            }
        });

        binding.targetPsi.setOnClickListener(v -> {
            if (state != State.MANUAL) {
                if (onStateChangeListener != null) {
                    onStateChangeListener.onTargetSet();
                }
            }
        });

        binding.touchView.setOnTouchListener(this);
    }


    public void setOnChangeListener(OnStateChangeListener onStateChangeListener) {
        this.onStateChangeListener = onStateChangeListener;
    }

    public void setState(State state) {
        this.state = state;
        binding.thumb.setTranslationY(calculateTransY());
        binding.touchView.setTranslationY(calculateTransY());

        int newBgColor = state == State.OFF ? context.getResources().getColor(R.color.gray) : getResources().getColor(R.color.colorAccent);
        setBackColor(newBgColor);
    }

    public State getState( ) {
        return state;
    }

    private int calculateTransY() {
        return state == State.MANUAL ? 0 : state == State.AUTO ? viewHeight - thumbWidth : (viewHeight - thumbWidth )/2;
    }

    private int calculateMaxTransY() {
        return state == State.MANUAL ? (viewHeight - thumbWidth) / 2 : (viewHeight - thumbWidth);
    }

    private int calculateMinTransY() {
        return state == State.AUTO ? (viewHeight - thumbWidth) / 2 : 0;
    }

    boolean isScrolling = false;
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (motionEvent.getAction() == MotionEvent.ACTION_UP) {
            if (isScrolling) {
                //do something for calculation
                calculateState(binding.thumb.getTranslationY());
            }

            isScrolling = false;
        }

        return mGestureDetector.onTouchEvent(motionEvent);
    }

    @Override
    public boolean onDown(@NonNull MotionEvent motionEvent) {
        isScrolling = false;
        return true;
    }

    @Override
    public void onShowPress(@NonNull MotionEvent motionEvent) {
    }

    @Override
    public boolean onSingleTapUp(@NonNull MotionEvent motionEvent) {
        if (state == State.AUTO) {
            if (onStateChangeListener != null) {
                onStateChangeListener.onTargetSet();
            }
        }
        return false;
    }

    @Override
    public boolean onScroll(@NonNull MotionEvent startEvent, @NonNull MotionEvent motionEvent1, float dx, float dy) {
        if (!isScrolling) {
            isScrolling = true;
        }

        float transY = (motionEvent1.getY() - startEvent.getY());
        float calculated = transY + binding.thumb.getTranslationY();

        calculated = Math.max(calculateMinTransY(), Math.min(calculateMaxTransY(), calculated));

        binding.touchView.setTranslationY(calculated);
        binding.thumb.setTranslationY(calculated);

        return true;
    }

    @Override
    public void onLongPress(@NonNull MotionEvent motionEvent) {
    }

    @Override
    public boolean onFling(@NonNull MotionEvent motionEvent, @NonNull MotionEvent motionEvent1, float v, float v1) {
        return false;
    }

    private void  calculateState(float transY) {
        int totalTrans = viewHeight - thumbWidth;

        boolean shouldAnim = false;
        if (transY == 0) {
            state = State.MANUAL;
        }else if (transY == totalTrans) {
            state = State.AUTO;
        }else if (transY == totalTrans / 2f) {
            state = State.OFF;
        }else {
            shouldAnim = true;
            if (transY < totalTrans / 4f) {
                state = State.MANUAL;
            }else if (transY > totalTrans * 3f / 4){
                state = State.AUTO;
            }else {
                state = State.OFF;
            }
        }

        int newBgColor = state == State.OFF ? context.getResources().getColor(R.color.gray) : getResources().getColor(R.color.colorAccent);

        if (shouldAnim) {
            ObjectAnimator animator = ObjectAnimator.ofFloat(binding.thumb, "translationY", transY, calculateTransY()).setDuration(200);
            animator.start();

            animator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    binding.touchView.setTranslationY(binding.thumb.getTranslationY());
                    setBackColor(newBgColor);
                    if (onStateChangeListener != null) {
                        onStateChangeListener.onStateChanged(state);
                    }
                }
            });
        }else {
            //send callback
            setBackColor(newBgColor);
            if (onStateChangeListener != null) {
                onStateChangeListener.onStateChanged(state);
            }
        }
    }

    public void setBottomText(String text) {
        binding.targetPsi.setText(text);
    }

    public void setBackColor(int backgroundColor) {
        this.bgColor = backgroundColor;
        binding.root.setBackgroundTintList(ColorStateList.valueOf(bgColor));
    }

    public interface OnStateChangeListener{
        void onStateChanged(State currentState);
        void onTargetSet();
    }

    public void disable(boolean disable) {
        binding.touchView.setOnTouchListener(disable ? null : this);
        binding.targetPsi.setEnabled(!disable);
    }

}
