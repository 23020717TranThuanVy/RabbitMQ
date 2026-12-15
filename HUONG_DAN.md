# Bài tập: thông báo đăng ký môn (Java + RabbitMQ)

Dự án mô phỏng Publisher–Subscriber bằng bốn chương trình Java chạy riêng: Đăng ký, Email, Học phí và Thời khóa biểu.

## Bước 1 — Chạy RabbitMQ

Cài Docker Desktop, mở PowerShell tại thư mục dự án rồi chạy:

```powershell
docker compose up -d
```

RabbitMQ lắng nghe ở `localhost:5672`; trang quản trị là <http://localhost:15672> (tài khoản `guest`, mật khẩu `guest`). Dữ liệu broker được giữ trong volume Docker.

## Bước 2 — Biên dịch

Cần JDK 17 trở lên và Maven:

```powershell
mvn compile
```

## Bước 3 — Mở bốn cửa sổ PowerShell

Trong mỗi cửa sổ, chạy một chương trình từ thư mục dự án:

Script `scripts/run.ps1` tự đặt terminal về UTF-8 để hiển thị tiếng Việt đúng. Chạy mỗi lệnh trong một cửa sổ riêng:

```powershell
.\scripts\run.ps1 EmailProgram
.\scripts\run.ps1 FeeProgram
.\scripts\run.ps1 TimetableProgram
.\scripts\run.ps1 RegistrationProgram
```

Nhập môn ở chương trình Đăng ký; ba chương trình còn lại sẽ in thông báo của mình. Chọn `2` trong chương trình Đăng ký để phát lại thông báo cũ. Mã thông báo gốc được giữ trong `data/notifications.jsonl`, nên có thể phát lại sau khi khởi động lại chương trình. Mức học phí mặc định là 500.000 đồng/tín chỉ; có thể đặt biến môi trường `PRICE_PER_CREDIT` trước khi chạy Học phí.

## Bước 4 — Thử tình huống consumer tắt

Để kiểm tra câu 3, khởi động các chương trình ít nhất một lần để topology (exchange và các queue) được tạo, sau đó dừng Học phí bằng Ctrl+C. Đăng ký năm môn rồi khởi động lại Học phí. Queue bền vững giữ các thông báo trong lúc consumer tắt. Mỗi thông báo có ID riêng; chương trình Học phí lưu các ID đã tính vào `data/processed-notifications.txt` để bỏ qua khi cùng một thông báo được gửi lại.

## Minh họa câu 2 — ba consumer dùng chung một queue

Dừng các consumer đang chạy. Mở ba cửa sổ PowerShell riêng; trong mỗi cửa sổ đặt cùng `QUEUE_NAME` rồi chạy một chương trình:

```powershell
$env:QUEUE_NAME = "course.registration.shared-demo"
.\scripts\run.ps1 EmailProgram
```

```powershell
$env:QUEUE_NAME = "course.registration.shared-demo"
.\scripts\run.ps1 FeeProgram
```

```powershell
$env:QUEUE_NAME = "course.registration.shared-demo"
.\scripts\run.ps1 TimetableProgram
```

Trong cửa sổ thứ tư, chạy Đăng ký **không đặt `QUEUE_NAME`** rồi đăng ký một môn. Cả ba consumer đang cạnh tranh trên queue `course.registration.shared-demo`; một thông báo chỉ được giao cho một consumer. Chụp cả ba cửa sổ: một cửa sổ hiện thông báo, hai cửa sổ còn lại vẫn chờ. Biến `QUEUE_NAME` chỉ áp dụng trong từng cửa sổ PowerShell; mở cửa sổ mới để quay lại cấu hình queue riêng mặc định.

## Minh họa câu 4 — thêm chương trình Thống kê

Mở một cửa sổ PowerShell mới và chạy consumer Thống kê:

```powershell
.\scripts\run.ps1 StatisticsProgram
```

Consumer này tự khai báo queue `course.registration.statistics` và bind queue vào exchange `course.registration`. Không cần sửa chương trình Đăng ký. Trong một cửa sổ khác, chạy Đăng ký và đăng ký vài sinh viên vào cùng một mã môn; chương trình Thống kê sẽ in sĩ số tăng dần. Chụp cửa sổ Thống kê có số sĩ số để làm minh chứng câu 4.

