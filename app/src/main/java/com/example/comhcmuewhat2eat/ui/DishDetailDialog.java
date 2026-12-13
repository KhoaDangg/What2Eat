package com.example.comhcmuewhat2eat.ui;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.comhcmuewhat2eat.R;
import com.example.comhcmuewhat2eat.model.Dish;
import com.example.comhcmuewhat2eat.model.FoodImageLoader;
import com.example.comhcmuewhat2eat.model.UserPreferences;
import java.util.Locale;

/**
 * [MVC - VIEW HELPER] Hộp thoại hiển thị chi tiết món ăn dùng chung cho MainActivity và FoodGridActivity.
 * Gồm ảnh món ăn, bậc độ hiếm, câu quip, nút lưu yêu thích và Implicit Intent mở Google Maps tìm quán gần đây.
 */
public final class DishDetailDialog {

    private DishDetailDialog() {}

    public static void show(Activity activity, Dish dish, UserPreferences userPrefs) {
        if (activity == null || dish == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        View content = LayoutInflater.from(activity).inflate(R.layout.dialog_dish_detail, null);
        View root = content.findViewById(R.id.dialogDishRoot);
        TextView tvTier = content.findViewById(R.id.tvDialogTier);
        TextView tvTitle = content.findViewById(R.id.tvDialogTitle);
        TextView tvSub = content.findViewById(R.id.tvDialogSub);
        ImageView ivDish = content.findViewById(R.id.ivDialogDish);
        TextView tvQuip = content.findViewById(R.id.tvDialogQuip);
        Button btnMaps = content.findViewById(R.id.btnDialogMaps);
        Button btnFavorite = content.findViewById(R.id.btnDialogFavorite);
        Button btnClose = content.findViewById(R.id.btnDialogClose);

        int rarityColor = Color.parseColor(dish.getRarityColor());

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.parseColor("#161D28"));
        cardBg.setCornerRadius(dpToPx(activity, 18));
        cardBg.setStroke(dpToPx(activity, 2), rarityColor);
        root.setBackground(cardBg);

        tvTier.setText(dish.getRarityName().toUpperCase(Locale.ROOT));
        tvTier.setTextColor(rarityColor);

        tvTitle.setText(dish.getName());
        tvSub.setText(dish.getSub() + " • " + dish.getFormattedPrice());

        GradientDrawable imgBg = new GradientDrawable();
        imgBg.setColor(Color.parseColor("#0F141C"));
        imgBg.setCornerRadius(dpToPx(activity, 12));
        imgBg.setStroke(dpToPx(activity, 3), rarityColor);
        ivDish.setBackground(imgBg);
        ivDish.setClipToOutline(true);
        FoodImageLoader.loadDishBitmapAsync(activity, dish.getImageId(), ivDish);

        if (!dish.getQuip().isEmpty()) {
            tvQuip.setText("\"" + dish.getQuip() + "\"");
            tvQuip.setVisibility(View.VISIBLE);
        }

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(content)
                .create();

        btnMaps.setOnClickListener(v -> {
            dialog.dismiss();
            openGoogleMaps(activity, dish.getName());
        });

        btnFavorite.setOnClickListener(v -> {
            userPrefs.addFavorite(dish.getName() + " (" + dish.getShortPrice() + ")");
            Toast.makeText(activity, R.string.toast_favorite_saved, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
    }

    public static void openGoogleMaps(Context context, String dishQuery) {
        Uri mapUri = Uri.parse("https://www.google.com/maps/search/" + Uri.encode(dishQuery + " gần đây"));
        Intent intent = new Intent(Intent.ACTION_VIEW, mapUri);
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.toast_maps_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    private static int dpToPx(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }
}
