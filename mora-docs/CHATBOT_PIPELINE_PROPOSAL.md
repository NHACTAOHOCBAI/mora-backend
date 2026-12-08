# Đề xuất pipeline chatbot Mora

## Mục tiêu

Giảm các nhánh điều phối chồng chéo, thống nhất kiểm tra câu trả lời và hạn chế truyền toàn bộ nội dung tài liệu ở mỗi lượt hỏi. Giữ trải nghiệm hỏi theo tài liệu, hỏi chung và trích dẫn nguồn. Đây là thiết kế đề xuất, chưa mô tả hành vi đã triển khai.

## Luồng đề xuất

```mermaid
flowchart TD
    U["Câu hỏi, lịch sử, requestId<br/>và tài liệu được chọn"] --> A{"Spring kiểm tra quyền<br/>và quyền sử dụng AI"}
    A -->|Không hợp lệ| X["Trả lỗi xử lý hoặc truy cập"]
    A -->|Hợp lệ| B["Xác định tài liệu READY trong phạm vi<br/>Gửi metadata và phạm vi được phép cho Python"]
    B --> Q["Chuẩn hóa câu hỏi theo ngữ cảnh hội thoại<br/>Giữ câu hỏi gốc"]
    Q --> P{"Router lập kế hoạch từ câu hỏi đã chuẩn hóa,<br/>lịch sử, tóm tắt và danh mục tài liệu"}

    P -->|GENERAL| G["Tạo câu trả lời bằng kiến thức chung"]
    P -->|CLARIFY| C["Yêu cầu chọn tài liệu hoặc làm rõ phạm vi"]
    P -->|TARGETED| H["Tìm hybrid bằng câu hỏi đã chuẩn hóa<br/>Hợp nhất và xếp hạng kết quả"]
    H -->|Có kết quả| S["Tổng hợp câu trả lời và trích dẫn<br/>từ câu hỏi gốc và context"]
    H -->|Tìm thành công nhưng không có kết quả| N["Thông báo chưa tìm thấy căn cứ"]
    H -->|Tìm kiếm lỗi hoặc không khả dụng| X

    P -->|OVERVIEW| O["Chọn tài liệu và đọc theo thứ tự trang"]
    P -->|PAGE_RANGE| R["Chọn tài liệu và khoảng trang yêu cầu"]
    O --> D["Lấy toàn bộ nội dung các trang theo nhu cầu"]
    R --> D
    D -->|Có nội dung| S
    D -->|Không có nội dung| N
    D -->|Lỗi lấy trang| X
    S -->|Thiếu dữ kiện| N
    S -->|Đủ dữ kiện| V{"Kiểm định citation và độ bám nguồn<br/>theo chính sách của chế độ"}
    V -->|Đạt| K["Trả câu trả lời kèm trích dẫn"]
    V -->|Không đạt| L{"Còn lượt tạo lại?"}
    L -->|Có, tối đa một lần| Y["Tạo lại với cùng context<br/>và lý do kiểm định thất bại"]
    Y --> S
    L -->|Không| N

    G --> J["Trả kết quả AI cho Spring"]
    C --> J
    N --> J
    K --> J
    J --> Z["Spring lưu tin nhắn và phát WebSocket sau commit<br/>Trả kết quả HTTP cho người hỏi"]
    P -.->|Lỗi lập kế hoạch, truy xuất,<br/>tạo hoặc kiểm định| X
```

Tiến độ là luồng phụ: Spring phát trạng thái bắt đầu, Python báo các bước thực sự chạy qua callback nội bộ, và Spring chuyển tiếp đến giao diện. Sơ đồ mô tả thiết kế đề xuất, không phải hành vi đã triển khai.

