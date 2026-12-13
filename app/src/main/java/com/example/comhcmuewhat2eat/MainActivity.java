package com.example.comhcmuewhat2eat;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import com.example.comhcmuewhat2eat.model.Dish;
import com.example.comhcmuewhat2eat.model.FoodImageLoader;
import com.example.comhcmuewhat2eat.model.FoodPickerModel;
import com.example.comhcmuewhat2eat.model.UserPreferences;
import com.example.comhcmuewhat2eat.ui.ActivityTransitionHelper;
import com.example.comhcmuewhat2eat.ui.CustomDishDialog;
import com.example.comhcmuewhat2eat.ui.DishDetailDialog;
import com.example.comhcmuewhat2eat.ui.UiInsetsHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * [MVC - CONTROLLER] Màn hình chính của ứng dụng What2Eat.
 * Chức năng chính:
 * - Quay hòm chọn món kiểu Case Opening (40 thẻ, ObjectAnimator 3.6s)
 * - Đồng bộ bộ lọc ngân sách / chay / bữa ăn / khẩu vị từ UserPreferences
 * - Toolbar Options Menu (menu_main.xml): Bộ lọc, Yêu thích, Quán ruột, Lật ô 3x3, Chia tiền, Lịch sử, Giới thiệu
 */
public class MainActivity extends AppCompatActivity {

    private UserPreferences userPrefs;
    private FoodPickerModel pickerModel;
    private final Random random = new Random();

    private TextView tvGreeting;
    private TextView tvSpinCounter;
    private TextView tvLastChoice;
    private TextView tvPoolSummary;
    private HorizontalScrollView hsvReel;
    private LinearLayout llReelTrack;
    private Spinner spBudget;
    private SwitchCompat swVegOnly;
    private Button btnOpenCase;
    private Button btnCustomDishes;

    private static final String[] BASE_BUDGET_LABELS = {
            "35k", "50k", "75k", "100k", "150k", "Tất cả (250k)"
    };
    private static final int[] BASE_BUDGET_VALUES = {
            35000, 50000, 75000, 100000, 150000, 250000
    };

    private final List<String> activeBudgetLabels = new ArrayList<>();
    private final List<Integer> activeBudgetValues = new ArrayList<>();
    private ArrayAdapter<String> budgetAdapter;

    private List<Dish> eligiblePool = new ArrayList<>();
    private boolean isSpinning = false;
    private boolean isSyncingControls = false;
    private boolean spinCancelled = false;
    private ObjectAnimator currentSpinAnimator;

    private static final int TOTAL_REEL_CARDS = 40;
    private static final int WINNER_INDEX = 32;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        UiInsetsHelper.enableDarkEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        UiInsetsHelper.applySystemBarPadding(findViewById(R.id.mainRoot));

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        userPrefs = new UserPreferences(this);
        pickerModel = new FoodPickerModel();

        tvGreeting = findViewById(R.id.tvGreeting);
        tvSpinCounter = findViewById(R.id.tvSpinCounter);
        tvLastChoice = findViewById(R.id.tvLastChoice);
        tvPoolSummary = findViewById(R.id.tvPoolSummary);
        hsvReel = findViewById(R.id.hsvReel);
        llReelTrack = findViewById(R.id.llReelTrack);
        spBudget = findViewById(R.id.spBudget);
        swVegOnly = findViewById(R.id.swVegOnly);
        btnOpenCase = findViewById(R.id.btnOpenCase);
        btnCustomDishes = findViewById(R.id.btnCustomDishes);

        hsvReel.setOnTouchListener((v, event) -> true);

        setupControls();

