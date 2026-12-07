# LibreBuds-K (Key Notes)

> **Bản fork tối ưu riêng cho Xiaomi 15T (Android 16 / HyperOS 3 Global) & Huawei FreeBuds SE 3 (màu Vàng kem / Beige).**

## 1. Mục tiêu & Thiết bị mục tiêu
- **Điện thoại**: Xiaomi 15T — Android 16, HyperOS 3 Global.
- **Tai nghe**: Huawei FreeBuds SE 3 (màu **Vàng kem / Beige**).
- **Mục tiêu**: Hỗ trợ đầy đủ FreeBuds SE 3 (pin, popup mở nắp, cử chỉ, EQ, độ trễ thấp, tìm tai nghe) và chạy nền ổn định, hiển thị chuẩn trên HyperOS 3 / Android 16.

## 2. Các tính năng & tối ưu đã triển khai

### Hỗ trợ Huawei FreeBuds SE 3 (`profiles/freebuds-se-3.json`)
- Khớp thiết bị theo `sku`: `BTFT0016`, `modelId`: `00015B`, `btName`: `HUAWEI FreeBuds SE 3`, `FreeBuds SE 3` (đã xác thực trên phần cứng thật, firmware `1.9.1.203`).
- Đã xác thực (`verified: 2026-12-03`) đầy đủ các nhóm tính năng:
  - **Pin**: Tai trái, tai phải, hộp sạc.
  - **Cử chỉ cảm ứng (`gestures`)**: Chạm đúp (phát/tạm dừng, bài tiếp, bài trước, trợ lý, tắt; cuộc gọi: nhận/tắt), chạm ba (bài tiếp, bài trước, tắt).
  - **Equalizer (`equalizer`)**: Các preset có sẵn (`Default`, `Bass`, `Treble`, `Voice`) và tối đa 3 Custom EQ 10-band.
  - **Độ trễ thấp (`lowLatency`)** & **Tìm tai nghe (`findEarbuds`)**.

### Hình minh họa & Animation riêng (màu Vàng kem / Beige)
- Bộ vector tông **Vàng kem (Beige) + viền Champagne Gold**:
  - `art_freebuds_se_3_closed.xml` & `avd_freebuds_se_3_open.xml` (animation mở nắp hộp sạc).
  - `battery_bud_left_freebuds_se_3.xml`, `battery_bud_right_freebuds_se_3.xml`, `battery_case_freebuds_se_3.xml`.
  - `thumb_buds_freebuds_se_3.xml` (dùng cho Island & danh sách thiết bị).
- Đã tích hợp vào `ProductArt.kt`, `PopupArt.kt` và `QuickSettingsDialogActivity.kt`.

### Quick Settings Tile & Panel
- `TileModel.kt`: Hiển thị tên thiết bị (`FreeBuds SE 3`) trên Quick Settings Tile khi tai nghe không có ANC (kèm unit test trong `TileModelTest.kt`).
- `QuickSettingsDialogActivity.kt`: Truyền `ui.state.profileId` vào `BatteryView` để hiển thị đúng bộ hình FreeBuds SE 3 Beige.

### Tối ưu Xiaomi 15T (Android 16 / HyperOS 3 Global)
- **Quyền đặc thù HyperOS (`HyperOsSupport.kt` & `SettingsScreen.kt`)**:
  - Thêm lối tắt mở nhanh **Autostart**, **Background pop-up windows** (kiểm tra trực tiếp MIUI AppOp `10021`), và **Battery (No restrictions)** ngay trong Settings (chỉ hiện trên máy Xiaomi/Redmi/POCO).
  - Tự động làm mới trạng thái quyền ngay khi quay lại app (`ON_RESUME`).
- **Tự khôi phục BLE quét mở nắp (`BudsService.kt`)**:
  - Gọi `BeaconScanner.ensureStarted(this)` mỗi khi `BudsService` khởi động/khởi động lại, giúp popup mở nắp không bị mất nếu HyperOS dọn tiến trình nền.
- **Hiển thị chuẩn Android 16 (`IslandWindow.kt` & `PopupWindow.kt`)**:
  - Chuyển sang `currentWindowMetrics`, bật `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`.
  - Tự đẩy **Island** xuống dưới thanh trạng thái + camera đục lỗ và căn **Card Popup** gọn phía trên thanh điều hướng cử chỉ.

