# Employee Management System - Auth Module

Module này dùng JWT theo mô hình stateless cho API nghiệp vụ.

Access Token có thời gian sống ngắn và được dùng để truy cập API. Refresh Token có thời gian sống dài hơn và chỉ dùng để cấp lại Access Token mới. Ở phía client, Access Token nên được gửi qua `Authorization: Bearer ...`, còn Refresh Token cần được lưu an toàn hơn, ưu tiên `HttpOnly Cookie` hoặc nơi lưu trữ hạn chế rủi ro XSS.

Nếu Access Token bị lộ, kẻ tấn công chỉ dùng được trong thời gian ngắn và hệ thống vẫn kiểm tra thêm bảng `tokens` với cờ `revoked`/`expired` nên có thể vô hiệu hóa sớm. Nếu Refresh Token bị lộ, nguy cơ cao hơn vì nó có thể xin token mới; do đó khi logout hoặc khi cần thu hồi, hệ thống đánh dấu toàn bộ token của nhân viên thành `revoked = true` và `expired = true` để chặn tái sử dụng.
