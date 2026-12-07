# Kiến trúc chatbot Mora

Mora trả lời trong Space bằng kiến thức chung hoặc dựa trên tài liệu học tập. Người hỏi thấy trạng thái chờ trong khi hệ thống xử lý. Khi hoàn tất, API trả câu trả lời cùng danh sách trích dẫn. Các thành viên đang mở Space nhận tin nhắn đã lưu qua WebSocket.

## 1. Một lượt hỏi đi qua hệ thống như thế nào?

Giao diện gửi `POST /api/chat/space` cùng câu hỏi, lịch sử và mã tài liệu đã chọn. Spring kiểm tra quyền, xác định tài liệu `READY` trong Space rồi gọi `POST /api/chat` ở dịch vụ Python. Theo hợp đồng metadata (bật bằng `AI_CHAT_METADATA_CONTRACT`), Spring chỉ gửi catalog tài liệu, phạm vi, lịch sử và capability token ngắn hạn; không gửi văn bản trang. Python gọi lại `POST /api/internal/chat-pages` chỉ cho `overview` hoặc `page`, kèm token. Endpoint nội bộ yêu cầu service key, kiểm chữ ký/hết hạn, Space, danh sách document và trạng thái `READY` lại ngay lúc phục vụ. Token mặc định hết hạn sau 10 phút. Tắt cờ sẽ dùng payload trang cũ để rollback.

```mermaid
flowchart TD
    U["Câu hỏi gốc, lịch sử và danh mục tài liệu"] --> Q["Chuẩn hóa câu hỏi nối tiếp"] --> R{"Router lập kế hoạch"}
    R -->|GENERAL| G["Tạo câu trả lời bằng kiến thức chung"]
    R -->|CLARIFY| C["Yêu cầu làm rõ"]
    R -->|TARGETED| H["Tìm hybrid top-K trong phạm vi"]
    R -->|OVERVIEW hoặc PAGE_RANGE| B["Lấy đầy đủ các trang đã chọn theo thứ tự"]
    H --> W{"Có ngữ cảnh?"}
    B --> W
    W -->|Không| N["Báo thiếu căn cứ"]
    W -->|Có| S["Tổng hợp câu trả lời và trích dẫn từ câu hỏi gốc và ngữ cảnh"]
    S -->|Thiếu dữ kiện| N
    S -->|Đủ dữ kiện| V{"Citation hợp lệ và đủ nguồn theo kế hoạch?"}
    V -->|Có| E{"Evaluator chấp nhận?"}
    V -->|Không| L{"Còn lượt tổng hợp lại?"}
    L -->|Có, thử lại với cùng ngữ cảnh và lý do| S
    L -->|Không| N
    E -->|Không| N
    E -->|Có| A["Trả lời kèm trích dẫn"]
    G --> J["Trả kết quả AI"]
    A --> J
    C --> J
    N --> J
    R -.->|Lỗi trong quá trình xử lý AI| X["Trả lỗi xử lý"]
```

Sau khi request kết thúc, giao diện tải lại lịch sử. Giao diện hợp nhất các tin từ lịch sử và WebSocket theo ID. Hệ thống vẫn có thể hiển thị câu trả lời đã lưu khi người hỏi mất kết nối WebSocket. [API Spring](../src/main/java/com/mora/backend/controller/ChatController.java) · [API Python](../../mora-ai/app/api/v1/endpoints/chat.py)

### Tiến độ trong khung chat

Frontend gửi `requestId` để ghép bong bóng tạm với lượt hỏi. Sau khi kiểm tra quyền và phạm vi, Spring thông báo bắt đầu cho các thành viên đang mở Space. Python báo các mốc thực tế qua callback nội bộ có xác thực và gắn mã riêng của lần xử lý. Lỗi gửi mốc được bỏ qua để lượt chat tiếp tục.

```mermaid
sequenceDiagram
    participant F as Giao diện Space
    participant S as Spring
    participant A as Dịch vụ AI
    F->>S: POST câu hỏi và requestId
    S-->>F: WebSocket bắt đầu và hiển thị bong bóng Mora
    S->>A: POST yêu cầu xử lý
    loop Mỗi bước thực sự chạy
        A->>S: Callback với mã bước
        S-->>F: WebSocket cập nhật tiến độ
    end
    A-->>S: JSON với câu trả lời và trích dẫn
    S-->>F: WebSocket hoàn tất và tin nhắn đã lưu
    S-->>F: JSON hoàn chỉnh cho người hỏi
```

