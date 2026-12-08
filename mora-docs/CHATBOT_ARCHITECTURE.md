# Kiến trúc chatbot Mora

Mora trả lời trong Space bằng kiến thức chung hoặc dựa trên tài liệu học tập. Người hỏi thấy trạng thái chờ trong khi hệ thống xử lý. Khi hoàn tất, API trả câu trả lời cùng danh sách trích dẫn. Các thành viên đang mở Space nhận tin nhắn đã lưu qua WebSocket.

## 1. Một lượt hỏi đi qua hệ thống như thế nào?

Giao diện gửi `POST /api/chat/space` cùng câu hỏi, lịch sử và mã tài liệu đã chọn. Spring kiểm tra quyền, xác định tài liệu `READY` trong Space rồi gọi `POST /api/chat` ở dịch vụ Python.

| `AI_CHAT_METADATA_CONTRACT` | Pipeline | Dữ liệu tài liệu Spring gửi |
| --- | --- | --- |
| `true` | `metadata`. Python xác thực kế hoạch trước khi truy xuất. `TARGETED` dùng hybrid search, còn `OVERVIEW` và `PAGE_RANGE` lấy trang theo nhu cầu. | Danh mục tài liệu, phạm vi được phép và token ngắn hạn. |
| `false` hoặc không đặt biến (mặc định) | `legacy`. Python có thể dùng nội dung trang đã nhận làm nguồn dự phòng khi hybrid search rỗng hoặc retrieval bị tắt. | Danh mục và toàn bộ nội dung trang của các tài liệu `READY` trong phạm vi. |

Đặt biến trong `mora-backend/.env` rồi khởi động lại Spring để áp dụng. Với pipeline `metadata`, khi chỉ mục đang tắt hoặc tìm kiếm hybrid trả rỗng, bộ lập kế hoạch có thể tìm từ khóa trên các trang được phép đọc. Lỗi gọi retrieval hoặc API đọc trang dẫn tới lỗi xử lý.

Khi cần đọc trang, Python gọi `POST /api/internal/chat-pages`. Endpoint xác thực service key và token gắn với lượt hỏi, rồi kiểm tra lại quyền người dùng, phạm vi Space, mã tài liệu và trạng thái `READY`. Token mặc định hết hạn sau 10 phút.

Sơ đồ dưới đây mô tả pipeline `metadata`.

```mermaid
flowchart TD
    U["Câu hỏi, lịch sử và phạm vi tài liệu"] --> B["Spring kiểm tra quyền và chuẩn bị yêu cầu"]
    B --> R["Router đọc câu hỏi, lịch sử gần và bản tóm tắt"]
    R -->|GENERAL| G["Trả lời bằng kiến thức chung"]
    R -->|RAG| D["Lập kế hoạch tìm căn cứ"]
    D -->|Tìm chi tiết| H["Tìm hybrid top-K"]
    D -->|Cần bao quát| T["Đọc theo thứ tự trang hoặc đề mục"]
    D -->|Chưa rõ phạm vi| Q["Hỏi người dùng làm rõ"]
    H --> W{"Có căn cứ hữu ích?"}
    T --> W
    W -->|Cần tìm thêm và còn lượt| D
    W -->|Có ngữ cảnh| S["Tổng hợp câu trả lời và trích dẫn"]
    W -->|Rỗng| N["Báo thiếu căn cứ"]
    S -->|Thiếu dữ kiện| N
    S -->|Đủ dữ kiện| V{"Định dạng và trích dẫn hợp lệ?"}
    V -->|Có| E{"Evaluator chấp nhận?"}
    V -->|Không| L{"Còn lượt tổng hợp lại?"}
    L -->|Có, thử lại với cùng ngữ cảnh và lý do| S
    L -->|Không| N
    E -->|Không| L
    E -->|Có| A["Trả lời kèm trích dẫn"]
    G --> J["Trả kết quả AI"]
    A --> J
    Q --> J
    N --> J
    J --> K["Spring lưu câu hỏi và câu trả lời"]
    K -->|Sau commit| M["Phát WebSocket"]
    K -->|Sau commit| F["Trả kết quả HTTP"]
    R -.->|Lỗi định tuyến| X["Trả lỗi xử lý"]
    H -.->|Lỗi truy xuất| X
    T -.->|Lỗi lấy trang| X
    G -.->|Lỗi tạo câu trả lời| X
    S -.->|Lỗi tổng hợp| X
    E -.->|Lỗi evaluator| X
```

