# Phần 1 - Phân tích logic: Access Token bị lộ

## 1. Phân tích lỗ hổng HARDCODED_SECRET_KEY
Khóa bí mật (Secret Key) là yếu tố sống còn để thuật toán mã hóa (như HS256) ký và xác minh tính toàn vẹn của Token. Việc gán cứng (hardcode) chuỗi này trực tiếp vào mã nguồn là một lỗ hổng nghiêm trọng (CWE-798).
* **Hậu quả:** Khi mã nguồn bị lộ (qua kho lưu trữ Git, dịch ngược file thực thi, hoặc nội gián), kẻ tấn công sẽ sở hữu chìa khóa này.
* **Kịch bản khai thác:** Kẻ tấn công sử dụng Secret Key lấy được để tự sinh ra một JWT giả mạo, tự ý thay đổi payload (ví dụ: đổi `username` thành `admin`). Server khi nhận được token giả mạo này sẽ vẫn dùng khóa cứng đó để giải mã, thấy khớp chữ ký, và cấp toàn quyền quản trị cho hacker. Hệ thống sẽ sụp đổ hoàn toàn.

## 2. Phân tích lỗ hổng ACCESS_TOKEN_EXPIRATION_DAYS
Access Token là thông tin xác thực đính kèm trong mỗi yêu cầu gửi lên server. Việc thiết lập thời gian sống quá dài (Lên tới 30 ngày) vi phạm nguyên tắc cấp quyền tối thiểu.
* **Hậu quả:** Kéo dài "khung thời gian rủi ro".
* **Kịch bản khai thác:** Nếu Access Token của người dùng bị đánh cắp (thông qua tấn công XSS, nghe lén mạng Wi-Fi công cộng, hoặc thiết bị bị chiếm đoạt), kẻ tấn công có thể sử dụng token đó trong suốt 30 ngày để thực hiện các giao dịch chứng khoán trái phép. Do hệ thống JWT là phi trạng thái (Stateless), server khó có thể thu hồi token đơn lẻ này trước khi nó tự hết hạn.