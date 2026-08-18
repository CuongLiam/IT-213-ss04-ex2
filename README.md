# Báo Cáo Phân Tích: Thiết Kế Lớp Cấu Trúc Dữ Liệu Bóc Tách Phòng Thủ

## Bối Cảnh
Hệ thống CRM cần bóc tách các tin nhắn thô gửi về từ tài xế thành thông tin có cấu trúc. Đội ngũ phát triển đang phân vân giữa hai giải pháp thiết kế lớp dữ liệu để lưu trữ thông tin bóc tách từ LLM (thông qua `BeanOutputConverter`).

---

## 1. Phân Tích Ưu/Nhược Điểm Của 2 Phương Án

### Phương án 1: Dùng trực tiếp JPA Entity (`IncidentReport`)
Dùng thực thể JPA làm đối tượng đích cho `BeanOutputConverter` bóc tách từ LLM rồi lưu trực tiếp xuống Database.

**Nhược điểm (Dưới góc nhìn Lập trình phòng thủ & Ràng buộc Hibernate):**
*   **Phá vỡ tính đóng gói (Encapsulation):** Hibernate/JPA bắt buộc phải có `Default Constructor` (constructor không tham số) và thường các thư viện parse JSON từ AI cũng cần các `Setter` public để gán giá trị. Việc mở toang các setter khiến Entity mất đi tính bất biến, dễ bị can thiệp và thay đổi trạng thái không kiểm soát.
*   **Lỗ hổng Mass Assignment:** JPA Entity thường chứa các trường nhạy cảm hoặc do hệ thống quản lý (như `id` tự tăng, `createdAt`, trạng thái duyệt). Nếu dùng trực tiếp, AI có thể "ảo giác" (hallucinate) sinh ra JSON chứa các trường này và đè lên dữ liệu quan trọng của hệ thống (ví dụ: tự ý gán `id = 999` hoặc vượt quyền).
*   **Không xử lý an toàn dữ liệu rác:** Dữ liệu từ AI sinh ra là không đáng tin cậy. Nếu map thẳng vào Entity, những dữ liệu sai lệch (như thiếu trường `non-nullable`, sai định dạng ngày tháng) có thể lọt thẳng xuống tầng Data Access, gây ra ngoại lệ hệ thống (`DataIntegrityViolationException`) thay vì được chặn sớm bằng logic nghiệp vụ.
*   **Ràng buộc kiểu dữ liệu cứng nhắc:** AI thường trả về ngày giờ dạng `String`. Nếu Entity dùng kiểu `LocalDateTime` nghiêm ngặt, việc convert trực tiếp có thể gây lỗi runtime ngay lập tức nếu AI định dạng chuỗi ngày tháng bị sai một vài ký tự.

### Phương án 2: Dùng Java Record DTO (`IncidentExtraction`) làm trung gian (Tối Ưu Nhất)
Dùng Java Record để đại diện cho dữ liệu thô bóc tách từ AI, sau đó viết logic chuyển đổi (mapping) và kiểm tra nghiệp vụ trước khi gán vào JPA Entity `IncidentReport`.

**Ưu điểm (Dưới góc nhìn Lập trình phòng thủ & Ràng buộc Hibernate):**
*   **Tính bất biến (Immutability):** Java Record là `immutable`. Dữ liệu sau khi bóc tách từ AI sẽ được đóng băng, không thể bị thay đổi vô tình, mang lại sự an toàn tuyệt đối cho DTO.
*   **Tách biệt mối quan tâm (Separation of Concerns):** DTO tách biệt hoàn toàn thế giới bên ngoài (dữ liệu thô, không đáng tin cậy từ LLM) và thế giới bên trong Core Domain (JPA Entity). Ở bước mapping từ DTO sang Entity, ta có thể tạo ra một "chốt chặn" kiểm tra dữ liệu, làm sạch (sanitize) và cung cấp giá trị mặc định nếu cần.
*   **Tuân thủ chặt chẽ ràng buộc JPA:** Entity `IncidentReport` có thể khai báo `Default Constructor` với access modifier là `protected` (đủ để Hibernate khởi tạo) mà không bị lộ ra ngoài. Đối với code nghiệp vụ, Entity chỉ có thể được tạo thông qua một Constructor đầy đủ tham số có kèm logic *validation* nội bộ, đảm bảo không một Entity lỗi nào được khởi tạo trong bộ nhớ. ID (`@GeneratedValue`) hoàn toàn được bảo vệ không có setter.
*   **Linh hoạt xử lý kiểu dữ liệu (Graceful Degradation):** DTO có thể nhận ngày tháng dưới dạng `String` (ví dụ: `String rawDate`). Sau đó, ở bước chuyển đổi, ta có thể dùng `try-catch` để parse chuỗi thành `LocalDateTime` an toàn cho Entity. Nếu AI trả về sai format, ta có thể xử lý dự phòng (fallback) hoặc báo lỗi thân thiện thay vì để hệ thống crash.

**=> Kết luận:** **Phương án 2** là giải pháp tối ưu và bắt buộc phải dùng trong các hệ thống doanh nghiệp (CRM) để đáp ứng tiêu chuẩn Lập trình phòng thủ (Defensive Programming).

---

## 2. Mã Nguồn Cài Đặt (Xem trong thư mục dự án)
Tôi đã tạo mã nguồn Java hoàn chỉnh áp dụng Phương án 2. Cấu trúc gồm:
*   `IncidentExtraction.java` (Record DTO): Hứng dữ liệu bóc tách từ AI.
*   `IncidentReport.java` (JPA Entity): Đối tượng Database bảo mật, kiểm soát chặt chẽ thông qua constructor và đóng gói setter.
