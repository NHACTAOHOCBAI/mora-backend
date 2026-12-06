# Luồng AI của chatbot Mora

Tài liệu theo dõi một lượt hỏi từ lúc `POST /api/chat` nhận câu hỏi, lịch sử và phạm vi nguồn đến lúc trả kết quả. Các mã ô trong sơ đồ tương ứng với các hàng trong bảng input/output.

## 1. Sơ đồ tổng quan

```mermaid
flowchart TD
    A1["A1 · Chuẩn hóa request<br/>Câu hỏi, lịch sử, nguồn → dữ liệu lượt hỏi"] --> A2["A2 · Router<br/>Dữ liệu lượt hỏi → ý định, phạm vi, kế hoạch"]
    A2 -->|GENERAL| A3["A3 · Soạn trực tiếp<br/>Câu hỏi và lịch sử → câu trả lời"]
    A2 -->|RAG| A4["A4 · Luồng RAG<br/>Kế hoạch và nguồn → kết quả có căn cứ hoặc thông báo"]
    A3 --> A5["A5 · Đóng gói<br/>Kết quả và mức sử dụng → JSON HTTP 200"]
    A4 --> A5
    A2 -.->|Lỗi dịch vụ AI| A6["A6 · Phản hồi lỗi<br/>Lỗi nội bộ → thông báo HTTP 503"]
    A3 -.-> A6
    A4 -.-> A6
```

| Ô | Input | Xử lý | Output |
|---|---|---|---|
| **A1** | `question`, `history` gồm `sender` và `text`, `chat_summary`, `space_id`, `document_ids`, `document_names`, `document_scope_explicit`, `context` | Chuẩn hóa dữ liệu lượt hỏi và dựng danh sách nguồn từ phạm vi Spring đã cấp. Mỗi mục `context` có số trang và văn bản, có thể có mã tệp, tên tệp hoặc đường dẫn đề mục. | Câu hỏi, lịch sử, bản tóm tắt, danh sách tệp hợp lệ và Markdown theo trang. |
| **A2** | Câu hỏi, tối đa 12 tin gần nhất, bản tóm tắt và tên tài liệu hợp lệ | Phân biệt hỏi đáp chung với hỏi dựa trên tài liệu. Router có thể chọn `GENERAL` cho giao tiếp xã giao, tác vụ độc lập ngoài học tập hoặc yêu cầu rõ ràng dùng kiến thức chung. Câu hỏi học thuật và ý định chưa rõ mặc định đi vào `RAG`. | `intent`; với `RAG` có `document_scope`, `evidence_plan` nếu hợp lệ và yêu cầu làm rõ nếu cần. |
| **A3** | Câu hỏi, lịch sử và bản tóm tắt | Gọi model chat để soạn phản hồi trực tiếp. | Văn bản câu trả lời, danh sách trích dẫn rỗng. |
| **A4** | Câu hỏi, phạm vi, kế hoạch và Markdown | Thực hiện các bước **R1–R9** bên dưới. | Câu trả lời có căn cứ, câu hỏi làm rõ hoặc thông báo thiếu căn cứ. |
| **A5** | Kết quả từ A3 hoặc A4, trích dẫn và mức sử dụng AI đã thu thập | Gộp các trích dẫn trùng theo tài liệu và trang. | HTTP 200 với `answerFound`, `answer`, `citations`, `usage`. `answerFound=true` cho hỏi đáp chung hoặc phần trả lời RAG đã qua kiểm định. |
| **A6** | Lỗi cấu hình AI hoặc lỗi thoát ra khỏi luồng chat | API chuyển lỗi thành thông báo an toàn cho người dùng. | HTTP 503 với `detail`. |

[Định dạng request và response](../../mora-ai/app/schemas/chat.py) · [API chat](../../mora-ai/app/api/v1/endpoints/chat.py) · [Điều phối AI](../../mora-ai/app/services/chat_service.py)

## 2. Sơ đồ RAG chi tiết