Luồng tài liệu có thể báo tìm nguồn, soạn câu trả lời, kiểm tra căn cứ và soạn lại nếu cần. Luồng hỏi đáp chung đi thẳng đến bước soạn sau khi phân tích. Tiến độ được phát qua topic `/topic/spaces/{spaceId}/ai-progress`, còn văn bản cuối vẫn đi qua `/messages` sau khi lưu. Khi mất kết nối, người hỏi thấy trạng thái chờ chung và giao diện tải lại lịch sử sau khi HTTP kết thúc.

Spring theo dõi tiến độ theo người dùng, Space và `requestId` trong bộ nhớ của instance nhận câu hỏi. Trạng thái xử lý được lưu trong cơ sở dữ liệu. Lượt bị gián đoạn có thể được nhận lại sau thời hạn mặc định 900 giây, điều chỉnh bằng `AI_CHAT_TURN_LEASE_SECONDS`. Chỉ lần xử lý đang sở hữu lượt được ghi kết quả. Mô hình triển khai hiện tại dùng một instance Spring để callback và broker WebSocket cùng thấy các lượt này.

### Theo dõi một lượt chat trên terminal

Lấy `request_id` từ dòng `chat.received` ở Spring rồi tìm cùng giá trị trong terminal Python. Trường `pipeline` cho biết lượt chạy `metadata` hay `legacy`. Spring ghi kết quả kiểm quyền và phạm vi, thời gian gọi AI, commit và phát WebSocket. Python ghi chuẩn hóa, route, nguồn context, kiểm định, lần thử lại và kết quả cuối.

Nếu đã lưu đầu ra của hai terminal vào file, có thể lọc bằng PowerShell.

```powershell
Select-String -Path .\spring.log, .\python.log -SimpleMatch 'request_id=<UUID>'
```

Để xem trước nội dung khi chạy local, đặt `CHAT_TRACE_INCLUDE_QUESTIONS=true` trong `mora-ai/.env` rồi khởi động lại Python. Tùy chọn này mặc định tắt và hiển thị tối đa 500 ký tự cho mỗi câu hỏi, câu chuẩn hóa và câu trả lời cuối. Log các bước luôn có ở mức INFO.

## 2. Chatbot tìm căn cứ trong tài liệu như thế nào?

### Chuẩn bị nguồn có thể tìm kiếm

Với PDF tải mới, dịch vụ AI render lần lượt từng trang thành ảnh PNG và gửi từng ảnh cho model đọc PDF. Kết quả Markdown giữ thứ tự đọc, bảng và công thức khi đọc được. AI đặt phần mô tả hình hoặc sơ đồ dưới nhãn riêng, đánh dấu phần không đọc rõ và ghi `[Trang trắng]` khi trang thực sự trắng. Spring lưu kết quả theo số trang vật lý chỉ khi cả tệp đã đọc thành công. Nếu một trang vẫn lỗi sau lần thử lại dành cho lỗi tạm thời, tệp chuyển sang trạng thái thất bại trước khi ghi trang hoặc lập chỉ mục. Luồng benchmark tiếp tục dùng parser cũ để giữ mốc so sánh.

Mora lưu nội dung trích xuất theo trang. Khi lập chỉ mục, hệ thống chia nội dung theo cấu trúc tài liệu, giữ tên tài liệu, số trang và đường dẫn đề mục nếu có. Thông tin này giúp chọn đoạn liên quan và gắn trích dẫn về đúng nguồn. [Lập chỉ mục](../../mora-ai/app/api/v1/endpoints/index.py) · [Chia đoạn](../../mora-ai/app/services/chunking_service.py)

### Chọn đoạn cho câu hỏi hiện tại

Router chọn cách lấy ngữ cảnh theo yêu cầu. Câu hỏi tìm một chi tiết dùng hybrid top-K. Tóm tắt, lập dàn ý và so sánh tổng quan đọc theo thứ tự trang trong mỗi tài liệu. Yêu cầu nêu số trang đọc trực tiếp trang hoặc khoảng trang đó.

