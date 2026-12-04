---
trigger: always_on
---

# LibreBuds-K Workspace Rules

## 1. Phạm vi & Thiết bị mục tiêu
- Tập trung tối ưu riêng cho **Huawei FreeBuds SE 3 (Beige)** (`sku: BTFT0016`, `modelId: 00015B`, firmware `1.9.1.203`) trên **Xiaomi 15T (Android 16 / HyperOS 3 Global)**. Không cần mở rộng hay quan tâm các dòng tai nghe khác.
- **Ưu tiên số 1**: Giao diện & tốc độ phản hồi của **Card Popup** (phong cách dễ thương / Hồng Pastel cho nữ, ảnh tĩnh gọn gàng — không dùng hiệu ứng lắc 3D, hiển thị đủ 3 cột % pin Left / Right / Case ở cả màn hình dọc và ngang).
- **Chuẩn hình minh họa FreeBuds SE 3**: Luôn vẽ đúng dáng **hộp sạc đứng (vertical)** và **tai nghe dạng earbud (open-fit, không có nút cao su in-ear)**; màu nền Card (`popup_background_cute.xml`) phải lấy đúng màu nền ảnh (`bitmap.getPixel`) để hòa làm một, không lộ viền ảnh.
- **Đóng Popup mượt trên HyperOS**: Khi đóng `PopupWindow` có `FLAG_DIM_BEHIND`, luôn giảm dần đồng bộ `dimAmount` (`0.3f → 0f`) + `alpha` (`1f → 0f`) + `translationY` qua `updateViewLayout()` và set `View.GONE` trước khi `removeView()` để tránh chớp màn hình.

## 2. Môi trường máy cục bộ & CI/CD
- Máy Windows này chưa cài JDK/Android SDK cục bộ; `git` nằm tại `C:\Program Files\Git\cmd\git.exe` (không có trong `PATH` mặc định).
- Mọi bản build & unit test chạy qua GitHub Actions (`.github/workflows/release.yml`) trên `ubuntu-latest` dùng `sdkmanager --licenses` có sẵn (không dùng `android-actions/setup-android@v3`).
- Mọi file `.kt` mới hoặc chỉnh sửa phải giữ dòng header bản quyền `LibreBuds contributors` trong 20 dòng đầu để pass `tools/check_ui_import.py`.

## 3. Ký ứng dụng & Quy tắc Git
- APK release được ký cố định qua 4 GitHub Actions Secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) để cài đè trực tiếp không cần gỡ app.
- Tuyệt đối không commit `release-keystore/` hoặc các file `bugreport-*.zip` (>100 MB).
- Luôn kiểm tra trực quan (mở xem ảnh) mọi hình ảnh minh họa sinh ra trước khi đưa vào `drawable-nodpi/` và phát hành tag mới.
