# Kiến trúc chatbot Mora hiện tại

Mora là trợ lý học tập có thể trả lời dựa trên tài liệu trong Space hoặc dùng kiến thức chung. Chất lượng của một lượt hỏi phụ thuộc vào hai dạng ngữ cảnh: **ngữ cảnh hội thoại** giúp hiểu người học đang nhắc tới điều gì, còn **ngữ cảnh tài liệu** cung cấp căn cứ cho câu trả lời và trích dẫn.

## 1. Chatbot nhận gì và chọn cách trả lời ra sao?

Một lượt hỏi đưa vào chatbot câu hỏi hiện tại, lịch sử hội thoại, phạm vi tài liệu đủ điều kiện trong Space và nội dung theo trang của các tài liệu đó. Chatbot trả về văn bản và danh sách nguồn nếu có. Khi người học không chọn tài liệu cụ thể, phạm vi mặc định là toàn bộ tài liệu đã sẵn sàng trong Space.

Trong luồng trả từng phần, danh sách tài liệu quyết định nhánh xử lý. Có tài liệu thì chatbot tìm căn cứ trong phạm vi đó. Danh sách rỗng thì chatbot trả lời bằng kiến thức chung.

```mermaid
flowchart TD
    Q["Câu hỏi, lịch sử gần nhất và phạm vi tài liệu"] --> D{"Có tài liệu đủ điều kiện?"}
    D -->|Có| W["Chuẩn bị truy vấn từ câu hỏi và lịch sử khi cần"]
    W --> R["Tìm đoạn liên quan hoặc dùng nội dung theo trang"]
    D -->|Không| G["Tạo câu trả lời bằng kiến thức chung"]
    R --> C{"Có ngữ cảnh tài liệu?"}
    C -->|Có| A["Phát văn bản dựa trên tài liệu"]
    C -->|Không| F["Báo thiếu nguồn rồi dùng kiến thức chung"]
    A --> T["Tạo danh sách trích dẫn từ câu trả lời và ngữ cảnh"]
    G --> O["Kết thúc lượt trả lời"]
    F --> O
    T --> O
```

Sơ đồ mô tả đường xử lý thông thường. Nếu thao tác truy xuất phát sinh lỗi, chatbot báo lỗi cho lượt hỏi. [Luồng tạo câu trả lời](../../mora-ai/app/services/chat_service.py)

## 2. Chatbot tìm căn cứ trong tài liệu như thế nào?

### Hai giai đoạn xử lý

Mora chuẩn bị tài liệu trước khi có câu hỏi. Giai đoạn này biến nội dung theo trang thành các đoạn có thể tìm kiếm và giữ liên kết với nguồn. Khi có câu hỏi, chatbot chỉ cần chọn đoạn trong phạm vi đã xác định, sau đó kết hợp chúng với lịch sử để tạo câu trả lời. Hai giai đoạn nối với nhau qua chỉ mục và bản nội dung theo trang dự phòng.

```mermaid
flowchart LR
    P["Nội dung theo trang"] --> X["Tách đoạn và gắn thông tin nguồn"]
    X --> I["Chỉ mục tìm theo nghĩa và từ khóa"]
    Q["Câu hỏi hiện tại"] --> W["Viết lại truy vấn khi cần"]
    H["Lịch sử gần nhất"] --> W
    W --> R["Truy xuất và chọn đoạn"]
    D["Phạm vi tài liệu"] --> R
    I --> R
    R --> C["Ngữ cảnh tài liệu"]
    P -->|Dự phòng| C
    C --> S["Sinh câu trả lời"]
    H --> S
    Q --> S
    C --> T["Lấy trích dẫn"]
    S --> T
```

### Chuẩn bị nguồn có thể tìm kiếm

