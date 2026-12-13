package com.example.comhcmuewhat2eat.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * [MVC - MODEL] Quản lý danh mục 53 món mặc định + món quán ruột, bộ lọc đa tiêu chí
 * và toàn bộ trạng thái bàn chơi Lật ô 3×3 (ma trận grid[3][3], revealed[3][3], giới hạn lượt lật).
 */
public class FoodPickerModel {
    public static final int SIDE = 3;
    // [SỬA NHANH LƯỢT LẬT 3x3] Đổi số lượt lật tối đa mỗi ván tại đây
    public static final int MAX_FLIPS = 2;

    private final Dish[][] grid;
    private final boolean[][] revealed;
    private int revealedCount;
    private final List<Dish> baseCatalog;
    private final List<Dish> catalog;
    private final Random random = new Random();

    public FoodPickerModel() {
        grid = new Dish[SIDE][SIDE];
        revealed = new boolean[SIDE][SIDE];
        baseCatalog = createCatalog();
        catalog = new ArrayList<>(baseCatalog);
    }

    public void setCustomDishes(List<Dish> customDishes) {
        catalog.clear();
        catalog.addAll(baseCatalog);
        if (customDishes != null) {
            catalog.addAll(customDishes);
        }
    }

    private static String[] tags(String... values) {
        return values;
    }

