# Giải thích các module trong pipeline chatbot đề xuất

Tài liệu này diễn giải [luồng đề xuất](CHATBOT_PIPELINE_PROPOSAL.md). Tên module và cấu trúc dữ liệu bên dưới là thiết kế để thảo luận, chưa khẳng định đã tồn tại trong mã nguồn. Một module là một nhóm trách nhiệm; không nhất thiết phải là một service hoặc một lần gọi model riêng.

## Tổng quan

```mermaid
flowchart LR
    UI["Giao diện"] --> API["Tiếp nhận và xác thực<br/>Spring"]
    API --> PIPE["Điều phối lượt chat<br/>Python"]
    PIPE --> PLAN["Lập kế hoạch"]
    PLAN --> CTX["Lấy context"]
    CTX --> GEN["Tạo câu trả lời"]
    GEN --> CHECK["Kiểm định"]
    CHECK --> PIPE
    PIPE --> SAVE["Lưu và phát kết quả<br/>Spring"]
    SAVE --> UI
```

Sơ đồ thể hiện nhánh tài liệu chính. Hỏi chung đi từ lập kế hoạch đến tạo câu trả lời chung; nếu phạm vi chưa rõ, hệ thống hỏi lại mà không tìm kiếm hay tổng hợp tài liệu. Các module tiến độ và bộ nhớ hội thoại hỗ trợ luồng, được giải thích ở cuối tài liệu.

## 1. Tiếp nhận và xác thực phạm vi

**Nơi phụ trách:** Spring, tại điểm nhận yêu cầu chat trong Space.

**Đầu vào:** người dùng hiện tại, Space, câu hỏi, lịch sử, `requestId` và danh sách tài liệu người dùng chọn nếu có.

**Việc thực hiện:** kiểm tra người dùng có quyền trong Space và được sử dụng AI; xác định tài liệu thuộc Space và có trạng thái READY. Nếu người dùng không chọn tài liệu, phạm vi gồm tài liệu READY trong Space. Spring chuyển ID, tên và thông tin phạm vi đã chọn sang Python.

**Đầu ra:** yêu cầu đã được xác thực, kèm danh mục tài liệu được phép. Danh mục này là giới hạn cứng cho mọi thao tác lấy dữ liệu sau đó; kết quả model không thể mở rộng quyền truy cập.

**Trường hợp đặc biệt:** tài liệu chọn không thuộc Space hoặc người dùng không có quyền thì trả lỗi truy cập. Tài liệu chưa READY không được dùng làm căn cứ. Việc không có tài liệu không tự động biến câu hỏi học thuật thành hỏi chung.

## 2. Điều phối lượt chat

**Nơi phụ trách:** Python, một pipeline điều khiển các module bên dưới.

**Đầu vào:** yêu cầu đã xác thực từ Spring.

**Việc thực hiện:** gọi module lập kế hoạch, chuyển đến nhánh phù hợp, theo dõi trạng thái và tập hợp kết quả cuối. Với nhánh tài liệu, module này điều phối tối đa hai lượt tạo câu trả lời và kiểm định. Nó không tự thực hiện tìm kiếm, viết câu trả lời hay đánh giá chất lượng.

**Đầu ra:** câu trả lời, `answerFound`, trích dẫn và thông tin sử dụng AI theo hợp đồng hiện tại. Nội bộ nên có trạng thái rõ ràng như trả lời được, cần làm rõ, thiếu căn cứ hoặc lỗi xử lý để tránh suy luận trạng thái từ nhiều cờ độc lập.

## 3. Lập kế hoạch trả lời

**Đầu vào:** câu hỏi gốc, lịch sử gần đây, tóm tắt hội thoại và danh mục tài liệu được phép, bao gồm việc người dùng có chọn tài liệu hay không.

**Việc thực hiện:** xác định người dùng cần kiến thức chung hay căn cứ tài liệu; với tài liệu, xác định cách đọc và phạm vi. Lịch sử giúp hiểu câu nối tiếp, nhưng yêu cầu rõ ràng ở lượt mới quyết định hành động hiện tại. Module không đọc toàn bộ nội dung tài liệu và không tự chọn tài liệu ngoài danh mục hợp lệ.

**Đầu ra:** một kế hoạch gồm chế độ, tài liệu liên quan, khoảng trang nếu có và thông tin cần làm rõ. Các chế độ:

