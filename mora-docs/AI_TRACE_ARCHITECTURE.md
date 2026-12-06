# Kiến trúc sơ đồ Luồng AI trong Space

Sơ đồ **Luồng AI** giúp dev lần theo một câu hỏi từ lúc backend nhận yêu cầu đến lúc trình duyệt của người hỏi xác nhận đã nhận phản hồi. Chế độ **Tác vụ** là mặc định. Chuyển sang **Kỹ thuật** để xem các bước bao ngoài, lần gọi model và các mốc bàn giao riêng lẻ.

## 1. Luồng xử lý một câu hỏi

Sơ đồ dưới đây dùng tên các ô trong hai chế độ. Mũi tên mô tả những đường xử lý có thể xảy ra. Khi mở một lượt hỏi trong Space, trace cho biết đường nào đã được chọn và bước đích nào đã chạy.

```mermaid
flowchart TD
    receive["Nhận câu hỏi"] --> billing["Kiểm tra hạn mức"]
    billing -->|Được phép| scope["Phạm vi Space"]
    billing -->|Hết hạn mức| failure["Lượt thất bại"]
    scope --> dispatch["Gửi sang AI"]
    dispatch --> pipeline["Điều phối AI"]
    pipeline --> config["Nạp cấu hình AI"]
    config --> router["Định tuyến câu hỏi"]
    history["Tin nhắn gần đây và bản tóm tắt của Space"] -.-> router
    router -->|Kiến thức chung| general["Soạn kiến thức chung"]
    router -->|Có kế hoạch RAG| scopeCheck["Kiểm tra phạm vi"]
    router -->|Thiếu kế hoạch dùng được| fallback["Tạo kế hoạch dự phòng"]
    fallback --> scopeCheck
    scopeCheck --> search["Tìm theo truy vấn"]
    scopeCheck --> read["Đọc theo phạm vi"]
    scopeCheck -->|Cần làm rõ| clarify["Hỏi lại"]
    search --> hybrid["Hybrid search"]
    search -->|Chỉ mục tắt hoặc kết quả rỗng| markdown["Từ khóa · Markdown"]
    hybrid --> evidence["Đánh giá căn cứ"]
    markdown --> evidence
    read --> evidence
    evidence -->|Cần thêm căn cứ| followUp["Lập vòng tìm tiếp"]
    followUp -->|Có việc tìm tiếp| search
    followUp -->|Có việc đọc tiếp| read
    evidence -->|Đủ căn cứ để soạn| synthesis["Soạn theo nguồn"]
    evidence -->|Thiếu căn cứ hữu ích| insufficient["Thiếu căn cứ"]
    synthesis -->|Có câu trả lời| verify["Xác minh trích dẫn"]
    synthesis -->|Báo thiếu thông tin| insufficient
    verify -->|Trích dẫn hợp lệ| evaluate["Evaluator"]
    verify -->|Còn lượt soạn lại| synthesis
    evaluate -->|Còn lượt soạn lại| synthesis
    verify -->|Hết lượt soạn lại và chưa đạt| insufficient
    evaluate -->|Hết lượt soạn lại và chưa đạt| insufficient
    evaluate -->|Đạt| aiResult["Kết quả AI"]
    general --> aiResult
    clarify --> aiResult
    insufficient --> aiResult
    aiResult --> usage["Ghi mức sử dụng"]
    usage --> save["Lưu kết quả chat"]
    save --> publish["Backend phát tin"]
    publish --> result["Kết quả backend"]
    result -->|Có xác nhận từ trình duyệt| receipt["Giao diện nhận tin"]
```

Sơ đồ trên rút gọn các nhánh để đọc theo nhóm. Trong trace thực tế, **Định tuyến dự phòng** là lần gọi lại model sau lỗi xác thực cấu trúc phản hồi. **Tạo kế hoạch dự phòng** tạo một việc tìm hoặc đọc khi chưa có kế hoạch dùng được, rồi chuyển việc đó vào planner chung. Khi đọc tài liệu, **Định vị đề mục** và **Chọn trang** xuất hiện tùy phạm vi. Lỗi dịch vụ có thể kết thúc lượt tại bước phát sinh lỗi.

[Sơ đồ AI chi tiết và các ví dụ hỏi đáp](./CHATBOT_AI_FLOW.md) · [Kiến trúc chatbot Mora](./CHATBOT_ARCHITECTURE.md)

## 2. Mỗi nhóm nhận gì và ghi gì

