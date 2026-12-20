# mdevphuoc

Plugin nhạc cho **Paper 1.21.11 / Java 21**, phát trực tiếp trong game bằng Note Block qua **NoteBlockAPI** (`RadioSongPlayer`). Không cần mod, không cần resource pack, không cần trình duyệt. Người chơi mới join vào giữa bài cũng được thêm vào trình phát.

- Tác giả: **MYPHUOCvn**
- License: **GPL-3.0** (xem `LICENSE`)
- Lệnh: `/m!p`, `/m!skip`, `/m!stop`, `/m!loop`, `/m!dev`

## 1. Yêu cầu

1. Server **Paper 1.21.11** (hoặc bản Paper tương thích) chạy **Java 21**.
2. Plugin **NoteBlockAPI** đã cài và bật. Plugin này cần `NoteBlockAPI.jar` trong `plugins/`, vì `plugin.yml` khai báo `depend: [NoteBlockAPI]`. Build dùng API NoteBlockAPI từ JitPack, nhưng runtime phải có plugin NoteBlockAPI.
3. `yt-dlp.exe`;`ffmpeg.exe`và deno.exe cho tải/ chuyển audio từ YouTube/Spotify:
   - Mặc định đặt trong `plugins/mdevphuoc/bin/yt-dlp.exe` và `plugins/mdevphuoc/bin/ffmpeg.exe`.
   - Lưu Ý nếu Cách Bạn yaoj mà không có thư mục 'bin' cách bạn có thể tự tạo 1 cái rồi thêm `yt-dlp.exe`;`ffmpeg.exe`và deno.exe vào
   - Hoặc đặt đường dẫn tuyệt đối trong `config.yml` (`yt-dlp`, `ffmpeg`).
4. `ffmpeg` phải nằm trong `PATH` hoặc được chỉ dẫn đường dẫn; plugin gọi trực tiếp file, không phụ thuộc biến môi trường `PATH`.

> NoteBlockAPI là thư viện/plugin khá cũ. Nếu bản Paper 1.21.11 của bạn không chạy được NoteBlockAPI, cần dùng một build/fork NoteBlockAPI tương thích 1.21.11. Plugin này không tự patch được phần âm thanh của NoteBlockAPI.

## 2. Build trên Windows

Cài **JDK 21** và đặt `JAVA_HOME` trỏ tới JDK 21. Maven/Gradle bên ngoài không cần vì project có Gradle wrapper.

```bat
cd mdevphuoc
.\gradlew.bat shadowJar
```

Kết quả:

```text
mdevphuoc\build\libs\mdevphuoc-1.0.1.jar
```

Nếu `.\gradlew.bat` báo thiếu Java, kiểm tra:

```bat
java -version
echo %JAVA_HOME%
```

Có thể dùng trực tiếp Gradle nếu đã cài:

```bat
gradlew.bat shadowJar
```

Hoặc:

```bat
gradle shadowJar
```

Build cần Internet lần đầu để tải dependencies Paper API, NoteBlockAPI, PlaceholderAPI, Gson và Gradle wrapper distribution.

### Repositories trong `build.gradle.kts`

- PaperMC: `https://repo.papermc.io/repository/maven-public/`
- JitPack: `https://jitpack.io` (NoteBlockAPI và PlaceholderAPI)
- PlaceholderAPI: `https://repo.helpch.at/releases` (nếu cần; build hiện dùng artifact JitPack `com.github.placeholderapi:placeholderapi:2.11.6`)
- Maven Central cho Gson

`shadowJar` đóng gói Gson và class của plugin, nhưng **không** đóng gói NoteBlockAPI/PlaceholderAPI vì hai thư viện này chạy như plugin riêng trên server.

## 3. Cài đặt

