package com.example.comhcmuewhat2eat.ui;

import android.graphics.Color;
import android.view.View;
import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * [MVC - VIEW HELPER] Xử lý Edge-to-Edge cho Android 15+ (targetSdk = 37).
 * Đảm bảo thanh trạng thái/điều hướng nền tối và tự đệm padding để không che nội dung trên mọi màn hình.
 */
public final class UiInsetsHelper {
    private static final int DARK_BAR_COLOR = Color.parseColor("#0F141C");

    private UiInsetsHelper() {}

    public static void enableDarkEdgeToEdge(ComponentActivity activity) {
        EdgeToEdge.enable(
                activity,
                SystemBarStyle.dark(DARK_BAR_COLOR),
                SystemBarStyle.dark(DARK_BAR_COLOR)
        );
    }

    public static void applySystemBarPadding(View rootView) {
        final int initialLeft = rootView.getPaddingLeft();
        final int initialTop = rootView.getPaddingTop();
        final int initialRight = rootView.getPaddingRight();
        final int initialBottom = rootView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(
                    initialLeft + bars.left,
                    initialTop + bars.top,
                    initialRight + bars.right,
                    initialBottom + bars.bottom
            );
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