Nội dung trích xuất từ tài liệu được lưu theo trang. Khi lập chỉ mục, chatbot chia nội dung thành các đoạn theo cấu trúc tài liệu. Mỗi đoạn giữ thông tin về tài liệu và số trang, cùng đường dẫn đề mục khi có. Đề mục giúp đoạn văn giữ được nghĩa khi tách khỏi phần còn lại của chương. Số trang giúp liên hệ đoạn đó với nguồn gốc khi trích dẫn. [Lập chỉ mục](../../mora-ai/app/api/v1/endpoints/index.py) · [Chia đoạn](../../mora-ai/app/services/chunking_service.py)

### Chọn đoạn cho câu hỏi hiện tại

1. **Chuẩn bị truy vấn.** Khi có thể tìm trên chỉ mục và câu hỏi có dấu hiệu nối tiếp, chatbot dùng tối đa 6 tin gần nhất, mỗi tin tối đa 1.000 ký tự, để bổ sung chủ đề còn thiếu. Nếu tin cuối của người dùng lặp lại câu hỏi hiện tại, chatbot bỏ tin đó khỏi lịch sử dùng để viết lại. Câu hỏi độc lập hoặc thiếu lịch sử được tìm nguyên văn. Khi tham chiếu mơ hồ, model lỗi, trả rỗng hoặc quá thời hạn 2 giây, chatbot tiếp tục tìm bằng câu hỏi gốc.
2. **Tìm theo ý nghĩa và theo từ khóa.** Tìm theo ý nghĩa giúp nối những cách diễn đạt gần nhau, chẳng hạn “deadlock” và “bế tắc”. Tìm theo từ khóa giúp giữ các đoạn chứa thuật ngữ hoặc cụm từ cụ thể. Cả hai dùng cùng truy vấn trong phạm vi Space và tài liệu đã xác định.
3. **Hợp nhất và xếp hạng.** Chatbot hợp nhất hai danh sách theo thứ hạng, rồi dùng cùng truy vấn để xếp hạng lại các ứng viên. Nếu bước xếp hạng bổ sung không khả dụng hoặc gặp lỗi, chatbot dùng thứ tự sau khi hợp nhất.
4. **Dùng nội dung theo trang khi cần.** Nếu chỉ mục không trả về đoạn nào hoặc tìm kiếm theo chỉ mục đang tắt, chatbot dùng nội dung theo trang đã nhận trong yêu cầu. Một lỗi phát sinh trong quá trình truy xuất được báo thành lỗi AI.

Trong luồng trả từng phần, trạng thái `retrieving` bao gồm cả thời gian chuẩn bị truy vấn. Mức sử dụng AI của bước viết lại được ghi dưới tên `rag_query_rewrite`.

[Truy xuất và xếp hạng](../../mora-ai/app/services/retrieval_service.py) · [Chọn nguồn ngữ cảnh](../../mora-ai/app/services/chat_service.py)

### Từ danh sách ứng viên đến ngữ cảnh cuối

Hai cách tìm kiếm có thể trả về cùng một đoạn và dùng thang điểm khác nhau. Mora hợp nhất theo **vị trí trong từng danh sách**. Một đoạn đứng cao ở cả hai danh sách được cộng điểm từ cả hai lần xuất hiện. Với cấu hình mặc định, mỗi cách tìm trả tối đa 20 ứng viên. Bước hợp nhất giữ tối đa 20 đoạn, sau đó bước xếp hạng lại chọn tối đa 5 đoạn để đưa vào ngữ cảnh. Khi dùng bản nội dung theo trang dự phòng, dịch vụ trả danh sách trang đã nhận, ngoài quy trình chọn 5 đoạn của chỉ mục.