| Chế độ | Khi dùng | Bước tiếp theo |
| --- | --- | --- |
| `GENERAL` | Giao tiếp, tác vụ độc lập hoặc yêu cầu rõ ràng chỉ dùng kiến thức chung | Tạo câu trả lời chung |
| `TARGETED` | Tìm thông tin về một chủ đề hoặc chi tiết | Tìm hybrid |
| `OVERVIEW` | Tóm tắt, lập dàn ý hoặc đối chiếu tổng quan | Đọc tài liệu theo thứ tự trang |
| `PAGE_RANGE` | Yêu cầu một trang hoặc khoảng trang cụ thể | Lấy trực tiếp các trang |
| `CLARIFY` | Không xác định được tài liệu hoặc phạm vi cần thiết | Hỏi lại người dùng |

Ví dụ, “tóm tắt slide này” trong Space có nhiều tài liệu mà không có lựa chọn rõ ràng sẽ dẫn tới `CLARIFY`. “Theo trang 5, deadlock là gì?” dùng `PAGE_RANGE` khi đã xác định được tài liệu.

## 4. Lấy context tài liệu

**Đầu vào:** kế hoạch tài liệu, câu hỏi, lịch sử cần thiết và phạm vi tài liệu được phép.

**Việc thực hiện:** chọn chiến lược theo kế hoạch, sau đó chuẩn hóa kết quả thành danh sách đoạn có nội dung, ID và tên tài liệu, số trang và đề mục nếu có.

- **`TARGETED`:** dùng câu hỏi đã chuẩn hóa để tìm dense và từ khóa, hợp nhất và xếp hạng lại. Kết quả rỗng được ghi `NO_RETRIEVAL_RESULT` và báo chưa tìm thấy căn cứ; lỗi hoặc tìm kiếm không khả dụng là lỗi xử lý.
- **`OVERVIEW`:** lấy toàn bộ nội dung các trang của tài liệu được xác định theo thứ tự, giữ thông tin nguồn.
- **`PAGE_RANGE`:** lấy toàn bộ nội dung các trang trong khoảng yêu cầu, theo thứ tự, giữ thông tin nguồn.

Giả định nội dung của hai chế độ này cùng các đầu vào và đầu ra khác luôn vừa ngân sách model. **Đầu ra:** `ContextResult` gồm nội dung nguồn và trạng thái có hoặc không có context. Lỗi truy xuất được truyền lên như lỗi xử lý. Một context không rỗng chưa chứng minh nó đủ để trả lời: bước tổng hợp vẫn phải đánh giá dữ kiện.

### Nguồn dữ liệu trang

Spring hiện lưu nội dung theo trang. Đề xuất thêm cách lấy trang nội bộ theo tài liệu và khoảng trang, thay cho gửi toàn bộ trang trong mọi request. Giao diện nội bộ cần xác thực dịch vụ gọi và kiểm tra Space cùng danh sách tài liệu đã được phép; không tin ID do model sinh ra. Chi tiết hợp đồng và cơ chế xác thực cần được thiết kế khi triển khai.

## 5. Tạo câu trả lời

**Đầu vào:** câu hỏi gốc, lịch sử, tóm tắt hội thoại và, với nhánh tài liệu, `ContextResult`.

**Việc thực hiện:**

- Với `GENERAL`, tạo câu trả lời tự nhiên bằng kiến thức chung theo chính sách sản phẩm.
- Với nhánh tài liệu, tổng hợp từ context, cung cấp trích dẫn theo tài liệu và trang, và báo liệu có đủ dữ kiện hay không. Không coi phần đánh dấu không đọc rõ là thông tin chắc chắn; khi dùng mô tả hình do AI tạo, phải nêu rõ đó là mô tả hình.

**Đầu ra:** bản nháp gồm nội dung, trích dẫn và trạng thái đủ dữ kiện. Nếu không đủ dữ kiện, pipeline thông báo thiếu căn cứ. Khi được yêu cầu tạo lại, module nhận thêm lý do kiểm định thất bại và vẫn sử dụng cùng context đã chọn.

## 6. Kiểm định câu trả lời

**Đầu vào:** bản nháp, context và chế độ trả lời.