Sau khi request kết thúc, giao diện tải lại lịch sử. Giao diện hợp nhất các tin từ lịch sử và WebSocket theo ID. Hệ thống vẫn có thể hiển thị câu trả lời đã lưu khi người hỏi mất kết nối WebSocket. [API Spring](../src/main/java/com/mora/backend/controller/ChatController.java) · [API Python](../../mora-ai/app/api/v1/endpoints/chat.py)

### Tiến độ trong khung chat

Sơ đồ tuần tự mô tả lượt mới qua pipeline `metadata`. Frontend gửi `requestId` để ghép bong bóng tạm với lượt hỏi. Sau khi kiểm tra quyền và phạm vi, Spring thông báo bắt đầu cho các thành viên đang mở Space. Python báo các mốc thực tế qua callback nội bộ có xác thực và gắn mã riêng của lần xử lý. Lỗi gửi mốc được bỏ qua để lượt chat tiếp tục.

```mermaid
sequenceDiagram
    participant F as Giao diện Space
    participant S as Spring
    participant A as Dịch vụ AI
    F->>S: POST câu hỏi và requestId
    S->>S: Kiểm tra quyền và phạm vi tài liệu READY
    opt Lượt mới có mã theo dõi tiến độ
        S-->>F: WebSocket analyzing
    end
    S->>A: POST metadata và phạm vi được phép
    opt Có mã tiến độ và kế hoạch truy xuất
        A->>S: Callback retrieving
        S-->>F: WebSocket cập nhật tiến độ
    end
    opt OVERVIEW hoặc PAGE_RANGE có tài liệu hợp lệ
        A->>S: POST /api/internal/chat-pages kèm token
        S-->>A: Kết quả lấy trang sau khi kiểm tra quyền
    end
    opt Có mã tiến độ và chạy bước tạo hoặc kiểm định
        A->>S: Callback writing, checking hoặc rewriting khi tương ứng
        S-->>F: WebSocket cập nhật tiến độ
    end
    alt Python trả kết quả
        A-->>S: JSON với kết quả chat
        S->>S: Lưu câu hỏi và câu trả lời, rồi commit
        S-->>F: WebSocket tin nhắn đã lưu
        opt Có mã theo dõi tiến độ
            S-->>F: WebSocket completed
        end
        S-->>F: Kết quả HTTP
    else Python trả lỗi xử lý
        A-->>S: Lỗi dịch vụ
        S->>S: Rollback
        opt Có mã theo dõi tiến độ
            S-->>F: WebSocket failed
        end
        S-->>F: Lỗi HTTP
    end
```

Luồng tài liệu có thể báo tìm nguồn, soạn câu trả lời, kiểm tra căn cứ và soạn lại nếu cần. Luồng hỏi đáp chung đi thẳng đến bước soạn sau khi phân tích. Tiến độ được phát qua topic `/topic/spaces/{spaceId}/ai-progress`, còn văn bản cuối vẫn đi qua `/messages` sau khi lưu. Khi mất kết nối, người hỏi thấy trạng thái chờ chung và giao diện tải lại lịch sử sau khi HTTP kết thúc.

Spring theo dõi tiến độ theo người dùng, Space và `requestId` trong bộ nhớ của instance nhận câu hỏi. Với lượt có `requestId` do client gửi, Spring lưu trạng thái theo người dùng, Space và ID đó. Cùng ID và nội dung có thể nhận kết quả cũ hoặc trạng thái đang xử lý. Cùng ID nhưng nội dung khác trả lỗi xung đột. Lượt bị gián đoạn có thể được nhận lại sau thời hạn mặc định 900 giây, điều chỉnh bằng `AI_CHAT_TURN_LEASE_SECONDS`. Chỉ lần xử lý đang sở hữu lượt được ghi kết quả. Mô hình triển khai hiện tại dùng một instance Spring để callback và broker WebSocket cùng thấy các lượt này.

### Theo dõi một lượt chat trên terminal

