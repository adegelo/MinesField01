package com.binus.minesfield01;

import android.content.Context;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.OverScroller;

public class TwoDimensionalScrollView extends ViewGroup {
    private OverScroller mScroller;
    private GestureDetector mGestureDetector;
    private View mChild;
    private int mLastMotionX;
    private int mLastMotionY;
    private boolean mIsBeingDragged = false;
    private static final int TOUCH_SLOP = 8;

    public TwoDimensionalScrollView(Context context) {
        super(context);
        init(context);
    }

    public TwoDimensionalScrollView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public TwoDimensionalScrollView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        mScroller = new OverScroller(context);
        mGestureDetector = new GestureDetector(context, new GestureListener());
        setFocusable(true);
        setDescendantFocusability(FOCUS_AFTER_DESCENDANTS);
    }

    @Override
    public void addView(View child) {
        if (getChildCount() > 0) {
            throw new IllegalStateException("TwoDimensionalScrollView can host only one direct child");
        }
        super.addView(child);
        mChild = child;
    }

    @Override
    public void addView(View child, int index) {
        if (getChildCount() > 0) {
            throw new IllegalStateException("TwoDimensionalScrollView can host only one direct child");
        }
        super.addView(child, index);
        mChild = child;
    }

    @Override
    public void addView(View child, ViewGroup.LayoutParams params) {
        if (getChildCount() > 0) {
            throw new IllegalStateException("TwoDimensionalScrollView can host only one direct child");
        }
        super.addView(child, params);
        mChild = child;
    }

    @Override
    public void addView(View child, int index, ViewGroup.LayoutParams params) {
        if (getChildCount() > 0) {
            throw new IllegalStateException("TwoDimensionalScrollView can host only one direct child");
        }
        super.addView(child, index, params);
        mChild = child;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        if (mChild != null) {
            // Deixa o child se medir sem restrições
            mChild.measure(MeasureSpec.UNSPECIFIED, MeasureSpec.UNSPECIFIED);
        }
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        if (mChild != null) {
            mChild.layout(0, 0, mChild.getMeasuredWidth(), mChild.getMeasuredHeight());
        }
    }

    // private boolean mIsBeingDragged = false;
    // private static final int TOUCH_SLOP = 8; // Tolerância para detectar drag

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        final int action = ev.getAction();

        switch (action) {
            case MotionEvent.ACTION_DOWN:
                mLastMotionX = (int) ev.getX();
                mLastMotionY = (int) ev.getY();
                mIsBeingDragged = !mScroller.isFinished();
                break;

            case MotionEvent.ACTION_MOVE:
                final int x = (int) ev.getX();
                final int y = (int) ev.getY();
                final int deltaX = Math.abs(x - mLastMotionX);
                final int deltaY = Math.abs(y - mLastMotionY);

                // Se movimento for maior que tolerância, intercepta o toque
                if (deltaX > TOUCH_SLOP || deltaY > TOUCH_SLOP) {
                    mIsBeingDragged = true;
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                mIsBeingDragged = false;
                break;
        }

        return mIsBeingDragged;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!mIsBeingDragged) {
            return false; // Deixa o child handle o toque
        }

        mGestureDetector.onTouchEvent(event);

        final int action = event.getAction();

        switch (action) {
            case MotionEvent.ACTION_DOWN:
                if (!mScroller.isFinished()) {
                    mScroller.abortAnimation();
                }
                mLastMotionX = (int) event.getX();
                mLastMotionY = (int) event.getY();
                return true;

            case MotionEvent.ACTION_MOVE:
                final int x = (int) event.getX();
                final int y = (int) event.getY();

                int deltaX = mLastMotionX - x;
                int deltaY = mLastMotionY - y;

                scrollBy(deltaX, deltaY);

                mLastMotionX = x;
                mLastMotionY = y;
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                mIsBeingDragged = false;
                return true;
        }

        return super.onTouchEvent(event);
    }

    @Override
    public void scrollTo(int x, int y) {
        // Calcula os limites de scroll
        if (mChild != null) {
            int maxX = Math.max(0, mChild.getWidth() - getWidth());
            int maxY = Math.max(0, mChild.getHeight() - getHeight());

            // Limita o scroll dentro dos bounds
            if (x < 0) x = 0;
            if (y < 0) y = 0;
            if (x > maxX) x = maxX;
            if (y > maxY) y = maxY;
        } else {
            x = 0;
            y = 0;
        }

        super.scrollTo(x, y);
    }

    @Override
    public void computeScroll() {
        if (mScroller.computeScrollOffset()) {
            scrollTo(mScroller.getCurrX(), mScroller.getCurrY());
            postInvalidate();
        }
    }

    public void smoothScrollTo(int x, int y) {
        if (mChild == null) return;

        int currentX = getScrollX();
        int currentY = getScrollY();

        if (currentX != x || currentY != y) {
            mScroller.startScroll(currentX, currentY, x - currentX, y - currentY, 250);
            invalidate();
        }
    }

    private class GestureListener extends GestureDetector.SimpleOnGestureListener {
        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            if (mChild == null) return false;

            int maxX = Math.max(0, mChild.getWidth() - getWidth());
            int maxY = Math.max(0, mChild.getHeight() - getHeight());

            mScroller.fling(getScrollX(), getScrollY(),
                    -(int) velocityX, -(int) velocityY,
                    0, maxX, 0, maxY);

            invalidate();
            return true;
        }

        @Override
        public boolean onDown(MotionEvent e) {
            return true;
        }
    }
}