    private List<Dish> createCatalog() {
        List<Dish> list = new ArrayList<>();
        // Bậc Bình dân & Phổ biến (25k - 65k)
        list.add(new Dish("Bánh mì", "Thịt nướng • Việt Nam", 25, false,
                "Vũ khí cận chiến của dân văn phòng.", 2,
                tags("Sáng", "Trưa", "Ăn vặt"), tags("Mặn", "Khô")));
        list.add(new Dish("Bánh mì chay", "Chay • Việt Nam", 25, true,
                "Nhanh gọn, nhẹ bụng.", 34,
                tags("Sáng", "Trưa", "Ăn vặt"), tags("Mặn", "Khô")));
        list.add(new Dish("Cháo sườn", "Món ăn trưa • Việt Nam", 25, false,
                "Ấm bụng giữa trưa.", 23,
                tags("Sáng", "Trưa", "Ăn vặt"), tags("Mặn", "Nước")));
        list.add(new Dish("Cơm chay", "Đậu hũ & rau • Việt Nam", 35, true,
                "Ăn chay nhưng chiến hết mình.", 7,
                tags("Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Xôi mặn", "Gà, thịt hoặc chả • Việt Nam", 35, false,
                "Dẻo dai đến hết ca chiều.", 123,
                tags("Sáng", "Trưa", "Ăn vặt"), tags("Mặn", "Khô")));
        list.add(new Dish("Bánh cuốn", "Món ăn trưa • Việt Nam", 35, false,
                "Mềm mịn, dễ ăn.", 14,
                tags("Sáng", "Trưa", "Ăn vặt"), tags("Mặn", "Khô", "Ngọt")));
        list.add(new Dish("Gỏi cuốn chay", "Chay • Việt Nam", 35, true,
                "Thanh mát, nhẹ nhàng.", 35,
                tags("Trưa", "Ăn vặt"), tags("Khô", "Ngọt")));
        list.add(new Dish("Bún chay", "Đậu hũ & rau • Việt Nam", 35, true,
                "Nhẹ bụng mà vẫn đủ chất.", 78,
                tags("Sáng", "Trưa", "Tối"), tags("Mặn", "Nước")));
        list.add(new Dish("Bánh mì kebab", "Doner kebab • Thổ Nhĩ Kỳ", 35, false,
                "Gọn lẹ, đầy đặn.", 107,
                tags("Sáng", "Trưa", "Ăn vặt"), tags("Mặn", "Khô", "Cay")));
        list.add(new Dish("Hủ tiếu", "Món ăn trưa • Việt Nam", 40, false,
                "Nước dùng ngọt thanh.", 11,
                tags("Sáng", "Trưa", "Tối"), tags("Mặn", "Nước", "Ngọt")));
        list.add(new Dish("Bún thịt nướng", "Món ăn trưa • Việt Nam", 40, false,
                "Thơm mùi thịt nướng.", 13,
                tags("Trưa", "Tối"), tags("Mặn", "Khô", "Ngọt")));
        list.add(new Dish("Mì nấm chay", "Chay • Việt Nam", 40, true,
                "Nước nấm ngọt tự nhiên.", 33,
                tags("Sáng", "Trưa", "Tối"), tags("Nước", "Ngọt")));
        list.add(new Dish("Cơm bình dân", "Chọn món mặn, rau & canh", 40, false,
                "Chân ái mỗi ngày.", 36,
                tags("Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Cơm tấm", "Sườn bì chả • Việt Nam", 45, false,
                "Sườn có thể gãy. Kèo này thì không.", 0,
                tags("Sáng", "Trưa", "Tối"), tags("Mặn", "Khô", "Ngọt")));
        list.add(new Dish("Bánh mì chảo", "Trứng, pa tê & xúc xích • Việt Nam", 45, false,
                "Nóng hơn cả nhóm chat công ty.", 124,
                tags("Sáng", "Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Cháo gà", "Gà xé & hành tiêu • Việt Nam", 45, false,
                "Một bát hồi máu giữa giờ làm.", 121,
                tags("Sáng", "Trưa", "Tối"), tags("Mặn", "Nước")));
        list.add(new Dish("Cơm gà Hội An", "Món ăn trưa • Việt Nam", 45, false,
                "Cơm vàng ươm, gà xé thơm.", 9,
                tags("Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Mì Quảng", "Món ăn trưa • Việt Nam", 45, false,
                "Đậm đà chuẩn vị miền Trung.", 12,
                tags("Sáng", "Trưa", "Tối"), tags("Mặn", "Nước", "Cay")));
        list.add(new Dish("Bún riêu", "Phần ăn trưa / người", 45, false,
                "Chua thanh vị cà chua.", 42,
                tags("Sáng", "Trưa", "Tối"), tags("Mặn", "Nước")));
        list.add(new Dish("Bún chả", "Chả nướng • Việt Nam", 50, false,
                "Một pha gắp chả đi vào lòng người.", 3,
                tags("Trưa", "Tối"), tags("Mặn", "Khô", "Ngọt")));
        list.add(new Dish("Nui xào bò", "Nui, bò & rau • Việt Nam", 50, false,
                "Nui deadline lại. Ăn trước đã.", 120,
                tags("Sáng", "Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Bún bò Huế", "Món ăn trưa • Việt Nam", 50, false,
                "Đậm vị sả ớt.", 10,
                tags("Sáng", "Trưa", "Tối"), tags("Mặn", "Nước", "Cay")));
        list.add(new Dish("Cơm rang dưa bò", "Món ăn trưa • Việt Nam", 50, false,
                "Chắc bụng cả buổi chiều.", 16,
                tags("Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Phở bò", "Tái nạm • Việt Nam", 55, false,
                "Đời có thể nhạt. Nước phở thì không.", 1,
                tags("Sáng", "Trưa", "Tối"), tags("Mặn", "Nước")));
        list.add(new Dish("Bún đậu mắm tôm", "Món ăn trưa • Việt Nam", 55, false,
                "Mẹt đầy đủ đậu rán, chả cốm.", 15,
                tags("Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Cơm xá xíu", "Thịt xá xíu & cơm • Món Hoa", 55, false,
                "Xá xíu một chút. No cả buổi.", 125,
                tags("Trưa", "Tối"), tags("Mặn", "Khô", "Ngọt")));
        list.add(new Dish("Mì xá xíu", "Mì trứng & thịt xá xíu • Món Hoa", 55, false,
                "Sợi mì dài hơn thời gian nghỉ trưa.", 127,
                tags("Sáng", "Trưa", "Tối"), tags("Mặn", "Nước", "Ngọt")));
        list.add(new Dish("Miến xào", "Thịt & rau • Việt Nam", 55, false,
                "Miến này không phải miếng mồi deadline.", 131,
                tags("Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Cơm gà xối mỡ", "Phần ăn trưa / người", 55, false,
                "Da giòn rụm, cơm chiên đỏ.", 39,
                tags("Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Bánh canh cua", "Phần ăn trưa / người", 60, false,
                "Sánh đặc, nhiều topping.", 43,
                tags("Sáng", "Trưa", "Tối"), tags("Mặn", "Nước")));
        list.add(new Dish("Gà rán", "Giòn cay • Quốc tế", 65, false,
                "Winner winner, chicken lunch.", 6,
                tags("Trưa", "Tối", "Ăn vặt"), tags("Mặn", "Khô", "Cay")));
        list.add(new Dish("Bò kho bánh mì", "Bò hầm & bánh mì • Việt Nam", 65, false,
                "Chấm bánh mì. Đừng chấm công muộn.", 122,
                tags("Sáng", "Trưa", "Tối"), tags("Mặn", "Nước", "Cay")));
        list.add(new Dish("Mì cay Hàn Quốc", "Một tô • Hàn Quốc", 65, false,
                "Cay tê đầu lưỡi, tỉnh ngủ ngay.", 94,
                tags("Trưa", "Tối", "Ăn vặt"), tags("Mặn", "Nước", "Cay")));
        list.add(new Dish("Burger bò", "Món ăn trưa • Quốc tế", 65, false,
                "Gọn gàng, đầy năng lượng.", 28,
                tags("Trưa", "Tối", "Ăn vặt"), tags("Mặn", "Khô")));

        // Bậc Nâng cấp (75k - 110k)
        list.add(new Dish("Cơm vịt quay", "Vịt quay & cơm • Món Hoa", 75, false,
                "Da giòn. Tinh thần cũng lên.", 126,
                tags("Trưa", "Tối"), tags("Mặn", "Khô", "Ngọt")));
        list.add(new Dish("Pad Thai", "Món ăn trưa • Thái Lan", 75, false,
                "Chua ngọt đậm vị me.", 30,
                tags("Trưa", "Tối"), tags("Khô", "Cay", "Ngọt")));
        list.add(new Dish("Bò né", "Phần ăn trưa / người", 75, false,
                "Xèo xèo trên chảo gang.", 44,
                tags("Sáng", "Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Burger gà & khoai tây", "Gà giòn & khoai tây • Quốc tế", 80, false,
                "Cắn một phát. Hết phân vân.", 129,
                tags("Trưa", "Tối", "Ăn vặt"), tags("Mặn", "Khô")));
        list.add(new Dish("Mì Ý bò bằm", "Món ăn trưa • Ý", 80, false,
                "Cổ điển nhưng chưa bao giờ sai.", 29,
                tags("Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Bibimbap", "Cơm trộn • Hàn Quốc", 85, false,
                "Trộn cơm. Đừng trộn deadline.", 8,
                tags("Trưa", "Tối"), tags("Mặn", "Khô", "Cay")));
        list.add(new Dish("Bò lúc lắc", "Món ăn trưa • Việt Nam", 85, false,
                "Bò mềm, khoai tây giòn.", 17,
                tags("Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Cơm niêu Singapore", "Một niêu / người", 85, false,
                "Cơm cháy giòn rụm dưới đáy.", 90,
                tags("Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Ramen", "Món ăn trưa • Nhật Bản", 100, false,
                "Nước dùng ninh đậm đà.", 24,
                tags("Trưa", "Tối"), tags("Mặn", "Nước")));
        list.add(new Dish("Pizza", "Phô mai • Ý", 100, false,
                "Một miếng cho bạn. Phần còn lại cũng vậy.", 5,
                tags("Trưa", "Tối", "Ăn vặt"), tags("Mặn", "Khô")));
        list.add(new Dish("Mì udon xào", "Hải sản & rau • Nhật Bản", 110, false,
                "Sợi to. Kèo thơm.", 128,
                tags("Trưa", "Tối"), tags("Mặn", "Khô")));

        // Bậc Sang xịn & Huyền thoại (115k - 230k)
        list.add(new Dish("Salad quinoa đậu gà", "Chay • Healthy", 115, true,
                "Healthy chuẩn bài.", 61,
                tags("Trưa", "Tối", "Ăn vặt"), tags("Khô", "Ngọt")));
        list.add(new Dish("Lẩu nấm chay", "Chay • Phần cá nhân", 120, true,
                "Nồi lẩu nấm thanh ngọt.", 32,
                tags("Trưa", "Tối"), tags("Nước", "Ngọt")));
        list.add(new Dish("Dimsum", "Khoảng 3 xửng / người", 130, false,
                "Đổi gió kiểu Hồng Kông.", 86,
                tags("Sáng", "Trưa", "Ăn vặt"), tags("Mặn", "Khô")));
        list.add(new Dish("Sushi cá hồi", "Cá hồi • Nhật Bản", 150, false,
                "Legendary drop. Ví bạn vừa disconnect.", 4,
                tags("Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Falafel kèm pita", "Đậu gà, rau & bánh pita", 150, true,
                "Chay kiểu Trung Đông siêu lạ.", 119,
                tags("Trưa", "Tối", "Ăn vặt"), tags("Mặn", "Khô")));
        list.add(new Dish("Mì Ý sốt cà chua & phô mai", "Cà chua & mascarpone • Ý", 170, false,
                "Sốt cà chua cứu một ngày nhạt nhẽo.", 130,
                tags("Trưa", "Tối"), tags("Khô", "Ngọt")));
        list.add(new Dish("Bò bít tết", "Phần ăn trưa / người", 180, false,
                "Tự thưởng sau một tuần cày cuốc.", 62,
                tags("Trưa", "Tối"), tags("Mặn", "Khô")));
        list.add(new Dish("Sườn nướng BBQ", "Kèm cơm hoặc khoai tây", 230, false,
                "Huyền thoại xuất hiện! Kèo quá cháy.", 68,
                tags("Trưa", "Tối"), tags("Mặn", "Khô", "Ngọt")));

        return list;
    }

    public List<Dish> getCatalog() {
        return Collections.unmodifiableList(catalog);
    }

    // [BỘ LỌC ĐA TIÊU CHÍ] Lọc chính xác theo Giá tối đa, Chay, Bữa ăn và Khẩu vị
    public List<Dish> getStrictEligibleDishes(int maxPrice, boolean vegOnly, String mealType, String taste) {
        List<Dish> result = new ArrayList<>();
        for (Dish d : catalog) {
            boolean matchVeg = !vegOnly || d.isVeg();
            boolean matchPrice = maxPrice <= 0 || d.getPrice() <= maxPrice;
            boolean matchMeal = d.matchesMealType(mealType);
            boolean matchTaste = d.matchesTaste(taste);
            if (matchVeg && matchPrice && matchMeal && matchTaste) {
                result.add(d);
            }
        }
        return result;
    }

    public List<Dish> getEligibleDishes(int maxPrice, boolean vegOnly) {
        return getEligibleDishes(maxPrice, vegOnly, "Tất cả", "Tất cả");
    }

    public List<Dish> getEligibleDishes(int maxPrice, boolean vegOnly, String mealType, String taste) {
        List<Dish> strict = getStrictEligibleDishes(maxPrice, vegOnly, mealType, taste);
        if (!strict.isEmpty()) {
            return strict;
        }
        // Fallback cấp 1: giữ nguyên ngân sách & chay, bỏ lọc bữa ăn/khẩu vị
        List<Dish> priceVegFallback = getStrictEligibleDishes(maxPrice, vegOnly, "Tất cả", "Tất cả");
        if (!priceVegFallback.isEmpty()) {
            return priceVegFallback;
        }
        // Fallback cấp 2: chỉ giữ yêu cầu chay
        List<Dish> vegFallback = new ArrayList<>();
        for (Dish d : catalog) {
            if (!vegOnly || d.isVeg()) {
                vegFallback.add(d);
            }
        }
        return vegFallback.isEmpty() ? new ArrayList<>(catalog) : vegFallback;
    }

    public Dish pickRandom(List<Dish> pool) {
        if (pool == null || pool.isEmpty()) return catalog.get(0);
        return pool.get(random.nextInt(pool.size()));
    }

    public int resetBoardByFilter(String mealType, String taste, int maxPrice, boolean vegOnly) {
        List<Dish> strictMatches = getStrictEligibleDishes(maxPrice, vegOnly, mealType, taste);
        int matchedCount = strictMatches.size();
        List<Dish> boardPool = new ArrayList<>(strictMatches);

        if (boardPool.size() < SIDE * SIDE) {
            List<Dish> secondary = getEligibleDishes(maxPrice, vegOnly, "Tất cả", "Tất cả");
            Collections.shuffle(secondary, random);
            for (Dish d : secondary) {
                if (!boardPool.contains(d)) {
                    boardPool.add(d);
                }
                if (boardPool.size() >= SIDE * SIDE) break;
            }
        }
        if (boardPool.size() < SIDE * SIDE) {
            List<Dish> allCopy = new ArrayList<>(catalog);
            Collections.shuffle(allCopy, random);
            for (Dish d : allCopy) {
                if ((!vegOnly || d.isVeg()) && !boardPool.contains(d)) {
                    boardPool.add(d);
                }
                if (boardPool.size() >= SIDE * SIDE) break;
            }
        }
        if (boardPool.size() < SIDE * SIDE) {
            List<Dish> allCopy = new ArrayList<>(catalog);
            Collections.shuffle(allCopy, random);
            for (Dish d : allCopy) {
                if (!boardPool.contains(d)) {
                    boardPool.add(d);
                }
                if (boardPool.size() >= SIDE * SIDE) break;
            }
        }

        Collections.shuffle(boardPool, random);
        revealedCount = 0;
        int idx = 0;
        for (int r = 0; r < SIDE; r++) {
            for (int c = 0; c < SIDE; c++) {
                grid[r][c] = boardPool.get(idx++);
                revealed[r][c] = false;
            }
        }
        return matchedCount;
    }

    public void resetBoardByFilter(String mealType, String taste, int maxPrice) {
        resetBoardByFilter(mealType, taste, maxPrice, false);
    }

    public Dish revealCell(int row, int col) {
        if (row < 0 || row >= SIDE || col < 0 || col >= SIDE
                || revealed[row][col] || revealedCount >= MAX_FLIPS) {
            return null;
        }
        revealed[row][col] = true;
        revealedCount++;
        return grid[row][col];
    }

    public Dish getCellDish(int row, int col) {
        if (row < 0 || row >= SIDE || col < 0 || col >= SIDE) return null;
        return grid[row][col];
    }

    public boolean isCellRevealed(int row, int col) {
        if (row < 0 || row >= SIDE || col < 0 || col >= SIDE) return false;
        return revealed[row][col];
    }

    public Dish[] flattenBoard() {
        Dish[] flat = new Dish[SIDE * SIDE];
        int idx = 0;
        for (int r = 0; r < SIDE; r++) {
            for (int c = 0; c < SIDE; c++) {
                flat[idx++] = grid[r][c];
            }
        }
        return flat;
    }

    public boolean[] flattenRevealed() {
        boolean[] flat = new boolean[SIDE * SIDE];
        int idx = 0;
        for (int r = 0; r < SIDE; r++) {
            for (int c = 0; c < SIDE; c++) {
                flat[idx++] = revealed[r][c];
            }
        }
        return flat;
    }

    public boolean restoreBoard(Dish[] flatDishes, boolean[] flatRevealed) {
        if (flatDishes == null || flatRevealed == null
                || flatDishes.length != SIDE * SIDE || flatRevealed.length != SIDE * SIDE) {
            return false;
        }
        int count = 0;
        int idx = 0;
        for (int r = 0; r < SIDE; r++) {
            for (int c = 0; c < SIDE; c++) {
                if (flatDishes[idx] == null) return false;
                grid[r][c] = flatDishes[idx];
                revealed[r][c] = flatRevealed[idx];
                if (flatRevealed[idx]) count++;
                idx++;
            }
        }
        revealedCount = count;
        return true;
    }

    public int getRemainingFlips() {
        return Math.max(0, MAX_FLIPS - revealedCount);
    }

    public boolean isRoundFinished() {
        return revealedCount >= MAX_FLIPS;
    }
}