1. **Xác thực phạm vi:** Spring kiểm tra quyền trong Space và xác định các tài liệu READY được phép sử dụng. Nếu người dùng chọn tài liệu, chỉ các tài liệu hợp lệ đã chọn nằm trong phạm vi.
2. **Chuẩn hóa và lập kế hoạch:** Python dùng lịch sử và bản tóm tắt để làm rõ câu hỏi trước Router, đồng thời giữ câu hỏi gốc. Nếu chuẩn hóa lỗi hoặc timeout, dùng câu hỏi gốc. Router phân tích câu hỏi đã chuẩn hóa cùng lịch sử, bản tóm tắt và metadata tài liệu; kết quả là `GENERAL`, `TARGETED`, `OVERVIEW`, `PAGE_RANGE` hoặc `CLARIFY`, cùng tài liệu và khoảng trang liên quan nếu xác định được. Câu hỏi học thuật hoặc chưa rõ ý định tiếp tục mặc định dùng tài liệu.
3. **Lấy context:** `TARGETED` tìm hybrid bằng câu hỏi đã chuẩn hóa. Nếu tìm kiếm thành công nhưng rỗng, ghi `NO_RETRIEVAL_RESULT`, trả `answerFound=false` và citations rỗng, không gọi tổng hợp hay kiểm định. Thông báo rằng chưa tìm thấy căn cứ, không khẳng định tài liệu không chứa câu trả lời. Nếu tìm kiếm lỗi hoặc không khả dụng, trả lỗi xử lý. `OVERVIEW` đọc theo thứ tự trang; `PAGE_RANGE` lấy các trang được yêu cầu. Hai chế độ đưa toàn bộ nội dung các trang đã chọn vào context, kèm thông tin nguồn. Nếu không có nội dung thì báo thiếu căn cứ; nếu lấy trang lỗi thì trả lỗi xử lý.
4. **Tạo và kiểm định:** Bước tổng hợp dùng câu hỏi gốc và context. Bước kiểm định chung xác thực trích dẫn theo chính sách của chế độ và đánh giá độ bám nguồn. Nếu không đạt, tạo lại tối đa một lần với lý do thất bại; nếu vẫn không đạt thì báo thiếu căn cứ. Lỗi dịch vụ vẫn là lỗi xử lý, không giả thành thiếu căn cứ.
5. **Lưu và phát:** Spring lưu tin nhắn và phát sau khi commit; giữ các mốc tiến độ và cơ chế HTTP/WebSocket hiện tại.

## Trước và sau

| Hiện tại | Đề xuất |
| --- | --- |
| Router quyết định nhiều thông tin, sau đó logic rẽ nhánh nằm trong hàm điều phối | Một kế hoạch có kiểu rõ ràng được truyền qua các bước |
| Chỉ viết lại truy vấn nối tiếp trong targeted | Chuẩn hóa câu hỏi trước Router để các bước sau cùng sử dụng |
| Targeted không có kết quả tìm kiếm thì dùng nội dung trang | Tìm kiếm thành công nhưng rỗng thì báo thiếu căn cứ ngay |
| Nội dung dài được chọn thành trích đoạn đối chiếu nguồn | Dùng toàn bộ nội dung các trang đã chọn |
| Spring gửi toàn bộ trang tài liệu cho mọi lượt | Spring gửi metadata và phạm vi được phép; nội dung trang được lấy theo nhu cầu |
| Kiểm tra citation khác nhau giữa targeted và overview/page | Một bước kiểm định chung áp dụng quy tắc phù hợp từng chế độ |
| Thử lại với cùng context, không có lý do cụ thể trong prompt | Thử lại tối đa một lần, kèm lý do kiểm định thất bại |
| Nhiều cờ trạng thái được cập nhật xuyên suốt hàm | Mỗi bước trả kết quả có trạng thái và lý do rõ ràng |

## Ví dụ

- “Deadlock có những điều kiện nào?” → `TARGETED`: tìm các đoạn liên quan và trả lời kèm nguồn.
- “Tóm tắt slide này” → `OVERVIEW` nếu xác định được một tệp; nếu có nhiều ứng viên thì `CLARIFY` để hỏi lại.
- “Giải thích trang 5” → `PAGE_RANGE`: lấy trang 5 trong tài liệu đã xác định.
- “Giải thích bằng kiến thức chung” → `GENERAL` nếu không đồng thời yêu cầu đối chiếu tài liệu.
- “Điều kiện thứ ba nghĩa là gì?” → chuẩn hóa theo lịch sử trước Router; `TARGETED` tìm bằng câu đã chuẩn hóa, còn bước tổng hợp giữ câu hỏi gốc.

## Hướng triển khai và kiểm chứng

### Các quyết định thiết kế cần áp dụng

