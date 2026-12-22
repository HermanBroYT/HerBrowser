package com.herbrowser.app;

import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

/** Small, reusable motion helpers for the browser chrome. */
final class AnimationManager {
    private AnimationManager() {}

    static void dockPress(View view, long durationMs) {
        if (view == null) return;
        view.animate().cancel();
        view.setScaleX(0.94f);
        view.setScaleY(0.94f);
        view.animate().scaleX(1f).scaleY(1f).setDuration(durationMs)
                .setInterpolator(new OvershootInterpolator(1.25f)).start();
    }

    static void enterPage(View view, long durationMs) {
        if (view == null) return;
        view.setAlpha(0.55f);
        view.setTranslationY(10f);
        view.animate().alpha(1f).translationY(0f).setDuration(durationMs)
                .setInterpolator(new DecelerateInterpolator(1.5f)).start();
    }

    static void progress(View view, int value, long durationMs) {
        if (view == null) return;
        view.animate().alpha(value >= 100 ? 0f : 1f).setDuration(durationMs).start();
    }
}
