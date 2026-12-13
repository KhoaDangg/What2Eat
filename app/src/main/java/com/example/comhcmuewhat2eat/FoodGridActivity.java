package com.example.comhcmuewhat2eat;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.os.BundleCompat;
import com.example.comhcmuewhat2eat.model.Dish;
import com.example.comhcmuewhat2eat.model.FoodImageLoader;
import com.example.comhcmuewhat2eat.model.FoodPickerModel;
import com.example.comhcmuewhat2eat.model.UserPreferences;
import com.example.comhcmuewhat2eat.ui.ActivityTransitionHelper;
import com.example.comhcmuewhat2eat.ui.DishDetailDialog;
import com.example.comhcmuewhat2eat.ui.UiInsetsHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * [MVC - CONTROLLER] Màn hình Lật ô 3×3 bí ẩn (Mở rộng từ bài thực hành TicTacToe).
 * Chức năng chính:
 * - Sinh động lưới GridLayout 3×3 bằng Java từ ma trận Dish[3][3] & boolean[3][3]
 * - Hiệu ứng lật thẻ 3D rotationY, giới hạn MAX_FLIPS lượt/ván, chạm lại ô đã mở để xem chi tiết
 * - Lưu/khôi phục trạng thái bàn chơi khi xoay màn hình (onSaveInstanceState) + Toolbar Menu (menu_food_grid.xml)
 */
public class FoodGridActivity extends AppCompatActivity {

    private static final String STATE_BOARD_DISHES = "state_board_dishes";
    private static final String STATE_BOARD_REVEALED = "state_board_revealed";
    private static final String STATE_BACK_EMOJIS = "state_back_emojis";
    private static final String STATE_BACK_LABELS = "state_back_labels";
    private static final String STATE_FILTER_SIG = "state_filter_sig";

    private FoodPickerModel pickerModel;
    private UserPreferences userPrefs;
    private GridLayout gridLayout;
    private TextView tvGridStatus;
    private TextView tvGridFilterInfo;
    private LinearLayout[][] cardViews;

    private String lastFilterSignature = "";
    private boolean isAnimating = false;
    private boolean animationCancelled = false;
    private ObjectAnimator currentFlipOut;
    private ObjectAnimator currentFlipIn;