## 3. CI/CD & Phát hành (GitHub Actions)
- Workflow `.github/workflows/release.yml` chạy trên `ubuntu-latest` (JDK 17, Android SDK có sẵn + `sdkmanager --licenses`):
  1. Kiểm tra `python3 tools/check_ui_import.py`.
  2. Chạy unit tests `./gradlew test`.
  3. Nếu có đủ GitHub Secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`), giải mã keystore và build `./gradlew :app:assembleRelease` với chữ ký cố định (cập nhật đè không cần gỡ app); nếu chưa cấu hình secrets, fallback về `./gradlew :app:assembleDebug`.
  4. Tự động tạo **GitHub Release** và đính kèm file `librebuds-<tag>.apk` khi push tag `v*`.
- **Lịch sử phiên bản**:
  - `v0.1.0`: Thêm profile FreeBuds SE 3 (Beige), artwork/animation riêng, tối ưu HyperOS 3 / Android 16 và workflow release.
  - `v0.1.1`: Tự khôi phục BLE scan trong `BudsService`, kiểm tra live AppOp `10021`, mở rộng đầy đủ tính năng SE 3 và tối ưu QS Tile/Panel.
  - `v0.1.2`: Cấu hình ký APK cố định (release signing qua GitHub Actions Secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) để các bản cập nhật sau cài đè trực tiếp không cần gỡ app.
  - `v0.1.3`: Hiển thị Card with animation khi tai nghe kết nối (nếu chọn `PopupStyle.CARD` và chưa có beacon popup trước đó) và ẩn icon thông báo nền trên thanh status bar (`IMPORTANCE_MIN`).
  - `v0.1.4`: Bổ sung `sku: BTFT0016` và `modelId: 00015B` từ phần cứng thật FreeBuds SE 3 (firmware `1.9.1.203`), đánh dấu `verified: 2026-12-03` cho toàn bộ tính năng.
  - `v0.1.5`: Sửa hình hộp sạc SE 3 bị nhuộm trắng toàn bộ trên Card (giờ giữ nguyên màu Beige, vẽ lại có chiều sâu), hiển thị pin dạng số lớn + nhãn nhỏ, quét BLE `BALANCED` khi có hardware filter, và ghi lý do hiện/không hiện popup vào Diagnostics.
  - `v0.1.6`: Sửa lỗi Card popup bị chặn trong 60 giây khi đóng/mở nắp hộp liên tục (`PopupPresenter.isCardOpen`).
  - `v0.1.7`: Thay hình minh họa Card popup FreeBuds SE 3 (Beige) bằng ảnh render 3D chuyên nghiệp, đồng bộ nền tối `#1C1C1E` và hiệu ứng fade-in/scale mượt mà.
  - `v0.1.8`: Cập nhật ảnh render Card popup FreeBuds SE 3 (Beige) chuẩn xác theo ảnh sản phẩm thật (hộp da vân + viền kim loại champagne gold + tai nghe L/R).
  - `v0.1.9`: Sửa lỗi mất dòng % pin khi xoay ngang màn hình (`values-land/dimens.xml`) và nâng cấp hiệu ứng trồi lên (slide-up + overshoot) cho ảnh sản phẩm trên Card.
  - `v0.1.10`: Thêm hiệu ứng xoay 3D (`rotationY`) và bay lơ lửng nhẹ kiểu iOS AirPods cho ảnh sản phẩm trên Card popup.
  - `v0.1.11`: Tăng tốc độ phản hồi popup (bật Card ngay từ `CONNECTING`, rút ngắn slide-in xuống `280ms`) và đưa BLE scan về `LOW_POWER` để tiết kiệm pin trên HyperOS.
  - `v0.1.12`: Bỏ hiệu ứng lắc 3D, giữ ảnh sản phẩm tĩnh gọn gàng trên Card popup.
  - `v0.1.13`: Sửa lỗi hiện trùng cả Island và Card khi mở nắp (`BudsService.resolveProfile` nhận diện đúng `freebuds-se-3` ngay từ `CONNECTING`).
  - `v0.1.14`: Thiết kế lại Card popup theo phong cách hoạt hình dễ thương (Kawaii Pastel Pink) với tranh vẽ hộp sạc & tai nghe SE 3 kèm họa tiết hoa/tim/sao lấp lánh, 3 thẻ pin dạng viên thuốc và badge trạng thái hồng phấn.
  - `v0.1.15`: Sửa tranh minh họa SE 3 đúng dáng hộp đứng + tai nghe earbud (không nút cao su) và tự động khớp màu nền Card theo màu nền ảnh để liền mạch không lộ viền.
  - `v0.1.16`: Sửa lỗi chớp màn hình nhẹ khi popup tắt đi bằng cách làm mờ dần `dimAmount` và `alpha` đồng bộ với hiệu ứng trượt xuống.
  - `v0.1.17`: Hiển thị `--` thay cho `0%` trên Card popup khi một bên tai nghe đang đeo ngoài hộp không báo mức pin.

