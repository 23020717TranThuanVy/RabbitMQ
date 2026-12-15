# Bài tập: Thông báo đăng ký môn

**Họ và tên:** Trần Thuận Vy
**MSSV:** 23020717

> Lưu ảnh chụp vào thư mục `evidence` cạnh file này, dùng đúng tên ảnh trong từng mục. Markdown sẽ hiển thị ảnh ngay bên dưới câu trả lời.

## Câu 1. Đăng ký một môn thì Email, Học phí và Thời khóa biểu có đều nhận được thông báo không?

Có. Chương trình Đăng ký gửi thông báo đến fanout exchange. Exchange chuyển một bản đến từng queue đã bind: Email, Học phí và Thời khóa biểu. Vì vậy, cả ba chương trình đều nhận cùng một thông báo nếu các queue đã được tạo và bind trước khi gửi.

**Minh chứng:** Chụp ba cửa sổ consumer cùng hiện một mã thông báo sau khi đăng ký một môn.

![Minh chứng câu 1](evidence/cau-1.png)

## Câu 2. Nếu cả ba chương trình cùng đọc một hàng đợi thì chuyện gì xảy ra? Vì sao?

RabbitMQ xem các consumer trên cùng một queue là nhóm cạnh tranh. Mỗi thông báo được giao cho một consumer trong nhóm, nên không đảm bảo cả ba chương trình cùng nhận. Muốn mọi chương trình nhận thông báo, cần tạo một queue riêng cho mỗi chương trình và bind cả ba queue vào fanout exchange.

**Minh chứng:** Chụp thử nghiệm nhiều consumer cùng đọc một queue, hoặc trang RabbitMQ cho thấy các queue riêng được bind vào exchange.

![Minh chứng câu 2](evidence/cau-2.png)

Chỉ một cửa sổ sẽ in thông báo vừa gửi; hai cửa sổ còn lại vẫn chờ. Đây là vì RabbitMQ giao mỗi message cho một consumer trong nhóm cùng đọc một queue, thay vì gửi một bản đến từng chương trình.

## Câu 3. Tắt Học phí, đăng ký 5 môn rồi bật lại: Học phí có nhận đủ 5 không? Nếu mất thì sửa thế nào?

Có, nếu queue Học phí đã được tạo trước khi tắt chương trình và RabbitMQ vẫn giữ dữ liệu. Queue cần durable, thông báo cần persistent và chương trình gửi nên dùng publisher confirms. Khi Học phí bật lại, RabbitMQ giao các thông báo đang chờ cho consumer. Nếu queue chưa tồn tại lúc gửi hoặc broker mất dữ liệu thì thông báo có thể mất.

**Minh chứng:** Chụp lúc Học phí đã tắt và đăng ký đủ 5 môn, sau đó chụp cửa sổ Học phí khi bật lại và nhận đủ 5 thông báo.

![Minh chứng câu 3](evidence/cau-3.png)

## Câu 4. Muốn thêm chương trình Thống kê sĩ số từng môn, có phải sửa chương trình Đăng ký không?

Không. Tạo một queue mới cho chương trình Thống kê sĩ số, bind queue đó vào cùng fanout exchange và chạy consumer mới. Chương trình Đăng ký tiếp tục gửi thông báo như cũ; exchange sẽ chuyển bản tin đến queue mới.

**Minh chứng:** Chụp queue Thống kê đã bind vào exchange và nhận được thông báo sau khi đăng ký môn.

![Minh chứng câu 4](evidence/cau-4.png)

## Câu 5. Một thông báo bị gửi 2 lần: học phí có bị cộng 2 lần không? Sửa thế nào?

Trong chương trình này, không. Khi phát lại, thông báo giữ nguyên `notificationId`. Học phí lưu các ID đã xử lý và bỏ qua ID trùng. Trong ứng dụng thực tế, nên lưu ID thông báo và cập nhật học phí trong cùng một transaction của cơ sở dữ liệu để tránh tính trùng nếu chương trình dừng giữa chừng.

**Minh chứng:** Chụp lần phát lại cùng `notificationId` và cửa sổ Học phí hiện thông báo trùng được bỏ qua, không tính tiền lần nữa.

![Minh chứng câu 5](evidence/cau-5.png)