        btnOpenCase.setOnClickListener(v -> spinCase());
        findViewById(R.id.btnOpenGrid).setOnClickListener(v -> openScreen(FoodGridActivity.class));
        findViewById(R.id.btnOpenBill).setOnClickListener(v -> openScreen(BillSplitActivity.class));
        findViewById(R.id.btnOpenFilter).setOnClickListener(v -> openScreen(FilterActivity.class));
        findViewById(R.id.btnShowFavorites).setOnClickListener(v -> showFavoritesDialog());
        btnCustomDishes.setOnClickListener(v -> openCustomDishesDialog());
    }

    private void openScreen(Class<?> targetActivity) {
        ActivityTransitionHelper.startWithSlide(this, new Intent(this, targetActivity));
    }

    private void setupControls() {
        budgetAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, activeBudgetLabels);
        budgetAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spBudget.setAdapter(budgetAdapter);

        spBudget.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!isSyncingControls) {
                    refreshPoolAndPreview(true);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        swVegOnly.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isSyncingControls) {
                refreshPoolAndPreview(true);
            }
        });
    }

    private void syncControlsFromPrefs() {
        if (isSpinning) return;
        isSyncingControls = true;

        activeBudgetLabels.clear();
        activeBudgetValues.clear();
        activeBudgetLabels.addAll(Arrays.asList(BASE_BUDGET_LABELS));
        for (int val : BASE_BUDGET_VALUES) {
            activeBudgetValues.add(val);
        }

        int savedPrice = userPrefs.getMaxPrice();
        int selectedIndex = activeBudgetValues.indexOf(savedPrice);
        if (selectedIndex == -1) {
            if (savedPrice > 0) {
                String label = "Tùy chỉnh (" + (savedPrice / 1000) + "k)";
                activeBudgetLabels.add(label);
                activeBudgetValues.add(savedPrice);
                selectedIndex = activeBudgetValues.size() - 1;
            } else {
                selectedIndex = 1;
            }
        }

        budgetAdapter.notifyDataSetChanged();
        spBudget.setSelection(selectedIndex, false);
        swVegOnly.setChecked(userPrefs.isVegOnly());

        isSyncingControls = false;
        refreshPoolAndPreview(false);
    }

    // [LỌC MÓN] Đồng bộ món quán ruột + lọc theo ngân sách/chay/bữa/khẩu vị rồi dựng lại băng chuyền
    private void refreshPoolAndPreview(boolean saveToPrefs) {
        int pos = spBudget.getSelectedItemPosition();
        if (pos < 0 || pos >= activeBudgetValues.size()) return;

        int budget = activeBudgetValues.get(pos);
        boolean vegOnly = swVegOnly.isChecked();
        if (saveToPrefs) {
            userPrefs.saveCaseSettings(budget, vegOnly);
        }

        String mealType = userPrefs.getMealType();
        String taste = userPrefs.getTaste();
        List<Dish> customDishes = userPrefs.getCustomDishes();
        pickerModel.setCustomDishes(customDishes);
        updateCustomDishButtonLabel(customDishes.size());

        List<Dish> strictMatches = pickerModel.getStrictEligibleDishes(budget, vegOnly, mealType, taste);
        eligiblePool = pickerModel.getEligibleDishes(budget, vegOnly, mealType, taste);

        StringBuilder summary = new StringBuilder();
        if (!strictMatches.isEmpty()) {
            summary.append("Bên trong hòm hiện có ")
                    .append(eligiblePool.size())
                    .append(" món phù hợp");
        } else {
            summary.append("Không có món khớp 100% — đang mở rộng sang ")
                    .append(eligiblePool.size())
                    .append(" món gần nhất");
        }

        List<String> activeFilters = new ArrayList<>();
        if (!"Tất cả".equalsIgnoreCase(mealType)) {
            activeFilters.add("Bữa: " + mealType);
        }
        if (!"Tất cả".equalsIgnoreCase(taste)) {
            activeFilters.add("Vị: " + taste);
        }
        if (!activeFilters.isEmpty()) {
            summary.append(" (").append(TextUtils.join(" • ", activeFilters)).append(")");
        }
        tvPoolSummary.setText(summary.toString());

        if (!isSpinning) {
            populateReelCards(null);
            hsvReel.scrollTo(0, 0);
        }
    }

    private void populateReelCards(Dish forcedWinner) {
        llReelTrack.removeAllViews();
        for (int i = 0; i < TOTAL_REEL_CARDS; i++) {
            Dish dish = (forcedWinner != null && i == WINNER_INDEX)
                    ? forcedWinner
                    : pickerModel.pickRandom(eligiblePool);
            llReelTrack.addView(createFoodCardView(dish));
        }
    }

    private View createFoodCardView(Dish dish) {
        int cardW = dpToPx(136);
        int cardH = dpToPx(166);
        int marginH = dpToPx(5);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(cardW, cardH);
        params.setMargins(marginH, 0, marginH, 0);
        card.setLayoutParams(params);
        card.setPadding(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#1E2736"));
        bg.setCornerRadius(dpToPx(10));
        bg.setStroke(dpToPx(2), Color.parseColor(dish.getRarityColor()));
        card.setBackground(bg);

        TextView tvTier = new TextView(this);
        tvTier.setText(dish.getRarityName().toUpperCase(Locale.ROOT));
        tvTier.setTextSize(9);
        tvTier.setTypeface(null, Typeface.BOLD);
        tvTier.setTextColor(Color.parseColor(dish.getRarityColor()));

        ImageView ivFood = new ImageView(this);
        LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(96));
        imgParams.topMargin = dpToPx(4);
        imgParams.bottomMargin = dpToPx(4);
        ivFood.setLayoutParams(imgParams);
        ivFood.setBackgroundColor(Color.parseColor("#0F141C"));
        ivFood.setScaleType(ImageView.ScaleType.FIT_CENTER);
        FoodImageLoader.loadDishBitmapAsync(this, dish.getImageId(), ivFood);

        TextView tvName = new TextView(this);
        tvName.setText(dish.getName());
        tvName.setTextSize(13);
        tvName.setTypeface(null, Typeface.BOLD);
        tvName.setTextColor(Color.WHITE);
        tvName.setSingleLine(true);
        tvName.setEllipsize(TextUtils.TruncateAt.END);

        TextView tvPrice = new TextView(this);
        tvPrice.setText(dish.getShortPrice() + (dish.isVeg() ? " • Chay" : ""));
        tvPrice.setTextSize(11);
        tvPrice.setTextColor(Color.parseColor("#CBD5E1"));

        card.addView(tvTier);
        card.addView(ivFood);
        card.addView(tvName);
        card.addView(tvPrice);
        return card;
    }

    // [QUAY HÒM - CASE OPENING] Chọn trước winner ở WINNER_INDEX=32, cuộn ObjectAnimator 3600ms (sửa nhanh tốc độ tại setDuration)
    private void spinCase() {
        if (isSpinning || eligiblePool.isEmpty()) return;
        isSpinning = true;
        spinCancelled = false;
        btnOpenCase.setEnabled(false);
        btnOpenCase.setText("ĐANG MỞ HÒM...");
        spBudget.setEnabled(false);
        swVegOnly.setEnabled(false);

        final Dish winner = pickerModel.pickRandom(eligiblePool);
        populateReelCards(winner);

        hsvReel.post(() -> {
            if (isFinishing() || isDestroyed()) return;

            int stepPx = dpToPx(146);
            int viewportW = hsvReel.getWidth();
            int jitter = random.nextInt(dpToPx(70)) - dpToPx(35);
            int targetX = WINNER_INDEX * stepPx + dpToPx(73) - (viewportW / 2) + jitter;

            hsvReel.scrollTo(0, 0);
            currentSpinAnimator = ObjectAnimator.ofInt(hsvReel, "scrollX", 0, Math.max(0, targetX));
            currentSpinAnimator.setDuration(3600);
            currentSpinAnimator.setInterpolator(new DecelerateInterpolator(3.2f));
            currentSpinAnimator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationCancel(Animator animation) {
                    spinCancelled = true;
                }

                @Override
                public void onAnimationEnd(Animator animation) {
                    currentSpinAnimator = null;
                    isSpinning = false;
                    if (spinCancelled || isFinishing() || isDestroyed()) {
                        return;
                    }
                    btnOpenCase.setEnabled(true);
                    btnOpenCase.setText("MỞ HÒM LẦN NỮA");
                    spBudget.setEnabled(true);
                    swVegOnly.setEnabled(true);

                    userPrefs.recordSpin(winner.getName());
                    updateHeader();
                    DishDetailDialog.show(MainActivity.this, winner, userPrefs);
                }
            });
            currentSpinAnimator.start();
        });
    }

    // [VÒNG ĐỜI] Tự nạp lại cài đặt khi quay về từ FilterActivity (chuẩn Mortgage)
    @Override
    protected void onResume() {
        super.onResume();
        updateHeader();
        syncControlsFromPrefs();
    }

    // [AN TOÀN VÒNG ĐỜI] Hủy animator đang chạy để tránh crash BadTokenException khi thoát giữa chừng
    @Override
    protected void onDestroy() {
        if (currentSpinAnimator != null) {
            currentSpinAnimator.cancel();
            currentSpinAnimator = null;
        }
        super.onDestroy();
    }

    private void updateHeader() {
        tvGreeting.setText("Trưa nay " + userPrefs.getUserName() + " ăn gì?");
        tvSpinCounter.setText("Bạn đã mở " + userPrefs.getSpinCount() + " hòm");
        String last = userPrefs.getLastChoice();
        tvLastChoice.setText("Lựa chọn gần nhất: " + (last.isEmpty() ? "Chưa có" : last));
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    // [TOOLBAR OPTIONS MENU] Nạp menu_main.xml và điều hướng toàn bộ chức năng
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_filter) {
            openScreen(FilterActivity.class);
            return true;
        } else if (id == R.id.action_favorites) {
            showFavoritesDialog();
            return true;
        } else if (id == R.id.action_custom_dishes) {
            openCustomDishesDialog();
            return true;
        } else if (id == R.id.action_grid) {
            openScreen(FoodGridActivity.class);
            return true;
        } else if (id == R.id.action_bill) {
            openScreen(BillSplitActivity.class);
            return true;
        } else if (id == R.id.action_history) {
            showHistoryDialog();
            return true;
        } else if (id == R.id.action_reset_filter) {
            userPrefs.resetFilter();
            syncControlsFromPrefs();
            Toast.makeText(this, R.string.toast_filter_reset, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showFavoritesDialog() {
        Set<String> favSet = userPrefs.getFavorites();
        if (favSet.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_favorites_title)
                    .setMessage(R.string.dialog_favorites_empty)
                    .setPositiveButton(R.string.action_close, null)
                    .show();
            return;
        }

        List<String> favList = new ArrayList<>(favSet);
        Collections.sort(favList);
        String[] items = favList.toArray(new String[0]);

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_favorites_title)
                .setItems(items, (dialog, which) -> showFavoriteItemActions(items[which]))
                .setNeutralButton(R.string.action_clear_all, (dialog, which) -> {
                    userPrefs.clearFavorites();
                    Toast.makeText(this, R.string.toast_favorites_cleared, Toast.LENGTH_SHORT).show();
                })
                .setPositiveButton(R.string.action_close, null)
                .show();
    }

    private void showFavoriteItemActions(String favoriteLabel) {
        int parenIdx = favoriteLabel.lastIndexOf(" (");
        String dishName = parenIdx > 0 ? favoriteLabel.substring(0, parenIdx) : favoriteLabel;

        new AlertDialog.Builder(this)
                .setTitle(favoriteLabel)
                .setPositiveButton(R.string.action_find_on_maps, (d, w) ->
                        DishDetailDialog.openGoogleMaps(this, dishName))
                .setNegativeButton(R.string.action_delete, (d, w) -> {
                    userPrefs.removeFavorite(favoriteLabel);
                    Toast.makeText(this, R.string.toast_favorite_removed, Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(R.string.action_close, null)
                .show();
    }

    private void showHistoryDialog() {
        List<String> history = userPrefs.getHistory();
        if (history.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_history_title)
                    .setMessage(R.string.dialog_history_empty)
                    .setPositiveButton(R.string.action_close, null)
                    .show();
            return;
        }

        String[] labels = new String[history.size()];
        for (int i = 0; i < history.size(); i++) {
            labels[i] = (i + 1) + ". " + history.get(i);
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_history_title)
                .setItems(labels, (dialog, which) ->
                        DishDetailDialog.openGoogleMaps(this, history.get(which)))
                .setNeutralButton(R.string.action_clear_all, (dialog, which) -> {
                    userPrefs.clearHistory();
                    Toast.makeText(this, R.string.toast_history_cleared, Toast.LENGTH_SHORT).show();
                })
                .setPositiveButton(R.string.action_close, null)
                .show();
    }

    private void openCustomDishesDialog() {
        CustomDishDialog.showManageDialog(this, userPrefs, () -> refreshPoolAndPreview(false));
    }

    private void updateCustomDishButtonLabel(int customCount) {
        if (customCount > 0) {
            btnCustomDishes.setText("+ Món quán ruột của bạn (" + customCount + ")");
        } else {
            btnCustomDishes.setText("+ Món quán ruột của bạn");
        }
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_about_title)
                .setMessage(R.string.dialog_about_message)
                .setPositiveButton(R.string.action_close, null)
                .show();
    }
}
