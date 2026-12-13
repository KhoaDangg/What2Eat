package com.example.comhcmuewhat2eat.model;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * [MVC - MODEL] Thực thể món ăn (Serializable để lưu/khôi phục trạng thái bảng 3×3 qua Bundle).
 * Gồm tên, mô tả, giá (VNĐ), cờ chay, câu quip, imageId (hoặc CUSTOM_IMAGE_ID=-1), 5 bậc độ hiếm và thẻ bữa/khẩu vị.
 */
public class Dish implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final String sub;
    private final int price;
    private final boolean veg;
    private final String quip;
    private final int imageId;
    private final int rarity;
    private final String[] mealTypes;
    private final String[] tastes;

    public static final String[] RARITY_COLORS = {
            "#4B69FF", // 0 - Bình dân (<= 45k)
            "#8847FF", // 1 - Phổ biến (<= 70k)
            "#D32CE6", // 2 - Nâng cấp (<= 110k)
            "#EB4B4B", // 3 - Sang xịn (<= 160k)
            "#E4AE39"  // 4 - Huyền thoại (> 160k)
    };

    public static final String[] RARITY_NAMES = {
            "Bình dân", "Phổ biến", "Nâng cấp", "Sang xịn", "Huyền thoại"
    };

    public Dish(String name, String sub, int priceK, boolean veg, String quip, int imageId,
                String[] mealTypes, String[] tastes) {
        this.name = name;
        this.sub = sub;
        this.price = priceK * 1000;
        this.veg = veg;
        this.quip = quip != null ? quip : "";
        this.imageId = imageId;
        this.rarity = computeRarity(priceK);
        this.mealTypes = mealTypes != null ? mealTypes.clone() : new String[0];
        this.tastes = tastes != null ? tastes.clone() : new String[0];
    }

    // [SỬA NHANH BẬC ĐỘ HIẾM] Đổi mốc giá (đơn vị nghìn đồng) phân loại 5 bậc độ hiếm tại đây
    private int computeRarity(int priceK) {
        if (priceK <= 45) return 0;
        if (priceK <= 70) return 1;
        if (priceK <= 110) return 2;
        if (priceK <= 160) return 3;
        return 4;
    }

    public String getName() { return name; }
    public String getSub() { return sub; }
    public int getPrice() { return price; }
    public boolean isVeg() { return veg; }
    public String getQuip() { return quip; }
    public int getImageId() { return imageId; }
    public int getRarity() { return rarity; }
    public String getRarityColor() { return RARITY_COLORS[rarity]; }
    public String getRarityName() { return RARITY_NAMES[rarity]; }

    public static final int CUSTOM_IMAGE_ID = -1;

    public boolean isCustom() {
        return imageId < 0;
    }

    public List<String> getMealTypes() {
        return Collections.unmodifiableList(Arrays.asList(mealTypes));
    }

    public List<String> getTastes() {
        return Collections.unmodifiableList(Arrays.asList(tastes));
    }

    public boolean matchesMealType(String mealType) {
        if (mealType == null || mealType.trim().isEmpty() || "Tất cả".equalsIgnoreCase(mealType.trim())) {
            return true;
        }
        for (String tag : mealTypes) {
            if ("Tất cả".equalsIgnoreCase(tag) || tag.equalsIgnoreCase(mealType.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean matchesTaste(String taste) {
        if (taste == null || taste.trim().isEmpty() || "Tất cả".equalsIgnoreCase(taste.trim())) {
            return true;
        }
        for (String tag : tastes) {
            if ("Tất cả".equalsIgnoreCase(tag) || tag.equalsIgnoreCase(taste.trim())) {
                return true;
            }
        }
        return false;
    }

    public String getFormattedPrice() {
        return String.format(Locale.US, "%,d đ", price).replace(',', '.');
    }

    public String getShortPrice() {
        return (price / 1000) + "k";
    }
}