Ví dụ, một đoạn định nghĩa *bế tắc* có thể đứng đầu danh sách theo ý nghĩa. Một đoạn chứa nguyên cụm *deadlock* và liệt kê bốn điều kiện có thể đứng đầu danh sách từ khóa. Cả hai có cơ hội lọt vào tập ứng viên. Bước xếp hạng lại có thể ưu tiên đoạn liệt kê điều kiện nếu câu hỏi yêu cầu liệt kê, rồi giữ đoạn định nghĩa để bổ sung ngữ cảnh. [Thuật toán hợp nhất và xếp hạng](../../mora-ai/app/services/retrieval_service.py) · [Cấu hình truy xuất](../../mora-ai/app/core/config.py)

## 3. Từ ngữ cảnh đến câu trả lời và trích dẫn

**Lịch sử giúp hiểu câu hỏi nối tiếp.** Bước viết lại dùng lịch sử gần để làm rõ truy vấn tìm tài liệu. Khi tạo văn bản trong luồng trả từng phần, chatbot dùng câu hỏi gốc và tối đa 12 tin nhắn cuối trong lịch sử nhận được.

**Ngữ cảnh tài liệu quyết định cách trả lời.** Khi có đoạn hoặc trang làm căn cứ, chatbot được chỉ dẫn dựa trên nội dung đó và nêu rõ phần thiếu dữ kiện. Nếu đã vào nhánh tài liệu mà cả chỉ mục lẫn nội dung theo trang đều không cung cấp ngữ cảnh, chatbot chuyển sang kiến thức chung và chèn lời báo ở đầu câu trả lời. Khi phạm vi tài liệu vốn rỗng, chatbot dùng kiến thức chung ngay từ đầu.

**Nguồn được lấy sau khi tạo văn bản.** Chatbot phát dần nội dung câu trả lời, sau đó dùng văn bản vừa tạo và ngữ cảnh đã dùng để lấy các trích dẫn hỗ trợ trực tiếp. Một nguồn có thể gồm tên tài liệu, số trang và đoạn trích. Nếu bước lấy nguồn gặp lỗi, văn bản đã tạo vẫn có thể được trả về với danh sách nguồn rỗng. [Sinh văn bản và lấy nguồn](../../mora-ai/app/services/chat_service.py)

### Các điểm quyết định ảnh hưởng đến căn cứ

| Tình huống | Hành vi của luồng trả từng phần |
| --- | --- |
| Có đoạn truy xuất được nhưng đoạn thiếu chi tiết người học hỏi | Chatbot vẫn sinh câu trả lời theo nhánh tài liệu. Chỉ dẫn yêu cầu mô hình chỉ ra dữ kiện còn thiếu. |
| Chỉ mục trả danh sách rỗng, bản theo trang có nội dung | Chatbot vẫn dùng nhánh tài liệu với nội dung theo trang. |
| Cả hai nguồn ngữ cảnh đều rỗng sau khi đã vào nhánh tài liệu | Chatbot phát lời báo thiếu nguồn rồi dùng kiến thức chung. |
| Truy xuất ném lỗi | Lượt hỏi báo lỗi AI. |
| Văn bản đã phát, bước lấy nguồn thất bại | Văn bản vẫn được giữ trong kết quả với danh sách trích dẫn rỗng. |

Trong luồng này, bước lấy nguồn hỏi mô hình đoạn nào trong ngữ cảnh hỗ trợ câu trả lời và yêu cầu giữ đúng đoạn trích, trang và tài liệu. Kết quả được đọc theo cấu trúc trích dẫn rồi phát ra, với độ bám nguồn phụ thuộc vào ngữ cảnh truy xuất và kết quả mô hình. [Điều phối và xử lý trích dẫn](../../mora-ai/app/services/chat_service.py)

## 4. Đường trả kết quả một lần

Chatbot còn có đường xử lý trả kết quả một lần. Ở đường này, một bước phân loại đọc câu hỏi, lịch sử gần nhất và bản tóm tắt hội thoại để chọn giữa trả lời từ tài liệu và trả lời chung. Câu hỏi học thuật được ưu tiên đưa vào nhánh tài liệu. Bản tóm tắt cũng có thể được dùng khi tạo câu trả lời. Luồng trả từng phần hiện dùng lịch sử gần nhất khi sinh văn bản.

