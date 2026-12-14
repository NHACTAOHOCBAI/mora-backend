# ĐỀ CƯƠNG CHI TIẾT KHÓA LUẬN TỐT NGHIỆP

**Đề tài dự kiến:** Xây dựng nền tảng học tập cộng tác tích hợp trợ lý AI hỏi đáp theo tài liệu Mora

> Tên đề tài chính thức, thông tin sinh viên và giảng viên hướng dẫn sẽ được cập nhật theo đề cương được duyệt. Các mục dưới đây là hướng dẫn nội dung cần viết, không phải kết quả nghiên cứu đã đạt được.

## Các phần đầu báo cáo

- Bìa chính và bìa phụ theo mẫu của trường.
- Thông tin hội đồng chấm khóa luận tốt nghiệp.
- Lời cảm ơn.
- Mục lục.
- Danh mục hình.
- Danh mục bảng.
- Danh mục từ viết tắt, xếp theo thứ tự bảng chữ cái.

## Tóm tắt khóa luận

Trình bày trong 1–2 trang: bài toán học tập và khai thác tài liệu, mục tiêu của Mora, hướng tiếp cận xây dựng nền tảng cộng tác và hỏi đáp dựa trên tài liệu, cùng các kết quả thực tế nổi bật của hệ thống và thực nghiệm.

# Chương 1. MỞ ĐẦU

## 1.1. Lý do chọn đề tài

### 1.1.1. Nhu cầu học tập và khai thác tài liệu số

Nêu nhu cầu tra cứu, tổng hợp và ôn tập từ tài liệu học tập; khó khăn khi người học phải tự tìm thông tin trong nhiều trang hoặc phối hợp học tập theo nhóm.

### 1.1.2. Hạn chế của phương pháp hỗ trợ hiện có

Phân tích khó khăn khi đối chiếu câu trả lời của mô hình ngôn ngữ với tài liệu gốc, nguy cơ tạo thông tin thiếu căn cứ và nhu cầu kết hợp hỏi đáp với không gian cộng tác.

## 1.2. Mục tiêu của đề tài

### 1.2.1. Mục tiêu về nền tảng học tập

Xây dựng ứng dụng web hỗ trợ quản lý tài khoản, không gian học tập, thành viên, tài liệu PDF và trao đổi nhóm.

### 1.2.2. Mục tiêu về trợ lý AI

Xây dựng chức năng hỏi đáp dựa trên tài liệu được chọn, có trích dẫn nguồn; hỗ trợ tạo bộ ôn tập, flashcard và câu hỏi trắc nghiệm từ tài liệu.

### 1.2.3. Mục tiêu đánh giá

Xây dựng bộ câu hỏi và quy trình đo chất lượng nội dung, trích dẫn, khả năng xử lý khi thiếu căn cứ và thời gian phản hồi.

## 1.3. Đối tượng và phạm vi nghiên cứu

### 1.3.1. Đối tượng nghiên cứu

Người học làm việc với tài liệu PDF; kỹ thuật trích xuất tài liệu, phân đoạn, tìm kiếm thông tin, sinh câu trả lời và đánh giá hệ thống RAG.

### 1.3.2. Phạm vi hệ thống

Ứng dụng web gồm frontend, backend và dịch vụ AI; tài liệu PDF trong không gian học tập; phạm vi dữ liệu và môi trường đánh giá được mô tả theo phiên bản thực tế.

## 1.4. Phương pháp nghiên cứu

### 1.4.1. Nghiên cứu lý thuyết và khảo sát

Tìm hiểu hệ thống liên quan, mô hình ngôn ngữ lớn, RAG, truy xuất thông tin và các phương pháp đánh giá.

### 1.4.2. Phương pháp xây dựng và thực nghiệm

Phân tích yêu cầu, thiết kế và hiện thực phần mềm; xây dựng bộ dữ liệu đánh giá, chạy thực nghiệm và phân tích kết quả.

## 1.5. Bố cục khóa luận

Tóm tắt nội dung năm chương, từ phát biểu bài toán đến thiết kế, hiện thực, đánh giá và kết luận.

# Chương 2. TỔNG QUAN VÀ CƠ SỞ LÝ THUYẾT

## 2.1. Khảo sát các hệ thống và nghiên cứu liên quan

### 2.1.1. Các hướng tiếp cận và sản phẩm liên quan

Khảo sát các nền tảng học tập, hỏi đáp dựa trên tài liệu và các nghiên cứu liên quan; lựa chọn nguồn có thể trích dẫn và kiểm chứng.

### 2.1.2. So sánh và xác định vấn đề

So sánh khả năng quản lý tài liệu, cộng tác, hỏi đáp và truy xuất nguồn; xác định bài toán và phạm vi mà Mora tập trung giải quyết.

