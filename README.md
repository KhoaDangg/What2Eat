# What2Eat — Ứng dụng chọn món ăn & chia tiền nhóm (Android Java - MVC)

Đồ án môn học **Phát triển ứng dụng trên thiết bị di động** — Trường Đại học Sư phạm TP. Hồ Chí Minh (HCMUE).

- **Nhóm thực hiện:** What2Eat
- **Sinh viên:** Đặng Trần Anh Khoa — MSSV: `50.01.104.073`
- **Giảng viên hướng dẫn:** ThS. Nguyễn Đỗ Thái Nguyên

## Tính năng chính
- **Quay hòm chọn món (`MainActivity`):** Băng chuyền 40 thẻ kiểu Case Opening với `ObjectAnimator`, 5 bậc độ hiếm theo giá, lọc nhanh ngân sách & món chay, tải ảnh WebP Sprite Sheet bất đồng bộ qua `LruCache`, tích hợp tìm quán trên Google Maps, Món yêu thích và Lịch sử 10 món gần nhất.
- **Lật ô 3×3 (`FoodGridActivity` — mở rộng từ TicTacToe):** Lưới `GridLayout` 3×3 tạo bằng Java, hiệu ứng lật 3D `rotationY`, giới hạn 2 lượt lật/ván, chạm xem lại ô đã mở, giữ trạng thái xoay màn hình qua `onSaveInstanceState`.
- **Bộ lọc khẩu vị (`FilterActivity` — mở rộng từ Mortgage):** Đa Activity kết hợp `SharedPreferences` (`UserPreferences`) lưu tên, ngân sách tối đa, bữa ăn và khẩu vị, tự đồng bộ ở `onResume()`.
- **Chia tiền nhóm (`BillSplitActivity` — mở rộng từ TipCalculator):** Tính realtime qua `TextWatcher`, 4 nút chọn nhanh % tip (`0%`, `5%`, `10%`, `15%`), nút `-`/`+` chỉnh số người và tùy chọn làm tròn lên 1.000đ.
- **Món quán ruột (`CustomDishDialog`):** Tự thêm, xem và xóa món quán ruột (lưu JSON trong `SharedPreferences`), xuất hiện đồng bộ trong cả hòm quay và lưới 3×3.
- **Toolbar Options Menu:** Điều hướng nhanh toàn bộ chức năng, đặt lại bộ lọc và xem giới thiệu nhóm.

## Cách chạy & kiểm thử
1. Mở dự án bằng **Android Studio** (Java 11, `minSdk 24`, `targetSdk 37`).
2. Nhấn **Run** để chạy trên Emulator hoặc thiết bị Android.
3. Chạy bộ kiểm thử đơn vị (9 Unit Tests với JUnit 4):
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```

## Báo cáo & hướng dẫn
- Báo cáo Word: `BaoCao/BaoCao_DoAn_What2Eat_DangTranAnhKhoa.docx`
- Hướng dẫn cài đặt: `BaoCao/HuongDanCaiDat.txt`
