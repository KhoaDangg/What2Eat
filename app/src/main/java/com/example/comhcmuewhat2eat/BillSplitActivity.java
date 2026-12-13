package com.example.comhcmuewhat2eat;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import com.example.comhcmuewhat2eat.model.BillSplitModel;
import com.example.comhcmuewhat2eat.ui.ActivityTransitionHelper;
import com.example.comhcmuewhat2eat.ui.UiInsetsHelper;
import java.util.Locale;

/**
 * [MVC - CONTROLLER] Màn hình Chia tiền nhóm ăn (Mở rộng từ bài thực hành TipCalculator).
 * Chức năng chính:
 * - Gắn TextWatcher tính realtime tiền tip, tổng thanh toán & tiền mỗi người trả qua BillSplitModel
 * - Mở rộng: 4 nút chọn nhanh % tip (TIP_PRESETS), nút -/+ tăng giảm số người và làm tròn lên 1.000đ
 */
public class BillSplitActivity extends AppCompatActivity {

    private BillSplitModel billModel;
    private EditText etBillAmount;
    private EditText etTipPercent;
    private EditText etPeopleCount;
    private SwitchCompat swRoundThousand;
    private TextView tvTipAmount;
    private TextView tvTotalAmount;
    private TextView tvPerPersonAmount;
    private Button[] tipPresetButtons;
    // [SỬA NHANH MỨC TIP] Đổi các mốc phần trăm tip chọn nhanh tại đây
    private static final int[] TIP_PRESETS = {0, 5, 10, 15};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        UiInsetsHelper.enableDarkEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_split);
        UiInsetsHelper.applySystemBarPadding(findViewById(R.id.billRoot));

        Toolbar toolbar = findViewById(R.id.toolbarBill);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        billModel = new BillSplitModel();
        etBillAmount = findViewById(R.id.etBillAmount);
        etTipPercent = findViewById(R.id.etTipPercent);
        etPeopleCount = findViewById(R.id.etPeopleCount);
        swRoundThousand = findViewById(R.id.swRoundThousand);
        tvTipAmount = findViewById(R.id.tvTipAmount);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvPerPersonAmount = findViewById(R.id.tvPerPersonAmount);

        tipPresetButtons = new Button[]{
                findViewById(R.id.btnTip0),
                findViewById(R.id.btnTip5),
                findViewById(R.id.btnTip10),
                findViewById(R.id.btnTip15)
        };
        for (int i = 0; i < tipPresetButtons.length; i++) {
            final int tipValue = TIP_PRESETS[i];
            tipPresetButtons[i].setOnClickListener(v -> {
                etTipPercent.setText(String.valueOf(tipValue));
                etTipPercent.setSelection(etTipPercent.getText().length());
            });
        }

        findViewById(R.id.btnPeopleMinus).setOnClickListener(v -> adjustPeopleCount(-1));
        findViewById(R.id.btnPeoplePlus).setOnClickListener(v -> adjustPeopleCount(1));

        swRoundThousand.setOnCheckedChangeListener((buttonView, isChecked) -> {
            billModel.setRoundToThousand(isChecked);
            calculateAndDisplay();
        });

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                calculateAndDisplay();
            }
        };

        etBillAmount.addTextChangedListener(watcher);
        etTipPercent.addTextChangedListener(watcher);
        etPeopleCount.addTextChangedListener(watcher);

        updateTipPresetHighlights(0);
    }

    @Override
    public boolean onSupportNavigateUp() {
        ActivityTransitionHelper.finishWithSlide(this);
        return true;
    }

    private void adjustPeopleCount(int delta) {
        int current = parseIntSafe(etPeopleCount.getText().toString(), 1);
        int updated = Math.max(1, current + delta);
        etPeopleCount.setText(String.valueOf(updated));
        etPeopleCount.setSelection(etPeopleCount.getText().length());
    }

    // [TÍNH REALTIME] Đọc input an toàn, gọi BillSplitModel tính toán và hiển thị định dạng VNĐ
    private void calculateAndDisplay() {
        double bill = parseDoubleSafe(etBillAmount.getText().toString(), 0);
        double tip = parseDoubleSafe(etTipPercent.getText().toString(), 0);
        int people = parseIntSafe(etPeopleCount.getText().toString(), 1);

        billModel.setBillAmount(bill);
        billModel.setTipPercent(tip);
        billModel.setPeopleCount(people);
        billModel.setRoundToThousand(swRoundThousand.isChecked());

        updateTipPresetHighlights(tip);

        tvTipAmount.setText("Tiền tip / phí: " + formatVnd(billModel.getTipAmount()));
        tvTotalAmount.setText("Tổng thanh toán: " + formatVnd(billModel.getTotalAmount()));
        String roundSuffix = billModel.isRoundToThousand() ? " (đã làm tròn)" : "";
        tvPerPersonAmount.setText("Mỗi người trả: " + formatVnd(billModel.getPerPersonAmount()) + roundSuffix);
    }

    private void updateTipPresetHighlights(double activeTip) {
        for (int i = 0; i < tipPresetButtons.length; i++) {
            boolean selected = Math.abs(activeTip - TIP_PRESETS[i]) < 0.001;
            tipPresetButtons[i].setBackgroundResource(selected ? R.drawable.bg_banner : R.drawable.bg_card);
            tipPresetButtons[i].setTextColor(selected ? Color.parseColor("#0F141C") : Color.parseColor("#CBD5E1"));
        }
    }

    private double parseDoubleSafe(String str, double fallback) {
        try {
            return Double.parseDouble(str.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private int parseIntSafe(String str, int fallback) {
        try {
            return Integer.parseInt(str.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private String formatVnd(double amount) {
        return String.format(Locale.US, "%,.0f đ", amount).replace(',', '.');
    }
}