## 2.2. Cơ sở lý thuyết về Mô hình ngôn ngữ lớn (LLM) và RAG

### 2.2.1. Mô hình ngôn ngữ lớn và hiện tượng ảo giác

Giới thiệu mô hình ngôn ngữ lớn, khả năng sinh văn bản và các hạn chế khi trả lời câu hỏi cần căn cứ từ tài liệu.

### 2.2.2. Kiến trúc RAG cơ bản

Trình bày các bước chuẩn bị tài liệu, truy xuất ngữ cảnh và sinh câu trả lời; phân tích giới hạn khi truy vấn trên tài liệu dài hoặc nhiều tài liệu.

### 2.2.3. Định tuyến truy vấn và kế hoạch tìm bằng chứng

Giới thiệu việc xác định ý định, phạm vi tài liệu và lựa chọn tìm kiếm hoặc đọc nội dung phù hợp với câu hỏi.

## 2.3. Các thuật toán truy xuất thông tin và xếp hạng lại

### 2.3.1. Phân đoạn văn bản, embedding và tìm kiếm ngữ nghĩa

Giới thiệu đơn vị nội dung truy xuất, biểu diễn vector và tìm kiếm theo độ tương đồng.

### 2.3.2. Tìm kiếm từ khóa bằng BM25

Trình bày nguyên lý tìm kiếm từ khóa và vai trò khi câu hỏi chứa thuật ngữ cụ thể.

### 2.3.3. Truy xuất kết hợp và hợp nhất kết quả

Trình bày sự kết hợp dense retrieval với BM25 và phương pháp Reciprocal Rank Fusion (RRF).

### 2.3.4. Xếp hạng lại với FlashRank

Giới thiệu mục đích xếp hạng lại các đoạn ứng viên trước khi đưa ngữ cảnh vào bước sinh câu trả lời.

## 2.4. Phương pháp đánh giá hệ thống RAG

### 2.4.1. Đánh giá nội dung và trích dẫn

Trình bày cách đối chiếu câu trả lời với các ý cần có, kiểm tra tài liệu và trang trích dẫn, cũng như đánh giá câu hỏi không đủ căn cứ.

### 2.4.2. Các độ đo Ragas

Giới thiệu Faithfulness, Answer Relevancy, Context Precision và Context Recall; nêu điều kiện, giới hạn của đánh giá tự động.

### 2.4.3. Đánh giá hiệu năng và khả năng theo dõi

Giới thiệu độ trễ, tỷ lệ hoàn thành và việc sử dụng trace để quan sát các bước xử lý.

## 2.5. Công nghệ và công cụ phát triển

### 2.5.1. Công nghệ giao diện và backend

Giới thiệu React, TypeScript, Spring Boot, REST API, JWT và WebSocket/STOMP theo vai trò trong hệ thống.

### 2.5.2. Dịch vụ AI và lưu trữ

Giới thiệu FastAPI, OpenAI, PostgreSQL, Qdrant và lưu trữ tệp tương thích S3 được cấu hình qua Cloudflare R2.

### 2.5.3. Môi trường triển khai và đánh giá

Giới thiệu Docker Compose cho môi trường local, bộ công cụ benchmark và Phoenix theo cách dự án sử dụng.

# Chương 3. PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG

## 3.1. Phân tích yêu cầu hệ thống

### 3.1.1. Yêu cầu chức năng

Phân tích quản lý tài khoản, không gian và thành viên; tải lên và quản lý PDF; chat nhóm, hỏi đáp AI, bộ ôn tập và chức năng quản trị.

### 3.1.2. Yêu cầu phi chức năng

Phân tích bảo mật, phân quyền truy cập, khả năng phản hồi, độ tin cậy của trích dẫn và khả năng triển khai, bảo trì.

### 3.1.3. Biểu đồ và đặc tả ca sử dụng

Trình bày biểu đồ use case tổng quát và đặc tả các luồng tiêu biểu: tải tài liệu, hỏi AI, trao đổi nhóm và tạo bộ ôn tập.

## 3.2. Kiến trúc tổng thể hệ thống (System Architecture)

### 3.2.1. Các thành phần và tương tác

Mô tả frontend React, backend Spring Boot, AI Service FastAPI, PostgreSQL, Qdrant, kho tệp và dịch vụ OpenAI; minh họa hướng trao đổi dữ liệu.

### 3.2.2. Vai trò và ranh giới dịch vụ

Giải thích trách nhiệm giao diện, xác thực và nghiệp vụ, lưu trữ, xử lý AI; mô tả trao đổi REST và WebSocket.

## 3.3. Thiết kế luồng xử lý tài liệu (Document Ingestion Pipeline)