- **Giả định context:** Nội dung của `OVERVIEW` và `PAGE_RANGE`, cùng các đầu vào cần thiết khác và đầu ra, luôn vừa ngân sách của model. Đưa toàn bộ nội dung các trang đã chọn vào bước tổng hợp, giữ document ID và số trang để kiểm định trích dẫn.
- **Plan và chuẩn hóa:** Lưu câu hỏi gốc, câu đã chuẩn hóa và trạng thái/lý do chuẩn hóa trong trace, theo chính sách bảo vệ dữ liệu. Không tự đoán khi tham chiếu mơ hồ: trả `CLARIFY`. `Plan` gồm `mode`, `documentIds`, `pageRange` khi cần và lý do hoặc nội dung cần làm rõ. Validate kiểu, phạm vi document, số trang dương và thứ tự khoảng trang trước khi truy xuất; plan không hợp lệ được hỏi lại hoặc báo lỗi tùy nguyên nhân. Điểm tin cậy của model nếu có chỉ là tín hiệu, không thay thế validation.
- **Phân quyền lấy trang:** Spring xác thực lời gọi giữa dịch vụ và cấp quyền theo từng request, bằng token ngắn hạn có ký hoặc định danh request để tra phạm vi server-side. Ràng buộc Space, document IDs, thời hạn và mục đích; kiểm tra lại quyền và trạng thái tài liệu khi lấy trang. Không tin ID do model hoặc Python tự đề xuất. Thiết kế và kiểm thử việc hết hạn, thu hồi quyền và truy cập chéo Space.
- **Kiểm định và thử lại:** Kiểm tra bằng quy tắc rằng document và trang thuộc context được phép, quote khớp nội dung nguồn sau chuẩn hóa khoảng trắng; sau đó evaluator đánh giá các phát biểu có căn cứ. Tổng quan hoặc so sánh phải có nguồn cho các tài liệu được sử dụng, đồng thời không suy ra độ bao phủ toàn bộ từ một citation. `ValidationResult` ghi trạng thái và lý do. Lỗi citation, lỗi định dạng hoặc evaluator từ chối dùng chung tối đa một lượt tạo lại với cùng context và lý do thất bại. Nếu context rỗng, bước tổng hợp báo thiếu dữ kiện hoặc lần tạo lại vẫn trượt, trả thông báo chưa đủ căn cứ. Lỗi evaluator là lỗi xử lý. Đánh giá tự động không bảo đảm tính chính xác tuyệt đối.
- **Lượt trùng và triển khai:** Quy định `requestId` duy nhất theo người dùng và Space: cùng ID và cùng nội dung trả trạng thái/kết quả đã có, cùng ID khác nội dung trả lỗi xung đột. Cần ràng buộc lưu trữ để xử lý đồng thời; xác định trạng thái thất bại và chính sách thử lại trước khi áp dụng. Triển khai hợp đồng nội bộ mới bằng feature flag hoặc phiên bản API tương thích, đo trước/sau và giữ đường rollback trong giai đoạn chuyển đổi.

- Tổ chức pipeline Python thành các bước chuẩn hóa câu hỏi, lập kế hoạch, lấy context, tạo câu trả lời và kiểm định, với kết quả có kiểu rõ ràng. Giữ hợp đồng API công khai hiện tại.
- Thiết kế API nội bộ lấy trang theo tài liệu và khoảng trang, kiểm tra phạm vi đã được Spring xác thực. Hybrid search tiếp tục giới hạn theo Space và document IDs.
- Giữ chính sách trả lời dựa trên tài liệu và tối đa hai lượt tổng hợp. Chuyển sang AI job là thay đổi riêng, không nằm trong đề xuất này.
- Kiểm thử các ví dụ trên, chuẩn hóa lỗi hoặc timeout, targeted tìm kiếm rỗng và tìm kiếm không khả dụng, nội dung trang dài, so sánh nhiều tài liệu, citation không hợp lệ, evaluator từ chối, thử lại thất bại và lỗi dịch vụ. Xác nhận tìm kiếm rỗng không gọi tổng hợp hoặc kiểm định và lỗi dịch vụ không bị coi là thiếu căn cứ.
- Đo payload, thời gian xử lý và chất lượng trả lời trên bộ benchmark hiện có trước và sau thay đổi.
- Bổ sung kiểm thử nội dung đầy đủ của các trang đã chọn, index chưa đồng bộ, rewrite sai, plan ngoài phạm vi, token hết hạn, truy cập chéo Space và request trùng đồng thời. Đo retrieval recall, tỷ lệ thiếu căn cứ sai, độ đúng và bao phủ citation, latency và chi phí; chốt ngưỡng chấp nhận trước rollout.