```mermaid
flowchart TD
    Router{"Có kế hoạch dùng được?"}
    R1["R1 · Kiểm tra kế hoạch và phạm vi<br/>Kế hoạch → thao tác được phép"]
    R2["R2 · Tìm đoạn<br/>Truy vấn và tệp → các đoạn có nguồn"]
    R3["R3 · Đọc theo phạm vi<br/>Tệp, trang hoặc đề mục → văn bản có nguồn"]
    R4["R4 · Tạo kế hoạch dự phòng<br/>Phạm vi router → việc tìm hoặc đọc"]
    R5{"R5 · Xem lại căn cứ<br/>Nguồn và phần thiếu → bước kế tiếp"}
    R6["R6 · Soạn câu trả lời<br/>Câu hỏi và căn cứ → văn bản + trích dẫn"]
    R7{"R7 · Xác minh trích dẫn<br/>Đoạn trích và trang → trích dẫn hợp lệ"}
    R8{"R8 · Evaluator<br/>Câu trả lời và nguồn → kết quả kiểm định"}
    R9["R9 · Kết quả RAG<br/>Câu trả lời, hỏi lại hoặc báo thiếu căn cứ"]

    R1 -->|Tìm chi tiết| R2
    R1 -->|Cần bao quát| R3
    Router -->|Có| R1
    Router -->|Thiếu hoặc không hợp lệ| R4
    R4 -->|Kế hoạch dự phòng| R1
    R1 -->|Cần làm rõ| R9
    R2 -->|Hybrid hoặc xếp hạng trang đã lưu| R5
    R3 -->|Trang hoặc trích đoạn theo nhóm| R5
    R5 -->|Cần tìm tiếp và còn ngân sách| R1
    R5 -->|Có căn cứ hữu ích| R6
    R5 -->|Thiếu căn cứ hoặc cần làm rõ| R9
    R6 -->|Có thông tin để trả lời| R7
    R6 -->|Thiếu thông tin| R9
    R7 -->|Đạt| R8
    R7 -->|Còn lần soạn lại| R6
    R7 -->|Hết lần soạn lại| R9
    R8 -->|Đạt hoặc hết lần soạn lại| R9
    R8 -->|Chưa đạt và còn lần soạn lại| R6
```

| Ô | Input | Xử lý | Output |
|---|---|---|---|
| **R1** | `document_scope`, danh sách nguồn được phép, kế hoạch gồm các việc `search` hoặc `read` | Xác nhận tên tệp, phạm vi đọc và đề mục. Câu hỏi chi tiết có đối tượng rõ dùng nguồn đã chọn dù thiếu tên tệp trong câu hỏi. Khi đọc một đề mục, tìm heading tương ứng trong Markdown và đọc đến heading ngang cấp hoặc cao hơn. | Các thao tác được phép hoặc yêu cầu làm rõ. |
| **R2** | Truy vấn, Space và ID các tệp hợp lệ | Tìm hybrid theo nghĩa và từ khóa, rồi xếp hạng lại. Nếu chỉ mục tắt hoặc trả rỗng, xếp hạng các trang đã lưu bằng từ khóa và cụm từ, lấy tối đa 5 trang. | Các đoạn hoặc trang gồm `documentId`, `documentName`, `pageNumber`, `text` và mục tiêu tìm `evidenceTask`. |
| **R3** | Tệp, đề mục hoặc khoảng trang và mục tiêu đọc | Đọc tuần tự. Phạm vi ngắn đưa trực tiếp vào ngữ cảnh. Phạm vi dài chia nhóm tối đa 12.000 ký tự, với tổng tối đa 12 nhóm cho cả kế hoạch. Đối chiếu trích đoạn với văn bản và trang gốc. | Các trang hoặc trích đoạn đã xác minh, kèm giới hạn nếu chưa đọc đủ, chưa trích đủ hoặc chưa xác định được ranh giới đề mục. |
| **R4** | Phạm vi router, câu hỏi gốc và truy vấn đã làm rõ nếu có | Tạo một việc tìm cho câu hỏi chi tiết hoặc một việc đọc cho tổng quan và phạm vi trang. Nếu Router xác định chủ đề mơ hồ, tạo yêu cầu làm rõ. | Kế hoạch dự phòng chuyển vào R1. |
| **R5** | Nguồn theo từng việc tìm, phần còn thiếu và ngân sách còn lại | Nếu đã có căn cứ ban đầu nhưng cần tìm tiếp, planner có thể dùng kết quả đó để lập vòng cuối. Tối đa **hai vòng**, mỗi vòng **bốn thao tác**. | Việc tìm bổ sung, căn cứ để soạn, hoặc thông báo thiếu căn cứ hay cần làm rõ. |
| **R6** | Câu hỏi, hội thoại, căn cứ và ghi chú giới hạn | Tổng hợp phần có căn cứ và nêu phần thiếu nếu chỉ trả lời được một phần. | `answer`, `citations`, `hasSufficientInfo`. Trích dẫn gồm tệp, số trang vật lý và đoạn trích. |
| **R7** | Trích dẫn do model tạo và ngữ cảnh thực sự dùng để soạn | Kiểm tra đoạn trích có trong nguồn của đúng tệp và trang cho mọi câu trả lời RAG. | Các trích dẫn hợp lệ hoặc yêu cầu soạn lại nếu chưa đạt điều kiện xác minh. |
| **R8** | Câu trả lời và ngữ cảnh | Model trả `is_faithful`, `score` và `hallucinations`. Câu trả lời RAG phải đạt `is_faithful=true`. R7 và R8 dùng chung ngân sách tối đa **một lần soạn lại**. | Câu trả lời được duyệt, yêu cầu soạn lại, hoặc thông báo thiếu căn cứ nếu hết lượt. Lỗi dịch vụ chuyển A6. |
| **R9** | Câu trả lời đã duyệt hoặc lý do dừng | Giữ câu trả lời một phần nếu phần đó hữu ích và qua kiểm định. Khi cần làm rõ, hết lượt kiểm định hoặc không có căn cứ, dùng thông báo phù hợp. | Câu trả lời và trích dẫn, hoặc thông báo với `answerFound=false` và trích dẫn rỗng. Chuyển A5 để đóng gói. |