Lấy `request_id` từ dòng `chat.received` ở Spring rồi tìm cùng giá trị trong terminal Python. Khi client bỏ qua ID, Spring sinh ID để ghép log giữa hai dịch vụ. Dùng `attempt_id` khi có để phân biệt các lần xử lý của cùng một lượt.

| Sự kiện | Cách đọc |
| --- | --- |
| Spring `chat.ai_call` | `pipeline=metadata` hoặc `pipeline=legacy` cho biết luồng thực tế. `payload_pages` là số trang gửi trong request chat. `elapsed_ms` ở dòng kết thúc là thời gian gọi AI. |
| Python `chat.query_rewrite`, `chat.routed`, `chat.context` | Cho biết kết quả chuẩn hóa, chế độ Router chọn và loại ngữ cảnh thực sự lấy được. `NO_RETRIEVAL_RESULT` là lượt tìm thành công và trả về rỗng. |
| Python `chat.validated`, `chat.evaluated`, `chat.retry`, `chat.completed` | Cho biết kết quả kiểm định, lý do thử lại và kết quả cuối. Các sự kiện chỉ xuất hiện khi nhánh tương ứng chạy. |
| Spring `chat.persisted`, `chat.websocket`, `chat.replayed` | Lần lượt xác nhận commit, kết quả phát WebSocket hoặc việc trả lại kết quả đã lưu cho lượt trùng. |

Nếu đã lưu đầu ra của hai terminal vào file, có thể lọc bằng PowerShell.

```powershell
Select-String -Path .\spring.log, .\python.log -SimpleMatch 'request_id=<UUID>'
```

Để xem trước nội dung khi chạy local, đặt `CHAT_TRACE_INCLUDE_QUESTIONS=true` trong `mora-ai/.env` rồi khởi động lại Python. Tùy chọn này mặc định tắt và hiển thị tối đa 500 ký tự cho mỗi câu hỏi, câu chuẩn hóa và câu trả lời cuối. Log các bước luôn có ở mức INFO.

## 2. Chatbot tìm căn cứ trong tài liệu như thế nào?

### Chuẩn bị nguồn có thể tìm kiếm

Với PDF tải mới, dịch vụ AI render lần lượt từng trang thành ảnh PNG và gửi từng ảnh cho model đọc PDF. Kết quả Markdown giữ thứ tự đọc, bảng và công thức khi đọc được. AI đặt phần mô tả hình hoặc sơ đồ dưới nhãn riêng, đánh dấu phần không đọc rõ và ghi `[Trang trắng]` khi trang thực sự trắng. Spring lưu kết quả theo số trang vật lý chỉ khi cả tệp đã đọc thành công. Nếu một trang vẫn lỗi sau lần thử lại dành cho lỗi tạm thời, tệp chuyển sang trạng thái thất bại trước khi ghi trang hoặc lập chỉ mục. Luồng benchmark tiếp tục dùng parser cũ để giữ mốc so sánh.

Mora lưu nội dung trích xuất theo trang. Khi lập chỉ mục, hệ thống chia nội dung theo cấu trúc tài liệu, giữ tên tài liệu, số trang và đường dẫn đề mục nếu có. Thông tin này giúp chọn đoạn liên quan và gắn trích dẫn về đúng nguồn. [Lập chỉ mục](../../mora-ai/app/api/v1/endpoints/index.py) · [Chia đoạn](../../mora-ai/app/services/chunking_service.py)

### Chọn ngữ cảnh trong pipeline metadata

Router lập kế hoạch tìm căn cứ trong cùng lượt phân loại. Kế hoạch dùng hai thao tác. Tìm theo truy vấn lấy các đoạn liên quan bằng hybrid top-K. Đọc theo phạm vi dùng tài liệu, khoảng trang hoặc đề mục Markdown theo thứ tự. Mỗi lượt có tối đa hai vòng, mỗi vòng tối đa bốn thao tác. Vòng hai có thể dùng căn cứ từ vòng một để xác định tên các mục cần tìm tiếp. Khi kế hoạch không hợp lệ, Mora dùng chế độ truy xuất theo phạm vi mà router đã xác định.

Với yêu cầu “tóm tắt slide này”, Mora dùng tệp duy nhất đã chọn, tệp duy nhất được nêu tên trong phạm vi hợp lệ hoặc tệp duy nhất sẵn sàng. Khi có nhiều ứng viên, Mora hỏi chọn tệp. Với so sánh nhiều tệp, người dùng có thể chọn hoặc nêu tên từng tệp, hay yêu cầu rõ ràng đọc toàn bộ phạm vi.