### 3.3.1. Tiếp nhận và xử lý PDF

Mô tả lưu tệp và metadata, xử lý bất đồng bộ, phân tích nội dung theo trang bằng PDFium và mô hình OpenAI; theo dõi trạng thái tài liệu.

### 3.3.2. Phân đoạn và lập chỉ mục

Trình bày phân đoạn nội dung, tạo embedding, lưu vector vào Qdrant và xây dựng chỉ mục BM25 theo không gian học tập.

### 3.3.3. Lưu trữ nội dung và thông tin nguồn

Mô tả nội dung trang, định danh tài liệu và metadata trang được dùng khi truy xuất và tạo trích dẫn.

## 3.4. Thiết kế kiến trúc Chatbot định tuyến đa chiến lược (Routed RAG Pipeline)

### 3.4.1. Định tuyến ý định và xác định phạm vi tài liệu

Mô tả phân loại RAG hoặc GENERAL; xác định phạm vi targeted, overview hoặc page, tài liệu được chọn và ngữ cảnh hội thoại.

### 3.4.2. Lập kế hoạch và thu thập bằng chứng

Trình bày các tác vụ search/read, xử lý câu hỏi nối tiếp hoặc cần làm rõ, tìm kiếm theo phạm vi và đọc nội dung theo trang hoặc mục.

### 3.4.3. Truy xuất lai và xếp hạng lại

Mô tả tìm kiếm vector và BM25, hợp nhất RRF, FlashRank và phương án dự phòng khi xếp hạng lại không khả dụng.

### 3.4.4. Tổng hợp, kiểm tra và trích dẫn

Trình bày sinh câu trả lời từ bằng chứng, kiểm tra tính trung thực và đầy đủ, xử lý thiếu căn cứ và trả trích dẫn tài liệu/trang.

### 3.4.5. Quản lý lịch sử hội thoại

Mô tả lịch sử, tóm tắt hội thoại và cách backend lưu, phát câu hỏi và phản hồi trong Space.

## 3.5. Thiết kế cơ sở dữ liệu

### 3.5.1. Thiết kế dữ liệu quan hệ

Trình bày ERD và các thực thể thực tế liên quan đến người dùng, Space, thành viên, tài liệu, trang, tin nhắn và bộ ôn tập.

### 3.5.2. Thiết kế dữ liệu truy xuất

Mô tả collection, vector và metadata trong Qdrant; liên hệ với nội dung trang và chỉ mục BM25 theo Space.

## 3.6. Thiết kế biểu đồ tuần tự (Sequence Diagrams) cho các luồng chính

### 3.6.1. Tải lên và lập chỉ mục tài liệu

Minh họa tương tác giữa người dùng, frontend, backend, kho tệp, AI Service và các hệ thống lưu trữ.

### 3.6.2. Hỏi đáp AI theo tài liệu

Minh họa kiểm tra quyền, định tuyến, thu thập bằng chứng, sinh câu trả lời, lưu lịch sử và phát kết quả.

### 3.6.3. Trao đổi nhóm và tạo bộ ôn tập

Minh họa luồng chat thời gian thực và luồng tạo flashcard/quiz từ tài liệu được chọn.

# Chương 4. HIỆN THỰC VÀ ĐÁNH GIÁ HỆ THỐNG

## 4.1. Môi trường phát triển và triển khai hạ tầng (Deployment)

### 4.1.1. Môi trường và tổ chức mã nguồn

Trình bày các thành phần frontend, backend, AI, đánh giá và hạ tầng; nêu phiên bản công nghệ sử dụng khi thực nghiệm.

### 4.1.2. Mô hình triển khai

Mô tả cấu hình Docker Compose, các dịch vụ và kết nối thực tế; chỉ bổ sung hạ tầng đám mây nếu có môi trường triển khai đã được xác minh.

## 4.2. Kết quả xây dựng giao diện và các chức năng chính

### 4.2.1. Tài khoản và không gian học tập

Minh họa đăng nhập, quản lý Space, thành viên và phân quyền bằng ảnh chụp hệ thống.

### 4.2.2. Quản lý và khai thác tài liệu

Minh họa tải PDF, trạng thái xử lý, xem nội dung và quản lý tài liệu trong Space.

### 4.2.3. Chat nhóm và hỏi đáp AI

Minh họa hội thoại thời gian thực, chọn tài liệu, câu trả lời AI và thông tin trích dẫn nguồn.

### 4.2.4. Bộ ôn tập và quản trị

Minh họa tạo và sử dụng flashcard, quiz, cùng các chức năng quản trị đã được kiểm chứng.

## 4.3. Thiết kế thực nghiệm và đánh giá chất lượng RAG

