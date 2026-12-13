package com.example.comhcmuewhat2eat.model;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * [MVC - MODEL] Quản lý lưu trữ bền vững bằng SharedPreferences (Mở rộng từ Mortgage).
 * Lưu: Tên người dùng, Bộ lọc (ngân sách, bữa, vị, chay), Số lần mở hòm, Lịch sử 10 món, Món yêu thích và JSON Món quán ruột.
 */
public class UserPreferences {
    private static final String PREF_NAME = "what2eat_prefs";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_MEAL_TYPE = "meal_type";
    private static final String KEY_TASTE = "taste";
    private static final String KEY_MAX_PRICE = "max_price";
    private static final String KEY_VEG_ONLY = "veg_only";
    private static final String KEY_SPIN_COUNT = "spin_count";
    private static final String KEY_LAST_CHOICE = "last_choice";
    private static final String KEY_FAVORITES = "favorites";
    private static final String KEY_HISTORY = "spin_history";
    private static final String KEY_CUSTOM_DISHES = "custom_dishes_json";
    private static final String HISTORY_DELIM = "||";
    private static final int MAX_HISTORY_ITEMS = 10;

    private final SharedPreferences prefs;

    public UserPreferences(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveFilter(String userName, String mealType, String taste, int maxPrice) {
        String safeName = (userName == null || userName.trim().isEmpty()) ? "Bạn" : userName.trim();
        prefs.edit()
                .putString(KEY_USER_NAME, safeName)
                .putString(KEY_MEAL_TYPE, mealType)
                .putString(KEY_TASTE, taste)
                .putInt(KEY_MAX_PRICE, Math.max(0, maxPrice))
                .apply();
    }

    public void saveCaseSettings(int maxPrice, boolean vegOnly) {
        prefs.edit()
                .putInt(KEY_MAX_PRICE, Math.max(0, maxPrice))
                .putBoolean(KEY_VEG_ONLY, vegOnly)
                .apply();
    }

    public void resetFilter() {
        prefs.edit()
                .putString(KEY_MEAL_TYPE, "Tất cả")
                .putString(KEY_TASTE, "Tất cả")
                .putInt(KEY_MAX_PRICE, 50000)
                .putBoolean(KEY_VEG_ONLY, false)
                .apply();
    }

    public void recordSpin(String dishName) {
        List<String> history = getHistory();
        if (dishName != null && !dishName.trim().isEmpty()) {
            history.add(0, dishName.trim());
            while (history.size() > MAX_HISTORY_ITEMS) {
                history.remove(history.size() - 1);
            }
        }
        StringBuilder joined = new StringBuilder();
        for (int i = 0; i < history.size(); i++) {
            if (i > 0) joined.append(HISTORY_DELIM);
            joined.append(history.get(i));
        }

        prefs.edit()
                .putInt(KEY_SPIN_COUNT, getSpinCount() + 1)
                .putString(KEY_LAST_CHOICE, dishName)
                .putString(KEY_HISTORY, joined.toString())
                .apply();
    }

    public List<String> getHistory() {
        String raw = prefs.getString(KEY_HISTORY, "");
        List<String> result = new ArrayList<>();
        if (raw.isEmpty()) return result;
        String[] parts = raw.split("\\|\\|");
        for (String p : parts) {
            if (!p.trim().isEmpty()) {
                result.add(p.trim());
            }
        }
        return result;
    }

    public void clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply();
    }

    // [MÓN QUÁN RUỘT - JSON] Đọc/lưu danh sách món tự thêm dưới dạng JSONArray trong SharedPreferences
    public List<Dish> getCustomDishes() {
        List<Dish> result = new ArrayList<>();
        String json = prefs.getString(KEY_CUSTOM_DISHES, "");
        if (json.isEmpty()) return result;
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String name = obj.optString("name", "").trim();
                if (name.isEmpty()) continue;
                String sub = obj.optString("sub", "Quán ruột của bạn");
                int priceK = Math.max(1, obj.optInt("priceK", 35));
                boolean veg = obj.optBoolean("veg", false);
                String quip = obj.optString("quip", "Món quán ruột tự thêm!");
                String mealType = obj.optString("mealType", "Tất cả");
                String taste = obj.optString("taste", "Tất cả");

                result.add(new Dish(
                        name,
                        sub,
                        priceK,
                        veg,
                        quip,
                        Dish.CUSTOM_IMAGE_ID,
                        new String[]{mealType},
                        new String[]{taste}
                ));
            }
        } catch (JSONException ignored) {
            // Bỏ qua dữ liệu hỏng nếu có
        }
        return result;
    }

    public void addCustomDish(Dish dish) {
        if (dish == null || dish.getName().trim().isEmpty()) return;
        List<Dish> existing = getCustomDishes();
        existing.removeIf(d -> d.getName().equalsIgnoreCase(dish.getName().trim()));
        existing.add(dish);
        saveCustomDishes(existing);
    }

    public boolean removeCustomDish(String dishName) {
        if (dishName == null) return false;
        List<Dish> existing = getCustomDishes();
        boolean removed = existing.removeIf(d -> d.getName().equalsIgnoreCase(dishName.trim()));
        if (removed) {
            saveCustomDishes(existing);
        }
        return removed;
    }

    public void clearCustomDishes() {
        prefs.edit().remove(KEY_CUSTOM_DISHES).apply();
    }

    private void saveCustomDishes(List<Dish> dishes) {
        JSONArray array = new JSONArray();
        for (Dish d : dishes) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("name", d.getName());
                obj.put("sub", d.getSub());
                obj.put("priceK", Math.max(1, d.getPrice() / 1000));
                obj.put("veg", d.isVeg());
                obj.put("quip", d.getQuip());
                String meal = d.getMealTypes().isEmpty() ? "Tất cả" : d.getMealTypes().get(0);
                String taste = d.getTastes().isEmpty() ? "Tất cả" : d.getTastes().get(0);
                obj.put("mealType", meal);
                obj.put("taste", taste);
                array.put(obj);
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_CUSTOM_DISHES, array.toString()).apply();
    }

    public String getUserName() { return prefs.getString(KEY_USER_NAME, "Bạn"); }
    public String getMealType() { return prefs.getString(KEY_MEAL_TYPE, "Tất cả"); }
    public String getTaste() { return prefs.getString(KEY_TASTE, "Tất cả"); }
    public int getMaxPrice() { return prefs.getInt(KEY_MAX_PRICE, 50000); }
    public boolean isVegOnly() { return prefs.getBoolean(KEY_VEG_ONLY, false); }
    public int getSpinCount() { return prefs.getInt(KEY_SPIN_COUNT, 0); }
    public String getLastChoice() { return prefs.getString(KEY_LAST_CHOICE, ""); }

    public void addFavorite(String dishLabel) {
        Set<String> favs = getFavorites();
        favs.add(dishLabel);
        prefs.edit().putStringSet(KEY_FAVORITES, favs).apply();
    }

    public void removeFavorite(String dishLabel) {
        Set<String> favs = getFavorites();
        if (favs.remove(dishLabel)) {
            prefs.edit().putStringSet(KEY_FAVORITES, favs).apply();
        }
    }

    public void clearFavorites() {
        prefs.edit().remove(KEY_FAVORITES).apply();
    }

    public Set<String> getFavorites() {
        Set<String> saved = prefs.getStringSet(KEY_FAVORITES, null);
        return saved != null ? new HashSet<>(saved) : new HashSet<>();
    }
}
