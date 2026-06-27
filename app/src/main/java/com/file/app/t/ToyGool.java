//package com.file.app.tools;
//
//import android.app.Activity;
//import android.content.Context;
//import android.content.res.Configuration;
//import android.content.res.Resources;
//import android.graphics.Rect;
//import android.os.Build;
//import android.util.DisplayMetrics;
//import android.view.Display;
//import android.view.View;
//import android.view.ViewTreeObserver;
//import android.view.WindowInsets;
//import android.view.WindowManager;
//import android.widget.FrameLayout;
//
//import androidx.annotation.NonNull;
//
//public class GlobalLayoutUtil {
//
//    private static volatile GlobalLayoutUtil instance;
//    private Activity activity;
//    private View mChildOfContent;
//    private FrameLayout.LayoutParams frameLayoutParams;
//    private int usableHeightPrevious = 0;
//    private boolean isImmersed = false;
//    private boolean enableKeyboardAdjust = true;
//    private boolean enableNavigationBarAdjust = true;
//    private boolean initialized = false;
//    private final Object lock = new Object();
//
//    private GlobalLayoutUtil() {}
//
//    public static GlobalLayoutUtil getInstance() {
//        if (instance == null) {
//            synchronized (GlobalLayoutUtil.class) {
//                if (instance == null) {
//                    instance = new GlobalLayoutUtil();
//                }
//            }
//        }
//        return instance;
//    }
//
//    public void init(@NonNull Activity activity) {
//        if (activity == null) {
//            throw new IllegalArgumentException("Activity cannot be null");
//        }
//        this.activity = activity;
//        setup();
//    }
//
//    private void setup() {
//        synchronized (lock) {
//            if (initialized) return;
//            FrameLayout content = activity.findViewById(android.R.id.content);
//            if (content == null || content.getChildCount() == 0) {
//                content.post(this::setup);
//                return;
//            }
//            mChildOfContent = content.getChildAt(0);
//            if (mChildOfContent == null) {
//                throw new IllegalStateException("Content view child is null");
//            }
//
//            frameLayoutParams = (FrameLayout.LayoutParams) mChildOfContent.getLayoutParams();
//            if (frameLayoutParams == null) {
//                frameLayoutParams = new FrameLayout.LayoutParams(
//                        FrameLayout.LayoutParams.MATCH_PARENT,
//                        FrameLayout.LayoutParams.MATCH_PARENT
//                );
//                mChildOfContent.setLayoutParams(frameLayoutParams);
//            }
//
//            ViewTreeObserver observer = mChildOfContent.getViewTreeObserver();
//            if (observer.isAlive()) {
//                observer.addOnGlobalLayoutListener(this::onGlobalLayoutChanged);
//            }
//
//            initialized = true;
//        }
//    }
//
//    private void onGlobalLayoutChanged() {
//        possiblyResizeChildOfContent();
//    }
//
//    private void possiblyResizeChildOfContent() {
//        if (activity == null || activity.isFinishing()) return;
//
//        int usableHeightNow = computeUsableHeight();
//        if (usableHeightNow == usableHeightPrevious) {
//            return;
//        }
//
//        int rootViewHeight = getRealScreenHeight();
//        int heightDifference = rootViewHeight - usableHeightNow;
//
//        if (heightDifference < 0) {
//            rootViewHeight = getRealScreenWidth();
//            heightDifference = rootViewHeight - usableHeightNow;
//        }
//
//        boolean isKeyboardVisible = heightDifference > rootViewHeight / 4;
//        boolean isNavigationBarVisible = !isKeyboardVisible && heightDifference >= getNavigationBarHeight(activity);
//
//        if (enableKeyboardAdjust && isKeyboardVisible) {
//            frameLayoutParams.height = rootViewHeight - heightDifference;
//        } else if (enableNavigationBarAdjust && isNavigationBarVisible) {
//            frameLayoutParams.height = rootViewHeight - getNavigationBarHeight(activity);
//        } else {
//            frameLayoutParams.height = usableHeightNow;
//        }
//
//        if (mChildOfContent != null && !mChildOfContent.isLayoutRequested()) {
//            mChildOfContent.requestLayout();
//        }
//
//        usableHeightPrevious = usableHeightNow;
//    }
//
//    private int computeUsableHeight() {
//        Rect rect = new Rect();
//        mChildOfContent.getWindowVisibleDisplayFrame(rect);
//        if (isImmersed)
//            return rect.bottom;
//        else
//            return rect.bottom - rect.top;
//    }
//
//    private int getRealScreenHeight() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            WindowInsets insets = activity.getWindow().getDecorView().getRootWindowInsets();
//            if (insets != null) {
//                return activity.getResources().getDisplayMetrics().heightPixels -
//                        insets.getInsets(WindowInsets.Type.systemBars()).top;
//            }
//        }
//
//        Display display = ((WindowManager) activity.getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
//        DisplayMetrics metrics = new DisplayMetrics();
//        display.getRealMetrics(metrics);
//        return metrics.heightPixels;
//    }
//
//    private int getRealScreenWidth() {
//        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
//        return metrics.widthPixels;
//    }
//
//    public static int getNavigationBarHeight(@NonNull Context context) {
//        Resources resources = context.getResources();
//        int resourceId = resources.getIdentifier("navigation_bar_height", "dimen", "android");
//        if (resourceId > 0) {
//            return resources.getDimensionPixelSize(resourceId);
//        }
//
//        if (isTablet(context)) {
//            return dpToPx(context, 48);
//        } else {
//            return dpToPx(context, 42);
//        }
//    }
//
//    private static boolean isTablet(@NonNull Context context) {
//        return (context.getResources().getConfiguration().screenLayout
//                & Configuration.SCREENLAYOUT_SIZE_MASK)
//                >= Configuration.SCREENLAYOUT_SIZE_LARGE;
//    }
//
//    private static int dpToPx(@NonNull Context context, float dp) {
//        return (int) (dp * context.getResources().getDisplayMetrics().density + 0.5f);
//    }
//
//    public GlobalLayoutUtil setEnableKeyboardAdjust(boolean enable) {
//        this.enableKeyboardAdjust = enable;
//        return this;
//    }
//
//    public GlobalLayoutUtil setEnableNavigationBarAdjust(boolean enable) {
//        this.enableNavigationBarAdjust = enable;
//        return this;
//    }
//
//    public GlobalLayoutUtil setImmersed(boolean immersed) {
//        this.isImmersed = immersed;
//        return this;
//    }
//
//    public void requestAdjust() {
//        if (initialized) {
//            possiblyResizeChildOfContent();
//        }
//    }
//
//    public void destroy() {
//        if (mChildOfContent != null && mChildOfContent.getViewTreeObserver().isAlive()) {
//            mChildOfContent.getViewTreeObserver().removeOnGlobalLayoutListener(this::onGlobalLayoutChanged);
//        }
//        activity = null;
//        mChildOfContent = null;
//        frameLayoutParams = null;
//        initialized = false;
//        usableHeightPrevious = 0;
//    }
//
//    public boolean isKeyboardProbablyVisible() {
//        if (!initialized) return false;
//        int usable = computeUsableHeight();
//        int screen = getRealScreenHeight();
//        int diff = screen - usable;
//        return diff > screen / 4;
//    }
//
//    public int getCurrentUsableHeight() {
//        return initialized ? computeUsableHeight() : 0;
//    }
//}