Trong sơ đồ Luồng AI, các bước gắn nhãn **Luồng cũ** xuất hiện khi trace đã lưu ghi nhận bước đó. **Định tuyến dự phòng** là lần gọi lại Router khi phản hồi sai định dạng. **Tạo kế hoạch dự phòng** tạo đầu vào cho planner khi Router chưa có kế hoạch dùng được.

[Kế hoạch và thực thi](../../mora-ai/app/services/evidence_plan.py) · [Chọn trang và xác minh đoạn trích](../../mora-ai/app/services/document_context.py)

## 3. Nguồn đầu vào của RAG

```mermaid
flowchart LR
    D1["D1 · PDF → ảnh PNG theo trang"] --> D2["D2 · Ảnh trang → Markdown có số trang"]
    D2 --> D3["D3 · Markdown → lưu theo trang + lập chỉ mục"]
```

| Ô | Input | Output |
|---|---|---|
| **D1** | Tệp PDF mới tải | Ảnh PNG của từng trang vật lý. |
| **D2** | Ảnh trang và chỉ dẫn trích xuất | `{pageNumber, text}`, với `text` là Markdown. Có thể chứa mô tả hình được gắn nhãn và dấu hiệu nội dung khó đọc. |
| **D3** | Markdown theo thứ tự trang và thông tin tệp | Văn bản theo trang cho đọc phạm vi và truy xuất dự phòng, cùng các đoạn được lập chỉ mục cho hybrid search. |

[Parser PDF](../../mora-ai/app/services/parser_service.py) · [Chia đoạn](../../mora-ai/app/services/chunking_service.py) · [Lập chỉ mục](../../mora-ai/app/api/v1/endpoints/index.py)

## 4. Ví dụ đi qua từng ô

**Câu hỏi:** “Hệ điều hành làm gì để lưu trạng thái CPU khi xử lý ngắt?”. Ví dụ dùng Space `10`, tài liệu `60` và số trang vật lý `9`. Dữ liệu dưới đây minh họa đường đi dự kiến, không phải bản ghi của một lần gọi model.