Trong nhánh tài liệu, bước tổng hợp trả ba phần: cờ cho biết tài liệu đủ dữ kiện, văn bản trả lời và danh sách trích dẫn. Nếu cờ báo đủ dữ kiện, một bước đánh giá riêng đối chiếu văn bản với cùng ngữ cảnh. Chatbot chấp nhận kết quả khi bộ đánh giá xác nhận câu trả lời bám nguồn hoặc cho điểm từ 0,7 trở lên. Nếu chưa đạt, chatbot tổng hợp lại tối đa một lần với cùng bộ ngữ cảnh. Thiếu dữ kiện hoặc đánh giá chưa đạt sau cả hai lượt dẫn đến kiến thức chung kèm lời báo thiếu nguồn.

Nếu bộ đánh giá phát sinh lỗi, lượt chat thông thường báo lỗi AI. Trong chế độ có ghi vết thực thi, lỗi đánh giá có thể được ghi nhận dưới dạng thiếu điểm, khi đó luồng giữ kết quả tổng hợp để phản ánh tình trạng của bước đánh giá. [Phân loại, tổng hợp và đánh giá](../../mora-ai/app/services/chat_service.py)

Luồng trả từng phần có thể phát văn bản trước khi lấy xong trích dẫn và chọn nhánh trực tiếp từ phạm vi tài liệu. Đường trả một lần chờ phân loại, tổng hợp và đánh giá trước khi trả kết quả từ tài liệu. Cùng một câu chào trong Space có tài liệu sẵn sàng có thể vào nhánh tài liệu ở luồng trả từng phần, trong khi bước phân loại của đường trả một lần được hướng dẫn chọn trả lời chung cho câu chào.

## 5. Ví dụ minh họa

Tên tệp và số trang bên dưới là giả định.

### Ví dụ 1. Hỏi từ giáo trình

An chọn *Hệ điều hành – Chương 5.pdf* và hỏi “Bốn điều kiện để xảy ra deadlock là gì?”. Chatbot tìm trong phạm vi tài liệu đã chọn. Một đoạn mang tiêu đề “Điều kiện xảy ra bế tắc” có thể được tìm thấy theo nghĩa, kể cả khi đoạn dùng từ “bế tắc” còn câu hỏi dùng “deadlock”. Mora lần lượt đưa ra bốn điều kiện và sau đó trả nguồn, chẳng hạn trang 12 của giáo trình.

### Ví dụ 2. Hỏi nối tiếp

An hỏi “Điều kiện thứ ba nghĩa là gì?”. Nếu lượt trước đang bàn về bốn điều kiện gây ra bế tắc, chatbot có thể tìm với truy vấn “Điều kiện thứ ba gây ra bế tắc (deadlock) là gì và có ý nghĩa gì?”. Đoạn tìm được giải thích điều kiện *không thu hồi tài nguyên*. Nếu chỉ mục không tìm được đoạn liên quan, bản nội dung theo trang có thể cung cấp căn cứ dự phòng cho bước sinh câu trả lời.

### Ví dụ 3. Hỏi khi thiếu nguồn

An hỏi “Giáo trình có nêu ví dụ deadlock trong cơ sở dữ liệu không?”. Nếu phạm vi chứa giáo trình và ngữ cảnh tìm được chỉ mô tả deadlock trong hệ điều hành, chatbot được yêu cầu nói rõ rằng phần tài liệu đang dùng thiếu ví dụ về cơ sở dữ liệu. Nếu đã vào nhánh tài liệu mà cả hai nguồn ngữ cảnh đều rỗng, chatbot có thể giải thích bằng kiến thức chung sau lời báo thiếu nguồn. Nếu Space chưa có tài liệu sẵn sàng, chatbot dùng kiến thức chung ngay từ đầu và danh sách trích dẫn rỗng.

