# MeTruyenChu Clipper - App Android (WebView)

App mở web metruyenchuvn.com, tự gắn bảng **TXT Chapter+ v1.3** (có chế độ
TỰ ĐỘNG lưu hàng loạt chương) giống hệt bản extension trên PC.
File TXT được lưu vào thư mục: **Download/MeTruyenChu/** trên điện thoại.

Bạn KHÔNG cần cài Android Studio. GitHub sẽ build APK giúp bạn.

---

## PHẦN 1: Build APK trên GitHub (làm 1 lần, ~5 phút)

### Bước 1: Tạo repo
1. Đăng nhập https://github.com (chưa có thì đăng ký, miễn phí).
2. Bấm dấu **+** góc trên phải → **New repository**.
3. Đặt tên tuỳ ý, ví dụ: `metruyenchu-clipper`.
4. Chọn **Private** (để riêng tư) → bấm **Create repository**.

### Bước 2: Đưa code lên
Cách dễ nhất, không cần cài gì:
1. Trong repo vừa tạo, bấm **uploading an existing file**
   (hoặc **Add file → Upload files**).
2. Giải nén file zip này ra máy tính.
3. Kéo thả TOÀN BỘ nội dung bên trong thư mục dự án vào trang upload
   (gồm: thư mục `app`, file `build.gradle`, `settings.gradle`,
   `gradle.properties`, `.gitignore`).
4. **QUAN TRỌNG:** giao diện kéo thả của GitHub hay bỏ sót thư mục ẩn
   `.github`. Sau khi upload xong đợt đầu, làm thêm:
   - Bấm **Add file → Create new file**
   - Ở ô tên file, gõ: `.github/workflows/build.yml`
     (gõ dấu `/` là nó tự tạo thư mục)
   - Mở file `.github/workflows/build.yml` trong zip bằng Notepad,
     copy toàn bộ nội dung dán vào → bấm **Commit changes**.

### Bước 3: Chờ build & tải APK
1. Vào tab **Actions** của repo → thấy workflow **Build APK** đang chạy
   (chấm vàng). Chờ 3-6 phút đến khi thành dấu tích xanh.
2. Bấm vào lần chạy đó → kéo xuống mục **Artifacts** →
   tải **MeTruyenChu-Clipper-APK** (file zip, bên trong là `app-debug.apk`).

> Sau này mỗi lần bạn sửa code và commit, GitHub tự build APK mới.

---

## PHẦN 2: Cài lên điện thoại

1. Chép file `app-debug.apk` sang điện thoại (Zalo, cáp, Drive... đều được).
2. Mở file → Android hỏi "Cài ứng dụng không rõ nguồn gốc" →
   vào Cài đặt cho phép trình quản lý file được cài app → bấm Cài đặt.
3. Mở app **MeTruyenChu Clipper**.

---

## PHẦN 3: Cách dùng trong app

Giống hệt bản PC:
1. Mở truyện, vào chương muốn bắt đầu.
2. Bảng xanh **TXT Chapter+ v1.3 APK** nằm góc dưới phải
   (bấm nút `−` để thu nhỏ khi đọc).
3. Nhập số chương vào ô **Tự động ... chương** → bấm **▶ Bắt đầu tự động**.
4. Để yên màn hình cho app chạy (đừng tắt màn hình / chuyển app khác quá
   lâu, Android có thể tạm dừng trang web).
5. Đủ mỗi 10 chương (hoặc số bạn đặt) → file TXT tự lưu vào
   **Download/MeTruyenChu/** → mở bằng app Files / Quản lý tệp.
6. Muốn dừng: bấm **⏹ Dừng**.

App cũng tự chặn popup + link quảng cáo ra ngoài trang truyện.

---

## Lỗi thường gặp

- **Actions báo lỗi đỏ:** bấm vào xem log. Hay gặp nhất là thiếu file
  `.github/workflows/build.yml` (xem lại Bước 2 mục 4) hoặc upload thiếu
  thư mục `app`.
- **Không thấy file TXT:** mở app Files → Bộ nhớ trong → Download →
  MeTruyenChu.
- **Tự động bị đứng:** màn hình tắt hoặc app bị Android "đóng băng".
  Mở lại app, nó tự chạy tiếp từ chỗ dừng (trạng thái được lưu).
- **Muốn đổi trang web khác:** sửa `HOME_URL` và `ALLOWED_HOST_SUFFIX`
  trong `app/src/main/java/com/clipper/metruyenchu/MainActivity.java`,
  commit là GitHub build bản mới.
