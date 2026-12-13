package com.example.comhcmuewhat2eat.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import com.example.comhcmuewhat2eat.R;

/**
 * [MVC - VIEW HELPER] Hiệu ứng chuyển màn hình trượt trái/phải khi mở và đóng các Activity (chuẩn Mortgage).
 */
public final class ActivityTransitionHelper {

    private ActivityTransitionHelper() {}

    public static void startWithSlide(Activity from, Intent intent) {
        from.startActivity(intent);
        applyEnterSlide(from);
    }

    public static void finishWithSlide(Activity activity) {
        activity.finish();
        applyExitSlide(activity);
    }

    @SuppressWarnings("deprecation")
    public static void applyEnterSlide(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            activity.overrideActivityTransition(
                    Activity.OVERRIDE_TRANSITION_OPEN,
                    R.anim.slide_in_right,
                    R.anim.slide_out_left
            );
        } else {
            activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        }
    }

    @SuppressWarnings("deprecation")
    public static void applyExitSlide(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            activity.overrideActivityTransition(
                    Activity.OVERRIDE_TRANSITION_CLOSE,
                    R.anim.slide_in_left,
                    R.anim.slide_out_right
            );
        } else {
            activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        }
    }
}
