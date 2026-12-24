# LazyTunes

Ứng dụng nghe nhạc trong máy trên Android, kèm các trò chơi theo nhịp.

> Đây là **repo trưng bày**: chỉ có mô tả và một phần code tiêu biểu. Mã nguồn đầy đủ nằm ở repo riêng tư.

| Thư viện | Đang phát | Chỉnh màu |
|---|---|---|
| ![Thư viện](docs/library.png) | ![Đang phát, kèm lời chạy theo nhạc](docs/nowplaying.png) | ![Chỉnh màu giao diện](docs/colors.png) |

| Thư viện khi xoay ngang | Nhãn khi xoay ngang |
|---|---|
| ![Thư viện khi xoay ngang](docs/library-landscape.png) | ![Nhãn khi xoay ngang](docs/tags-landscape.png) |

## Tính năng chính

- Trình phát nhạc trong máy: thư viện, hàng đợi, playlist, yêu thích, lời bài hát chạy theo thời gian.
- Trò chơi theo nhịp dùng chính nhạc trong thư viện.
- Công cụ: sao lưu, tìm file trùng, lấy lời bài hát hàng loạt.
- Tám bộ giao diện sáng và tối, có thể tự chỉnh màu.
- Giao diện tiếng Việt, Anh, Nhật.

## Công nghệ

Kotlin, Jetpack Compose, Material 3, Media3 (ExoPlayer), Room, Koin.

## Case khó: file lời bài hát không đồng nhất

File LRC ngoài thực tế có nhiều biến thể: một dòng mang nhiều mốc thời gian (điệp khúc), phần lẻ từ 1 đến 3 chữ số, dùng dấu phẩy thay dấu chấm, hoặc có thêm mốc cho từng từ.

Cách xử lý: tách toàn bộ mốc ở đầu dòng thành nhiều dòng riêng, quy phần lẻ về mili giây, bỏ mốc theo từ, bỏ qua dòng hỏng thay vì báo lỗi, rồi sắp xếp theo thời gian.

## Phần code trích

| File | Nội dung |
|---|---|
| `LrcParser.kt` | Đọc lời bài hát định dạng LRC |
| `SmartHash.kt` | Nhận diện file nhạc bằng MB đầu, MB cuối và kích thước, không cần đọc cả file |

Cần JDK 17 trở lên:

```bash
./gradlew test
```

## Cách làm

Dự án được phát triển với hỗ trợ của AI. Tôi phụ trách yêu cầu, kiểm thử và quyết định thiết kế.