| Nhóm | Đầu vào | Tác vụ và dữ liệu cần xem | Bước tiếp theo |
| --- | --- | --- | --- |
| **Tiếp nhận** | Câu hỏi, Space, nguồn tài liệu đã chọn | **Kiểm tra hạn mức** ghi lý do được phép hoặc bị chặn trên trace mới. **Phạm vi Space** xác định các tài liệu được phép dùng. **Gửi sang AI** đo thời gian từ khi backend gửi yêu cầu đến khi nhận phản hồi. | Nạp cấu hình và định tuyến khi lượt được phép tiếp tục. |
| **Định tuyến** | Câu hỏi, lịch sử gần đây, tóm tắt hội thoại và danh sách tài liệu hợp lệ | **Router** quyết định ý định và phạm vi. **Model định tuyến** ghi lần gọi model, model được dùng và ý định model trả về nếu có. Một kế hoạch tìm căn cứ có thể chứa việc tìm chi tiết hoặc đọc theo phạm vi. | Soạn kiến thức chung hoặc thực thi kế hoạch RAG. |
| **Tìm theo truy vấn** | Truy vấn và ID tài liệu được phép | Khi dùng chỉ mục, xem các bước **Embedding**, **Dense · Qdrant**, **Từ khóa · BM25**, **Hợp nhất RRF**, **Xếp hạng lại** và **Chọn đoạn**. Khi dùng Markdown, xem số nguồn và phần trích từ các trang đã lưu nếu trace có ghi. | Gom bằng chứng để đánh giá và soạn câu trả lời. |
| **Đọc và gom căn cứ** | Phạm vi tệp, trang hoặc đề mục, cùng mục tiêu cần đọc | Phạm vi ngắn có thể chuyển văn bản trực tiếp. Phạm vi dài có thể chia nhóm, trích xuất rồi xác minh đoạn nguồn. Xem vòng truy xuất, giới hạn phát sinh và lý do gọi thêm việc tìm nếu có. | Tìm tiếp, soạn theo nguồn, hỏi lại hoặc báo thiếu căn cứ. |
| **Soạn và kiểm định** | Câu hỏi và căn cứ đã thu thập, hoặc hội thoại cho nhánh kiến thức chung | Với RAG, **Soạn theo nguồn** tạo câu trả lời và trích dẫn, **Xác minh trích dẫn** kiểm tra tệp, trang và đoạn trích, rồi **Evaluator** kiểm tra mức độ bám nguồn. Khi cần thử lại, xem số lần và lý do ở trace. | Trả câu đã qua kiểm định, câu hỏi làm rõ hoặc thông báo thiếu căn cứ. |
| **Kết quả** | Phản hồi từ dịch vụ AI và dữ liệu sử dụng đã ghi nhận | Phân biệt **Ghi mức sử dụng**, **Lưu kết quả chat**, **Backend phát tin** và **Giao diện nhận tin**. **Lên lịch tóm tắt** ghi việc lên lịch tác vụ nền khi đạt điều kiện. | Kết thúc lượt backend và ghi nhận xác nhận từ trình duyệt nếu có. |

## 3. Cách đọc trace trên giao diện

### Câu hỏi gốc, lịch sử và truy vấn tìm nguồn

Backend chuyển câu hỏi hiện tại, lịch sử do giao diện gửi và bản tóm tắt đã lưu của Space sang dịch vụ AI. Router, bước soạn kiến thức chung và bước soạn theo nguồn đều dùng tối đa 12 tin nhắn cuối trong lịch sử nhận được. Đường chấm từ lịch sử vào Router trong Mermaid biểu thị dữ liệu đầu vào.

Việc làm rõ câu hỏi nối tiếp diễn ra **bên trong Router**. Chẳng hạn, khi người dùng vừa hỏi về NUMA rồi nói “Tóm tắt mục trên”, Router có thể dùng lịch sử để lập việc đọc đề mục NUMA. Với câu hỏi cần tìm chi tiết, Router có thể tạo các truy vấn theo từng ý cần căn cứ. Khi phải tạo kế hoạch dự phòng, hệ thống ưu tiên `resolved_query` nếu Router đã làm rõ tham chiếu, rồi dùng câu hỏi gốc khi trường này trống. Bước soạn vẫn nhận câu hỏi gốc để trả lời đúng yêu cầu của người dùng.

Trên web, **Định tuyến câu hỏi** cho thấy câu hỏi gốc, ý định và phạm vi được ghi. Xem **Kế hoạch RAG** trong chế độ **Kỹ thuật** để đọc các truy vấn của kế hoạch, hoặc xem **Tìm theo truy vấn** và **Đọc theo phạm vi** để biết việc nào đã thực thi. Trace của Router ghi các trường chọn lọc như câu hỏi và ID tài liệu. Lịch sử, bản tóm tắt và `resolved_query` không được ghi thành các trường riêng ở ô này.

[Chuẩn bị đầu vào ở backend](../src/main/java/com/mora/backend/service/impl/ChatServiceImpl.java) · [Định tuyến và soạn câu trả lời](../../mora-ai/app/services/chat_service.py)

### Trạng thái và dữ liệu từng bước