Với yêu cầu “tóm tắt slide này”, Mora dùng tệp duy nhất đã chọn, tệp duy nhất được nêu tên trong phạm vi hợp lệ hoặc tệp duy nhất sẵn sàng. Khi có nhiều ứng viên, Mora hỏi chọn tệp. Với so sánh nhiều tệp, người dùng có thể chọn hoặc nêu tên từng tệp, hay yêu cầu rõ ràng đọc toàn bộ phạm vi.

Theo giả định triển khai, Mora đưa đầy đủ các trang đã chọn vào bước tổng hợp theo thứ tự document/trang, không rút thành trích đoạn hay chia nhóm. Mora kiểm tra trích dẫn trước Evaluator ở cả ba chế độ dựa trên tài liệu. Với câu hỏi so sánh, trích dẫn phải bao phủ các tài liệu trong kế hoạch.

#### Tìm chi tiết bằng hybrid top-K

1. **Chuẩn bị truy vấn.** Trước khi lập kế hoạch, Mora dùng bản tóm tắt hội thoại và tối đa 6 tin gần nhất, mỗi tin tối đa 1.000 ký tự, để làm rõ câu hỏi nối tiếp. Nếu tin cuối của người dùng lặp lại câu hỏi hiện tại, Mora loại tin lặp khỏi lịch sử dùng cho bước này. Khi thiếu ngữ cảnh hội thoại, model lỗi, trả rỗng hoặc chạm timeout 2 giây, Mora dùng câu hỏi gốc. Router có thể yêu cầu làm rõ tham chiếu mơ hồ. Nhật ký mặc định chỉ ghi trạng thái và lý do chuẩn hóa. `CHAT_TRACE_INCLUDE_QUESTIONS=true` cho phép xem trước câu hỏi gốc, câu đã chuẩn hóa và câu trả lời khi chẩn đoán. Mức sử dụng AI của bước này được ghi dưới tên `rag_query_rewrite`.
2. **Tìm theo nghĩa và từ khóa.** Dense search, BM25 và bước xếp hạng lại dùng cùng một truy vấn. Kết quả tìm kiếm được giới hạn theo Space và danh sách tài liệu đã chọn.
3. **Hợp nhất theo thứ hạng và xếp hạng lại.** Với cấu hình mặc định, mỗi cách tìm trả tối đa 20 ứng viên. Bước hợp nhất giữ tối đa 20 đoạn rồi chọn tối đa 5 đoạn để đưa vào ngữ cảnh. Khi bộ xếp hạng lại gặp lỗi, Mora dùng thứ tự sau khi hợp nhất.
4. **Kết quả rỗng.** Nếu chỉ mục không trả đoạn nào, Mora trả thiếu căn cứ và không gọi tổng hợp hoặc Evaluator. Lỗi truy xuất được trả về dưới dạng lỗi API.

[Điều phối retrieval](../../mora-ai/app/services/chat_service.py) · [Hybrid search và xếp hạng](../../mora-ai/app/services/retrieval_service.py)

## 3. Câu trả lời và trích dẫn được xử lý thế nào?

Router đọc câu hỏi đã chuẩn hóa, tối đa 12 tin nhắn cuối và bản tóm tắt nếu có. RAG là nhánh mặc định cho câu hỏi học thuật, câu hỏi nối tiếp về tài liệu và lượt có ý định chưa rõ. Router chỉ cho phép hỏi đáp chung khi xác định lượt hỏi không cần căn cứ tài liệu và có một trong ba lý do hợp lệ gồm giao tiếp xã giao, tác vụ độc lập ngoài phạm vi học tập hoặc yêu cầu rõ ràng dùng kiến thức chung. Nếu kết quả định tuyến thiếu lý do hợp lệ hoặc đồng thời báo cần căn cứ tài liệu, Mora chọn RAG.

Trong nhánh RAG, bước tổng hợp nhận câu hỏi gốc, lịch sử, bản tóm tắt và ngữ cảnh đã chọn. Model trả văn bản, danh sách trích dẫn và cờ đủ dữ kiện. Mora kiểm tra trích dẫn, rồi dùng Evaluator đối chiếu văn bản với ngữ cảnh. Mora chấp nhận khi Evaluator xác nhận bám nguồn và cho điểm từ 0,7 trở lên. Lỗi định dạng hoặc trích dẫn được thử tổng hợp lại một lần với cùng ngữ cảnh; câu trả lời không được nguồn hỗ trợ dẫn tới thông báo thiếu căn cứ. Các trích dẫn cuối cùng được gom theo tài liệu và trang.

