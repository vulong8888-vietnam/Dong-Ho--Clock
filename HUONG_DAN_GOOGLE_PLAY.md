# Hướng dẫn đưa Đồng Hồ lên Google Play

Thông tin về yêu cầu của Google đúng tại thời điểm 13/11/2026. Google thay đổi chính sách thường xuyên, hãy đối chiếu với [Play Console Help](https://support.google.com/googleplay/android-developer) trước khi nộp.

## Bước 1. Đổi tên gói (applicationId)

Mở `app/build.gradle.kts`, đổi dòng `applicationId = "vn.dongho.app"` thành tên riêng của bạn, ví dụ `com.tenban.dongho`.
Tên này là duy nhất trên toàn Google Play và **không đổi được sau khi đã đăng**. Chỉ đổi `applicationId`, giữ nguyên `namespace`.

## Bước 2. Tạo khóa ký (làm một lần)

Cài Java (JDK 17), rồi chạy lệnh sau trên máy của bạn:

```
keytool -genkeypair -v -keystore dongho-upload.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
```

Lệnh sẽ hỏi mật khẩu và vài thông tin cá nhân. Hãy ghi lại **mật khẩu** và **bí danh (alias)**.

> Sao lưu file `dongho-upload.jks` và mật khẩu ở nơi an toàn (ví dụ trình quản lý mật khẩu). **Không đưa file này lên GitHub.** Nếu mất cả hai, bạn phải nhờ Google đặt lại khóa tải lên.

Chuyển file sang dạng chữ (base64) để cất vào GitHub Secrets:

- Linux: `base64 -w0 dongho-upload.jks`
- macOS: `base64 -i dongho-upload.jks`
- Windows (PowerShell): `[Convert]::ToBase64String([IO.File]::ReadAllBytes("dongho-upload.jks"))`

## Bước 3. Thêm Secrets trên GitHub

Vào repository, chọn **Settings → Secrets and variables → Actions → New repository secret**, tạo bốn secret:

| Tên | Giá trị |
|---|---|
| `KEYSTORE_BASE64` | chuỗi base64 ở bước 2 |
| `KEYSTORE_PASSWORD` | mật khẩu của file khóa |
| `KEY_ALIAS` | `upload` (hoặc bí danh bạn đã đặt) |
| `KEY_PASSWORD` | mật khẩu của khóa (thường trùng mật khẩu file khóa) |

Sau khi có đủ secrets, mỗi lần đẩy code lên nhánh `main`, GitHub Actions sẽ tạo thêm artifact **DongHo-aab-google-play** chứa `DongHo.aab` (file nộp cho Google Play) và `DongHo.apk` đã ký. Artifact **DongHo-debug-apk** vẫn luôn có để cài thử.

## Bước 4. Tạo tài khoản nhà phát triển

1. Vào [Google Play Console](https://play.google.com/console) và đăng ký tài khoản (phí một lần khoảng 25 USD, bạn nên xem lại số tiền trên trang đăng ký).
2. Chọn loại tài khoản **cá nhân** hoặc **tổ chức**. Tài khoản cá nhân tạo sau 13/11/2023 phải chạy thử kín trước khi đăng chính thức (bước 6).
3. Xác minh danh tính theo hướng dẫn (giấy tờ tùy thân, địa chỉ, số điện thoại).

## Bước 5. Tạo app và nộp bản thử

1. Trong Play Console, chọn **Create app**, đặt tên "Đồng Hồ", ngôn ngữ mặc định tiếng Việt, loại **App**, miễn phí.
2. Vào **Testing → Closed testing → Create track**, tạo bản phát hành và tải lên `DongHo.aab`. Google sẽ mời bạn bật **Play App Signing**, hãy đồng ý.
3. Điền các mục bắt buộc trong **App content**:
   - **Privacy policy:** dán đường dẫn tới chính sách quyền riêng tư (xem `PRIVACY_POLICY.md`, bạn có thể dùng đường dẫn tới file này trên GitHub hoặc bật GitHub Pages).
   - **Data safety:** xem phần "Khai báo dữ liệu" bên dưới.
   - **Content rating:** làm bảng câu hỏi, app này thuộc mức dành cho mọi lứa tuổi.
   - **Target audience:** chọn nhóm tuổi 18 trở lên hoặc mọi lứa tuổi theo ý bạn.
   - **Ads:** chọn **Có quảng cáo** (app chứa quảng cáo).
   - **Advertising ID:** chọn có sử dụng mã quảng cáo, mục đích là quảng cáo hoặc tiếp thị.
   - Nếu Play Console hỏi về quyền **toàn màn hình (USE_FULL_SCREEN_INTENT)**, chọn mục đích là báo thức. Đây là quyền để màn hình báo thức hiện lên khi máy đang khóa.
4. Điền **Store listing**: tên, mô tả ngắn (tối đa 80 ký tự), mô tả đầy đủ, biểu tượng 512×512 PNG, ảnh bìa 1024×500, ít nhất 2 ảnh chụp màn hình điện thoại.

## Bước 6. Chạy thử kín trước khi đăng (tài khoản cá nhân mới)

- Cần **ít nhất 12 người thử nghiệm**, cùng tham gia liên tục **14 ngày**. Người nào rời giữa chừng thì không được tính.
- Thêm email Gmail của họ vào danh sách người thử nghiệm (hoặc một Google Group), rồi gửi cho họ đường link tham gia của bản thử.
- Sau 14 ngày, vào **Dashboard** và bấm **Apply for production**, trả lời ba phần câu hỏi. Google thường duyệt trong vài ngày.

## Bước 7. Đăng lên chính thức

Sau khi được duyệt, tạo bản phát hành ở **Production**, chọn lại `DongHo.aab` (hoặc bản mới hơn), rồi gửi duyệt. Mỗi lần cập nhật hãy đẩy code lên `main` để lấy `DongHo.aab` mới. Số phiên bản (`versionCode`) tự tăng theo số lần chạy của GitHub Actions nên không cần sửa tay.

## Quảng cáo AdMob

Ứng dụng hiện quảng cáo toàn màn hình (loại "App open") **tối đa một lần mỗi ngày**, vào lần mở app đầu tiên trong ngày (tính theo ngày trên đồng hồ điện thoại).

- Lần mở app đầu tiên sau khi cài không có quảng cáo, để người dùng làm quen và cấp quyền thông báo.
- Quảng cáo tải chậm quá 6 giây hoặc không có quảng cáo phù hợp thì app bỏ qua và thử lại ở lần mở sau. Quảng cáo không bao giờ làm chậm hay chặn app.
- Màn hình báo thức không bao giờ có quảng cáo.
- Ngày chỉ được tính là "đã xem" khi quảng cáo thật sự hiện lên.

**Mặc định mọi bản build dùng quảng cáo thử nghiệm của Google** (có chữ "Test Ad", không có doanh thu). Để dùng quảng cáo thật:

1. Tạo tài khoản tại [AdMob](https://admob.google.com), thêm một app Android (có thể thêm trước khi app lên Google Play).
2. Tạo một đơn vị quảng cáo loại **App open**. Ghi lại hai mã: **ID ứng dụng** (dạng `ca-app-pub-XXXX~YYYY`) và **ID đơn vị quảng cáo** (dạng `ca-app-pub-XXXX/ZZZZ`).
3. Trên GitHub vào **Settings → Secrets and variables → Actions → tab Variables → New repository variable**, tạo hai biến `ADMOB_APP_ID` và `ADMOB_APP_OPEN_UNIT_ID` với hai mã trên.
4. Trong AdMob, vào **Privacy & messaging**, tạo thông báo xin đồng ý cho người dùng ở Liên minh châu Âu và Anh. Nếu chưa tạo, người dùng ở các khu vực yêu cầu có thể không thấy quảng cáo. Nếu bạn chỉ phát hành ở Việt Nam (chọn trong Play Console, mục quốc gia và khu vực) thì có thể bỏ qua bước này.
5. AdMob có thể nhắc bạn thêm file `app-ads.txt` lên website của nhà phát triển. Làm theo hướng dẫn trong AdMob khi được nhắc.

Chỉ **bản debug** (`DongHo-debug.apk`) luôn dùng quảng cáo thử nghiệm. Bản release (`DongHo.apk`, `DongHo.aab`) dùng quảng cáo thật khi đã đặt hai biến ở bước 3. **Đừng tự bấm vào quảng cáo thật trên máy của bạn**, hãy dùng bản debug để thử. Bấm vào quảng cáo của chính mình có thể làm AdMob khóa tài khoản.

## Khai báo dữ liệu (Data safety)

Bộ quảng cáo của Google tự thu thập và chia sẻ một số dữ liệu. Theo [trang hướng dẫn của AdMob](https://developers.google.com/admob/android/play-data-disclosure) (áp dụng cho Google Mobile Ads SDK 25.5.0, hãy xem lại mỗi khi nâng cấp SDK), bạn cần khai báo **đã thu thập và chia sẻ**:

- Địa chỉ IP.
- Tương tác với sản phẩm (mở app, chạm, xem video).
- Thông tin chẩn đoán (hiệu năng của app và SDK).
- Mã định danh thiết bị (mã quảng cáo Android, app set ID).

Mục đích là quảng cáo, phân tích và chống gian lận. Dữ liệu được mã hóa khi truyền. Các chức năng còn lại của app (báo thức, lịch, cài đặt) không gửi dữ liệu ra ngoài.

Ở mục **Target audience**, không chọn nhóm trẻ em. App này không dành cho trẻ em.

## Thời tiết (Open-Meteo)

Ứng dụng gọi `api.open-meteo.com` để lấy nhiệt độ và độ ẩm của thành phố người dùng chọn. Không xin quyền vị trí.

- **Giấy phép:** gói miễn phí của Open-Meteo **chỉ dành cho mục đích phi thương mại**, và trang điều khoản của họ coi ứng dụng có quảng cáo là thương mại. Vì Đồng Hồ có quảng cáo AdMob, trước khi đăng Google Play bạn cần mua gói thương mại của Open-Meteo (xem trang Pricing của họ) hoặc đổi sang dịch vụ thời tiết khác. Gói miễn phí cũng yêu cầu ghi nguồn theo giấy phép CC BY 4.0.
- **Data safety:** thêm việc ứng dụng gửi yêu cầu mạng (địa chỉ IP) tới dịch vụ thời tiết. Tọa độ gửi đi là của thành phố đã chọn, không phải vị trí thiết bị.

## Kiểm tra trước khi nộp

- Cài thử bản debug trên điện thoại thật. Đặt báo thức sau 2 phút, khóa máy và chờ. Màn hình báo thức phải hiện lên và có chuông.
- Android 13 trở lên sẽ hỏi quyền thông báo khi mở app lần đầu. Hãy chọn **Cho phép**, nếu không báo thức sẽ không kêu.
- Thử tắt hẳn app (vuốt khỏi danh sách ứng dụng gần đây), rồi chờ báo thức kêu.
- Thử khởi động lại máy rồi chờ báo thức.
- Thử quảng cáo bằng bản debug: mở app lần đầu sau khi cài thì không có quảng cáo. Thoát hẳn rồi mở lại, quảng cáo thử nghiệm sẽ hiện lên. Thoát và mở lại lần nữa trong cùng ngày thì không hiện. Muốn thử lại, vào Cài đặt → Ứng dụng → Đồng Hồ → Xóa dữ liệu.
- Một số hãng máy (Xiaomi, Oppo, Vivo, Huawei) có chế độ tiết kiệm pin tự tắt ứng dụng. Nếu báo thức không kêu, hãy cho Đồng Hồ chạy nền không hạn chế trong cài đặt pin của máy.