## Minh họa câu 5 — gửi lại cùng một thông báo

Mở Học phí trong một PowerShell mới, không đặt `QUEUE_NAME`:

```powershell
.\scripts\run.ps1 FeeProgram
```

Trong một cửa sổ khác, chạy Đăng ký, chọn `1` và đăng ký một môn. Chờ Học phí in tổng tiền cùng mã thông báo. Trong Đăng ký, chọn `2`, tìm thông báo vừa tạo ở cuối danh sách và chọn số thứ tự của nó. Lần gửi lại giữ nguyên `notificationId`; Học phí sẽ in thông báo bỏ qua ID trùng, không tính tổng tiền lần hai. Chụp hai cửa sổ cạnh nhau sao mã thông báo giống nhau và lần gửi lại bị bỏ qua.

## Giải thích thiết kế

- `course.registration` là **fanout exchange**: một lần publish được nhân đến mọi queue đã bind.
- Email, Học phí và Thời khóa biểu có **ba queue bền vững riêng**. Nếu dùng chung một queue, các consumer sẽ chia nhau thông báo theo kiểu competing consumers; mỗi thông báo chỉ tới một consumer.
- Queue được khai báo bởi chương trình Đăng ký trước khi publish, nên chúng vẫn nhận thông báo trong khi consumer đang tắt. Nếu broker còn mới, chạy Đăng ký để tạo topology trước khi gửi.
- Thông báo được đánh dấu persistent, publisher chờ publisher confirm, consumer dùng manual ack sau khi xử lý. Nếu consumer dừng trước ack, RabbitMQ có thể giao lại thông báo.
- Học phí chống cộng trùng bằng `notificationId`. Bản demo ghi ID vào file cục bộ trước khi ack. Với hệ thống thực tế, lưu ID và cập nhật học phí trong cùng transaction của cơ sở dữ liệu để tránh lỗi đúng lúc tiến trình dừng giữa hai thao tác.
- Lịch sử gửi lại nằm trong `data/notifications.jsonl`; gửi lại giữ nguyên ID để consumer nhận diện đó là cùng một thông báo. Học phí mặc định chỉ tính một lần cho mỗi ID.

## Trả lời 5 câu hỏi trong slide

1. **Đăng ký một môn thì cả Email, Học phí, Thời khóa biểu có nhận không?** Có, nếu cả ba queue đã được tạo và bind vào fanout exchange. Chương trình Đăng ký khai báo sẵn cả ba queue trước khi gửi.
2. **Nếu ba chương trình cùng đọc một queue thì sao?** RabbitMQ phân phối mỗi message cho một consumer trong nhóm; chúng cạnh tranh nhau và không phải cả ba đều nhận. Dùng một queue riêng cho từng chương trình và bind cả ba queue vào fanout exchange.
3. **Tắt Học phí, đăng ký năm môn rồi bật lại có nhận đủ không?** Có trong cấu hình này nếu queue đã tồn tại và broker còn giữ dữ liệu: queue durable và message persistent. Consumer nhận lại message đang chờ sau khi bật. Nếu queue chưa được tạo hoặc broker bị mất dữ liệu, có thể mất; cần khai báo queue trước, bật persistence cho message, và dùng publisher confirms để chương trình gửi biết broker đã nhận.
4. **Thêm chương trình Thống kê sĩ số có cần sửa Đăng ký không?** Không. Thêm một queue mới bind vào cùng exchange và một consumer mới đọc queue đó.
5. **Một thông báo gửi hai lần thì học phí có cộng hai lần không?** Không trong demo: lần gửi lại giữ nguyên `notificationId`, Học phí lưu ID đã tính và bỏ qua ID trùng. Trong ứng dụng thực tế nên lưu ID và nghiệp vụ tính phí nguyên tử trong cơ sở dữ liệu.

## Ảnh minh chứng cần chụp

Chụp terminal của ba consumer sau khi đăng ký một môn để thể hiện cùng ID xuất hiện ở cả ba. Chụp thêm lần thử dừng Học phí, phát năm môn, bật lại và lần phát lại ID cũ cho thấy thông báo trùng được bỏ qua.