Mora có thể đưa trực tiếp các trang vào bước tổng hợp khi phần đọc vừa ngân sách 24.000 ký tự ước tính. Với phần đọc dài, Mora chia nhóm liên tiếp theo từng tệp, tối đa 12.000 ký tự mỗi nhóm và 12 nhóm cho cả kế hoạch. Với câu hỏi liệt kê, mỗi nhóm cung cấp căn cứ cho các mục tìm thấy. Mora đối chiếu trích đoạn với số trang và nội dung gốc rồi tổng hợp các mục từ các nhóm. Nếu còn phần chưa đọc hoặc chưa thu đủ căn cứ, câu trả lời nêu giới hạn đó. [Thực thi kế hoạch](../../mora-ai/app/services/evidence_plan.py)

#### Tìm chi tiết bằng hybrid top-K

1. **Chuẩn bị truy vấn.** Với kế hoạch hợp lệ, router viết truy vấn từ câu hỏi và lịch sử. Mỗi vế cần tìm căn cứ riêng có thể dùng một truy vấn riêng. Khi thiếu kế hoạch dùng được, hệ thống tạo một việc tìm hoặc đọc dựa trên phạm vi. Việc này dùng truy vấn đã được Router làm rõ từ hội thoại nếu có, hoặc dùng câu hỏi gốc.
2. **Tìm theo nghĩa và từ khóa.** Dense search, BM25 và bước xếp hạng lại dùng cùng một truy vấn. Kết quả tìm kiếm được giới hạn theo Space và danh sách tài liệu đã chọn.
3. **Hợp nhất theo thứ hạng và xếp hạng lại.** Với cấu hình mặc định, mỗi cách tìm trả tối đa 20 ứng viên. Bước hợp nhất giữ tối đa 20 đoạn rồi chọn tối đa 5 đoạn để đưa vào ngữ cảnh. Khi bộ xếp hạng lại gặp lỗi, Mora dùng thứ tự sau khi hợp nhất.
4. **Dùng nội dung theo trang khi cần.** Khi chỉ mục không trả đoạn nào hoặc đang tắt, planner xếp hạng các trang đã lưu theo từ khóa và cụm từ trong truy vấn. Bước tổng hợp nhận tối đa năm trang phù hợp trong phạm vi đã chọn. Lỗi truy xuất được trả về dưới dạng lỗi API.

[Điều phối retrieval](../../mora-ai/app/services/chat_service.py) · [Hybrid search và xếp hạng](../../mora-ai/app/services/retrieval_service.py)

## 3. Pipeline metadata xử lý câu trả lời và trích dẫn thế nào?

Router đọc câu hỏi gốc, tối đa 12 tin nhắn cuối và bản tóm tắt nếu có. Router có thể làm rõ truy vấn trong cùng lượt lập kế hoạch. RAG là nhánh mặc định cho câu hỏi học thuật, câu hỏi nối tiếp về tài liệu và lượt có ý định chưa rõ. Router chỉ cho phép hỏi đáp chung khi xác định lượt hỏi không cần căn cứ tài liệu và có một trong ba lý do hợp lệ gồm giao tiếp xã giao, tác vụ độc lập ngoài phạm vi học tập hoặc yêu cầu rõ ràng dùng kiến thức chung. Nếu kết quả định tuyến thiếu lý do hợp lệ hoặc đồng thời báo cần căn cứ tài liệu, Mora chọn RAG.

Trong nhánh RAG, bước tổng hợp nhận câu hỏi gốc, lịch sử, bản tóm tắt và ngữ cảnh theo từng việc tìm. Nếu căn cứ chỉ đủ cho một phần, Mora có thể trả lời phần đó và nêu dữ kiện còn thiếu. Mọi câu trả lời RAG đều qua bước xác minh đoạn trích và trang nguồn, rồi cần Evaluator xác nhận câu trả lời bám nguồn. Khi chưa đạt, Mora thử tổng hợp lại một lần với cùng ngữ cảnh. Các trích dẫn cuối cùng được gom theo tài liệu và trang.