- **Tác vụ** gộp **Router** và **Model định tuyến** thành ô **Định tuyến câu hỏi**. Panel bên phải hiện từng sự kiện của cả hai bước. Thời gian các khối **Gửi sang AI** và **Điều phối AI** xuất hiện phía trên sơ đồ. Có thể bấm vào thời gian hoặc thông báo lỗi để mở sự kiện tương ứng.
- **Kỹ thuật** hiển thị các ô và mốc riêng lẻ, gồm các bước truy xuất cũ nếu lượt đang xem từng ghi chúng. Danh sách **Sự kiện theo thứ tự** cho phép mở đúng lần thực thi và tua đến thời điểm của sự kiện.
- **Lần 1** là số thứ tự của một lần thực thi thuộc từng bước. **Model định tuyến · Lần 1 · Router** là lần gọi model đầu tiên có Router làm bước cha. Dòng **Chọn nhánh → Model định tuyến** ghi việc Router gọi model. Dòng **Chọn nhánh → Kế hoạch RAG** ghi quyết định xử lý sau khi định tuyến.
- **Input** và **Output** xuất hiện khi sự kiện bắt đầu hoặc hoàn tất có dữ liệu được ghi. Một ô có thể chỉ hiện **Hoàn tất**, thời gian và bước tiếp theo. Các trường JSON trong panel là dữ liệu đã được chọn để lưu trong trace.
- **Nét đứt màu hổ phách** cho biết đã ghi nhận lựa chọn nhánh. **Nét liền xanh** cho biết trace có sự kiện xác nhận đúng lần thực thi của bước đích. Khi một cạnh trong chế độ Tác vụ đi qua nhiều bước đã gộp, từng chuyển tiếp phải có đủ bằng chứng để cạnh chuyển xanh. Trace cũ, dữ liệu đến muộn hoặc trace bị cắt có thể thiếu một phần bằng chứng.
- Dùng **Vòng truy xuất** để xem từng vòng, hoặc dùng thanh thời gian để xem trạng thái ở từng thời điểm. Khi tìm lỗi, bắt đầu từ ô **Lỗi** hoặc **Đã chuyển dự phòng** rồi kiểm tra đầu vào, lý do và sự kiện kế tiếp.

[Thành phần giao diện Luồng AI](../../mora-frontend/src/features/chat/components/ai-trace/AiTracePanel.tsx) · [Quy tắc hiển thị cạnh](../../mora-frontend/src/features/chat/components/ai-trace/trace-view.ts)

## 4. Ví dụ khoanh vùng khi debug

- **Định tuyến chậm.** Trong trace của câu “Mục tiêu của hệ điều hành”, Router mất **24,5 giây** và Model định tuyến mất **24,4 giây**. Thời gian gọi model nằm trong thời gian Router. Khi phân tích độ trễ của lượt, ưu tiên kiểm tra lần gọi model này và đọc riêng thời gian các bước soạn, truy xuất hoặc kiểm định.
- **Thiếu đoạn nguồn.** Nếu câu hỏi đã vào RAG mà phản hồi báo thiếu căn cứ, xem ID tài liệu ở **Phạm vi Space** và **Kiểm tra phạm vi**, rồi kiểm tra truy vấn, nhánh hybrid hay Markdown và các nguồn tìm được. Nếu đã có nguồn mà câu trả lời vẫn bị loại, xem **Xác minh trích dẫn** và **Evaluator** để biết khâu nào yêu cầu soạn lại.
- **Tin đã lưu nhưng trình duyệt chưa có xác nhận.** Khi **Lưu kết quả chat** hoàn tất, xem **Backend phát tin** để kiểm tra việc phát qua WebSocket. Nếu **Giao diện nhận tin** còn thiếu, trace chưa có báo nhận từ trình duyệt người hỏi. Báo nhận cũng có thể đến sau khi giao diện tải lịch sử.

## 5. Sự kiện đi vào sơ đồ như thế nào

Spring tạo trace theo mã lượt hỏi khi Space bật theo dõi. Backend ghi các mốc của mình, dịch vụ AI gửi các sự kiện xử lý vào cùng trace, và frontend tải trace theo mã lượt hỏi. Khi nhận phản hồi qua WebSocket hoặc tải lịch sử, frontend có thể gửi xác nhận cho bước **Giao diện nhận tin**.

Mỗi sự kiện có số thứ tự, ID bước và ID lần thực thi. Sự kiện rẽ nhánh có thể kèm ID lần thực thi đích. Frontend dùng các ID này để dựng đường đi và phát lại. Hai chế độ dùng chung dữ liệu đã lưu, nên có thể mở trace cũ trong **Kỹ thuật** khi cần xem các mốc từng tồn tại.

[Ghi và lưu trace ở Spring](../src/main/java/com/mora/backend/service/AiTraceStore.java) · [API trace của Space](../src/main/java/com/mora/backend/controller/AiTraceController.java) · [Phát sự kiện từ dịch vụ AI](../../mora-ai/app/core/chat_trace.py)