## 6. Bản đồ đầu vào và đầu ra của từng bước

Trong các sơ đồ dưới đây, nhãn trên mũi tên là dữ liệu được chuyển. Tên Router, Retrieval, Synthesis, Evaluator và General Chat là các vai trò trong bộ điều phối. Router, Synthesis, Evaluator và General Chat dùng cùng cấu hình mô hình chat hiện tại với chỉ dẫn khác nhau. Retrieval điều phối tìm kiếm. Bước lấy trích dẫn của luồng trả từng phần và bước tóm tắt hội thoại có đầu vào, đầu ra riêng.

### Hợp đồng dữ liệu của một lượt

| Dữ liệu vào | Nội dung | Bước đọc dữ liệu |
| --- | --- | --- |
| `question` | Văn bản người học vừa hỏi | Chọn ý định ở đường trả một lần, chuẩn bị truy vấn và sinh câu trả lời |
| `history` | Danh sách cặp `sender` và `text` | Bước viết lại lấy tối đa 6 tin gần nhất. Router, Synthesis, General Chat và bước sinh từng phần lấy tối đa 12 tin nhắn cuối |
| `chat_summary` | Bản tóm tắt đã lưu cho Space, nếu có | Router, Synthesis và General Chat của đường trả một lần |
| `spaceId`, `documentIds` | Phạm vi được dùng để tìm nguồn | Retrieval giới hạn kết quả. Luồng trả từng phần còn dùng danh sách tài liệu để chọn nhánh |
| `context` | Văn bản theo trang, kèm số trang, tên và mã tài liệu. Mục ngữ cảnh có thể mang đường dẫn đề mục | Retrieval dùng làm nguồn dự phòng, bước sinh văn bản và lấy nguồn đọc ngữ cảnh đã chọn |
| `stream_id` | Mã lượt trả từng phần nếu được cấp | Dịch vụ AI dùng để theo dõi yêu cầu dừng |

Ở đầu ra, đường trả một lần gửi `answer`, `citations` và thông tin mức sử dụng AI. Luồng trả từng phần phát `status`, nhiều `delta`, danh sách `citations` khi lượt chưa bị hủy và thông tin `usage`. Một trích dẫn có `pageNumber`, `quote` và có thể có `documentId`, `documentName`. [Kiểu dữ liệu chat](../../mora-ai/app/schemas/chat.py) · [Luồng phát dữ liệu](../../mora-ai/app/api/v1/endpoints/chat.py)

### Đường có Router Agent và Evaluator Agent

```mermaid
flowchart TD
    Q["Câu hỏi mới"] --> R["Router Agent"]
    H["Tối đa 12 tin nhắn cuối và bản tóm tắt"] --> R
    R -->|"intent và reason. Chỉ intent điều hướng"| D{"RAG hay GENERAL?"}
    D -->|RAG| W["Chuẩn bị truy vấn trong Retrieval Agent"]
    Q --> W
    J["Tối đa 6 tin gần nhất"] --> W
    W -->|"Truy vấn tìm kiếm"| T["Truy xuất hoặc dùng nội dung theo trang"]
    I["Space, mã tài liệu và nội dung theo trang"] --> T
    T -->|"Danh sách đoạn hoặc trang đã chọn"| C{"Có ngữ cảnh?"}
    C -->|Có| S["Synthesis Agent"]
    Q --> S
    H --> S
    S -->|"answer, citations, hasSufficientInfo"| F{"Đủ dữ kiện?"}
    F -->|Có| E["Evaluator Agent"]
    C -->|Cùng ngữ cảnh tài liệu| E
    E -->|"is_faithful, score, hallucinations"| K{"Bám nguồn hoặc điểm từ 0,7?"}
    K -->|Đạt| A["Trả văn bản và nguồn đã gom theo tài liệu và trang"]
    K -->|Chưa đạt và còn một lần thử| S
    K -->|Hết lượt thử| B["General Chat Agent kèm lời báo thiếu nguồn"]
    C -->|Rỗng| B
    F -->|Thiếu| B
    D -->|GENERAL| G["General Chat Agent"]
    Q --> G
    H --> G
    Q --> B
    H --> B
    B --> O["Trả văn bản và danh sách nguồn rỗng"]
    G --> O
```