1. Dừng server.
2. Copy `mdevphuoc-1.0.1.jar` vào `plugins/`.
3. Copy `NoteBlockAPI.jar` vào `plugins/` (nếu chưa có).
4. Copy `yt-dlp.exe` và `ffmpeg.exe` vào `plugins/mdevphuoc/bin/` (tự tạo khi bật plugin) hoặc cấu hình đường dẫn tuyệt đối.
5. Copy file `.nbs` vào `plugins/mdevphuoc/songs/` nếu muốn phát nhạc local.
6. Khởi động server. Console phải hiện banner mdevphuoc.
7. Nếu server có PlaceholderAPI và muốn `%mdevphuoc_song%`, `%mdevphuoc_author%`, để PluginAPI chạy trước/ cùng lúc; plugin tự đăng ký expansion nếu phát hiện PAPI.

Cấu trúc sau khi bật:

```text
plugins/
├── mdevphuoc/
│   ├── config.yml
│   ├── songs/
│   │   ├── cache/
│   │   └── ... .nbs đã convert
│   ├── temp/
│   └── bin/
│       ├── yt-dlp.exe
│       └── ffmpeg.exe
├── mdevphuoc-1.0.1.jar
└── NoteBlockAPI.jar
```

## 4. Cấu hình `config.yml`

```yaml
yt-dlp: "bin/yt-dlp.exe"
ffmpeg: "bin/ffmpeg.exe"
js-runtime: "bin/deno.exe"
songs-dir: "songs"
cache-dir: "songs/cache"
temp-dir: "temp"
timeout-seconds: 180
max-song-minutes: 10
volume: 100
title-stay-ticks: 100
open-dev-to-everyone: false
loop-playlist: false
```

- Đường dẫn bắt đầu bằng `plugins/` được tính từ thư mục server; đường dẫn khác được tính bên trong `plugins/mdevphuoc/`. Đường dẫn tuyệt đối dùng nguyên.
- `max-song-minutes` giới hạn độ dài chuyển đổi để tránh file NBS quá lớn.
- `open-dev-to-everyone: true` cho phép mọi người dùng `/m!dev` (vẫn giữ node permission `mdevphuoc.dev` cho LuckPerms khi cần).
- `loop-playlist` có thể bật sẵn lặp toàn bộ danh sách.

## 5. Lệnh và quyền

| Lệnh | Quyền | Mặc định | Tác dụng |
|---|---|---|---|
| `/m!p <url|tên file .nbs|từ khóa>` | `mdevphuoc.use` | `true` | Thêm vào hàng đợi; nếu đang trống thì phát ngay |
| `/m!skip` | `mdevphuoc.use` | `true` | Bỏ qua bài hiện tại; nếu bật loop thì đẩy bài vừa skip xuống cuối |
| `/m!stop` | `mdevphuoc.use` | `true` | Dừng ngay và xóa hàng đợi |
| `/m!loop` | `mdevphuoc.use` | `true` | Bật/tắt lặp toàn bộ danh sách |
| `/m!dev` | `mdevphuoc.dev` | `op` | Mở GUI quản lý |

Tất cả người chơi dùng được `/m!p`, `/m!skip`, `/m!stop`, `/m!loop` vì `mdevphuoc.use` mặc định `true`. `/m!dev` mặc định chỉ op; có thể mở bằng config hoặc LuckPerms:

```text
/lp permission set <người chơi> mdevphuoc.dev true
```

`/m!stop` dừng ngay và xóa toàn bộ hàng đợi. Sau `/m!stop`, `/m!skip` sẽ không có gì để phát và `/m!loop` cũng không tự bật nhạc; phải `/m!p` bài mới. `/m!loop` chỉ bật/tắt lặp, không tự restart bài đang phát. `/m!skip` khi chỉ còn 1 bài và tắt loop sẽ dừng phát vì hết bài. Skip/stop không crossfade nên có thể nghe như cắt đột ngột; đây là bình thường với Note Block.

Nếu muốn giới hạn sau này, cứ giữ node permission và dùng LuckPerms/constraint bình thường.