    private final List<String[]> cardBacks = new ArrayList<>(Arrays.asList(
            new String[]{"🎲", "KÉT #1"},
            new String[]{"🎯", "KÉT #2"},
            new String[]{"🃏", "KÉT #3"},
            new String[]{"🔮", "KÉT #4"},
            new String[]{"🗝️", "KÉT #5"},
            new String[]{"🎁", "KÉT #6"},
            new String[]{"⚡", "KÉT #7"},
            new String[]{"💎", "KÉT #8"},
            new String[]{"🔥", "KÉT #9"}
    ));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        UiInsetsHelper.enableDarkEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_grid);
        UiInsetsHelper.applySystemBarPadding(findViewById(R.id.gridRoot));

        Toolbar toolbar = findViewById(R.id.toolbarGrid);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        pickerModel = new FoodPickerModel();
        userPrefs = new UserPreferences(this);
        gridLayout = findViewById(R.id.gridLayoutDishes);
        tvGridStatus = findViewById(R.id.tvGridStatus);
        tvGridFilterInfo = findViewById(R.id.tvGridFilterInfo);
        Button btnResetGrid = findViewById(R.id.btnResetGrid);

        if (!restoreSavedBoard(savedInstanceState)) {
            setupNewBoard(false);
        }

        btnResetGrid.setOnClickListener(v -> {
            if (!isAnimating) {
                setupNewBoard(true);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        String currentSig = buildFilterSignature();
        if (!lastFilterSignature.isEmpty() && !lastFilterSignature.equals(currentSig) && !isAnimating) {
            setupNewBoard(true);
        } else {
            updateFilterInfoBadge();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_food_grid, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_grid_shuffle) {
            if (!isAnimating) {
                setupNewBoard(true);
            }
            return true;
        } else if (id == R.id.action_grid_filter) {
            ActivityTransitionHelper.startWithSlide(this, new Intent(this, FilterActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        ActivityTransitionHelper.finishWithSlide(this);
        return true;
    }

    // [GIỮ TRẠNG THÁI XOAY MÀN HÌNH] Lưu ma trận 9 món và trạng thái đã lật vào Bundle
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(STATE_BOARD_DISHES, pickerModel.flattenBoard());
        outState.putBooleanArray(STATE_BOARD_REVEALED, pickerModel.flattenRevealed());
        outState.putString(STATE_FILTER_SIG, lastFilterSignature);

        ArrayList<String> emojis = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        for (String[] back : cardBacks) {
            emojis.add(back[0]);
            labels.add(back[1]);
        }
        outState.putStringArrayList(STATE_BACK_EMOJIS, emojis);
        outState.putStringArrayList(STATE_BACK_LABELS, labels);
    }

    private boolean restoreSavedBoard(Bundle savedInstanceState) {
        if (savedInstanceState == null) return false;
        Dish[] dishes = BundleCompat.getSerializable(savedInstanceState, STATE_BOARD_DISHES, Dish[].class);
        boolean[] revealed = savedInstanceState.getBooleanArray(STATE_BOARD_REVEALED);
        ArrayList<String> emojis = savedInstanceState.getStringArrayList(STATE_BACK_EMOJIS);
        ArrayList<String> labels = savedInstanceState.getStringArrayList(STATE_BACK_LABELS);

        if (dishes == null || revealed == null) return false;
        if (!pickerModel.restoreBoard(dishes, revealed)) return false;

        if (emojis != null && labels != null && emojis.size() == cardBacks.size() && labels.size() == cardBacks.size()) {
            cardBacks.clear();
            for (int i = 0; i < emojis.size(); i++) {
                cardBacks.add(new String[]{emojis.get(i), labels.get(i)});
            }
        }
        lastFilterSignature = savedInstanceState.getString(STATE_FILTER_SIG, buildFilterSignature());

        renderBoardViews(false);
        updateBoardStatusAfterRestore();
        updateFilterInfoBadge();
        return true;
    }

    private String buildFilterSignature() {
        return userPrefs.getMealType() + "|" + userPrefs.getTaste()
                + "|" + userPrefs.getMaxPrice() + "|" + userPrefs.isVegOnly();
    }

    private void updateFilterInfoBadge() {
        StringBuilder sb = new StringBuilder("Bộ lọc: ≤ ")
                .append(userPrefs.getMaxPrice() / 1000).append("k");
        if (userPrefs.isVegOnly()) {
            sb.append(" • Chay");
        }
        if (!"Tất cả".equalsIgnoreCase(userPrefs.getMealType())) {
            sb.append(" • Bữa: ").append(userPrefs.getMealType());
        }
        if (!"Tất cả".equalsIgnoreCase(userPrefs.getTaste())) {
            sb.append(" • Vị: ").append(userPrefs.getTaste());
        }
        tvGridFilterInfo.setText(sb.toString());
    }

    private void setupNewBoard(boolean animateShuffle) {
        pickerModel.setCustomDishes(userPrefs.getCustomDishes());
        pickerModel.resetBoardByFilter(
                userPrefs.getMealType(),
                userPrefs.getTaste(),
                userPrefs.getMaxPrice(),
                userPrefs.isVegOnly()
        );
        lastFilterSignature = buildFilterSignature();
        Collections.shuffle(cardBacks);

        tvGridStatus.setText("Còn " + FoodPickerModel.MAX_FLIPS + "/" + FoodPickerModel.MAX_FLIPS
                + " lượt lật — Chạm vào 1 thẻ bất kỳ!");
        updateFilterInfoBadge();
        renderBoardViews(animateShuffle);
    }

    // [TẠO LƯỚI 3x3 BẰNG JAVA] Sinh 9 thẻ két bí ẩn vào GridLayout (chuẩn TicTacToe)
    private void renderBoardViews(boolean animateShuffle) {
        gridLayout.removeAllViews();
        cardViews = new LinearLayout[FoodPickerModel.SIDE][FoodPickerModel.SIDE];

        float density = getResources().getDisplayMetrics().density;
        int idx = 0;

        for (int r = 0; r < FoodPickerModel.SIDE; r++) {
            for (int c = 0; c < FoodPickerModel.SIDE; c++) {
                String[] backInfo = cardBacks.get(idx++);
                LinearLayout card = createCardBackView(backInfo[0], backInfo[1]);
                card.setCameraDistance(8000 * density);

                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = 0;
                params.height = 0;
                params.rowSpec = GridLayout.spec(r, 1f);
                params.columnSpec = GridLayout.spec(c, 1f);
                params.setMargins(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6));
                card.setLayoutParams(params);

                final int row = r;
                final int col = c;
                card.setOnClickListener(v -> onCellClicked(row, col));

                if (pickerModel.isCellRevealed(r, c)) {
                    Dish revealedDish = pickerModel.getCellDish(r, c);
                    if (revealedDish != null) {
                        card.setTag("REVEALED");
                        renderRevealedCard(card, revealedDish);
                    }
                } else if (pickerModel.isRoundFinished()) {
                    card.setEnabled(false);
                    card.setAlpha(0.38f);
                } else if (animateShuffle) {
                    card.setScaleX(0.3f);
                    card.setScaleY(0.3f);
                    card.setRotation(-20f);
                    card.setAlpha(0f);
                    long delay = (r * 3L + c) * 45L;
                    card.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .rotation(0f)
                            .alpha(1f)
                            .setStartDelay(delay)
                            .setDuration(280)
                            .setInterpolator(new OvershootInterpolator(1.2f))
                            .start();
                }

                cardViews[r][c] = card;
                gridLayout.addView(card);
            }
        }
    }

    private void updateBoardStatusAfterRestore() {
        int left = pickerModel.getRemainingFlips();
        if (left == FoodPickerModel.MAX_FLIPS) {
            tvGridStatus.setText("Còn " + FoodPickerModel.MAX_FLIPS + "/" + FoodPickerModel.MAX_FLIPS
                    + " lượt lật — Chạm vào 1 thẻ bất kỳ!");
        } else if (left > 0) {
            tvGridStatus.setText("Còn " + left + "/" + FoodPickerModel.MAX_FLIPS + " lượt lật • Chạm ô đã mở để xem lại");
        } else {
            tvGridStatus.setText("Đã dùng hết " + FoodPickerModel.MAX_FLIPS + "/" + FoodPickerModel.MAX_FLIPS
                    + " lượt lật! Chạm ô đã mở để xem lại hoặc xáo trộn ván mới.");
        }
    }

    private LinearLayout createCardBackView(String emoji, String label) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));
        card.setClickable(true);
        card.setFocusable(true);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#1E2736"));
        bg.setCornerRadius(dpToPx(14));
        bg.setStroke(dpToPx(2), Color.parseColor("#E4AE39"));
        card.setBackground(bg);

        TextView tvIcon = new TextView(this);
        tvIcon.setText(emoji);
        tvIcon.setTextSize(30);
        tvIcon.setGravity(Gravity.CENTER);

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextSize(11);
        tvLabel.setTypeface(null, Typeface.BOLD);
        tvLabel.setTextColor(Color.parseColor("#E4AE39"));
        tvLabel.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dpToPx(6);
        tvLabel.setLayoutParams(lp);

        card.addView(tvIcon);
        card.addView(tvLabel);
        return card;
    }

    // [XỬ LÝ CHẠM Ô & LẬT 3D] Bấm lại ô đã mở -> xem chi tiết; bấm ô mới -> chạy 2 ObjectAnimator rotationY
    private void onCellClicked(int row, int col) {
        if (isAnimating) return;

        // Cho phép bấm lại vào ô đã lật để xem chi tiết / mở Maps / lưu yêu thích
        if (pickerModel.isCellRevealed(row, col)) {
            Dish revealedDish = pickerModel.getCellDish(row, col);
            if (revealedDish != null) {
                DishDetailDialog.show(this, revealedDish, userPrefs);
            }
            return;
        }

        if (pickerModel.isRoundFinished()) return;

        Dish dish = pickerModel.revealCell(row, col);
        if (dish == null) return;

        isAnimating = true;
        animationCancelled = false;
        LinearLayout card = cardViews[row][col];
        card.setTag("REVEALED");

        currentFlipOut = ObjectAnimator.ofFloat(card, "rotationY", 0f, 90f);
        currentFlipOut.setDuration(180);
        currentFlipOut.setInterpolator(new AccelerateInterpolator());

        currentFlipIn = ObjectAnimator.ofFloat(card, "rotationY", -90f, 0f);
        currentFlipIn.setDuration(200);
        currentFlipIn.setInterpolator(new DecelerateInterpolator());

        currentFlipOut.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationCancel(Animator animation) {
                animationCancelled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (animationCancelled || isFinishing() || isDestroyed()) return;
                renderRevealedCard(card, dish);
                currentFlipIn.start();
            }
        });

        currentFlipIn.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationCancel(Animator animation) {
                animationCancelled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                isAnimating = false;
                if (animationCancelled || isFinishing() || isDestroyed()) return;
                updateStatusAndLockIfDone(dish);
                DishDetailDialog.show(FoodGridActivity.this, dish, userPrefs);
            }
        });

        currentFlipOut.start();
    }

    private void renderRevealedCard(LinearLayout card, Dish dish) {
        card.removeAllViews();
        card.setPadding(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6));

        int rarityColor = Color.parseColor(dish.getRarityColor());
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#161D28"));
        bg.setCornerRadius(dpToPx(14));
        bg.setStroke(dpToPx(3), rarityColor);
        card.setBackground(bg);

        TextView tvTier = new TextView(this);
        tvTier.setText(dish.getRarityName().toUpperCase(Locale.ROOT));
        tvTier.setTextSize(8);
        tvTier.setTypeface(null, Typeface.BOLD);
        tvTier.setTextColor(rarityColor);
        tvTier.setGravity(Gravity.CENTER);

        ImageView ivDish = new ImageView(this);
        LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        imgLp.topMargin = dpToPx(4);
        imgLp.bottomMargin = dpToPx(4);
        ivDish.setLayoutParams(imgLp);
        ivDish.setBackgroundColor(Color.parseColor("#0F141C"));
        ivDish.setScaleType(ImageView.ScaleType.FIT_CENTER);
        FoodImageLoader.loadDishBitmapAsync(this, dish.getImageId(), ivDish);

        TextView tvName = new TextView(this);
        tvName.setText(dish.getName());
        tvName.setTextSize(11);
        tvName.setTypeface(null, Typeface.BOLD);
        tvName.setTextColor(Color.WHITE);
        tvName.setGravity(Gravity.CENTER);
        tvName.setSingleLine(true);
        tvName.setEllipsize(TextUtils.TruncateAt.END);

        TextView tvPrice = new TextView(this);
        tvPrice.setText(dish.getShortPrice());
        tvPrice.setTextSize(10);
        tvPrice.setTextColor(Color.parseColor("#CBD5E1"));
        tvPrice.setGravity(Gravity.CENTER);

        card.addView(tvTier);
        card.addView(ivDish);
        card.addView(tvName);
        card.addView(tvPrice);
    }

    private void updateStatusAndLockIfDone(Dish lastDish) {
        int left = pickerModel.getRemainingFlips();
        if (left > 0) {
            tvGridStatus.setText("Vừa mở: " + lastDish.getName() + " • Còn " + left + "/" + FoodPickerModel.MAX_FLIPS + " lượt lật");
        } else {
            tvGridStatus.setText("Đã dùng hết " + FoodPickerModel.MAX_FLIPS + "/" + FoodPickerModel.MAX_FLIPS
                    + " lượt lật! Chạm ô đã mở để xem lại hoặc bấm 'XÁO TRỘN LẠI'.");
            for (int r = 0; r < FoodPickerModel.SIDE; r++) {
                for (int c = 0; c < FoodPickerModel.SIDE; c++) {
                    LinearLayout card = cardViews[r][c];
                    if (!"REVEALED".equals(card.getTag())) {
                        card.setEnabled(false);
                        card.animate().alpha(0.38f).setDuration(250).start();
                    }
                }
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (currentFlipOut != null) {
            currentFlipOut.cancel();
            currentFlipOut = null;
        }
        if (currentFlipIn != null) {
            currentFlipIn.cancel();
            currentFlipIn = null;
        }
        super.onDestroy();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