## 4. Tiến độ & Checklist khi có thiết bị thật
- [x] Tạo profile `freebuds-se-3.json` & bộ vector/animation riêng màu Beige.
- [x] Tối ưu Xiaomi 15T (HyperOS 3 / Android 16): quyền nền, BLE scan recovery, Island/Card cutout & QS Tile/Panel.
- [x] Thiết lập GitHub Actions build & ký APK release cố định (`v0.1.2`).
- [x] Cài lên Xiaomi 15T và xuất Diagnostics từ FreeBuds SE 3 thật (`BTFT0016-00015B`, firmware `1.9.1.203`).
- [x] Bổ sung `sku`, `modelId` và cập nhật `verified: 2026-12-03` cho các tính năng trong `profiles/freebuds-se-3.json`.

---

<div align="center">

<img src=".github/assets/icon.png" width="128" height="128" alt="LibreBuds icon" />

# LibreBuds

**Open-source companion app for HUAWEI FreeBuds on Android.**<br />
Battery, noise control, gestures, equalizer and a popup when you open the case. No root, no vendor app.

<a href="https://github.com/librebuds/librebuds/releases"><img src="https://img.shields.io/github/v/release/librebuds/librebuds?include_prereleases&label=release" alt="Latest release" /></a>
<a href="https://github.com/librebuds/librebuds/releases"><img src="https://img.shields.io/github/downloads/librebuds/librebuds/total?label=downloads" alt="Downloads" /></a>
<a href="LICENSE"><img src="https://img.shields.io/github/license/librebuds/librebuds?color=blue" alt="License: GPL-3.0" /></a>
<img src="https://img.shields.io/badge/Android-13%2B-3DDC84?logo=android&logoColor=white" alt="Android 13+" />
<img src="https://img.shields.io/badge/platform-Android-3DDC84" alt="Platform: Android" />
<a href="https://github.com/librebuds/librebuds-windows"><img src="https://img.shields.io/badge/Windows-librebuds--windows-0078D4" alt="Windows version" /></a>

<br />

<a href="https://github.com/librebuds/librebuds/releases"><b>Download</b></a> ·
<a href="#features">Features</a> ·
<a href="#supported-models">Supported models</a> ·
<a href="#faq-and-troubleshooting">FAQ</a> ·
<a href="#building-from-source">Build</a>

</div>

<br />

<p align="center">
  <img src=".github/assets/screenshots/home-light.webp" width="200" alt="Home screen with the paired earbuds and their battery levels" />
  <img src=".github/assets/screenshots/device-light.webp" width="200" alt="Device screen with left, right and case battery and noise control" />
  <img src=".github/assets/screenshots/levels-light.webp" width="200" alt="Noise cancellation level picker" />
  <img src=".github/assets/screenshots/eq-light.webp" width="200" alt="Custom equalizer preset editor" />
</p>
<p align="center">
  <img src=".github/assets/screenshots/card-dark.webp" width="200" alt="Card popup with the case animation, shown when the case opens" />
  <img src=".github/assets/screenshots/island-dark.webp" width="200" alt="Island popup at the top of the screen" />
  <img src=".github/assets/screenshots/gestures-dark.webp" width="200" alt="Pinch and head gesture settings" />
  <img src=".github/assets/screenshots/device-dark.webp" width="200" alt="Device screen in dark theme" />
</p>

> [!NOTE]
> LibreBuds is in early testing. Builds on the releases page are marked as pre-releases while
> the feature set settles. Bug reports with a diagnostics export are very welcome.

