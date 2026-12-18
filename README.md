# Đồng Hồ (Android)

Ứng dụng đồng hồ gồm bảy kiểu mặt đồng hồ, lịch dương và âm, ngày lễ Việt Nam, báo thức, bấm giờ và hẹn giờ.
Giao diện là một trang web (`app/src/main/assets/index.html`) chạy trong WebView, hiển thị toàn màn hình.
Báo thức và hẹn giờ do hệ thống Android đảm nhận (`app/src/main/java/vn/dongho/app/`), nên vẫn kêu khi khóa máy, khi đã thoát app và sau khi khởi động lại máy.

## Lấy file APK để cài thử

Hướng dẫn chi tiết từng bước kèm hình dung các màn hình: **HUONG_DAN_GITHUB.md**. Tóm tắt:

1. Tạo một repository mới trên GitHub và đẩy toàn bộ thư mục này lên nhánh `main` (nhớ thư mục ẩn `.github`).
2. Vào tab **Actions**, mở lần chạy **Build APK và AAB** mới nhất (khoảng 3 đến 6 phút).
3. Kéo xuống mục **Artifacts**, tải `DongHo-debug-apk`, giải nén ra `DongHo-debug.apk`.
4. Chép file vào điện thoại, mở lên và cho phép "Cài đặt ứng dụng không rõ nguồn gốc" khi được hỏi.
5. Lần đầu mở app, chọn **Cho phép** khi Android hỏi quyền thông báo.

Muốn có link tải cố định, đẩy một tag bắt đầu bằng `v`:

```
git tag v1.0
git push origin v1.0
```

APK sẽ được đính kèm tự động vào mục **Releases** của repository.

## Đưa lên Google Play

Xem **HUONG_DAN_GOOGLE_PLAY.md**. Tóm tắt: đổi `applicationId`, tạo khóa ký, thêm bốn secret vào GitHub, rồi lấy file `DongHo.aab` từ artifact **DongHo-aab-google-play**.
Chính sách quyền riêng tư mẫu nằm ở **PRIVACY_POLICY.md** (nhớ điền email liên hệ).

## Ghi chú

- Ứng dụng nhắm Android 16 (API 36) theo yêu cầu của Google Play từ 31/8/2026, chạy được từ Android 8.0 (API 26) trở lên.
- APK debug ký bằng khóa debug, chỉ để cài thử. Bản đưa lên Google Play phải ký bằng khóa của bạn.
- Một số hãng máy (Xiaomi, Oppo, Vivo, Huawei) tự tắt ứng dụng chạy nền để tiết kiệm pin. Nếu báo thức không kêu, hãy cho Đồng Hồ chạy nền không hạn chế trong cài đặt pin.
- Phông chữ Inter đã nhúng sẵn trong app (thư mục `fonts/`, giấy phép OFL), nên giao diện hiển thị đúng cả khi không có mạng. Muốn đổi phông, thay file trong `fonts/` rồi chạy `python3 tools/embed_fonts.py`.
- Thời tiết hiện tại (nhiệt độ, độ ẩm) lấy từ Open-Meteo theo thành phố bạn chọn, hiện cùng dòng ngày tháng. **Gói miễn phí của Open-Meteo không dùng cho ứng dụng có quảng cáo**, xem mục "Thời tiết" trong **HUONG_DAN_GOOGLE_PLAY.md** trước khi đăng.
- Quảng cáo Google AdMob hiện toàn màn hình tối đa một lần mỗi ngày, vào lần mở app đầu tiên trong ngày. Mặc định dùng quảng cáo thử nghiệm của Google, muốn dùng quảng cáo thật xem mục "Quảng cáo AdMob" trong **HUONG_DAN_GOOGLE_PLAY.md**. Bản debug luôn dùng quảng cáo thử nghiệm.

## Sửa giao diện

Sửa trực tiếp `app/src/main/assets/index.html`, đẩy lên GitHub và Actions sẽ build lại APK mới.