**Việc thực hiện:** kiểm tra trích dẫn có khớp tài liệu, trang và nội dung nguồn hay không; đánh giá các phát biểu trong câu trả lời có được context hỗ trợ hay không. Chính sách có thể khác theo chế độ: ví dụ, tổng quan hoặc so sánh cần kiểm tra độ bao phủ các tài liệu trong context. Cần chốt quy tắc cụ thể và đo tác động trước khi thay đổi hành vi hiện tại.

**Đầu ra:** `ValidationResult` cho biết đạt hay không đạt và lý do cụ thể, chẳng hạn trích dẫn không hợp lệ, thiếu trích dẫn hoặc phát biểu không có căn cứ. Lý do này được chuyển vào lượt tạo lại duy nhất. Nếu lượt thứ hai vẫn không đạt, trả thông báo thiếu căn cứ và không trả trích dẫn. Nếu bộ kiểm định lỗi, trả lỗi xử lý thay vì kết luận tài liệu không đủ dữ kiện.

Dùng chung tối đa một lượt tạo lại với cùng context và lý do cho lỗi citation, định dạng hoặc evaluator từ chối. Nếu context rỗng, tổng hợp báo thiếu dữ kiện hoặc lần tạo lại vẫn trượt, báo chưa đủ căn cứ. Lỗi evaluator đi theo nhánh lỗi xử lý. Kiểm định tự động giúp giảm lỗi nhưng không chứng minh câu trả lời hoàn toàn chính xác; cần đo bằng benchmark và mẫu đánh giá thực tế. Các quy tắc chi tiết theo proposal.

## 7. Lưu và phát kết quả

**Nơi phụ trách:** Spring.

**Đầu vào:** câu hỏi, kết quả từ Python, trích dẫn và `requestId`.

**Việc thực hiện:** lưu tin nhắn theo giao dịch và phát tin nhắn đã lưu qua WebSocket sau khi commit. HTTP trả kết quả cho người hỏi; giao diện hợp nhất tin theo ID và tải lại lịch sử khi request kết thúc để phục hồi nếu bỏ lỡ sự kiện.

**Đầu ra:** tin nhắn trong lịch sử, sự kiện WebSocket và phản hồi HTTP theo hợp đồng hiện có. Lỗi xử lý AI được thể hiện là lỗi, không lưu một câu trả lời thành công giả.

## 8. Tiến độ và bộ nhớ hội thoại

**Tiến độ** là luồng phụ: Spring phát trạng thái bắt đầu, Python gửi callback nội bộ cho các bước thực sự chạy như tìm nguồn, soạn, kiểm tra và soạn lại; Spring chuyển tiếp đến giao diện. Lỗi gửi tiến độ không làm dừng chat. `requestId` dùng để gắn tiến độ với lượt hỏi. Đề xuất này giữ cơ chế hiện tại, chưa chuyển sang hệ thống job.

**Bộ nhớ hội thoại** gồm lịch sử gần đây và bản tóm tắt. Module lập kế hoạch dùng chúng để hiểu đối tượng đang được nhắc đến; tìm kiếm có thể dùng lịch sử để viết lại truy vấn; module tạo câu trả lời dùng lịch sử để trả lời tự nhiên. Spring tiếp tục kích hoạt tóm tắt nền theo chu kỳ hiện tại. Lịch sử hỗ trợ hiểu câu hỏi, nhưng không thay thế tài liệu làm căn cứ cho câu trả lời theo nguồn.

## Ví dụ một lượt hỏi

Người dùng chọn giáo trình và hỏi “Bốn điều kiện xảy ra deadlock là gì?”:

1. Spring xác thực quyền và xác nhận giáo trình READY, rồi gửi danh mục được phép sang Python.
2. Module lập kế hoạch chọn `TARGETED` trong phạm vi giáo trình đó.
3. Module lấy context tìm các đoạn liên quan, trả về nội dung cùng ID tài liệu và số trang.
4. Module tạo câu trả lời dùng câu hỏi gốc và các đoạn tìm được để soạn câu trả lời cùng trích dẫn.
5. Module kiểm định kiểm tra trích dẫn và độ bám nguồn. Nếu không đạt, hệ thống thử tạo lại một lần với lý do cụ thể.
6. Spring lưu và phát kết quả; giao diện hiển thị câu trả lời và trích dẫn. Nếu không đủ căn cứ hoặc cả hai lượt đều không đạt, người dùng nhận thông báo tương ứng.