## Features

| Feature | Details |
| --- | --- |
| **Popup when the case opens** | A card that slides up with an animation of your model's case opening, or a compact island at the top of the screen. Shows left, right and case battery. |
| **Battery** | Separate levels for the left earbud, right earbud and case, with charging state. Also in a persistent notification, a home screen widget and the quick settings tile. |
| **Noise control** | Off, noise cancellation and awareness, with the levels your model offers (for example Dynamic, Cozy, General, Ultra or Dual-engine). |
| **Awareness modes** | Standard, voice mode and adaptive awareness, plus the awareness level where supported. |
| **Gestures** | Double tap, triple tap, touch and hold, swipe and the noise control cycle, per earbud and during calls. Pinch controls on stem models. Head gestures (nod, shake) to answer or decline calls. |
| **Equalizer** | Built-in presets and up to three custom presets with a 10-band editor. |
| **Find earbuds** | Play a sound on the left or right earbud. |
| **Sound** | Low latency mode, sound quality priority, pickup mode and voice prompt language. |
| **Multipoint** | Turn dual connection on or off, see the connected devices, pick the preferred one, connect or disconnect them. |
| **More settings** | Wear detection, single-earbud noise cancelling, adaptive volume, conversation awareness, ear tip type, drop detection, rest reminders and HD calls, depending on the model. |
| **Quick settings tile** | Battery at a glance and noise control from the notification shade. |
| **Widgets** | A battery widget and a noise control widget. |
| **Connection island** | A small island when the earbuds connect or move to another device, with an undo action. |
| **Material You** | Optional dynamic colours, light and dark theme. |

Which settings appear depends on what your earbuds report. Settings that have not yet been
confirmed on a given model are labelled *Experimental* in the app.

## Supported models

| Model | Status | Settings | Popup art |
| --- | --- | --- | --- |
| FreeBuds 5 | ✅ Tested on hardware | Full | Model animation |
| FreeBuds Pro 5 | ✅ Tested on hardware | Full | Model animation |
| FreeBuds 6 | 🟡 Expected to work | Full | Model animation |
| FreeBuds Pro 2 | 🟡 Expected to work | Full | Model animation |
| FreeBuds Pro 3 | 🟡 Expected to work | Full | Model animation |
| FreeBuds Pro 4 | 🟡 Expected to work | Full | Model animation |
| FreeBuds 4 | 🟡 Expected to work | Full | Model animation |
| FreeBuds 3 | 🟡 Expected to work | Battery, noise control | Model animation |

<details>
<summary><b>Other models with basic support</b> (battery and noise control, expected to work)</summary>

<br />