## 6. GUI `/m!dev`

GUI 54 slot:

- Slot 0: bài đang phát.
- Slot 1: bật/tắt loop.
- Slot 2: skip bài hiện tại.
- Slot 3: dừng phát và xóa hàng đợi.
- Slot 4: thêm nhạc (mở chế độ nhập chat tiếp theo).
- Slot 5: tải lại GUI.
- Slot 6/7: trang trước/sau khi hàng đợi > 45 bài.
- Slot 8: thông tin.
- Các slot còn lại: danh sách hàng đợi.
  - Click trái: phát ngay bài đó (thay bài đang phát).
  - Click phải: xóa bài khỏi hàng đợi.
  - Click nút “Thêm nhạc”: GUI đóng, nhắn tin yêu cầu nhập URL/tên file/từ khóa trong chat; tin nhắn tiếp theo được dùng để thêm.

## 7. Cách hoạt động

1. `/m!p` với file `.nbs` trong `songs/` sẽ đọc ngay bằng `NBSDecoder`.
2. `/m!p` với YouTube/YouTube Music/Spotify/từ khóa:
   - `yt-dlp` lấy metadata (tiêu đề, kênh/nghệ sĩ) và tải audio tốt nhất.
   - `ffmpeg` chuyển về mono 16-bit PCM 22050 Hz.
   - `AudioTranscriber` chia frame, dùng FFT và salience harmonic để trích melody và bass.
   - `NbsWriter` ghi file `.nbs` (NBS cũ, không custom instrument) vào `songs/cache/<sha256>.nbs` và một bản hiển thị trong `songs/`.
   - Khi xong, bài được thêm vào hàng đợi hoặc phát ngay nếu đang trống.
3. `RadioSongPlayer` phát qua Note Block, thêm người chơi mới trong `PlayerJoinEvent`.
4. `SongEndEvent` chuyển bài tiếp theo; hết danh sách và tắt loop thì dừng sạch.
5. Mỗi bài bắt đầu gửi title 100 tick (5 giây) cho toàn server: dòng trên tên bài, dòng dưới tác giả.

### Giới hạn kỹ thuật cần biết

- Đây là **transcriber đơn giản**, không phải engine nhạc MIDI hoàn hảo. Track nhiều nhạc cụ/dòng song sonor có thể mất note, sai tông, hoặc ra bản đơn giản hơn.
- Note Block chỉ có khoảng 2 octave cho mỗi instrument; transcriber chuyển octave để đưa key vào khoảng 33-87.
- Bản chất Note Block là âm ngắn/động tín hiệu, nên transcriber lặp note theo từng tick để duy trì âm; file có thể lớn hơn file nhạc gốc.
- Chất lượng phụ thuộc file audio, bitrate, và đoạn nhạc. Nên thử với track ngắn trước.
- Spotify không được phát trực tiếp bằng API không xác thực; plugin dùng oEmbed để lấy metadata rồi tìm audio trên YouTube bằng `yt-dlp`. Nếu Spotify/Chính sách nội dung không cho tìm, chuyển đổi có thể fail.
- YouTube/Spotify có thể thay đổi endpoint/cookie/age restriction; `yt-dlp` cần cập nhật định kỳ.

## 8. PlaceholderAPI

Nếu có PlaceholderAPI, plugin đăng ký expansion:

- `%mdevphuoc_song%`: tên bài đang phát.
- `%mdevphuoc_author%`: nghệ sĩ/nhạc sĩ đang phát.
- `%mdevphuoc_title%` và `%mdevphuoc_artist%` tương đương.

Không có PAPI thì plugin vẫn chạy, chỉ không có placeholder.

## 9. Lỗi thường gặp

