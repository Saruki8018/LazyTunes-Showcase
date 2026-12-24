# LazyTunes

App Android nghe và quản lý nhạc có sẵn trên máy: không quảng cáo, tùy biến được giao diện.

> Đây là **repo trưng bày**: chỉ có mô tả và một phần code tiêu biểu. Mã nguồn đầy đủ nằm ở repo riêng tư.

| Thư viện | Đang phát | Chỉnh màu |
|---|---|---|
| ![Thư viện](docs/library.png) | ![Đang phát, kèm lời chạy theo nhạc](docs/nowplaying.png) | ![Chỉnh màu giao diện](docs/colors.png) |

| Thư viện khi xoay ngang | Nhãn khi xoay ngang |
|---|---|
| ![Thư viện khi xoay ngang](docs/library-landscape.png) | ![Nhãn khi xoay ngang](docs/tags-landscape.png) |

## Tính năng chính

- **Phát nhạc:** hàng đợi được lưu lại, trộn bài có trọng số, hẹn giờ tắt, widget, Android Auto.
- **Thư viện:** quét MediaStore, tìm kiếm, thư mục, thẻ, playlist, yêu thích, lịch sử và thống kê.
- **Lời bài hát và thông tin:** lời đồng bộ LRC, trình sửa lời, sửa metadata và ảnh bìa.
- **Giao diện:** 8 bộ theme, trang trí theo mùa, nhiều kiểu visualizer; tiếng Việt, Anh, Nhật.
- **Tiện ích:** sao lưu dữ liệu, tìm bài trùng, tải lời hàng loạt.
- **Mini game:** Beat Tap, Beat Pad, Beat Dash, Beat Echo, Beat Order.

## Công nghệ

Kotlin, Jetpack Compose, Material 3, Media3 (ExoPlayer), Room, Koin, Coroutines/Flow. Min SDK 26.

## Vài quyết định thiết kế (có code kèm theo)

**Trộn bài ít lặp lại.** Bài nghe nhiều hoặc vừa nghe có trọng số thấp hơn. Dùng căn bậc hai của số lần nghe và một mức sàn để bài hay nghe không bị dồn hết xuống cuối.

**Bấm trộn thì thứ tự phải đổi.** Nếu kết quả trùng thứ tự cũ, đổi chỗ một cặp bài liền kề. Thay đổi nhỏ nên gần như giữ nguyên trọng số.

**Nhập playlist M3U không đoán bừa.** Khớp theo đường dẫn đầy đủ, rồi đường dẫn tương đối, cuối cùng mới đến tên file. Tên file trùng ở nhiều nơi thì báo không khớp. File không phải UTF-8 được đọc bằng Latin-1.

**Đọc LRC chịu lỗi.** Hỗ trợ nhiều mốc thời gian trên một dòng, bỏ thẻ thời gian theo từ, dòng sai định dạng được bỏ qua.

**Nhận diện file nhạc không cần đọc cả file.** Băm MB đầu, MB cuối và kích thước, đủ dùng cho thư viện cá nhân.

## Phần code trích

| File (trong `src/main/kotlin/com/wondertunes`) | Nội dung |
|---|---|
| `domain/usecase/SmartShuffleUseCase.kt` | Trộn ngẫu nhiên có trọng số, không lặp phần tử |
| `domain/usecase/ShuffleQueueUseCase.kt`, `ShuffleGuard.kt` | Trộn thường và đảm bảo thứ tự thay đổi |
| `domain/usecase/M3uMatching.kt` | Giải mã M3U và khớp với thư viện |
| `util/LrcParser.kt` | Đọc lời đồng bộ |
| `util/SmartHash.kt` | Nhận diện file nhạc |
| `domain/model/Song.kt` | Bản rút gọn để build được |

Chạy test (cần JDK 17 trở lên):

```bash
./gradlew test
```

## Cách làm

Dự án được phát triển với hỗ trợ của AI. Tôi phụ trách yêu cầu, kiểm thử và quyết định thiết kế.
