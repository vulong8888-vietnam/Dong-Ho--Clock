# Build file APK trên GitHub (từng bước)

Mục tiêu: đưa project này lên GitHub, để GitHub tự build ra file `DongHo-debug.apk` cho bạn cài lên điện thoại. Không cần cài Android Studio hay công cụ nào trên máy.

## Danh sách việc cần làm

- [ ] Có tài khoản GitHub (miễn phí, đăng ký tại github.com/signup)
- [ ] Tạo repository mới
- [ ] Tải toàn bộ project lên (cách A hoặc cách B bên dưới)
- [ ] Chờ GitHub build xong (khoảng 3 đến 8 phút)
- [ ] Tải file APK về và cài lên điện thoại

## Bước 1. Tạo repository

1. Đăng nhập GitHub, bấm dấu **+** ở góc trên bên phải, chọn **New repository**.
2. Đặt tên, ví dụ `dong-ho-android`.
3. Chọn **Private** (chỉ mình bạn thấy). Nếu sau này muốn dùng GitHub Pages để đăng chính sách quyền riêng tư thì chọn **Public**.
4. **Không** tick các ô "Add a README file", "Add .gitignore", "Choose a license". Project đã có sẵn.
5. Bấm **Create repository**.

## Bước 2. Tải project lên

### Cách A. Dùng trình duyệt (dễ nhất)

1. Giải nén file `dong-ho-android.zip`. Bạn sẽ có thư mục `dong-ho-android`.
2. Ở trang repository vừa tạo, bấm liên kết **uploading an existing file**.
3. Mở thư mục `dong-ho-android` đã giải nén, chọn **tất cả nội dung bên trong nó** (không chọn chính thư mục `dong-ho-android`), rồi kéo thả vào trang GitHub.
4. **Thư mục `.github` là thư mục ẩn.** Nếu bạn không thấy nó thì phải bật hiển thị trước:
   - Windows: trong File Explorer chọn **View → Show → Hidden items**.
   - macOS: trong Finder bấm **Cmd + Shift + .** (dấu chấm).
5. Chờ tải xong (khoảng 40 tệp, vài chục giây). Kéo xuống dưới, chọn **Commit directly to the main branch**, bấm **Commit changes**.
6. Kiểm tra: trang repository phải có thư mục `.github`, `app`, `fonts`, `tools`. Nếu **thiếu `.github`**, làm tiếp bước tạo tay:
   - Bấm **Add file → Create new file**.
   - Ở ô tên, gõ `.github/workflows/build-apk.yml` (khi gõ dấu `/` GitHub tự tạo thư mục).
   - Mở file `build-apk.yml` trong thư mục `.github/workflows` đã giải nén bằng Notepad, copy toàn bộ, dán vào ô nội dung.
   - Bấm **Commit changes**.

### Cách B. Dùng lệnh git (nếu bạn đã cài git)

Mở terminal trong thư mục `dong-ho-android` đã giải nén, chạy lần lượt (thay `TEN_BAN` bằng tên tài khoản GitHub của bạn):

```
git init -b main
git add .
git commit -m "Đồng Hồ Android"
git remote add origin https://github.com/TEN_BAN/dong-ho-android.git
git push -u origin main
```

Khi GitHub hỏi mật khẩu, hãy dùng **Personal access token** (Settings → Developer settings → Personal access tokens) thay cho mật khẩu tài khoản, hoặc đăng nhập bằng `gh auth login`.

## Bước 3. Chạy build

GitHub tự build ngay sau khi bạn tải code lên.

1. Vào tab **Actions** của repository.
2. Nếu thấy nút **I understand my workflows, go ahead and enable them**, bấm vào đó.
3. Mở lần chạy **Build APK và AAB**. Biểu tượng vòng xoay vàng là đang chạy, dấu tick xanh là thành công, dấu X đỏ là lỗi. Lần đầu lâu hơn vì phải tải thư viện.
4. Muốn build lại: vào Actions → chọn **Build APK và AAB** ở cột bên trái → **Run workflow** → **Run workflow**.

## Bước 4. Tải APK và cài lên điện thoại

1. Mở lần chạy đã có dấu tick xanh, kéo xuống mục **Artifacts**.
2. Tải **DongHo-debug-apk**, giải nén ra file `DongHo-debug.apk`.
3. Chép file sang điện thoại (cáp USB, Google Drive, Zalo...), mở file và cho phép cài ứng dụng từ nguồn này.
4. Google Play Protect có thể cảnh báo vì file ký bằng khóa debug. Chọn **Cài đặt dù sao** (Install anyway).
5. Mở app, chọn **Cho phép** khi Android hỏi quyền thông báo, nếu không báo thức sẽ không kêu.
6. Thử: đặt báo thức sau 2 phút, khóa máy và chờ. Màn hình báo thức phải hiện lên và có chuông.

## Nếu build báo lỗi

1. Vào tab Actions, mở lần chạy có dấu X đỏ, bấm vào bước có dấu X đỏ để mở nhật ký.
2. Kéo xuống cuối, copy khoảng 40 dòng cuối cùng (hoặc đoạn có chữ `error:` hoặc `What went wrong`).
3. Gửi đoạn đó cho Claude cùng tên bước bị lỗi để được sửa.

Hai tình huống hay gặp:

- **Báo không tải được thư viện (ví dụ `Could not resolve ...`):** thường là lỗi mạng tạm thời. Mở lần chạy, bấm **Re-run failed jobs**.
- **Không thấy workflow nào trong tab Actions:** file `.github/workflows/build-apk.yml` chưa được tải lên. Làm lại bước 6 của cách A.

## Quan trọng: giữ bí mật khóa ký

Sau này khi đưa app lên Google Play (xem `HUONG_DAN_GOOGLE_PLAY.md`), bạn sẽ tạo file khóa `.jks` và mật khẩu. **Không bao giờ tải các thứ này lên repository.** Chúng chỉ được cất trong GitHub **Settings → Secrets and variables → Actions**. Project đã chặn sẵn việc vô tình thêm file `.jks` và `.keystore` bằng `.gitignore`, nhưng nếu bạn tải file lên bằng trình duyệt thì vẫn phải tự để ý.

## Về giới hạn miễn phí

Repository riêng tư có 2.000 phút build miễn phí mỗi tháng, repository công khai không giới hạn. Một lần build khoảng 5 phút, nên dùng thoải mái. Bạn nên xem lại số phút hiện hành ở trang Billing của GitHub.