### 4.3.1. Bộ dữ liệu và môi trường thực nghiệm

Mô tả ba PDF và bộ 60 ca gồm 15 ca phát triển, 45 ca kiểm thử; nêu nhóm câu hỏi, dữ liệu tham chiếu, cấu hình và phiên bản thực nghiệm.

### 4.3.2. Kịch bản và tiêu chí đánh giá

Mô tả cách chạy benchmark qua API; đánh giá nội dung, độ bao phủ trích dẫn, câu thiếu căn cứ, câu hỏi nối tiếp, thời gian phản hồi và trace. Nếu sử dụng Ragas, nêu thêm quy trình chấm và số ca được chấm.

### 4.3.3. Kết quả đo lường

Trình bày bảng số đạt/mẫu số, kết quả theo nhóm câu hỏi, độ trễ p50/p95 và các chỉ số Ragas nếu đã chạy; ghi rõ cấu hình, số ca lỗi hoặc chưa chấm.

### 4.3.4. So sánh cấu hình khi có thực nghiệm đối chứng

Nếu đã xây dựng và chạy cấu hình đối chứng, mô tả công bằng cấu hình, dữ liệu và kết quả so sánh. Không đưa kết luận đối chứng khi chưa thực nghiệm.

## 4.4. Bàn luận và phân tích lỗi (Error Analysis)

### 4.4.1. Phân tích kết quả đạt được

Nêu các trường hợp hệ thống trả lời và trích dẫn tốt, liên hệ kết quả với yêu cầu đề tài.

### 4.4.2. Phân tích trường hợp chưa đạt

Đối chiếu câu trả lời, trang nguồn và trace để phân tích lỗi trích xuất PDF, truy xuất, tổng hợp hoặc nhận diện phạm vi.

### 4.4.3. Giới hạn của thực nghiệm

Bàn về kích thước và đặc điểm dữ liệu, ảnh hưởng của mô hình chấm tự động, chi phí và khả năng khái quát hóa kết quả.

# Chương 5. KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN

## 5.1. Kết luận

### 5.1.1. Kết quả đạt được

Tổng kết sản phẩm phần mềm, giải pháp hỏi đáp và kết quả đánh giá đã thực sự thực hiện.

### 5.1.2. Mức độ đáp ứng mục tiêu

Đối chiếu kết quả với các mục tiêu đã đặt ra ở Chương 1.

## 5.2. Hạn chế của đề tài

Trình bày các giới hạn được quan sát về chất lượng trích xuất và trả lời, thời gian xử lý, chi phí sử dụng dịch vụ AI và phạm vi đánh giá.

## 5.3. Hướng phát triển trong tương lai

### 5.3.1. Cải thiện xử lý tài liệu và chất lượng hỏi đáp

Mở rộng và đánh giá khả năng xử lý bảng, sơ đồ, tài liệu phức tạp và câu hỏi cần tổng hợp nhiều nguồn.

### 5.3.2. Cải tiến chức năng học tập và cộng tác

Phát triển thêm khả năng ôn tập, quản lý nội dung và tương tác nhóm dựa trên các chức năng flashcard, quiz hiện có.

### 5.3.3. Tối ưu vận hành và đánh giá

Nghiên cứu giảm độ trễ, chi phí, mở rộng bộ đánh giá và khảo sát các mô hình phù hợp khi có điều kiện thực nghiệm.

# TÀI LIỆU THAM KHẢO

- Chỉ đưa vào những tài liệu thực sự được trích dẫn, sử dụng và đề cập trong khóa luận.
- Trình bày theo chuẩn IEEE; tách riêng tài liệu tiếng Việt và tiếng Anh, sắp xếp theo quy định của trường.

# PHỤ LỤC

- **Phụ lục A:** Đặc tả ca sử dụng, sơ đồ UML và thiết kế bổ sung.
- **Phụ lục B:** Mô tả bộ dữ liệu, câu hỏi và kết quả thực nghiệm bổ sung.
- **Phụ lục C:** Hướng dẫn cài đặt, cấu hình và sử dụng hệ thống.
- **Phụ lục D:** Giao diện, bảng biểu hoặc tài liệu minh họa bổ sung.

## Lưu ý trình bày

Nội dung khóa luận tối thiểu 50 trang A4 và không nên vượt quá 100 trang, không tính các phần ngoài nội dung theo quy định. Dùng Times New Roman 13 pt, giãn dòng 1,5; lề trên 3 cm, dưới 3,5 cm, trái 3,5 cm, phải 2 cm. Đánh số hình và bảng theo chương, bổ sung nguồn và chú thích; đánh số trang từ phần tóm tắt. Cập nhật mục lục và số trang sau khi hoàn thiện báo cáo.