| Ô đã đi qua | Input → output minh họa |
|---|---|
| **A1** | Câu hỏi + `space_id=10` + `document_ids=[60]` + Markdown đã lưu → phạm vi gồm `[BHT CNPM] HDH _Chuong1-2.pdf`. |
| **A2** | Câu hỏi và phạm vi → `RAG`, `targeted`, một việc `search` về lưu trạng thái CPU khi xử lý ngắt. |
| **A4 / R1** | Kế hoạch và ID nguồn được chọn → cho phép tìm trong tệp `60`, không cần hỏi tên tệp. |
| **R2** | Truy vấn và tệp `60` → đoạn ở trang `9` nếu hybrid tìm thấy. Khi chỉ mục tắt hoặc trả rỗng, xếp hạng Markdown của tệp `60` theo truy vấn để lấy trang phù hợp. |
| **R5** | Căn cứ ở trang `9` về thanh ghi và bộ đếm chương trình → chuyển thẳng sang soạn. |
| **R6** | Câu hỏi và đoạn nguồn → câu trả lời “Hệ điều hành lưu các thanh ghi và bộ đếm chương trình của CPU khi xử lý ngắt”, kèm đoạn trích từ tệp `60`, trang `9`. |
| **R7 / R8** | Trích dẫn có đúng đoạn văn và số trang → giữ trích dẫn. Nội dung trả lời bám nguồn → Evaluator chấp nhận. |
| **R9 / A5** | Kết quả đã duyệt → HTTP 200, `answerFound=true`, `answer`, trích dẫn có `documentId=60` và `pageNumber=9`, cùng `usage`. |

## 5. Ví dụ thực tế cho các luồng chính

Các câu hỏi RAG dưới đây dùng nội dung đã đối chiếu trong Space **Benchmark: Hệ điều hành — RAG baseline v1**. Số trang là số trang trong PDF viewer. Câu trả lời và dữ liệu trung gian minh họa kết quả mong đợi.

### Hỏi đáp chung

- **Input:** “Giải thích bằng kiến thức chung vì sao máy tính cần hệ điều hành.”
- **A2 → A3:** Router chọn `GENERAL` vì người dùng yêu cầu rõ kiến thức chung. Bước soạn nhận câu hỏi và hội thoại.
- **Output người dùng thấy:** “Hệ điều hành quản lý CPU, bộ nhớ và thiết bị, đồng thời cung cấp môi trường để ứng dụng chạy.” Phản hồi có `answerFound=true` và `citations=[]`.

### So sánh hai khái niệm ở hai tệp

- **Input:** Chọn `Chuong1-4.pdf` và `Chuong1-5.pdf`, rồi hỏi “SMP và gom cụm đối xứng tổ chức thành phần xử lý và chia sẻ tài nguyên như thế nào?”.
- **A2 → R2:** Kế hoạch có hai việc `search`. Việc tìm SMP lấy nguồn ở tệp `62`, trang 7. Việc tìm gom cụm lấy nguồn ở tệp `65`, trang 1–2. Hai nhóm nguồn được giữ riêng theo `evidenceTask`.
- **R6 → R8 → A5:** Bước soạn đối chiếu hai nhóm, rồi hệ thống kiểm tra trích dẫn và nội dung. Kết quả có thể là “Trong SMP, các bộ xử lý truy cập bộ nhớ chính chung. Trong gom cụm đối xứng, nhiều nút cùng chạy ứng dụng và giám sát nhau. Chúng thường chia sẻ lưu trữ qua SAN.” Phản hồi dẫn nguồn từ cả hai tệp.

### Tìm danh sách rồi mới giải thích từng mục

- **Input:** Chọn `Chuong1-5.pdf`, rồi hỏi “Slide trình bày những kiểu tổ chức thực thi chương trình nào? Giải thích mỗi kiểu dựa trên cách CPU chạy hoặc chuyển giữa các công việc.”
- **A2 → R2 → R5:** Vòng đầu có thể tìm danh sách ở trang 4, gồm **đơn chương, đa chương, đa nhiệm**. Nếu đoạn nguồn chưa giải thích đủ, planner dùng các tên đã tìm được để lập ba truy vấn cho vòng cuối.
- **R2 → R6 → A5:** Các nguồn trang 6, 8 và 10 lần lượt hỗ trợ ba ý. Kết quả mong đợi là “Đơn chương nạp một công việc vào bộ nhớ mỗi lúc. Đa chương chuyển sang công việc khác khi công việc hiện tại phải chờ, chẳng hạn chờ I/O. Đa nhiệm chuyển giữa các công việc thường xuyên hơn để người dùng có thể tương tác khi chúng chạy.”

### Tổng hợp theo phạm vi slide