| Family | Models |
| --- | --- |
| FreeBuds | 3i, 4i, 4E, 4E (no ANC, battery only), 5i, 6i, 7, 7i, Pro, Pro 2+, Neo, Studio |
| FreeBuds SE | SE, SE 2, SE 4 ANC, SE 5 MAX |
| FreeBuds Lipstick | Lipstick, Lipstick 2 |
| FreeClip and FreeArc | FreeClip, FreeClip 2, FreeClip 2 (Collector's Edition), FreeArc |
| FreeLace | FreeLace, FreeLace Pro, FreeLace Pro 2 |
| Other | W Buds, W Buds 2, Eyewear, Eyewear 2 |

These models use a generic popup animation.

</details>

| Symbol | Meaning |
| --- | --- |
| ✅ | Tested with real earbuds |
| 🟡 | Supported in the app, not yet tested on this model. Reports welcome |

Tested on a model that is not marked ✅? Please [open an issue](https://github.com/librebuds/librebuds/issues)
with the result and a diagnostics export, so it can be marked.

## Download and install

1. Download the latest `librebuds-<version>.apk` from [GitHub Releases](https://github.com/librebuds/librebuds/releases).
   Release APKs are signed, so later versions install over earlier ones.
2. Open the APK on your phone and allow installs from your browser or file manager when asked.
3. Start LibreBuds and grant the permissions on the welcome screen.

Requires Android 13 or newer. LibreBuds is not on Google Play yet.

<details>
<summary><b>"Display over other apps" is greyed out or blocked</b></summary>

<br />

Android treats this permission as a *restricted setting* for apps installed from a file. Open
**App info** for LibreBuds, tap the **⋮** menu, choose **Allow restricted settings**, then grant
the permission again.

</details>

## Permissions

| Permission | Why |
| --- | --- |
| **Nearby devices** (Bluetooth connect and scan) | Talk to your paired earbuds, and notice when their case opens nearby for the popup. Declared as never used for location. |
| **Notifications** | Battery status and the background connection notice. |
| **Display over other apps** | Draw the popup card and the island over other apps. Without it, the popup shows as a notification. |
| **Companion device** (optional) | "Reliable background start" lets Android start LibreBuds when your earbuds connect, even after the system stopped the app. Android asks you to confirm. |

LibreBuds has no internet permission. It does not collect or send any data. Fonts are loaded
through Android's downloadable fonts service.

## Windows

The Windows app lives in a separate repository: [librebuds/librebuds-windows](https://github.com/librebuds/librebuds-windows),
a fork of [OpenFreebuds](https://github.com/melianmiko/OpenFreebuds).

## FAQ and troubleshooting

<details>
<summary><b>The popup does not show when I open the case</b></summary>

<br />

- Check that **Popup when the case opens** is on in LibreBuds settings.
- Grant **Nearby devices** and **Display over other apps** (see above for the restricted setting).
- Bluetooth must be on, and the earbuds must already be paired with the phone.
- The popup appears once per opening. Close the case for a few seconds before trying again.
- Use **Show test popup** in settings to check the popup itself works.

</details>

<details>
<summary><b>The popup shows as a notification instead of a card</b></summary>

<br />

LibreBuds falls back to a notification when it is not allowed to draw over other apps. Grant
**Display over other apps** in App info.

</details>

<details>
<summary><b>LibreBuds stops updating in the background</b></summary>

<br />

Some phones stop background apps aggressively. Open **App info → Battery** and choose
**Unrestricted**, and turn on **Reliable background start** in LibreBuds settings.

</details>

<details>
<summary><b>"Controlled by another device"</b></summary>

<br />

Another phone or computer is currently connected to the earbuds' control channel. Tap
**Take over** to control them from this phone.

</details>

<details>
<summary><b>A setting does not change or shows Experimental</b></summary>

<br />

*Experimental* means the setting is supported by the model but not yet confirmed with real
earbuds. If it does not work, please open an issue with a diagnostics export.

</details>

## Building from source

You need JDK 17 or newer and the Android SDK (compile SDK 37). No keystore is needed for debug
builds.

```bash
git clone https://github.com/librebuds/librebuds.git
cd librebuds/android
./gradlew :app:assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew test                      # unit tests
```

Release builds are signed only when `android/keystore.properties` (or the path in
`LIBREBUDS_KEYSTORE_PROPERTIES`) is present; otherwise `./gradlew :app:assembleRelease`
produces an unsigned APK.

Debug builds have a demo mode in settings that shows sample earbuds, useful for UI work without
hardware.

## Contributing

Bug reports, test results on new models and pull requests are welcome.

- When reporting a problem, attach a diagnostics export: **Settings → Share diagnostics** or
  **Save diagnostics to file**. The export leaves out serial numbers, host device names and full
  Bluetooth addresses.
- Mention your earbud model, firmware version (shown on the device screen) and phone.
- Before a pull request, run `./gradlew test` in `android/` and `python3 tools/check_ui_import.py`.

## Credits

- [LibrePods](https://github.com/librepods-org/librepods) (GPL-3.0): LibreBuds started as a
  remake of the LibrePods Android app. Its UI components, theme, island and popup window are
  imported and modified. No LibrePods media or fonts are included.
- [OpenFreebuds](https://github.com/melianmiko/OpenFreebuds): the base of
  [LibreBuds for Windows](https://github.com/librebuds/librebuds-windows).
- Material Symbols icons by Google (Apache License 2.0) and the Inter typeface (SIL Open Font
  License 1.1).

See [NOTICE](NOTICE) for details.

## License

LibreBuds is free software, licensed under the [GNU General Public License v3.0](LICENSE).

## Disclaimer

LibreBuds is an independent project. It is not affiliated with or endorsed by Huawei.
FreeBuds and HUAWEI are trademarks of Huawei Technologies Co., Ltd. Product names are used only
to identify compatible devices.