| Tình huống | Kết quả |
| --- | --- |
| Hỏi đáp chung hoặc RAG đạt kiểm định | HTTP 200 với `answerFound=true`, văn bản và danh sách trích dẫn nếu có |
| Thiếu ngữ cảnh, bước tổng hợp báo thiếu dữ kiện hoặc cả hai lượt trượt kiểm định | HTTP 200 với `answerFound=false`, thông báo thiếu căn cứ và danh sách trích dẫn rỗng |
| Phạm vi tài liệu hoặc tham chiếu cần làm rõ (`CLARIFY`) | HTTP 200 với `answerFound=false`, lời nhắc làm rõ và danh sách trích dẫn rỗng |
| Lỗi truy xuất, model hoặc Evaluator trong lượt chat | Lỗi API và giao diện hiển thị thông báo lỗi |

Spring trả `answerFound`, `answer` và `citations` trong `result`. Phản hồi Python còn có `usage` để Spring ghi mức sử dụng AI. Mỗi trích dẫn có số trang, đoạn trích và có thể có mã hoặc tên tài liệu. Benchmark hiện chạy pipeline `legacy` với context trang, độc lập với cờ chat của Spring. [Tổng hợp và kiểm định](../../mora-ai/app/services/chat_service.py) · [Kiểu dữ liệu](../../mora-ai/app/schemas/chat.py)

## 4. Ví dụ minh họa

Tên tệp và số trang bên dưới là giả định.

- **Hỏi từ giáo trình.** An chọn *Hệ điều hành – Chương 5.pdf* và hỏi “Bốn điều kiện để xảy ra deadlock là gì?”. Mora tìm đoạn “Điều kiện xảy ra bế tắc”, tổng hợp, kiểm định rồi trả câu trả lời kèm trích dẫn trang 12.
- **Hỏi nối tiếp.** An hỏi “Điều kiện thứ ba nghĩa là gì?”. Nếu các tin gần nhất đang nói về bế tắc, Mora có thể tìm bằng “Điều kiện thứ ba gây ra bế tắc (deadlock) là gì và có ý nghĩa gì?”. Bước tổng hợp nhận câu hỏi gốc và dùng đoạn tìm được để giải thích điều kiện không thu hồi tài nguyên.
- **Tóm tắt slide.** An chọn *Hệ điều hành – Chương 5.pdf* và hỏi “Tóm tắt slide này giúp tôi”. Mora đọc các trang theo thứ tự để tổng hợp nội dung của cả tệp và dẫn nguồn theo trang. Nếu An chưa chọn tệp và Space có nhiều tài liệu, Mora hỏi lại tệp nào cần tóm tắt.
- **Hỏi khi thiếu nguồn.** An hỏi “Giáo trình có nêu ví dụ deadlock trong cơ sở dữ liệu không?”. Nếu ngữ cảnh chỉ nói về các điều kiện xảy ra bế tắc và không đủ để trả lời, Mora báo thiếu căn cứ trong tài liệu.
- **Chọn nguồn cho câu hỏi nối tiếp.** “Theo giáo trình, điều này nghĩa là gì?” dùng lịch sử để tìm chủ đề và tra tài liệu. “Hãy giải thích điều này bằng kiến thức chung” cho phép Mora dùng kiến thức chung nếu lượt hỏi không đồng thời yêu cầu đối chiếu giáo trình.

## 5. Vòng đời bộ nhớ hội thoại

Lịch sử đi kèm mỗi yêu cầu gồm vai trò và nội dung từng tin. Router và bước tạo câu trả lời đọc các cửa sổ lịch sử tương ứng.

Sau khi lưu câu trả lời, Spring kích hoạt tóm tắt nền khi số tin nhắn của trợ lý trong Space chia hết cho 6. Yêu cầu tóm tắt gồm lịch sử đi kèm lượt hỏi, câu hỏi và phản hồi mới. Lần đầu dùng toàn bộ danh sách đã nhận. Các lần sau dùng bản tóm tắt cũ và tối đa 12 tin cuối. Bản tóm tắt mới được lưu khi tác vụ thành công. [Điều phối chat](../src/main/java/com/mora/backend/service/impl/ChatServiceImpl.java) · [Tác vụ tóm tắt](../src/main/java/com/mora/backend/service/impl/ChatSummaryHelper.java)