- **Input:** Chọn `Chuong1-4.pdf`, rồi hỏi “Tổng hợp phần đa bộ xử lý trong các trang 6–9, nêu từng kiến trúc hoặc thiết kế minh họa.”
- **A2 → R1 → R3:** Router lập việc `read` với phạm vi trang 6–9. Bước đọc chuyển nội dung theo thứ tự, cùng số trang vật lý, sang bước soạn. Với phạm vi dài hơn, R3 chia nhóm liên tiếp để xử lý.
- **R6 → A5:** Mora nêu bối cảnh đa bộ xử lý ở trang 6, **SMP** ở trang 7, **thiết kế lõi kép** ở trang 8 và **NUMA** ở trang 9. Dấu hiệu đạt là phần tổng hợp có NUMA ở cuối khoảng trang và dẫn nguồn tương ứng. Nếu đọc thiếu một phần, Mora nói rõ phạm vi đã dùng.

### Tóm tắt mục từ lượt trước

- **Input:** Chọn `Chuong1-4.pdf` và gửi hai tin liền nhau. Tin đầu là “Giải thích mục Hệ thống NUMA trong slide này”. Tin sau là “Tóm tắt mục trên trong hai ý”.
- **A2 → R1 → R3:** “Mục trên” được giải thành **Hệ thống NUMA** từ hội thoại. Việc `read` dùng `section` tương ứng. Hệ thống tìm heading trong Markdown và lấy phần thuộc đề mục đó.
- **Output người dùng thấy:** “NUMA tổ chức bộ nhớ theo các nút. Các nút kết nối qua mạng liên kết, cho phép CPU truy cập bộ nhớ ở nút khác.” Trích dẫn trỏ đến trang 9 của tệp `62`. Nếu còn nhiều mục có thể khớp với lịch sử, Mora hỏi lại tên mục.

### Hỏi lại phạm vi, trả lời một phần và báo lỗi

| Tình huống | Input | Output mong đợi |
|---|---|---|
| **Chưa xác định được tệp · R1 → R9 → A5** | Để nguồn là **Tất cả tài liệu** và hỏi “Tóm tắt slide này” trong một lượt chưa có tệp được nhắc tới. | “Bạn chọn hoặc nêu tên tài liệu muốn mình đọc nhé.” HTTP 200, `answerFound=false`, `citations=[]`. |
| **Có căn cứ cho một phần · R6 → R8 → A5** | “Chỉ dựa vào `Chuong1-4.pdf`, NUMA nhanh hơn SMP bao nhiêu phần trăm? Nếu thiếu số liệu, hãy nêu khác biệt về bố trí bộ nhớ.” | Báo chưa đủ số liệu để tính phần trăm, rồi giải thích bộ nhớ chính chung của SMP và bố trí bộ nhớ theo nút của NUMA. Dẫn trang 7 và 9. Phần có căn cứ đã qua kiểm định vẫn trả `answerFound=true`. |
| **Lỗi dịch vụ · A6** | Cuộc gọi model bị timeout và lỗi thoát khỏi luồng chat trước khi có kết quả. | HTTP 503 với trường `detail` mô tả lỗi dịch vụ AI. Đây là đường ra ở tầng API. |

## 6. Đọc sơ đồ Luồng AI khi debug

- **Nét đứt màu hổ phách** cho biết backend đã ghi quyết định rẽ nhánh. Cạnh chuyển thành **nét liền xanh** khi có sự kiện của đúng lần thực thi ở ô đích. Với trace cũ thiếu mã lần thực thi đích, sơ đồ chỉ thể hiện quyết định đã ghi được.
- **Toàn lượt** cho thấy các nhánh đã ghi nhận của cả câu hỏi. Chọn một vòng hoặc một lần thực thi để xem riêng truy vấn, đoạn nguồn và bước con. Nếu planner cân nhắc tìm tiếp nhưng trả danh sách việc rỗng, ô **Bắt đầu vòng hai** sẽ không sáng.
- **Kết quả AI**, **Ghi mức sử dụng**, **Lưu kết quả chat**, **Backend phát tin** và **Giao diện nhận tin** là các mốc riêng. Sơ đồ chỉ xác nhận mốc cuối khi nhận báo cáo từ giao diện của người hỏi qua WebSocket hoặc sau khi tải lịch sử. Thời gian có nhãn **tổng** có thể bao gồm các bước con, nên không cộng các thời lượng này với nhau.
- Khi trace báo thiếu, bị cắt hoặc chưa xác định được độ đầy đủ, dùng phần đã ghi nhận để khoanh vùng. Một ô chưa có sự kiện trong trường hợp đó chưa đủ để kết luận bước bị bỏ qua.

[Kiến trúc chatbot và các thành phần ngoài dịch vụ AI](./CHATBOT_ARCHITECTURE.md)