| Tình huống | Kết quả |
| --- | --- |
| Hỏi đáp chung hoặc RAG đạt kiểm định | HTTP 200 với `answerFound=true`, văn bản và danh sách trích dẫn nếu có |
| Thiếu ngữ cảnh, bước tổng hợp báo thiếu dữ kiện hoặc cả hai lượt trượt kiểm định | HTTP 200 với `answerFound=false`, thông báo thiếu căn cứ và danh sách trích dẫn rỗng |
| Lỗi truy xuất, model hoặc Evaluator trong lượt chat | Lỗi API và giao diện hiển thị thông báo lỗi |

Spring trả `answerFound`, `answer` và `citations` trong `result`. Phản hồi Python còn có `usage` để Spring ghi mức sử dụng AI. Mỗi trích dẫn có số trang, đoạn trích và có thể có mã hoặc tên tài liệu. Trace benchmark ghi lý do thiếu căn cứ trong `insufficientReason`. Nếu bộ đánh giá gặp lỗi trong benchmark, trace đánh dấu lỗi kiểm định và giữ bản tổng hợp để phân tích. [Tổng hợp và kiểm định](../../mora-ai/app/services/chat_service.py) · [Kiểu dữ liệu](../../mora-ai/app/schemas/chat.py)

## 4. Ví dụ minh họa

Tên tệp và số trang bên dưới là giả định.

- **Hỏi từ giáo trình.** An chọn *Hệ điều hành – Chương 5.pdf* và hỏi “Bốn điều kiện để xảy ra deadlock là gì?”. Mora tìm đoạn “Điều kiện xảy ra bế tắc”, tổng hợp, kiểm định rồi trả câu trả lời kèm trích dẫn trang 12.
- **Hỏi nối tiếp.** An hỏi “Điều kiện thứ ba nghĩa là gì?”. Nếu các tin gần nhất đang nói về bế tắc, Mora có thể tìm bằng “Điều kiện thứ ba gây ra bế tắc (deadlock) là gì và có ý nghĩa gì?”. Bước tổng hợp nhận câu hỏi gốc và dùng đoạn tìm được để giải thích điều kiện không thu hồi tài nguyên.
- **Tóm tắt slide.** An chọn *Hệ điều hành – Chương 5.pdf* và hỏi “Tóm tắt slide này giúp tôi”. Mora đọc các trang theo thứ tự để tổng hợp nội dung của cả tệp và dẫn nguồn theo trang. Nếu An chưa chọn tệp và Space có nhiều tài liệu, Mora hỏi lại tệp nào cần tóm tắt.
- **Hỏi khi thiếu nguồn.** An hỏi “Giáo trình có nêu ví dụ deadlock trong cơ sở dữ liệu không?”. Nếu ngữ cảnh chỉ nói về các điều kiện xảy ra bế tắc và không đủ để trả lời, Mora báo thiếu căn cứ trong tài liệu.
- **Chọn nguồn cho câu hỏi nối tiếp.** “Theo giáo trình, điều này nghĩa là gì?” dùng lịch sử để tìm chủ đề và tra tài liệu. “Hãy giải thích điều này bằng kiến thức chung” cho phép Mora dùng kiến thức chung nếu lượt hỏi không đồng thời yêu cầu đối chiếu giáo trình.

## 5. Vòng đời bộ nhớ hội thoại

Lịch sử đi kèm mỗi yêu cầu gồm vai trò và nội dung từng tin. Bước viết lại truy vấn và bước tạo câu trả lời đọc các cửa sổ lịch sử tương ứng.

Sau khi lưu câu trả lời, Spring kích hoạt tóm tắt nền khi số tin nhắn của trợ lý trong Space chia hết cho 6. Yêu cầu tóm tắt gồm lịch sử đi kèm lượt hỏi, câu hỏi và phản hồi mới. Lần đầu dùng toàn bộ danh sách đã nhận. Các lần sau dùng bản tóm tắt cũ và tối đa 12 tin cuối. Bản tóm tắt mới được lưu khi tác vụ thành công. [Điều phối chat](../src/main/java/com/mora/backend/service/impl/ChatServiceImpl.java) · [Tác vụ tóm tắt](../src/main/java/com/mora/backend/service/impl/ChatSummaryHelper.java)