Router dùng lịch sử và tóm tắt để xác định ý định. Trong nhánh RAG, Retrieval có thể viết lại câu hỏi bằng lịch sử gần trước khi tìm trên chỉ mục. Khi tổng hợp lại, bộ điều phối dùng cùng câu hỏi gốc, lịch sử, tóm tắt và ngữ cảnh đã tìm được. Danh sách nhận định thiếu căn cứ từ Evaluator nằm trong cấu trúc phản hồi đánh giá. Quyết định điều phối hiện dùng cờ bám nguồn và điểm số, còn lần thử lại dùng cùng dữ liệu đầu vào. Các nhánh lỗi của Evaluator được mô tả ở mục 4. [Router, tổng hợp và đánh giá](../../mora-ai/app/services/chat_service.py)

### Luồng trả từng phần trên màn hình Space

```mermaid
sequenceDiagram
    participant O as Bộ điều phối
    participant R as Retrieval
    participant W as Mô hình viết lại truy vấn
    participant M as Mô hình sinh văn bản
    participant C as Bước lấy trích dẫn
    participant K as Nơi nhận kết quả
    Note over O: Nhận câu hỏi, lịch sử, phạm vi, các trang và bản tóm tắt
    alt Có tài liệu trong phạm vi
        O-->>K: status retrieving
        O->>R: Câu hỏi gốc, lịch sử, Space, mã tài liệu, các trang
        opt Có thể tìm trên chỉ mục và câu hỏi nối tiếp
            R->>W: Câu hỏi gốc và tối đa 6 tin gần nhất
            W-->>R: Truy vấn độc lập hoặc câu hỏi gốc
        end
        R-->>O: Các đoạn đã chọn hoặc danh sách trang dự phòng
    end
    alt Có ngữ cảnh tài liệu
        Note over O: Chuẩn bị câu hỏi, tối đa 12 tin cuối, ngữ cảnh và chỉ dẫn bám nguồn
    else Trả lời chung
        opt Đã vào nhánh tài liệu nhưng ngữ cảnh rỗng
            O-->>K: delta chứa lời báo thiếu nguồn
        end
        Note over O: Chuẩn bị câu hỏi, tối đa 12 tin cuối và chỉ dẫn trả lời chung
    end
    O-->>K: status generating
    O->>M: Gửi nội dung và chỉ dẫn đã chuẩn bị
    loop Mỗi phần văn bản mới
        M-->>O: Phần văn bản mới
        O-->>K: delta với text
    end
    opt Có ngữ cảnh, văn bản khác rỗng và chưa có yêu cầu dừng
        O-->>K: status citing
        O->>C: Văn bản đã sinh + cùng ngữ cảnh đã dùng
        C-->>O: Danh sách trích dẫn, hoặc rỗng khi lỗi
    end
    opt Chưa có yêu cầu dừng
        O-->>K: citations
    end
    O-->>K: usage
```

Ở đường này danh sách tài liệu thay vai trò chọn nhánh của Router. Dữ liệu đưa vào sinh văn bản gồm câu hỏi, các tin gần nhất và ngữ cảnh nếu có. Bản tóm tắt được nhận cùng yêu cầu nhưng luồng này hiện không đưa nó vào nội dung yêu cầu mô hình. Bước lấy trích dẫn chạy sau văn bản và trả danh sách nguồn. Evaluator của đường trả một lần không tham gia luồng này. [Xử lý trả từng phần](../../mora-ai/app/services/chat_service.py)

### Vòng đời bộ nhớ hội thoại

