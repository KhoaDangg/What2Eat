package com.example.comhcmuewhat2eat.ui;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import com.example.comhcmuewhat2eat.R;
import com.example.comhcmuewhat2eat.model.Dish;
import com.example.comhcmuewhat2eat.model.UserPreferences;
import java.util.List;

/**
 * [MVC - VIEW HELPER] Hộp thoại CRUD quản lý & thêm mới "Món quán ruột" của người dùng.
 * Lưu dữ liệu dạng JSON qua UserPreferences và tự động kích hoạt callback cập nhật hòm quay / bảng 3×3.
 */
public final class CustomDishDialog {

    private static final String[] MEAL_OPTIONS = {"Tất cả", "Sáng", "Trưa", "Tối", "Ăn vặt"};
    private static final String[] TASTE_OPTIONS = {"Tất cả", "Mặn", "Cay", "Nước", "Khô", "Ngọt"};

    private CustomDishDialog() {}

    public static void showManageDialog(Activity activity, UserPreferences userPrefs, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        List<Dish> customDishes = userPrefs.getCustomDishes();
        if (customDishes.isEmpty()) {
            new AlertDialog.Builder(activity)
                    .setTitle(R.string.dialog_custom_dishes_title)
                    .setMessage(R.string.dialog_custom_dishes_empty)
                    .setPositiveButton(R.string.action_add_custom_dish, (d, w) ->
                            showAddDialog(activity, userPrefs, onChanged))
                    .setNegativeButton(R.string.action_close, null)
                    .show();
            return;
        }

        String[] items = new String[customDishes.size()];
        for (int i = 0; i < customDishes.size(); i++) {
            Dish dish = customDishes.get(i);
            items[i] = dish.getName() + " • " + dish.getShortPrice()
                    + (dish.isVeg() ? " (Chay)" : "");
        }

        new AlertDialog.Builder(activity)
                .setTitle(activity.getString(R.string.dialog_custom_dishes_title)
                        + " (" + customDishes.size() + ")")
                .setItems(items, (dialog, which) ->
                        showDishItemActions(activity, customDishes.get(which), userPrefs, onChanged))
                .setPositiveButton(R.string.action_add_custom_dish, (d, w) ->
                        showAddDialog(activity, userPrefs, onChanged))
                .setNeutralButton(R.string.action_clear_all, (d, w) -> {
                    userPrefs.clearCustomDishes();
                    Toast.makeText(activity, R.string.toast_custom_dishes_cleared, Toast.LENGTH_SHORT).show();
                    if (onChanged != null) onChanged.run();
                })
                .setNegativeButton(R.string.action_close, null)
                .show();
    }

    private static void showDishItemActions(Activity activity, Dish dish,
                                            UserPreferences userPrefs, Runnable onChanged) {
        new AlertDialog.Builder(activity)
                .setTitle(dish.getName())
                .setMessage(dish.getSub() + " • " + dish.getFormattedPrice()
                        + "\nBậc: " + dish.getRarityName())
                .setPositiveButton(R.string.action_find_on_maps, (d, w) ->
                        DishDetailDialog.openGoogleMaps(activity, dish.getName()))
                .setNegativeButton(R.string.action_delete, (d, w) -> {
                    userPrefs.removeCustomDish(dish.getName());
                    Toast.makeText(activity, R.string.toast_custom_dish_removed, Toast.LENGTH_SHORT).show();
                    if (onChanged != null) onChanged.run();
                })
                .setNeutralButton(R.string.action_close, null)
                .show();
    }

    public static void showAddDialog(Activity activity, UserPreferences userPrefs, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        View content = LayoutInflater.from(activity).inflate(R.layout.dialog_add_custom_dish, null);
        EditText etName = content.findViewById(R.id.etCustomDishName);
        EditText etPrice = content.findViewById(R.id.etCustomDishPrice);
        EditText etNote = content.findViewById(R.id.etCustomDishNote);
        Spinner spMeal = content.findViewById(R.id.spCustomMealType);
        Spinner spTaste = content.findViewById(R.id.spCustomTaste);
        SwitchCompat swVeg = content.findViewById(R.id.swCustomDishVeg);
        Button btnCancel = content.findViewById(R.id.btnCancelCustomDish);
        Button btnSave = content.findViewById(R.id.btnSaveCustomDish);

        ArrayAdapter<String> mealAdapter = new ArrayAdapter<>(
                activity, android.R.layout.simple_spinner_item, MEAL_OPTIONS);
        mealAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMeal.setAdapter(mealAdapter);

        ArrayAdapter<String> tasteAdapter = new ArrayAdapter<>(
                activity, android.R.layout.simple_spinner_item, TASTE_OPTIONS);
        tasteAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTaste.setAdapter(tasteAdapter);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(content)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String priceText = etPrice.getText().toString().trim();
            String note = etNote.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(activity, "Vui lòng nhập tên món ăn!", Toast.LENGTH_SHORT).show();
                return;
            }

            int priceVnd;
            try {
                priceVnd = Integer.parseInt(priceText);
            } catch (NumberFormatException e) {
                Toast.makeText(activity, "Giá món ăn không hợp lệ!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (priceVnd < 1000) {
                Toast.makeText(activity, "Giá món phải từ 1.000 đ trở lên!", Toast.LENGTH_SHORT).show();
                return;
            }

            int priceK = Math.max(1, Math.round(priceVnd / 1000f));
            String sub = note.isEmpty() ? "Quán ruột của bạn" : "Quán ruột • " + note;
            String meal = MEAL_OPTIONS[spMeal.getSelectedItemPosition()];
            String taste = TASTE_OPTIONS[spTaste.getSelectedItemPosition()];
            boolean veg = swVeg.isChecked();

            Dish newDish = new Dish(
                    name,
                    sub,
                    priceK,
                    veg,
                    "Món quán ruột do chính bạn thêm vào thực đơn!",
                    Dish.CUSTOM_IMAGE_ID,
                    new String[]{meal},
                    new String[]{taste}
            );

            userPrefs.addCustomDish(newDish);
            Toast.makeText(activity, R.string.toast_custom_dish_added, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
            if (onChanged != null) onChanged.run();
        });

        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
    }
}
