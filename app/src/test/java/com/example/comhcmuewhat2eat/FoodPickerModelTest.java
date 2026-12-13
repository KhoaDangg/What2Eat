package com.example.comhcmuewhat2eat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.comhcmuewhat2eat.model.Dish;
import com.example.comhcmuewhat2eat.model.FoodPickerModel;
import java.util.List;
import org.junit.Test;

public class FoodPickerModelTest {

    @Test
    public void strictFilterRespectsBudgetVegMealAndTaste() {
        FoodPickerModel model = new FoodPickerModel();

        List<Dish> dishes = model.getStrictEligibleDishes(45000, true, "Sáng", "Nước");
        assertFalse(dishes.isEmpty());
        for (Dish d : dishes) {
            assertTrue(d.isVeg());
            assertTrue(d.getPrice() <= 45000);
            assertTrue(d.matchesMealType("Sáng"));
            assertTrue(d.matchesTaste("Nước"));
        }
    }

    @Test
    public void strictBudgetNeverExceedsMaxPrice() {
        FoodPickerModel model = new FoodPickerModel();

        List<Dish> dishes = model.getStrictEligibleDishes(35000, false, "Tất cả", "Tất cả");
        assertFalse(dishes.isEmpty());
        for (Dish d : dishes) {
            assertTrue("Dish " + d.getName() + " exceeds 35k", d.getPrice() <= 35000);
        }
    }

    @Test
    public void eligibleDishesFallsBackWhenStrictIsEmpty() {
        FoodPickerModel model = new FoodPickerModel();

        List<Dish> strict = model.getStrictEligibleDishes(25000, true, "Tối", "Cay");
        assertTrue(strict.isEmpty());

        List<Dish> fallback = model.getEligibleDishes(25000, true, "Tối", "Cay");
        assertFalse(fallback.isEmpty());
        for (Dish d : fallback) {
            assertTrue(d.isVeg());
        }
    }

    @Test
    public void boardLimitsFlipsAndRestoresState() {
        FoodPickerModel model = new FoodPickerModel();
        model.resetBoardByFilter("Trưa", "Mặn", 100000, false);

        assertEquals(FoodPickerModel.MAX_FLIPS, model.getRemainingFlips());
        assertFalse(model.isRoundFinished());

        Dish first = model.revealCell(0, 0);
        assertNotNull(first);
        assertNull(model.revealCell(0, 0)); // Không lật lại cùng 1 ô
        assertEquals(FoodPickerModel.MAX_FLIPS - 1, model.getRemainingFlips());

        Dish second = model.revealCell(1, 1);
        assertNotNull(second);
        assertTrue(model.isRoundFinished());
        assertNull(model.revealCell(2, 2)); // Hết lượt lật

        Dish[] savedBoard = model.flattenBoard();
        boolean[] savedRevealed = model.flattenRevealed();

        FoodPickerModel restored = new FoodPickerModel();
        assertTrue(restored.restoreBoard(savedBoard, savedRevealed));
        assertTrue(restored.isRoundFinished());
        assertTrue(restored.isCellRevealed(0, 0));
        assertTrue(restored.isCellRevealed(1, 1));
        assertFalse(restored.isCellRevealed(2, 2));
        assertEquals(first.getName(), restored.getCellDish(0, 0).getName());
    }

    @Test
    public void customDishesAreIncludedInFilterAndWildcardTagsMatch() {
        FoodPickerModel model = new FoodPickerModel();
        int baseSize = model.getCatalog().size();

        Dish custom = new Dish(
                "Cơm tấm cổng sau",
                "Quán ruột • Cổng sau HCMUE",
                30,
                false,
                "Ngon bổ rẻ",
                Dish.CUSTOM_IMAGE_ID,
                new String[]{"Tất cả"},
                new String[]{"Mặn"}
        );
        assertTrue(custom.isCustom());

        model.setCustomDishes(java.util.Collections.singletonList(custom));
        assertEquals(baseSize + 1, model.getCatalog().size());

        List<Dish> eveningSavory = model.getStrictEligibleDishes(35000, false, "Tối", "Mặn");
        boolean found = false;
        for (Dish d : eveningSavory) {
            if ("Cơm tấm cổng sau".equals(d.getName())) {
                found = true;
                break;
            }
        }
        assertTrue("Custom dish should appear in matching filter results", found);
    }
}
