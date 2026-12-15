package com.meranoli.beta;

import android.content.Context;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;

import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import com.airbnb.lottie.LottieAnimationView;

/**
 * Micro-interactions for the app. Free, established libraries only:
 * Lottie (airbnb, Apache 2.0) for the like heart, AndroidX DynamicAnimation (Apache 2.0) for springs.
 * Reduce-motion (animator duration scale 0) turns every effect off: values are set, nothing moves.
 */
final class Motion {
  private Motion(){}

  static boolean reduce(Context c){
    return Settings.Global.getFloat(c.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
  }

  /** Like heart (Lottie, useAnimations "heart", MIT). Red outline; red fill on like. */
  static LottieAnimationView heartView(Context c){
    LottieAnimationView v = new LottieAnimationView(c);
    v.setAnimation(R.raw.heart_like);
    v.setRepeatCount(0);
    v.setProgress(0f);
    return v;
  }

  /** Toggle the heart. On plays the fill; off resets it. Reduce-motion jumps to the end state. */
  static void heart(LottieAnimationView v, boolean on, boolean animate){
    v.cancelAnimation();
    if(!on){ v.setProgress(0f); return; }
    if(!animate || reduce(v.getContext())){ v.setProgress(1f); return; }
    v.setProgress(0f);
    v.playAnimation();
  }

  /** Three dots that hop in turn with a spring, looping about every 1.1 s. Static under reduce-motion. */
  static void typingDots(final View[] dots){
    if(dots.length == 0 || reduce(dots[0].getContext())) return;
    final float density = dots[0].getResources().getDisplayMetrics().density;
    final float hop = -4f * density;
    for(int i = 0; i < dots.length; i++){
      final View dot = dots[i];
      final Runnable[] cycle = new Runnable[1];
      cycle[0] = () -> {
        if(!dot.isAttachedToWindow()) return;          // stops when the row is gone
        SpringAnimation up = spring(dot, DynamicAnimation.TRANSLATION_Y, hop);
        up.addEndListener((a, canceled, value, velocity) -> {
          if(!canceled) spring(dot, DynamicAnimation.TRANSLATION_Y, 0f).start();
        });
        up.start();
        dot.postDelayed(cycle[0], 1100L);
      };
      dot.postDelayed(cycle[0], i * 150L);
    }
  }

  /** Press: the view springs to 94% while touched and back on release. Clicks still fire. */
  static void press(final View v){
    v.setOnTouchListener((view, e) -> {
      if(reduce(view.getContext())) return false;
      switch(e.getActionMasked()){
        case MotionEvent.ACTION_DOWN: scaleTo(view, 0.94f); break;
        case MotionEvent.ACTION_UP:
        case MotionEvent.ACTION_CANCEL: scaleTo(view, 1f); break;
        default: break;
      }
      return false;
    });
  }

  /** Pop: a quick spring from 85% back to full size, for toggles and selections. */
  static void pop(View v){
    if(reduce(v.getContext())) return;
    v.setScaleX(0.85f); v.setScaleY(0.85f);
    scaleTo(v, 1f);
  }

  private static void scaleTo(View v, float target){
    Object prev = v.getTag(R.id.motion_scale);
    if(prev instanceof SpringAnimation[]){ ((SpringAnimation[]) prev)[0].cancel(); ((SpringAnimation[]) prev)[1].cancel(); }
    SpringAnimation sx = spring(v, DynamicAnimation.SCALE_X, target);
    SpringAnimation sy = spring(v, DynamicAnimation.SCALE_Y, target);
    v.setTag(R.id.motion_scale, new SpringAnimation[]{sx, sy});
    sx.start(); sy.start();
  }

  private static SpringAnimation spring(View v, DynamicAnimation.ViewProperty prop, float target){
    SpringAnimation s = new SpringAnimation(v, prop, target);
    s.setSpring(new SpringForce(target)
        .setStiffness(SpringForce.STIFFNESS_MEDIUM)
        .setDampingRatio(SpringForce.DAMPING_RATIO_LOW_BOUNCY));
    return s;
  }
}
