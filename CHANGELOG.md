# Changelog

## mdevphuoc 1.0.1

Chức năng/cấu hình:

- Hỗ trợ JavaScript runtime cho yt-dlp: đặt `deno.exe` trong `plugins/mdevphuoc/bin/` hoặc đặt đường dẫn tuyệt đối vào `js-runtime` trong `config.yml`. Plugin tự truyền `--js-runtimes deno:<path>` khi phát hiện file.
- Mặc định `max-song-minutes` là 10 để tránh cắt bài dài hơn 5 phút. Nếu đang dùng config cũ, cần sửa tay và xóa `songs/cache` để chuyển lại.
- Log trạng thái khi dùng `/m!skip`, `/m!stop`, `/m!loop` và log độ dài bài đang phát để dễ kiểm tra.

Sửa lỗi:

- Sửa lỗi `MalformedJsonException` khi yt-dlp in warning/log: tách riêng stdout/stderr và chỉ parse JSON từ stdout.
- Bổ sung parser lấy object JSON đầu tiên, chịu được warning nằm trước/sau JSON.
- Tự retry với bộ option tối giản nếu yt-dlp bản cũ không hỗ trợ `--no-input`, `--no-progress` hoặc `--dump-single-json`.

Lưu ý:

- `/m!stop` vẫn dừng ngay và xóa hàng đợi.
- `/m!skip` khi chỉ còn 1 bài và tắt loop sẽ dừng phát.
- `/m!loop` chỉ bật/tắt lặp, không tự restart bài đang phát.
- `/m!skip` và `/m!stop` không crossfade, nên có thể nghe cắt đột ngột.
- Chất lượng chuyển đổi YouTube -> NBS vẫn là bản giản hóa (melody/bass), không phải trích máy tính hoàn hảo.