```mermaid
flowchart TD
    H["Lịch sử đi kèm yêu cầu, gồm vai trò và nội dung từng tin"] --> L["Lấy tối đa 12 tin cuối"]
    H --> W["Lấy tối đa 6 tin gần nhất để viết lại truy vấn khi cần"]
    L --> S["Sinh văn bản từng phần"]
    L --> R["Router, Synthesis và General Chat của đường trả một lần"]
    P["Bản tóm tắt đã lưu theo Space"] --> R
    F["Đường trả một lần vừa lưu câu trả lời"] --> D{"Số tin của trợ lý trong Space chia hết cho 6?"}
    D -->|Có| N["Gửi lịch sử đi kèm lượt + câu hỏi mới + câu trả lời mới"]
    N --> B{"Có bản tóm tắt cũ?"}
    P --> B
    B -->|Chưa có| A["Dùng toàn bộ danh sách tin của yêu cầu tóm tắt"]
    B -->|Đã có| C["Gộp bản tóm tắt cũ với tối đa 12 tin cuối của yêu cầu tóm tắt"]
    A --> M["Sinh bản tóm tắt tiếng Việt, chỉ dẫn tối đa 150 từ"]
    C --> M
    M -->|Thành công| P
```

Mốc **6** đếm tin nhắn của trợ lý trong Space tại thời điểm đường trả một lần lưu phản hồi. Cửa sổ **12** đếm từng tin nhắn trong danh sách nhận được, có thể gồm cả tin nhắn nhóm. Lần tóm tắt đầu dùng toàn bộ danh sách được gửi tới tác vụ. Các lần sau dùng bản tóm tắt cũ và tối đa 12 tin cuối của danh sách mới. Việc cập nhật diễn ra nền, nên lượt hỏi ngay sau đó có thể vẫn đọc bản cũ. Nếu tóm tắt thất bại, bản đã lưu được giữ lại. Hiện luồng trả từng phần không kích hoạt tác vụ cập nhật này. [Điểm kích hoạt](../src/main/java/com/mora/backend/service/impl/ChatServiceImpl.java) · [Tác vụ cập nhật tóm tắt](../src/main/java/com/mora/backend/service/impl/ChatSummaryHelper.java) · [Bước sinh tóm tắt](../../mora-ai/app/services/chat_service.py)

### Ví dụ luồng dữ liệu của câu hỏi nối tiếp

```mermaid
flowchart LR
    Q["question = Điều kiện thứ ba nghĩa là gì?"] --> W["Viết lại truy vấn"]
    W -->|"Điều kiện thứ ba gây ra bế tắc (deadlock) là gì và có ý nghĩa gì?"| T["Tìm đoạn trong phạm vi tài liệu"]
    Q --> M["Bước sinh văn bản"]
    H["Lịch sử đang bàn về bốn điều kiện gây ra bế tắc"] --> W
    H --> M
    P["chat_summary: nhóm đang ôn deadlock"] --> R["Router và bước sinh của đường trả một lần"]
    T -->|"Đoạn liên quan, hoặc trang dự phòng nếu không có kết quả"| M
    M -->|"Ví dụ: hệ thống không cưỡng chế lấy lại tài nguyên đang được giữ"| A["Câu trả lời"]
    A -->|"Luồng từng phần: văn bản và ngữ cảnh đưa sang bước lấy nguồn"| C["Ví dụ nguồn: Giáo trình Hệ điều hành, trang 12"]
```

Lịch sử gần giúp gắn “thứ ba” với chủ đề bế tắc trong truy vấn. Bước sinh văn bản nhận câu hỏi gốc và dựa vào đoạn lấy từ tài liệu để giải thích. Số trang trích dẫn đến từ ngữ cảnh tài liệu. Nội dung bản tóm tắt có thể giúp đường trả một lần nhận ra chủ đề chung khi những lượt cũ đã ra khỏi cửa sổ 12 tin.