- **Không thấy lệnh**: kiểm tra console khi load plugin, `plugins/mdevphuoc-1.0.1.jar` đúng, `NoteBlockAPI` đã cài, server không báo lỗi command `m!p`. Nếu server/bukkit chặn dấu `!` trong tên command, hãy báo log; hiện trạng thái là dùng đúng `plugin.yml`.
- **Không thấy âm thanh**: kiểm tra `volume`, âm lượng player/Note Block, player có đang online, và server có đủ permission gửi sound. Note Block phát ở vị trí player/ toàn server tùy cấu hình NoteBlockAPI.
- **yt-dlp không tải được / 403 / không có JavaScript runtime**: cài Deno, copy `deno.exe` vào `plugins/mdevphuoc/bin/` (hoặc đặt đường dẫn tuyệt đối vào `js-runtime` trong `config.yml`), rồi restart server. Plugin tự thêm `--js-runtimes deno:<path>` nếu file tồn tại. Cũng nên cập nhật `yt-dlp.exe` lên bản mới. Nếu vẫn 403, thử URL khác/kiểm tra age restriction/cookie.
- **ffmpeg lỗi**: kiểm tra `ffmpeg.exe` có đúng đường dẫn, không bị block antivirus, là build Windows 64-bit.
- **Chuyển đổi fail**: xem log console `Không xử lý được bài này...` và `plugins/mdevphuoc/temp/`.
- **Nhạc cắt giữa bài / chỉ chơi được một phần**: kiểm tra bài có dài hơn `max-song-minutes` không (mặc định mới là 10, file cũ có thể đang 5). Nếu đúng, tăng `max-song-minutes` trong `config.yml`, xóa nội dung `plugins/mdevphuoc/songs/cache` để chuyển lại, rồi `/m!p` lại bài đó. NBS đã cache có thể vẫn là bản cắt ngắn.
- **Nhạc cắt khi `/m!skip` hoặc `/m!stop`**: đây là hành vi cắt đột ngột, không crossfade. `/m!stop` còn xóa hàng đợi, nên sau đó `/m!skip` sẽ không phát gì.
- **Nghe loạng choạng/nhách lúc chuyển đổi**: transcriber là bản giản hóa, track nhiều nhạc cụ/tiết tấu có thể bị mất note hoặc nghịch đoạn. Thử file `.nbs` local hoặc track khác để phân biệt lỗi chuyển đổi/Note Block với lỗi chung.
- **File .nbs không đọc**: phải là `.nbs` hợp lệ, nằm trong `songs/` (hoặc đường dẫn tuyệt đối/đúng tên). NBS custom instrument có thể không hỗ trợ đầy đủ.
- **Plugin không load**: `NoteBlockAPI` có thể tên plugin khác; kiểm tra `plugins/NoteBlockAPI.jar` và log `depend`.

## 10. Git/tree project

```text
mdevphuoc/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── gradle/wrapper/gradle-wrapper.jar
├── gradle/wrapper/gradle-wrapper.properties
├── LICENSE
├── CHANGELOG.md
├── README.md
├── .gitignore
└── src/main/
    ├── resources/
    │   ├── plugin.yml
    │   └── config.yml
    └── java/vn/mydph/mdevphuoc/
        ├── MdevphuocPlugin.java
        ├── audio/
        │   ├── AudioConverter.java
        │   ├── AudioSources.java
        │   ├── AudioTranscriber.java
        │   ├── ConversionRequest.java
        │   ├── NbsWriter.java
        │   ├── ProcessUtil.java
        │   ├── Sanitizer.java
        │   ├── Track.java
        │   └── WavDecoder.java
        ├── banner/Banner.java
        ├── command/MainCommand.java
        ├── gui/DevGui.java
        ├── gui/GuiListener.java
        ├── management/MusicManager.java
        ├── listener/PlayerListener.java
        └── placeholder/PapiExpansion.java
```

## 11. License

Dự án phân phối theo **GPL-3.0**. Vui lòng đọc `LICENSE`. Nếu bạn phát hành/bán bản sửa đổi, tuân thủ GPL-3.0 và công bố mã nguồn kèm theo.
