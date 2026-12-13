package com.example.comhcmuewhat2eat;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.comhcmuewhat2eat.model.UserPreferences;
import com.example.comhcmuewhat2eat.ui.ActivityTransitionHelper;
import com.example.comhcmuewhat2eat.ui.UiInsetsHelper;

/**
 * [MVC - CONTROLLER] Màn hình Cài đặt bộ lọc khẩu vị & ngân sách (Mở rộng từ bài thực hành Mortgage).
 * Chức năng chính:
 * - Nhập tên hiển thị, ngân sách tối đa, chọn Bữa ăn & Khẩu vị bằng RadioGroup
 * - Lưu bền vững vào SharedPreferences (UserPreferences) và tự đồng bộ khi quay về MainActivity / FoodGridActivity
 */
public class FilterActivity extends AppCompatActivity {

    private UserPreferences userPrefs;
    private EditText etUserName;
    private EditText etMaxPrice;
    private RadioGroup rgMealType;
    private RadioGroup rgTaste;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        UiInsetsHelper.enableDarkEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter);
        UiInsetsHelper.applySystemBarPadding(findViewById(R.id.filterRoot));

        Toolbar toolbar = findViewById(R.id.toolbarFilter);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        userPrefs = new UserPreferences(this);
        etUserName = findViewById(R.id.etUserName);
        etMaxPrice = findViewById(R.id.etMaxPrice);
        rgMealType = findViewById(R.id.rgMealType);
        rgTaste = findViewById(R.id.rgTaste);
        Button btnSaveFilter = findViewById(R.id.btnSaveFilter);

        loadSavedPreferences();

        btnSaveFilter.setOnClickListener(v -> savePreferences());
    }

    @Override
    public boolean onSupportNavigateUp() {
        ActivityTransitionHelper.finishWithSlide(this);
        return true;
    }

    private void loadSavedPreferences() {
        etUserName.setText(userPrefs.getUserName());
        etMaxPrice.setText(String.valueOf(userPrefs.getMaxPrice()));
        selectRadioByText(rgMealType, userPrefs.getMealType());
        selectRadioByText(rgTaste, userPrefs.getTaste());
    }

    private void selectRadioByText(RadioGroup group, String text) {
        for (int i = 0; i < group.getChildCount(); i++) {
            RadioButton rb = (RadioButton) group.getChildAt(i);
            if (rb.getText().toString().equals(text)) {
                rb.setChecked(true);
                break;
            }
        }
    }

    private String getSelectedRadioText(RadioGroup group) {
        int checkedId = group.getCheckedRadioButtonId();
        if (checkedId != -1) {
            RadioButton rb = findViewById(checkedId);
            return rb.getText().toString();
        }
        return "Tất cả";
    }

    // [LƯU CÀI ĐẶT] Kiểm tra ngân sách hợp lệ (> 0) rồi lưu vào SharedPreferences và đóng màn hình trượt
    private void savePreferences() {
        String name = etUserName.getText().toString();
        String mealType = getSelectedRadioText(rgMealType);
        String taste = getSelectedRadioText(rgTaste);

        int maxPrice = userPrefs.getMaxPrice();
        try {
            String priceText = etMaxPrice.getText().toString().trim();
            if (!priceText.isEmpty()) {
                int parsed = Integer.parseInt(priceText);
                if (parsed > 0) {
                    maxPrice = parsed;
                } else {
                    Toast.makeText(this, "Ngân sách phải lớn hơn 0 đ!", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Ngân sách không hợp lệ!", Toast.LENGTH_SHORT).show();
            return;
        }

        userPrefs.saveFilter(name, mealType, taste, maxPrice);
        Toast.makeText(this, "Đã lưu bộ lọc khẩu vị!", Toast.LENGTH_SHORT).show();
        ActivityTransitionHelper.finishWithSlide(this);
    }
}
