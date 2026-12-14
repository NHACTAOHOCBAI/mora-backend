# BẢN THẢO KHÓA LUẬN TỐT NGHIỆP

> Những nội dung đặt trong dấu ngoặc vuông cần được tác giả điền hoặc xác nhận. Các trang dưới đây là bản thảo theo mẫu UIT; căn chỉnh và ngắt trang khi chuyển sang Word.

## BÌA CHÍNH

**ĐẠI HỌC QUỐC GIA THÀNH PHỐ HỒ CHÍ MINH**  
**TRƯỜNG ĐẠI HỌC CÔNG NGHỆ THÔNG TIN**  
**KHOA [TÊN KHOA]**

**Nguyễn Đăng Phúc**

**KHÓA LUẬN TỐT NGHIỆP**

**Nghiên cứu kiến trúc RAG và xây dựng không gian học tập cộng tác tích hợp trợ lý AI minh bạch nguồn gốc tài liệu**  
**Research on RAG Architecture and Development of a Collaborative Learning Space Integrated with a Source-Transparent AI Assistant**

**[KỸ SƯ / CỬ NHÂN] NGÀNH [TÊN NGÀNH]**

**THÀNH PHỐ HỒ CHÍ MINH, [NĂM]**

---

## BÌA PHỤ

**ĐẠI HỌC QUỐC GIA THÀNH PHỐ HỒ CHÍ MINH**  
**TRƯỜNG ĐẠI HỌC CÔNG NGHỆ THÔNG TIN**  
**KHOA [TÊN KHOA]**

**Nguyễn Đăng Phúc – 23521203**

**KHÓA LUẬN TỐT NGHIỆP**

**Nghiên cứu kiến trúc RAG và xây dựng không gian học tập cộng tác tích hợp trợ lý AI minh bạch nguồn gốc tài liệu**  
**Research on RAG Architecture and Development of a Collaborative Learning Space Integrated with a Source-Transparent AI Assistant**

**[KỸ SƯ / CỬ NHÂN] NGÀNH [TÊN NGÀNH]**

**GIẢNG VIÊN HƯỚNG DẪN**  
**ThS. Trần Thị Hồng Yến**

**THÀNH PHỐ HỒ CHÍ MINH, [NĂM]**

---

## THÔNG TIN HỘI ĐỒNG CHẤM KHÓA LUẬN TỐT NGHIỆP

Hội đồng chấm khóa luận tốt nghiệp được thành lập theo Quyết định số **[SỐ QUYẾT ĐỊNH]** ngày **[NGÀY/THÁNG/NĂM]** của Hiệu trưởng Trường Đại học Công nghệ Thông tin.

| Vai trò | Họ và tên |
| --- | --- |
| Chủ tịch hội đồng | [CẦN CUNG CẤP] |
| Thư ký hội đồng | [CẦN CUNG CẤP] |
| Các thành viên | [CẦN CUNG CẤP THEO QUYẾT ĐỊNH] |

> Điền đúng chức danh và danh sách theo quyết định thực tế; điều chỉnh bảng theo mẫu chính thức của khoa.

---

## LỜI CẢM ƠN

Trong quá trình thực hiện khóa luận và xây dựng hệ thống Mora, em đã nhận được sự hướng dẫn, hỗ trợ và góp ý từ quý thầy cô, bạn bè và những người đồng hành.

Em xin chân thành cảm ơn quý thầy cô Trường Đại học Công nghệ Thông tin, đặc biệt là quý thầy cô **[TÊN KHOA]**, đã truyền đạt kiến thức và tạo điều kiện để em thực hiện đề tài. Em xin gửi lời cảm ơn đến **ThS. Trần Thị Hồng Yến** vì sự hướng dẫn, những nhận xét và góp ý trong quá trình nghiên cứu, xây dựng và hoàn thiện khóa luận.

Em cũng xin cảm ơn **[CÁ NHÂN / TẬP THỂ HỖ TRỢ, NẾU CÓ]** cùng gia đình và bạn bè đã động viên và hỗ trợ trong thời gian thực hiện đề tài. Trong quá trình thực hiện, khóa luận khó tránh khỏi những thiếu sót; em mong nhận được ý kiến đóng góp của quý thầy cô và hội đồng.

**[ĐỊA ĐIỂM], ngày [NGÀY] tháng [THÁNG] năm [NĂM]**  
**Nguyễn Đăng Phúc**

> Xác nhận nội dung lời cảm ơn và ngày ký trước khi nộp.

---

## MỤC LỤC

> Số trang là chỗ trống; cập nhật sau khi chuyển sang Word và dàn trang.

- Tóm tắt khóa luận — [trang]
- Chương 1. MỞ ĐẦU — [trang]
  - 1.1. Lý do chọn đề tài — [trang]
    - 1.1.1. Nhu cầu học tập và khai thác tài liệu số — [trang]
    - 1.1.2. Hạn chế của phương pháp hỗ trợ hiện có — [trang]
  - 1.2. Mục tiêu của đề tài — [trang]
    - 1.2.1. Mục tiêu về nền tảng học tập — [trang]
    - 1.2.2. Mục tiêu về trợ lý AI — [trang]
    - 1.2.3. Mục tiêu đánh giá — [trang]
  - 1.3. Đối tượng và phạm vi nghiên cứu — [trang]
    - 1.3.1. Đối tượng nghiên cứu — [trang]
    - 1.3.2. Phạm vi hệ thống — [trang]
  - 1.4. Phương pháp nghiên cứu — [trang]
    - 1.4.1. Nghiên cứu lý thuyết và khảo sát — [trang]
    - 1.4.2. Phương pháp xây dựng và thực nghiệm — [trang]
  - 1.5. Bố cục khóa luận — [trang]
- Chương 2. TỔNG QUAN VÀ CƠ SỞ LÝ THUYẾT — [trang]
  - 2.1. Khảo sát các hệ thống và nghiên cứu liên quan — [trang]
    - 2.1.1. Các hướng tiếp cận và công trình liên quan — [trang]
    - 2.1.2. So sánh và xác định vấn đề — [trang]
  - 2.2. Cơ sở lý thuyết về Mô hình ngôn ngữ lớn (LLM) và RAG — [trang]
    - 2.2.1. Mô hình ngôn ngữ lớn và hiện tượng ảo giác — [trang]
    - 2.2.2. Kiến trúc RAG cơ bản — [trang]
    - 2.2.3. Định tuyến truy vấn và kế hoạch tìm bằng chứng — [trang]
  - 2.3. Các thuật toán truy xuất thông tin và xếp hạng lại — [trang]
    - 2.3.1. Phân đoạn văn bản, embedding và tìm kiếm ngữ nghĩa — [trang]
    - 2.3.2. Tìm kiếm từ khóa bằng BM25 — [trang]
    - 2.3.3. Truy xuất kết hợp và hợp nhất kết quả — [trang]
    - 2.3.4. Xếp hạng lại với FlashRank — [trang]
  - 2.4. Phương pháp đánh giá hệ thống RAG — [trang]
    - 2.4.1. Đánh giá nội dung và trích dẫn — [trang]
    - 2.4.2. Các độ đo Ragas — [trang]
    - 2.4.3. Đánh giá hiệu năng và khả năng theo dõi — [trang]
  - 2.5. Công nghệ và công cụ phát triển — [trang]
    - 2.5.1. Công nghệ giao diện và backend — [trang]
    - 2.5.2. Dịch vụ AI và lưu trữ — [trang]
    - 2.5.3. Môi trường triển khai và đánh giá — [trang]
- Chương 3. PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG — [trang]
  - 3.1. Phân tích yêu cầu hệ thống — [trang]
    - 3.1.1. Yêu cầu chức năng — [trang]
    - 3.1.2. Yêu cầu phi chức năng — [trang]
    - 3.1.3. Biểu đồ và đặc tả ca sử dụng — [trang]
  - 3.2. Kiến trúc tổng thể hệ thống (System Architecture) — [trang]
    - 3.2.1. Các thành phần và tương tác — [trang]
    - 3.2.2. Vai trò và ranh giới dịch vụ — [trang]
  - 3.3. Thiết kế luồng xử lý tài liệu (Document Ingestion Pipeline) — [trang]
    - 3.3.1. Tiếp nhận và xử lý PDF — [trang]
    - 3.3.2. Phân đoạn và lập chỉ mục — [trang]
    - 3.3.3. Lưu trữ nội dung và thông tin nguồn — [trang]
  - 3.4. Thiết kế kiến trúc Chatbot định tuyến đa chiến lược (Routed RAG Pipeline) — [trang]
    - 3.4.1. Định tuyến ý định và xác định phạm vi tài liệu — [trang]
    - 3.4.2. Lập kế hoạch và thu thập bằng chứng — [trang]
    - 3.4.3. Truy xuất lai và xếp hạng lại — [trang]
    - 3.4.4. Tổng hợp, kiểm tra và trích dẫn — [trang]
    - 3.4.5. Quản lý lịch sử hội thoại — [trang]
  - 3.5. Thiết kế cơ sở dữ liệu — [trang]
    - 3.5.1. Thiết kế dữ liệu quan hệ — [trang]
    - 3.5.2. Thiết kế dữ liệu truy xuất — [trang]
  - 3.6. Thiết kế biểu đồ tuần tự (Sequence Diagrams) cho các luồng chính — [trang]
    - 3.6.1. Tải lên và lập chỉ mục tài liệu — [trang]
    - 3.6.2. Hỏi đáp AI theo tài liệu — [trang]
    - 3.6.3. Trao đổi nhóm và tạo bộ ôn tập — [trang]
- Chương 4. HIỆN THỰC VÀ ĐÁNH GIÁ HỆ THỐNG — [trang]
  - 4.1. Môi trường phát triển và triển khai hạ tầng (Deployment) — [trang]
    - 4.1.1. Môi trường và tổ chức mã nguồn — [trang]
    - 4.1.2. Mô hình triển khai — [trang]
  - 4.2. Kết quả xây dựng giao diện và các chức năng chính — [trang]
    - 4.2.1. Tài khoản và không gian học tập — [trang]
    - 4.2.2. Quản lý và khai thác tài liệu — [trang]
    - 4.2.3. Chat nhóm và hỏi đáp AI — [trang]
    - 4.2.4. Bộ ôn tập và quản trị — [trang]
  - 4.3. Thiết kế thực nghiệm và đánh giá chất lượng RAG — [trang]
    - 4.3.1. Bộ dữ liệu và môi trường thực nghiệm — [trang]
    - 4.3.2. Kịch bản và tiêu chí đánh giá — [trang]
    - 4.3.3. Kết quả đo lường — [trang]
    - 4.3.4. So sánh cấu hình khi có thực nghiệm đối chứng — [trang]
  - 4.4. Bàn luận và phân tích lỗi (Error Analysis) — [trang]
    - 4.4.1. Phân tích kết quả đạt được — [trang]
    - 4.4.2. Phân tích trường hợp chưa đạt — [trang]
    - 4.4.3. Giới hạn của thực nghiệm — [trang]
- Chương 5. KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN — [trang]
  - 5.1. Kết luận — [trang]
    - 5.1.1. Kết quả đạt được — [trang]
    - 5.1.2. Mức độ đáp ứng mục tiêu — [trang]
  - 5.2. Hạn chế của đề tài — [trang]
  - 5.3. Hướng phát triển trong tương lai — [trang]
    - 5.3.1. Cải thiện xử lý tài liệu và chất lượng hỏi đáp — [trang]
    - 5.3.2. Cải tiến chức năng học tập và cộng tác — [trang]
    - 5.3.3. Tối ưu vận hành và đánh giá — [trang]
- TÀI LIỆU THAM KHẢO — [trang]
- PHỤ LỤC — [trang]

---

## DANH MỤC HÌNH

- Hình 2.1. Kiến trúc RAG cơ bản — [trang]
- Hình 2.2. Quy trình truy xuất kết hợp — [trang]
- Hình 2.3. Các khía cạnh đánh giá hệ thống RAG — [trang]
- Hình 3.1. Biểu đồ ca sử dụng tổng quát — [trang]
- Hình 3.2. Kiến trúc tổng thể Mora — [trang]
- Hình 3.3. Luồng xử lý tài liệu — [trang]
- Hình 3.4. Luồng điều phối và thu thập bằng chứng — [trang]
- Hình 3.5. Biểu đồ thực thể và quan hệ dữ liệu — [trang]
- Hình 3.6. Trình tự xử lý tài liệu — [trang]
- Hình 3.7. Trình tự hỏi đáp AI — [trang]
- Hình 3.8. Biểu đồ tuần tự chat nhóm — [trang]
- Hình 3.9. Biểu đồ tuần tự tạo bộ ôn tập — [trang]
- Hình 4.1. Mô hình triển khai thực tế — [trang]
- Hình 4.2. Giao diện đăng nhập Mora — [trang]
- Hình 4.3. Danh sách không gian học tập — [trang]
- Hình 4.4. Quản lý thành viên Space — [trang]
- Hình 4.5. Tải và theo dõi tài liệu PDF — [trang]
- Hình 4.6. Giao diện xem tài liệu — [trang]
- Hình 4.7. Hội thoại nhóm trong Space — [trang]
- Hình 4.8. Hỏi đáp AI và trích dẫn nguồn — [trang]
- Hình 4.9. Đối chiếu trích dẫn với tài liệu — [trang]
- Hình 4.10. Phản hồi khi thiếu căn cứ — [trang]
- Hình 4.11. Danh sách bộ ôn tập và flashcard — [trang]
- Hình 4.12. Giao diện làm và chấm quiz — [trang]
- Hình 4.13. Giao diện quản trị hệ thống — [trang]
- Hình 4.14. Ví dụ tài liệu và trang bằng chứng trong benchmark — [trang]
- Hình 4.15. Tổng hợp kết quả benchmark theo nhóm câu hỏi — [trang]
- Hình 4.16. Phân bố thời gian phản hồi — [trang]
- Hình 4.17. Trace phân tích một trường hợp chưa đạt — [trang]

---

## DANH MỤC BẢNG

- Bảng 3.1. Các yêu cầu chức năng chính của hệ thống — [trang]
- Bảng 3.2. Đặc tả rút gọn ca sử dụng hỏi AI; cần đối chiếu kiểm thử — [trang]
- Bảng 3.3. Các nhóm dữ liệu chính theo entity của dự án — [trang]
- Bảng 4.1. Phân bố ca đánh giá theo dataset của dự án — [trang]
- Bảng 4.2. Khung trình bày kết quả đánh giá; chưa có số liệu — [trang]

---

## DANH MỤC TỪ VIẾT TẮT

| Từ viết tắt | Cụm từ đầy đủ | Ý nghĩa |
| --- | --- | --- |
| AI | Artificial Intelligence | Trí tuệ nhân tạo |
| API | Application Programming Interface | Giao diện lập trình ứng dụng |
| BM25 | Best Matching 25 | Phương pháp xếp hạng kết quả tìm kiếm từ khóa |
| ERD | Entity–Relationship Diagram | Biểu đồ thực thể và quan hệ |
| HTTP | Hypertext Transfer Protocol | Giao thức truyền siêu văn bản |
| JWT | JSON Web Token | Định dạng token dùng cho xác thực |
| LLM | Large Language Model | Mô hình ngôn ngữ lớn |
| PDF | Portable Document Format | Định dạng tài liệu di động |
| RAG | Retrieval-Augmented Generation | Sinh tăng cường truy xuất |
| REST | Representational State Transfer | Phong cách kiến trúc giao diện dịch vụ |
| RRF | Reciprocal Rank Fusion | Phương pháp hợp nhất theo thứ hạng nghịch đảo |
| STOMP | Simple Text Oriented Messaging Protocol | Giao thức nhắn tin hướng văn bản |
| UML | Unified Modeling Language | Ngôn ngữ mô hình hóa thống nhất |

---

## Tóm tắt khóa luận

Việc học tập với tài liệu số thường đòi hỏi người học tìm kiếm thông tin trong nhiều trang, đối chiếu các nguồn và trao đổi kết quả với thành viên khác. Mô hình ngôn ngữ lớn hỗ trợ diễn đạt và tổng hợp thông tin, nhưng có thể sinh nội dung không được tài liệu hỗ trợ. Khả năng kiểm tra vị trí nguồn vì vậy là yêu cầu quan trọng đối với một hệ thống hỏi đáp phục vụ học tập.

Khóa luận trình bày Mora, nền tảng web tổ chức hoạt động học tập theo không gian cộng tác. Người dùng có thể quản lý tài liệu PDF, trao đổi trong nhóm, đặt câu hỏi cho trợ lý AI và tạo bộ ôn tập. Hệ thống gồm giao diện React, backend Spring Boot và dịch vụ AI xây dựng bằng FastAPI. Backend quản lý quyền truy cập, dữ liệu nghiệp vụ và hội thoại; dịch vụ AI xử lý tài liệu, lập chỉ mục và hỗ trợ trả lời câu hỏi.

Giải pháp hỏi đáp sử dụng sinh tăng cường truy xuất (Retrieval-Augmented Generation, RAG). Tài liệu được phân tích theo trang, phân đoạn và lập chỉ mục để giữ liên hệ giữa nội dung và nguồn. Khi nhận câu hỏi, hệ thống xác định ý định, phạm vi và kế hoạch tìm hoặc đọc bằng chứng; truy xuất kết hợp tín hiệu ngữ nghĩa với từ khóa, sau đó xếp hạng lại các đoạn phù hợp. Câu trả lời theo tài liệu được kiểm tra cùng thông tin trích dẫn; trường hợp không đủ căn cứ được thông báo theo trạng thái xử lý tương ứng. Cơ chế này hỗ trợ người học đối chiếu nguồn nhưng không bảo đảm mọi phản hồi đều chính xác.

Mã nguồn hiện có thể hiện các chức năng quản lý không gian, tài liệu, hội thoại và bộ ôn tập, cùng pipeline hỏi đáp có trích dẫn. Để đánh giá, dự án xây dựng bộ 60 tình huống trên ba tài liệu PDF, chia thành 15 ca phát triển và 45 ca kiểm thử. Bộ dữ liệu bao gồm câu hỏi tra cứu, đọc bảng và sơ đồ, tính toán, tổng hợp, câu hỏi nối tiếp và trường hợp thiếu căn cứ. Quy trình đánh giá dự kiến xem xét nội dung, trích dẫn và thời gian phản hồi. Tại thời điểm hoàn thiện bản thảo này chưa có báo cáo kết quả chạy được cung cấp, nên chưa thể đưa ra kết luận định lượng về chất lượng hệ thống.

> **Cần hoàn thiện trước khi nộp:** Bổ sung kết quả và kết luận từ lượt thực nghiệm đã chốt; kiểm tra độ dài tóm tắt sau khi dàn trang để đạt 1–2 trang theo quy định.

# Chương 1. MỞ ĐẦU

## 1.1. Lý do chọn đề tài

### 1.1.1. Nhu cầu học tập và khai thác tài liệu số

Sự phát triển của tài liệu số tạo điều kiện để người học tiếp cận bài giảng, giáo trình và tài liệu kỹ thuật ở nhiều định dạng và mức độ chi tiết. Tuy nhiên, việc tìm một khái niệm, đối chiếu bảng số liệu hoặc tổng hợp kiến thức từ nhiều trang vẫn đòi hỏi người học đọc, tìm kiếm và ghi chép thủ công. Trong học tập nhóm, các thành viên còn cần chia sẻ nguồn và trao đổi về cùng một nội dung.

Một công cụ hỗ trợ học tập vì vậy cần tạo điều kiện cho người dùng tổ chức tài liệu theo ngữ cảnh học tập, trao đổi với nhau và nhanh chóng xác định vị trí thông tin trong tài liệu. Đây là bối cảnh hình thành đề tài Mora.

Trong môi trường học tập theo nhóm, cùng một bộ tài liệu thường được sử dụng cho nhiều hoạt động: đọc trước bài giảng, thảo luận, làm bài tập và ôn tập. Mỗi hoạt động đòi hỏi một cách tiếp cận khác nhau. Câu hỏi tra cứu trực tiếp cần xác định đoạn hoặc trang có thông tin cụ thể; yêu cầu tổng quan cần xem xét phạm vi rộng hơn; trong khi câu hỏi nối tiếp lại phụ thuộc vào nội dung của các lượt trao đổi trước.

Nếu mỗi thành viên tự lưu tệp và tự ghi chép, nhóm có thể gặp khó khăn trong việc duy trì ngữ cảnh chung: một nhận xét không rõ dựa trên tài liệu nào, câu trả lời không chỉ ra vị trí cần đọc, hoặc các thành viên không thấy cùng lịch sử trao đổi. Vì vậy, tổ chức tài liệu theo không gian học tập và lưu trữ hội thoại là các yêu cầu nghiệp vụ có liên hệ trực tiếp với bài toán hỏi đáp.

### 1.1.2. Hạn chế của phương pháp hỗ trợ hiện có

Mô hình ngôn ngữ lớn có khả năng diễn đạt và trả lời bằng ngôn ngữ tự nhiên, nhưng câu trả lời có thể chứa thông tin không có căn cứ hoặc không phù hợp với tài liệu đang xét. Khi nguồn tài liệu dài, việc đưa toàn bộ nội dung vào ngữ cảnh cũng chịu giới hạn về dung lượng và chi phí. Ngoài ra, câu trả lời không kèm vị trí nguồn khiến người học khó kiểm tra lại.

Retrieval-Augmented Generation (RAG) đưa thông tin được truy xuất vào quá trình tạo câu trả lời [1]. Cách tiếp cận này tạo cơ sở để hệ thống chỉ dẫn nguồn, nhưng chất lượng vẫn phụ thuộc vào việc trích xuất, chọn bằng chứng và tổng hợp; trích dẫn không tự bảo đảm câu trả lời đúng.

Một câu trả lời có thể đúng về kiến thức chung nhưng không trả lời đúng yêu cầu “theo tài liệu” nếu giáo trình sử dụng cách định nghĩa hoặc thuật ngữ riêng. Trong báo cáo này, câu trả lời có căn cứ được hiểu theo nghĩa vận hành: hệ thống cung cấp thông tin về nguồn đã sử dụng để người đọc kiểm tra; mức độ chính xác vẫn phải được đánh giá riêng.

Sự phân biệt này ảnh hưởng đến thiết kế. Người dùng cần giới hạn tập tài liệu được sử dụng, còn hệ thống cần duy trì liên kết giữa nội dung đã trích xuất và trang PDF gốc. Khi nguồn không đủ, việc thông báo giới hạn là một hành vi cần được kiểm thử, bởi việc tạo một câu trả lời có vẻ hợp lý nhưng không có bằng chứng có thể gây hiểu nhầm.

## 1.2. Mục tiêu của đề tài

### 1.2.1. Mục tiêu về nền tảng học tập

Đề tài hướng đến xây dựng ứng dụng web cho phép người dùng tạo và tham gia không gian học tập, quản lý thành viên, tải tài liệu PDF và trao đổi trong nhóm. Các chức năng này tạo một ngữ cảnh chung để nhóm tổ chức tài liệu và thảo luận. Đề cương ban đầu còn đặt mục tiêu xây dựng ghi chú chung cho các thành viên; mức độ hiện thực mục tiêu này được đối chiếu ở Chương 5.

Mục tiêu sản phẩm có thể được xem xét theo chuỗi hoạt động: người dùng đăng nhập, tham gia Space, tải tài liệu, trao đổi với thành viên, đặt câu hỏi hoặc tạo nội dung ôn tập. Mỗi bước đều phụ thuộc vào việc nhận diện người dùng và duy trì quan hệ giữa dữ liệu với Space. Một chức năng chỉ được coi là hoàn thành theo nghĩa kiểm thử khi luồng thành công và các tình huống không đủ quyền hoặc dữ liệu không sẵn sàng đều được xem xét.

### 1.2.2. Mục tiêu về trợ lý AI

Trợ lý AI tiếp nhận câu hỏi trong không gian học tập, sử dụng tài liệu thuộc phạm vi được phép để tìm bằng chứng và sinh phản hồi có thông tin nguồn khi phù hợp. Hệ thống đồng thời hỗ trợ tạo bộ ôn tập gồm flashcard và câu hỏi trắc nghiệm từ tài liệu đã chọn.

Mục tiêu kỹ thuật không giới hạn ở việc gửi toàn bộ văn bản cho mô hình. Pipeline phải xác định thông tin cần tìm, chọn phạm vi phù hợp, thu thập bằng chứng và đưa nguồn cho người dùng. Với tác vụ ôn tập, dữ liệu đầu vào vẫn xuất phát từ tài liệu mà người dùng lựa chọn; sản phẩm cần cho phép xem và sử dụng kết quả trong ngữ cảnh Space.

### 1.2.3. Mục tiêu đánh giá

Đề tài xây dựng quy trình đánh giá có thể lặp lại với bộ câu hỏi, đáp án và trang bằng chứng tham chiếu. Các khía cạnh cần đo gồm nội dung, trích dẫn, xử lý thiếu căn cứ, khả năng hiểu câu hỏi nối tiếp và thời gian phản hồi. Mục tiêu đo lường không đồng nghĩa với việc các chỉ tiêu đã đạt một ngưỡng cụ thể.

## 1.3. Đối tượng và phạm vi nghiên cứu

### 1.3.1. Đối tượng nghiên cứu

Đối tượng nghiên cứu gồm tài liệu học tập PDF, nhu cầu học tập cộng tác và các kỹ thuật phân tích tài liệu, biểu diễn ngữ nghĩa, truy xuất thông tin và sinh câu trả lời dựa trên bằng chứng. Đối tượng sử dụng chính là người học cần trao đổi và khai thác tài liệu trong một không gian chung.

### 1.3.2. Phạm vi hệ thống

Phạm vi hiện thực tập trung vào ứng dụng web với frontend, backend và AI Service; tài liệu đầu vào được mô tả trong báo cáo là PDF. Phần đánh giá sử dụng bộ dữ liệu nội bộ gồm ba tệp PDF và các câu hỏi tham chiếu; kết quả trên bộ này không đại diện cho mọi loại tài liệu hoặc mọi nhóm người dùng.

> **Cần xác nhận:** Chuyên ngành và các thay đổi phạm vi so với đề cương đã đăng ký, nếu có.

Trong giới hạn của bản thảo, “dựa trên tài liệu” không đồng nghĩa với việc tất cả nội dung trong PDF đều được đọc chính xác. Quá trình chuyển trang thành nội dung văn bản và các bước truy xuất có thể mất thông tin. Báo cáo do đó mô tả cả chuỗi từ dữ liệu đầu vào đến câu trả lời, thay vì chỉ đánh giá riêng mô hình sinh.

Không gian học tập là ranh giới tổ chức dữ liệu và phân quyền trong hệ thống.

## 1.4. Phương pháp nghiên cứu

### 1.4.1. Nghiên cứu lý thuyết và khảo sát

Tác giả nghiên cứu tài liệu về mô hình ngôn ngữ, RAG, tìm kiếm thông tin và đánh giá hệ thống hỏi đáp; đồng thời khảo sát các hướng tiếp cận hỗ trợ làm việc với nguồn tài liệu. Các công trình liên quan được phân tích theo phương pháp, mục tiêu và phạm vi đánh giá.

### 1.4.2. Phương pháp xây dựng và thực nghiệm

Quá trình thực hiện gồm xác định yêu cầu, phân tích và thiết kế, hiện thực từng thành phần, kiểm thử chức năng và đánh giá thực nghiệm. Mã nguồn, cấu hình và trace được dùng làm căn cứ mô tả luồng xử lý; bộ benchmark được dùng để đánh giá có hệ thống trên các tình huống được chuẩn bị trước.

Đối với phương pháp thực nghiệm, cần tách quá trình phát triển khỏi quá trình đánh giá cuối. Tập dev có thể được dùng để kiểm tra và điều chỉnh, còn tập test được sử dụng sau khi cấu hình đã được chốt. Trước mỗi lượt chạy, cần lưu phiên bản mã nguồn, dữ liệu, cấu hình và điều kiện môi trường; sau đó tổng hợp cả kết quả thành công, thất bại và các ca chưa thể đánh giá.

Quá trình phân tích kết quả không chỉ dừng ở điểm trung bình. Một ca có thể trượt do đọc sai nội dung PDF, thiếu trang trong kết quả truy xuất hoặc bước tổng hợp bỏ qua bằng chứng. Phân loại các nguyên nhân này giúp liên hệ kết quả định lượng với quyết định kỹ thuật.

## 1.5. Bố cục khóa luận

Khóa luận gồm năm chương: Chương 1 trình bày bài toán và mục tiêu; Chương 2 trình bày tổng quan và cơ sở lý thuyết; Chương 3 phân tích và thiết kế; Chương 4 trình bày hiện thực và đánh giá; Chương 5 kết luận, nêu hạn chế và hướng phát triển.

# Chương 2. TỔNG QUAN VÀ CƠ SỞ LÝ THUYẾT

## 2.1. Khảo sát các hệ thống và nghiên cứu liên quan

### 2.1.1. Các hướng tiếp cận và công trình liên quan

Lewis và cộng sự đề xuất kết hợp mô hình sinh với bộ nhớ ngoài được truy xuất để giải quyết các tác vụ cần tri thức [1]. Hướng tiếp cận này tạo cơ sở cho việc đưa nội dung tài liệu vào ngữ cảnh trả lời, song chất lượng đầu ra vẫn phụ thuộc vào cả truy xuất và sinh.

Liu và cộng sự khảo sát khả năng sử dụng ngữ cảnh dài trên các bài toán hỏi đáp nhiều tài liệu và truy xuất giá trị. Nghiên cứu cho thấy hiệu năng của các mô hình được khảo sát có thể giảm khi thông tin liên quan nằm ở giữa ngữ cảnh dài [2]. Kết quả này cho thấy việc đưa nhiều nội dung vào lời nhắc không đồng nghĩa với việc mô hình sử dụng hiệu quả toàn bộ thông tin.

Ở khía cạnh đánh giá, Ragas đề xuất các phép đo cho nhiều thành phần của hệ thống RAG, gồm chất lượng ngữ cảnh và mức độ câu trả lời bám sát ngữ cảnh [3]. ARES cũng nghiên cứu đánh giá tự động các khía cạnh của RAG, kết hợp bộ đánh giá được điều chỉnh theo tác vụ với dữ liệu gán nhãn để ước lượng chất lượng [4]. Các phương pháp này hỗ trợ phân tích ở quy mô lớn, nhưng cần xem xét dữ liệu, cấu hình và sai số của bộ đánh giá khi diễn giải kết quả.

### 2.1.2. So sánh và xác định vấn đề

Các công trình trên tập trung vào những vấn đề bổ sung cho nhau: Lewis và cộng sự nghiên cứu phương pháp kết hợp truy xuất với sinh [1]; Liu và cộng sự phân tích việc sử dụng ngữ cảnh dài [2]; Ragas và ARES tập trung vào đánh giá [3], [4]. Chúng không trực tiếp chứng minh chất lượng hoặc ưu thế của Mora.

Từ các hướng tiếp cận đó, đề tài tập trung tổ chức tài liệu và hội thoại trong không gian học tập chung, kết hợp hỏi đáp theo phạm vi nguồn được chọn và thông tin trích dẫn. Việc đánh giá cần phân biệt chất lượng câu trả lời, tính phù hợp của nguồn và hành vi khi thiếu căn cứ. Bộ đánh giá nội bộ được xây dựng để khảo sát các khía cạnh này trong phạm vi dữ liệu của dự án; chưa có cơ sở khẳng định ưu thế so với hệ thống khác nếu chưa thực hiện đối chứng.

## 2.2. Cơ sở lý thuyết về Mô hình ngôn ngữ lớn (LLM) và RAG

### 2.2.1. Mô hình ngôn ngữ lớn và hiện tượng ảo giác

Mô hình ngôn ngữ lớn sinh phản hồi dựa trên ngữ cảnh và các quy luật đã học từ dữ liệu. Một phản hồi lưu loát vẫn có thể chứa nội dung sai hoặc không được nguồn hỗ trợ. Do đó, trong bài toán học tập theo tài liệu, cần phân biệt tính mạch lạc của câu trả lời với tính đúng đắn và khả năng đối chiếu nguồn.

Về mặt sử dụng, mô hình ngôn ngữ nhận đầu vào gồm chỉ dẫn và ngữ cảnh rồi tạo đầu ra theo xác suất. Điều này cho phép hệ thống diễn đạt lại, tổng hợp hoặc trích xuất theo yêu cầu, nhưng kết quả phụ thuộc vào cách cung cấp thông tin và cấu hình mô hình. Ngữ cảnh dài không tự bảo đảm mô hình sẽ sử dụng đúng mọi chi tiết; hiện tượng này đã được quan sát trong các thí nghiệm hỏi đáp và truy xuất thông tin của Liu và cộng sự [2].

Trong báo cáo, cần phân biệt ít nhất ba loại sai sót: thông tin được sinh không xuất hiện trong bằng chứng; thông tin có trong bằng chứng nhưng được diễn đạt sai hoặc thiếu điều kiện; và thông tin đúng trong bối cảnh khác nhưng không trả lời theo nguồn được yêu cầu. Việc đánh giá một trong các loại trên không thay thế hoàn toàn các loại còn lại.

### 2.2.2. Kiến trúc RAG cơ bản

Trong kiến trúc RAG, dữ liệu nguồn được chuẩn bị để có thể truy xuất; khi nhận câu hỏi, hệ thống chọn thông tin liên quan và đưa thông tin đó vào lời nhắc sinh [1]. Phương pháp này giúp gắn phản hồi với nguồn bên ngoài, nhưng nếu truy xuất thiếu nội dung hoặc dữ liệu đầu vào được phân tích sai, bước sinh vẫn có thể tạo kết quả không đầy đủ.

Pipeline RAG thường gồm hai giai đoạn. Ở giai đoạn chuẩn bị, tài liệu được phân tích thành các đơn vị có thể lưu và tìm kiếm. Ở giai đoạn trả lời, câu hỏi được chuyển thành truy vấn, bộ truy xuất trả ứng viên và mô hình sử dụng một phần ứng viên làm ngữ cảnh [1]. Trong ứng dụng có trích dẫn, mỗi đơn vị phải giữ metadata đủ để truy nguyên nguồn.

Sai sót có thể lan truyền qua từng giai đoạn. Một bảng bị chuyển sai thành văn bản làm cho chỉ mục chứa dữ liệu sai; bộ truy xuất có thể tìm đúng đoạn đã sai đó; bước sinh sau cùng lại diễn đạt nhất quán với ngữ cảnh nhưng không đúng PDF. Vì vậy, faithfulness đối với ngữ cảnh và tính đúng đắn đối với tài liệu gốc là hai vấn đề có liên quan nhưng không đồng nhất.

> **Vị trí chờ hình:** Sơ đồ tự xây dựng thể hiện tài liệu → phân đoạn/lập chỉ mục → truy xuất theo câu hỏi → mô hình sinh → câu trả lời và nguồn.

*Hình 2.1. Kiến trúc RAG cơ bản. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 2.2.3. Định tuyến truy vấn và kế hoạch tìm bằng chứng

Câu hỏi chi tiết, yêu cầu tổng quan và yêu cầu đọc trang cụ thể đòi hỏi cách chọn ngữ cảnh khác nhau. Định tuyến có thể xác định loại yêu cầu và phạm vi nguồn, sau đó lập kế hoạch tìm kiếm hoặc đọc theo thứ tự. Việc định tuyến cũng cần xử lý câu hỏi nối tiếp và trường hợp chưa xác định được đối tượng đang hỏi.

Định tuyến còn giúp xử lý sự khác nhau giữa “giải thích khái niệm X”, “tóm tắt toàn bộ tài liệu” và “đọc trang 12”. Với câu hỏi chi tiết, một số đoạn liên quan có thể đủ làm căn cứ; với yêu cầu tổng quan, chỉ chọn vài đoạn có điểm tương đồng cao có thể bỏ qua các phần quan trọng. Câu hỏi yêu cầu trang cụ thể đặt thêm ràng buộc về vị trí và thứ tự đọc.

Đối với hội thoại nhiều lượt, từ chỉ định như “phần đó” hoặc “giải thích thêm” cần được liên kết với lịch sử. Nếu lịch sử không xác định được đối tượng, hệ thống cần yêu cầu làm rõ thay vì tự chọn một chủ đề. Việc không có tên tài liệu không phải lúc nào cũng đồng nghĩa với câu hỏi mơ hồ, vì phạm vi có thể đã được người dùng chọn trên giao diện.

## 2.3. Các thuật toán truy xuất thông tin và xếp hạng lại

### 2.3.1. Phân đoạn văn bản, embedding và tìm kiếm ngữ nghĩa

Phân đoạn chia văn bản thành các đơn vị thuận tiện cho tìm kiếm và đưa vào ngữ cảnh. Mô hình embedding ánh xạ câu truy vấn và đoạn văn bản thành vector; tìm kiếm dense chọn các vector có độ tương đồng cao. Ranh giới đoạn và chất lượng biểu diễn ảnh hưởng đến việc bằng chứng cần thiết có được tìm thấy hay không.

Kích thước và ranh giới đoạn tạo ra sự đánh đổi. Đoạn quá ngắn có thể mất định nghĩa, điều kiện hoặc phần tiêu đề; đoạn quá dài có thể đưa nhiều nội dung không liên quan vào ngữ cảnh. Metadata trang giúp giữ quan hệ với PDF ngay cả khi nội dung được chia nhỏ.

Cho hai vector khác không x và y, độ tương đồng cosine được định nghĩa là tích vô hướng x·y chia cho tích độ dài của chúng. Kết quả phản ánh góc giữa các vector, không trực tiếp chứng minh rằng đoạn được tìm có đầy đủ căn cứ. Cách đo tương đồng và cấu hình chỉ mục cụ thể phải được mô tả theo phiên bản triển khai.

### 2.3.2. Tìm kiếm từ khóa bằng BM25

BM25 là một họ hàm xếp hạng trong truy xuất thông tin dựa trên các tín hiệu từ khóa, bao gồm tần suất từ trong tài liệu, mức độ phổ biến của từ và độ dài tài liệu [5]. Phương pháp này hữu ích khi câu hỏi chứa thuật ngữ, tên hoặc chuỗi ký tự cụ thể.

Trực giác của BM25 là một từ xuất hiện trong nhiều tài liệu thường ít hữu ích hơn trong việc phân biệt tài liệu liên quan, trong khi số lần xuất hiện trong một tài liệu có thể cung cấp tín hiệu về mức độ liên quan [5]. Cơ chế chuẩn hóa độ dài giúp hạn chế việc tài liệu dài luôn có lợi thế chỉ vì chứa nhiều từ hơn.

Trong Mora, chỉ mục BM25 được tổ chức trong bộ nhớ theo Space. Mã nguồn có cơ chế dựng lại chỉ mục từ dữ liệu lưu trữ khi cần; trạng thái chỉ mục là một điều kiện cần ghi nhận khi lặp lại thực nghiệm.

### 2.3.3. Truy xuất kết hợp và hợp nhất kết quả

Tìm kiếm kết hợp tận dụng cả tín hiệu ngữ nghĩa lẫn từ khóa. Reciprocal Rank Fusion (RRF) kết hợp các danh sách bằng cách cộng đóng góp nghịch đảo theo thứ hạng của mỗi kết quả [6]. Cách kết hợp theo thứ hạng giúp tránh phải trực tiếp so sánh điểm số có thang đo khác nhau.

Với một đoạn d, điểm RRF có thể biểu diễn bằng tổng 1/(k + r_i(d)) trên các danh sách i chứa đoạn đó; r_i là thứ hạng và k là hằng số điều tiết [6]. Một đoạn xuất hiện ở vị trí cao trong nhiều danh sách thường nhận tổng điểm cao hơn. Phương pháp phụ thuộc thứ hạng hơn là giá trị điểm gốc.

Truy xuất lai hữu ích khi hai phương pháp bổ sung thông tin cho nhau, nhưng cũng có thể đưa thêm ứng viên nhiễu. Do đó, đánh giá phải quan sát tập ứng viên thực tế và kết quả cuối cùng, không mặc định việc kết hợp luôn tốt hơn từng phương pháp riêng lẻ.

> **Vị trí chờ hình:** Sơ đồ hai nhánh dense và BM25, hợp nhất RRF, xếp hạng lại và chọn ngữ cảnh.

*Hình 2.2. Quy trình truy xuất kết hợp. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 2.3.4. Xếp hạng lại với FlashRank

Sau khi thu được tập ứng viên, bước xếp hạng lại đánh giá mức liên quan giữa câu hỏi và từng đoạn để chọn ngữ cảnh đưa vào mô hình. Mora sử dụng FlashRank; theo mã nguồn, khi bước này không khả dụng hoặc gặp lỗi, hệ thống có phương án dùng thứ hạng RRF.

Reranker nhận từng cặp câu hỏi–ứng viên và tạo thứ hạng mới theo mức phù hợp. Một bước xếp hạng lại thường tốn thêm xử lý, vì vậy hệ thống giới hạn số ứng viên và số đoạn cuối đưa vào ngữ cảnh. Nếu thành phần này bị lỗi, việc dự phòng bằng kết quả RRF giúp duy trì luồng xử lý nhưng có thể ảnh hưởng chất lượng; ảnh hưởng đó cần đo thay vì giả định.

## 2.4. Phương pháp đánh giá hệ thống RAG

### 2.4.1. Đánh giá nội dung và trích dẫn

Đánh giá nội dung kiểm tra câu trả lời có bao gồm các ý bắt buộc hay không. Đánh giá trích dẫn đối chiếu cặp tài liệu–trang với bằng chứng tham chiếu và phạm vi được chọn. Với câu hỏi thiếu căn cứ, tiêu chí phù hợp là hệ thống thể hiện giới hạn thay vì khẳng định có đáp án không được hỗ trợ. Cần xem riêng các trường hợp lỗi thực thi và trường hợp có phản hồi nhưng chất lượng chưa đạt.

Với câu trả lời có nhiều ý, việc chấm đạt nên dựa trên các ý bắt buộc được định nghĩa trước, không chỉ so sánh chuỗi văn bản. Một câu có thể diễn đạt khác đáp án tham chiếu nhưng vẫn đúng nội dung. Ngược lại, câu có một số từ trùng khớp nhưng thiếu điều kiện quan trọng không nên được tính là đầy đủ.

Đối với trích dẫn, cần tách sự hiện diện của một trang liên quan khỏi việc bằng chứng đó thực sự hỗ trợ nội dung được khẳng định. Quy trình benchmark của Mora kiểm tra nhóm trang bằng chứng và phạm vi tài liệu; kiểm tra thủ công vẫn cần thiết cho những trường hợp cần xác minh quan hệ giữa từng ý và nguồn.

### 2.4.2. Các độ đo Ragas

Ragas là một khung đánh giá tự động cho hệ thống RAG [3]. Các độ đo được sử dụng trong quy trình của dự án gồm Faithfulness, Answer Relevancy, Context Precision và Context Recall. Điểm đánh giá phụ thuộc cấu hình và dữ liệu đầu vào; vì vậy phải báo số ca được chấm, bỏ qua và lỗi, đồng thời đối chiếu với kiểm tra nội dung và trích dẫn.

Faithfulness tập trung vào sự hỗ trợ của ngữ cảnh đối với câu trả lời; Answer Relevancy xem xét mức phù hợp với câu hỏi. Context Precision và Context Recall liên quan chất lượng và độ bao phủ ngữ cảnh truy xuất. Ý nghĩa cụ thể của phép tính phụ thuộc phiên bản Ragas, cấu hình judge và dữ liệu tham chiếu [3].

Điểm cao trên một tiêu chí không đủ để khẳng định hệ thống đáp ứng toàn bộ mục tiêu. Ví dụ, ngữ cảnh liên quan nhưng thiếu một trang bắt buộc có thể dẫn đến câu trả lời chưa đầy đủ. Báo cáo cần đi kèm cấu hình, số lượng mẫu, giá trị thiếu và các trường hợp điển hình.

> **Vị trí chờ hình:** Sơ đồ liên hệ câu hỏi, ngữ cảnh, câu trả lời, đáp án tham chiếu với các nhóm độ đo Ragas.

*Hình 2.3. Các khía cạnh đánh giá hệ thống RAG. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 2.4.3. Đánh giá hiệu năng và khả năng theo dõi

Độ trễ mô tả thời gian từ khi gửi yêu cầu đến khi nhận phản hồi; phân vị p50 và p95 giúp trình bày phân bố thay vì chỉ dùng giá trị trung bình. Trace ghi nhận các bước trong pipeline, hỗ trợ phân tích việc bằng chứng bị bỏ sót ở giai đoạn nào. Thời gian và tỷ lệ hoàn thành cần đi kèm điều kiện chạy cụ thể.

Đối với độ trễ, p50 là ngưỡng mà một nửa các quan sát không vượt quá, còn p95 phản ánh vùng chậm hơn trong phân bố. Hai chỉ số nên tính trên cùng định nghĩa mẫu, ví dụ các request thành công, và báo số lượng mẫu tương ứng. Không được trộn các yêu cầu lỗi vào trung bình mà không giải thích cách tính.

Trace giúp xác định thời gian và dữ liệu đi qua các bước như router, truy xuất, đọc và sinh. Tuy nhiên trace là dữ liệu quan sát của lượt chạy, không tự giải thích nguyên nhân gốc; cần đối chiếu log, nguồn và cấu hình.

## 2.5. Công nghệ và công cụ phát triển

### 2.5.1. Công nghệ giao diện và backend

Frontend sử dụng React và TypeScript để cung cấp giao diện web. Backend Spring Boot cung cấp API nghiệp vụ, xác thực JWT và giao tiếp thời gian thực qua WebSocket/STOMP. Các thành phần này phối hợp để người dùng tương tác với dữ liệu và trao đổi trong không gian học tập.

### 2.5.2. Dịch vụ AI và lưu trữ

AI Service sử dụng FastAPI và dịch vụ OpenAI cho các tác vụ xử lý tài liệu, embedding và sinh phản hồi. PostgreSQL lưu dữ liệu nghiệp vụ; Qdrant phục vụ lưu trữ và truy xuất vector. Backend có cấu hình lưu tệp với Cloudflare R2 qua giao diện tương thích S3.

### 2.5.3. Môi trường triển khai và đánh giá

Docker Compose được cung cấp để điều phối stack local. Bộ benchmark gửi yêu cầu qua backend và ghi nhận kết quả; Phoenix hỗ trợ quan sát trace khi môi trường đánh giá được cấu hình. Môi trường này là căn cứ cho mô tả triển khai local, không mặc định đại diện cho hạ tầng production.

Đề cương ban đầu dự kiến sử dụng IBM Docling, Gemini và Supabase Storage. Trong phiên bản mã nguồn được khảo sát, dịch vụ AI sử dụng PDFium và OpenAI cho xử lý tài liệu, còn backend cấu hình lưu tệp trên Cloudflare R2 qua API tương thích S3. Các lựa chọn này phản ánh hiện thực hiện tại; việc thay đổi so với đề cương cần được xác nhận theo quy trình của cơ sở đào tạo.

# Chương 3. PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG

## 3.1. Phân tích yêu cầu hệ thống

### 3.1.1. Yêu cầu chức năng

Các nhóm chức năng chính gồm quản lý tài khoản; tạo và tham gia Space; quản lý thành viên và tài liệu; chat nhóm; hỏi AI theo tài liệu; tạo và sử dụng bộ ôn tập; quản trị người dùng, Space và tài liệu.

| Mã | Yêu cầu | Tác nhân |
| --- | --- | --- |
| F01 | Đăng ký, đăng nhập và quản lý tài khoản | Người dùng |
| F02 | Tạo, tham gia và quản lý Space theo quyền | Người dùng |
| F03 | Tải lên, xem và quản lý PDF | Thành viên Space |
| F04 | Gửi tin nhắn nhóm và câu hỏi AI | Thành viên Space |
| F05 | Tạo và sử dụng flashcard, quiz | Thành viên Space |
| F06 | Theo dõi và quản trị hệ thống | Quản trị viên |

*Bảng 3.1. Các yêu cầu chức năng chính của hệ thống.*

Ngoài luồng chính, hệ thống phải bảo đảm người dùng chỉ tiếp cận dữ liệu nằm trong phạm vi được phép. Thành viên có thể gửi câu hỏi và trao đổi trong Space mà họ được tham gia; các thao tác quản lý cần tuân theo vai trò thực tế của hệ thống. Người quản trị có góc nhìn và quyền quản lý khác với người dùng thông thường.

Các yêu cầu về tài liệu bao gồm theo dõi trạng thái xử lý và liên hệ kết quả với tệp gốc. Đối với AI, yêu cầu đầu ra không chỉ là một chuỗi văn bản mà còn gồm nguồn, tình trạng có tìm thấy câu trả lời và thông tin phục vụ hiển thị hoặc kiểm tra khi có.

### 3.1.2. Yêu cầu phi chức năng

Hệ thống cần kiểm tra danh tính và quyền truy cập Space cho API và kênh thời gian thực; bảo vệ cấu hình nhạy cảm tại các dịch vụ; lưu nguồn để người dùng có thể đối chiếu. Thời gian phản hồi và khả năng xử lý tải là các tiêu chí cần đo trong môi trường cụ thể. Các yêu cầu định lượng chưa có số mục tiêu được phê duyệt không được trình bày như cam kết đã đạt.

> **Cần cung cấp:** Các chỉ tiêu phi chức năng hoặc yêu cầu bảo mật đã được nhóm và giảng viên thống nhất, nếu có.

Bảo mật được xem xét qua xác thực yêu cầu, giới hạn truy cập Space, bảo vệ kết nối giữa các dịch vụ và quản lý bí mật cấu hình. Do WebSocket duy trì kết nối lâu hơn một yêu cầu REST, việc kiểm tra quyền đăng ký kênh cũng cần được mô tả riêng. Các yêu cầu này cần được xác minh bằng kiểm thử trên phiên bản chốt.

Khả năng quan sát bao gồm log trạng thái tài liệu và trace pipeline AI trong môi trường đánh giá. Khả năng bảo trì phụ thuộc vào việc phân định trách nhiệm giữa các dịch vụ và lưu cấu hình tái lập. Không có các yêu cầu định lượng chính thức trong dữ liệu đã cung cấp, vì thế báo cáo không đặt ra ngưỡng tùy ý.

### 3.1.3. Biểu đồ và đặc tả ca sử dụng

Một ca sử dụng tiêu biểu là hỏi AI theo tài liệu: thành viên có quyền truy cập mở Space, chọn tài liệu và nhập câu hỏi; backend kiểm tra quyền, lưu yêu cầu và chuyển thông tin tới AI Service; hệ thống trả lời cùng trích dẫn hoặc thông báo giới hạn khi không đủ căn cứ. Ngoại lệ gồm tài liệu chưa sẵn sàng, truy cập không hợp lệ và lỗi dịch vụ.

> **Cần bổ sung:** Biểu đồ use case hoàn chỉnh và bảng đặc tả có điều kiện trước, luồng chính, luồng thay thế và hậu điều kiện cho các ca tiêu biểu.

| Thành phần | Đặc tả ca sử dụng hỏi AI |
| --- | --- |
| Tác nhân chính | Thành viên Space đã xác thực |
| Điều kiện trước | Người dùng có quyền truy cập Space; tài liệu cần dùng đã sẵn sàng |
| Luồng chính | Chọn phạm vi, gửi câu hỏi, xử lý yêu cầu, xem phản hồi và nguồn |
| Luồng thay thế | Câu hỏi cần làm rõ hoặc tài liệu không đủ căn cứ |
| Ngoại lệ | Không có quyền, tài liệu chưa sẵn sàng hoặc dịch vụ gặp lỗi |
| Kết quả | Hội thoại được cập nhật theo kết quả xử lý |

*Bảng 3.2. Đặc tả rút gọn ca sử dụng hỏi AI; cần đối chiếu kiểm thử.*

Với ca tải tài liệu, điều kiện trước là người dùng có quyền thao tác trong Space và tệp đáp ứng định dạng được hỗ trợ. Kết quả không nhất thiết sẵn sàng ngay sau khi gửi: xử lý diễn ra bất đồng bộ và trạng thái cuối có thể là thành công hoặc thất bại.

> **Vị trí chờ hình:** Sơ đồ UML thể hiện người dùng, thành viên Space và quản trị viên cùng các ca sử dụng chính; đối chiếu vai trò thực tế.

*Hình 3.1. Biểu đồ ca sử dụng tổng quát. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

## 3.2. Kiến trúc tổng thể hệ thống (System Architecture)

### 3.2.1. Các thành phần và tương tác

Frontend giao tiếp với backend qua REST và WebSocket. Backend quản lý xác thực, nghiệp vụ, dữ liệu quan hệ và tệp; AI Service thực hiện phân tích PDF, lập chỉ mục và xử lý câu hỏi. Qdrant phục vụ truy xuất vector, còn OpenAI được gọi từ dịch vụ AI.

```mermaid
flowchart LR
 U[Người dùng] --> F[Frontend React]
 F -->|REST và WebSocket| B[Backend Spring Boot]
 B --> P[(PostgreSQL)]
 B --> O[(Kho tệp R2)]
 B -->|HTTP| A[AI Service FastAPI]
 A --> Q[(Qdrant)]
 A --> M[OpenAI]
```

*Hình 3.2. Kiến trúc tổng thể Mora; tác giả tổng hợp từ mã nguồn dự án.*

Thiết kế này phân biệt đường dữ liệu đồng bộ và bất đồng bộ. Một số thao tác như gửi yêu cầu thông qua API cần phản hồi cho frontend, trong khi việc xử lý PDF có thể kéo dài và được theo dõi qua trạng thái. WebSocket được sử dụng để phát sự kiện hội thoại tới các client đang theo dõi Space.

Frontend không trực tiếp gọi AI Service trong kiến trúc mô tả. Backend là điểm kiểm tra quyền và điều phối thông tin cần thiết, nhờ đó logic truy cập dữ liệu không phụ thuộc vào việc client tự chọn đúng phạm vi.

### 3.2.2. Vai trò và ranh giới dịch vụ

Backend tập trung vào danh tính, quyền, nghiệp vụ Space và lưu vết hội thoại. AI Service đóng gói các thành phần đặc thù như phân tích PDF, embedding, truy xuất và sinh câu trả lời. Việc chia thành dịch vụ cho phép các thành phần có môi trường và thư viện phù hợp, đồng thời tạo thêm yêu cầu về cấu hình kết nối và xử lý lỗi giữa dịch vụ.

Việc phân chia dịch vụ cũng tạo ra các điểm lỗi bổ sung: backend có thể truy cập cơ sở dữ liệu nhưng không kết nối được AI, hoặc AI có thể không truy cập được dịch vụ embedding và kho vector. Giao diện cần phản ánh trạng thái hoặc lỗi phù hợp, còn log vận hành cần đủ thông tin để xác định thành phần gặp lỗi mà không tiết lộ bí mật.

Trong môi trường local, Docker Compose mô tả các dịch vụ và mạng cần thiết. Sơ đồ triển khai thực tế chỉ được đưa vào báo cáo sau khi đối chiếu với môi trường mà nhóm đã vận hành.

## 3.3. Thiết kế luồng xử lý tài liệu (Document Ingestion Pipeline)

### 3.3.1. Tiếp nhận và xử lý PDF

Khi nhận PDF, backend lưu tệp và thông tin tài liệu, sau đó điều phối tác vụ xử lý bất đồng bộ. AI Service sử dụng PDFium để lấy ảnh trang và gọi mô hình phân tích nội dung; kết quả được gắn với số trang. Quy trình có các trạng thái UPLOADING, PARSING, INDEXING, READY và FAILED để theo dõi tiến độ.

```mermaid
flowchart LR
 U[Tải PDF] --> S[Lưu tệp và metadata]
 S --> P[Phân tích theo trang]
 P --> C[Phân đoạn và tạo embedding]
 C --> I[Lập chỉ mục]
 I --> R[Sẵn sàng hỏi đáp]
 P -->|Lỗi| F[FAILED]
 I -->|Lỗi| F
```

*Hình 3.3. Luồng xử lý tài liệu; tác giả tổng hợp từ mã nguồn dự án.*

Trạng thái xử lý cho phép phân biệt việc tệp đã được nhận với việc dữ liệu đã sẵn sàng để truy xuất. Một tài liệu ở trạng thái FAILED cần được xem xét log và xử lý lại theo quy trình tương ứng; không nên tính nó là tài liệu đã sẵn sàng trong benchmark.

Từ góc độ chất lượng, PDF có thể chứa văn bản, bảng và sơ đồ. Việc chuyển ảnh trang sang văn bản tạo điều kiện dùng cùng pipeline, nhưng các phần bố cục phức tạp có thể làm mất quan hệ hàng–cột hoặc vị trí. Đây là lý do bộ đánh giá cần có các nhóm đọc bảng và sơ đồ.

### 3.3.2. Phân đoạn và lập chỉ mục

Các trang sau khi phân tích được chuyển thành những đoạn nội dung phục vụ truy xuất. Dịch vụ AI tạo embedding và ghi vào Qdrant; đồng thời xây dựng chỉ mục BM25 theo Space. Việc giữ liên hệ giữa đoạn, tài liệu và trang là cơ sở cho lọc phạm vi và chỉ dẫn nguồn.

Khi tạo chỉ mục, các đoạn được liên kết với định danh tài liệu và Space. Lọc theo phạm vi này có hai vai trò: giảm tập bằng chứng không liên quan và bảo đảm yêu cầu của người dùng được xử lý với tập nguồn thích hợp. Bộ truy xuất phải phối hợp với backend để nhận đúng phạm vi đã được xác thực.

Việc thay đổi mô hình embedding có thể làm vector cũ không còn tương thích với truy vấn mới. Tài liệu dự án mô tả quy trình lập lại chỉ mục; khi báo cáo một lượt thực nghiệm, cần ghi mô hình và phiên bản chỉ mục để có thể tái lập.

### 3.3.3. Lưu trữ nội dung và thông tin nguồn

Backend lưu thông tin tài liệu và nội dung theo trang trong cơ sở dữ liệu quan hệ, trong khi kho tệp giữ PDF gốc và Qdrant giữ dữ liệu truy xuất vector. Thông tin định danh Space, tài liệu và trang được sử dụng xuyên suốt khi chọn bằng chứng và tạo phản hồi.

## 3.4. Thiết kế kiến trúc Chatbot định tuyến đa chiến lược (Routed RAG Pipeline)

### 3.4.1. Định tuyến ý định và xác định phạm vi tài liệu

Router sử dụng câu hỏi, lịch sử và tóm tắt để quyết định yêu cầu cần tài liệu (RAG) hay thuộc nhóm hội thoại chung (GENERAL). Với RAG, hệ thống xác định phạm vi targeted, overview hoặc page, cũng như tài liệu và phạm vi trang liên quan. Đây là các thuộc tính phạm vi của luồng RAG, còn yêu cầu làm rõ được xử lý theo tình huống.

Các quyết định của router nên được đọc như các thuộc tính có liên hệ, không phải các hệ thống độc lập. Intent quyết định có đi theo luồng dựa vào nguồn hay không; phạm vi xác định kiểu tài liệu cần xét; kế hoạch xác định những việc tìm hoặc đọc cụ thể. Một câu hỏi có thể yêu cầu xử lý qua nhiều bước trong cùng một intent RAG.

Ví dụ, yêu cầu “tìm định nghĩa X” phù hợp với phạm vi chi tiết, còn “tóm tắt trang 5 đến 10” có ràng buộc trang. Nếu câu hỏi tiếp theo là “giải thích thêm”, nội dung lịch sử giúp xác định đối tượng; nếu lịch sử không đủ thì hệ thống cần hỏi rõ.

### 3.4.2. Lập kế hoạch và thu thập bằng chứng

Kế hoạch bằng chứng gồm tối đa bốn tác vụ search hoặc read. Search phục vụ tìm chi tiết; read phục vụ đọc theo phạm vi hoặc tổng hợp. Hệ thống có thể yêu cầu làm rõ khi đối tượng hoặc phạm vi chưa xác định; với câu hỏi nối tiếp, truy vấn có thể được diễn giải lại dựa trên ngữ cảnh. Giới hạn về thời gian và lượng nội dung đọc được dùng để kiểm soát xử lý.

Một kế hoạch gồm nhiều tác vụ cho phép phân rã câu hỏi cần nhiều bằng chứng. Chẳng hạn, khi so sánh hai thuộc tính, từng vế có thể được tìm riêng trước khi tổng hợp. Quy trình thực tế còn có giới hạn về số tác vụ, thời gian, lượng nội dung và số nhóm đọc để tránh một lượt yêu cầu sử dụng tài nguyên không giới hạn.

Khi phạm vi quá rộng hoặc thông tin không đủ, một phản hồi nêu giới hạn giúp người dùng thu hẹp yêu cầu. Đây cũng là hành vi cần ghi nhận khi đánh giá, thay vì mặc định mọi câu trả lời ngắn đều là lỗi.

> **Vị trí chờ hình:** Sơ đồ thể hiện RAG/GENERAL, phạm vi tài liệu, lập kế hoạch search/read, chọn bằng chứng và xử lý yêu cầu làm rõ.

*Hình 3.4. Luồng điều phối và thu thập bằng chứng. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 3.4.3. Truy xuất lai và xếp hạng lại

Với tác vụ tìm kiếm, hệ thống tạo embedding, truy vấn dense trên Qdrant và truy xuất từ khóa BM25 trong phạm vi phù hợp. Các danh sách được hợp nhất bằng RRF và đưa qua FlashRank để chọn đoạn liên quan; nếu reranker không hoạt động, thứ hạng RRF được dùng dự phòng. Việc chọn nguồn không bảo đảm bằng chứng đã đầy đủ cho mọi câu hỏi.

Các bước truy xuất cần được quan sát theo thứ tự: phạm vi đầu vào, danh sách ứng viên dense, danh sách BM25, kết quả hợp nhất và các đoạn giữ lại sau rerank. Nếu trang kỳ vọng có trong ứng viên nhưng biến mất sau xếp hạng, nguyên nhân cần được phân tích ở bước chọn thay vì quy toàn bộ cho phân tích PDF.

Trong đánh giá, các ca có nhiều nhóm bằng chứng cần xét đủ các nhóm tương ứng. Một trang đúng duy nhất có thể không đủ cho câu hỏi tổng hợp nhiều tài liệu.

### 3.4.4. Tổng hợp, kiểm tra và trích dẫn

Bước tổng hợp nhận câu hỏi và các đoạn bằng chứng để tạo phản hồi cùng thông tin nguồn. Thành phần đánh giá kiểm tra tính bám sát bằng chứng, độ đầy đủ và nhất quán số liệu; hệ thống có thể thử lại hoặc trả thông báo giới hạn khi không đủ căn cứ. Với hội thoại GENERAL, phản hồi không nhất thiết dựa trên tài liệu.

Trích dẫn gồm định danh và thông tin vị trí nguồn; bước kiểm tra nguồn trong mã có nhiệm vụ đối chiếu trích dẫn với bằng chứng được chọn. Tuy nhiên, sự khớp vị trí hoặc đoạn trích chưa thay thế việc đánh giá ý nghĩa: người đọc vẫn cần xem bằng chứng có thực sự hỗ trợ kết luận và các điều kiện kèm theo hay không.

Thành phần đánh giá sau tổng hợp có thể phát hiện thiếu ý, nội dung không được hỗ trợ hoặc sai lệch số liệu. Việc dùng mô hình để đánh giá một mô hình khác cũng có sai số; kết quả này là một lớp kiểm tra trong pipeline, không phải chứng nhận tính đúng tuyệt đối.

### 3.4.5. Quản lý lịch sử hội thoại

Backend lưu câu hỏi, phản hồi và metadata liên quan, đồng thời phát sự kiện tới các thành viên qua WebSocket. Lịch sử gần đây và tóm tắt hội thoại được dùng để xử lý các lượt tiếp theo; backend cập nhật tóm tắt theo chu kỳ được cấu hình trong mã nguồn.

## 3.5. Thiết kế cơ sở dữ liệu

### 3.5.1. Thiết kế dữ liệu quan hệ

Dữ liệu quan hệ gồm các thực thể người dùng, Space, thành viên, lời mời, tài liệu, trang tài liệu, tin nhắn, ghim tin nhắn, bộ ôn tập, flashcard và câu hỏi quiz. Các quan hệ và khóa cụ thể cần được thể hiện theo entity và schema đang sử dụng tại thời điểm chốt báo cáo.

> **Cần bổ sung:** ERD đầy đủ được đối chiếu với schema của phiên bản triển khai, kèm chú thích các khóa và bảng liên kết.

| Nhóm dữ liệu | Vai trò trong hệ thống |
| --- | --- |
| Người dùng và vai trò | Xác thực và xác định quyền toàn hệ thống |
| Space, thành viên, lời mời | Tổ chức cộng tác và quyền trong Space |
| Tài liệu và trang | Liên kết PDF gốc với nội dung được phân tích |
| Tin nhắn và ghim | Lưu tương tác và nội dung hội thoại cần lưu ý |
| Bộ ôn tập, flashcard, quiz | Lưu dữ liệu ôn tập được tạo từ tài liệu |

*Bảng 3.3. Các nhóm dữ liệu chính theo entity của dự án.*

Quan hệ cụ thể, tên cột và ràng buộc phải được rút ra từ schema tại phiên bản chốt. Với ERD phục vụ báo cáo, chỉ nên đưa các thuộc tính đủ giải thích khóa, liên kết và nghiệp vụ; bảng đầy đủ có thể đặt trong phụ lục.

> **Vị trí chờ hình:** ERD đối chiếu schema thực tế: người dùng, Space, thành viên, tài liệu, trang, tin nhắn và bộ ôn tập; thể hiện khóa và bội số.

*Hình 3.5. Biểu đồ thực thể và quan hệ dữ liệu. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 3.5.2. Thiết kế dữ liệu truy xuất

Qdrant lưu vector của các đoạn cùng metadata để giới hạn theo Space và tài liệu. Nội dung trang trong PostgreSQL và metadata của chỉ mục hỗ trợ liên hệ kết quả truy xuất với nguồn gốc. BM25 được tổ chức theo Space và có thể được dựng lại từ dữ liệu chỉ mục theo quy trình của dự án.

## 3.6. Thiết kế biểu đồ tuần tự (Sequence Diagrams) cho các luồng chính

### 3.6.1. Tải lên và lập chỉ mục tài liệu

Trong luồng tải tài liệu, frontend gửi PDF tới backend; backend kiểm tra và lưu thông tin, rồi gọi AI Service để phân tích và lập chỉ mục. Sau khi xử lý, trạng thái được cập nhật để frontend hiển thị cho người dùng.

```mermaid
sequenceDiagram
 actor U as Người dùng
 participant F as Frontend
 participant B as Backend
 participant A as AI Service
 participant D as CSDL và lưu trữ
 U->>F: Chọn và tải PDF
 F->>B: Gửi tài liệu
 B->>D: Lưu tệp và metadata
 B->>A: Phân tích và lập chỉ mục
 A->>D: Lưu chỉ mục vector
 A-->>B: Kết quả xử lý
 B->>D: Cập nhật trạng thái
 B-->>F: Thông tin tài liệu
```

*Hình 3.6. Trình tự xử lý tài liệu; tác giả tổng hợp từ mã nguồn.*

Về xử lý lỗi, trình tự thực tế phải cho phép phân biệt lỗi lưu tệp, lỗi phân tích trang và lỗi lập chỉ mục. Người dùng nhìn thấy trạng thái tổng quát, trong khi người vận hành cần log phù hợp để tìm bước thất bại. Việc chạy lại cần được thực hiện theo quy trình hệ thống hỗ trợ, không giả định mọi trạng thái đều có thể phục hồi tự động.

### 3.6.2. Hỏi đáp AI theo tài liệu

Backend kiểm tra quyền và lưu câu hỏi trước khi gọi AI Service. Dịch vụ AI quyết định luồng xử lý, thu thập bằng chứng khi cần và trả kết quả; backend lưu và phát phản hồi cho các thành viên.

```mermaid
sequenceDiagram
 actor U as Người dùng
 participant F as Frontend
 participant B as Backend
 participant A as AI Service
 participant Q as Qdrant
 U->>F: Đặt câu hỏi
 F->>B: Gửi yêu cầu và JWT
 B->>B: Kiểm tra quyền và lưu câu hỏi
 B->>A: Câu hỏi, lịch sử và phạm vi
 A->>A: Định tuyến và lập kế hoạch
 opt Cần tìm bằng chứng
 A->>Q: Truy xuất vector
 Q-->>A: Các đoạn ứng viên
 A->>A: Kết hợp, chọn và kiểm tra bằng chứng
 end
 A-->>B: Phản hồi và nguồn
 B-->>F: Phát kết quả qua WebSocket
```

*Hình 3.7. Trình tự hỏi đáp AI; sơ đồ giản lược theo mã nguồn.*

Một lượt hỏi đáp có hai kênh kết quả liên quan: lời gọi API khởi tạo yêu cầu và sự kiện hội thoại được phát tới client trong Space. Các kiểm tra danh tính và thành viên phải được thực hiện ở backend trước khi sử dụng dữ liệu hoặc phát sự kiện. Sơ đồ giản lược không thể hiện mọi bước tổng hợp, kiểm tra và dự phòng; các bước này được phân tích ở mục 3.4.

### 3.6.3. Trao đổi nhóm và tạo bộ ôn tập

Tin nhắn nhóm được backend kiểm tra quyền, lưu và phát tới các thành viên mà không đi qua luồng AI. Với bộ ôn tập, backend tiếp nhận tài liệu đã chọn, gọi dịch vụ AI để tạo nội dung và lưu kết quả cho người dùng xem hoặc làm quiz.

> **Cần bổ sung:** Biểu đồ tuần tự chi tiết cho chat nhóm và tạo bộ ôn tập nếu giảng viên yêu cầu hồ sơ thiết kế đầy đủ.

> **Vị trí chờ hình:** Sơ đồ tương tác người dùng, frontend, backend, cơ sở dữ liệu và WebSocket khi gửi tin nhắn nhóm.

*Hình 3.8. Biểu đồ tuần tự chat nhóm. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

> **Vị trí chờ hình:** Sơ đồ frontend, backend, AI Service và cơ sở dữ liệu khi tạo, lưu bộ flashcard hoặc quiz.

*Hình 3.9. Biểu đồ tuần tự tạo bộ ôn tập. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

# Chương 4. HIỆN THỰC VÀ ĐÁNH GIÁ HỆ THỐNG

## 4.1. Môi trường phát triển và triển khai hạ tầng (Deployment)

### 4.1.1. Môi trường và tổ chức mã nguồn

Mã nguồn được tổ chức thành các thư mục frontend, backend, AI Service, đánh giá và hạ tầng. Các thành phần tương ứng với giao diện, nghiệp vụ, xử lý AI, kiểm thử thực nghiệm và điều phối local.

> **Cần cung cấp:** Phiên bản commit, hệ điều hành, cấu hình máy, phiên bản runtime và tên model thực tế được dùng để chốt báo cáo.

Để việc thực nghiệm có thể tái lập, mô tả môi trường cần bao gồm commit của từng repository thành phần, phiên bản runtime và thư viện chính, cấu hình model, chế độ retrieval, corpus và dataset. Các giá trị bí mật chỉ cần mô tả tên loại cấu hình; không đưa giá trị thật vào báo cáo.

Thời điểm chạy và trạng thái chỉ mục cũng cần được ghi lại. Nếu dữ liệu hoặc mô hình embedding thay đổi giữa các lượt, không thể xem các kết quả đó là cùng một cấu hình chỉ dựa trên tên hệ thống.

### 4.1.2. Mô hình triển khai

Cấu hình local sử dụng Docker Compose để điều phối frontend, backend, AI Service, PostgreSQL và Qdrant; tệp và thông tin cấu hình phụ thuộc môi trường được thiết lập riêng. Cấu hình chứa khóa truy cập phải được bảo vệ và không đưa vào báo cáo.

> **Cần cung cấp:** Sơ đồ và thông tin môi trường triển khai thực tế nếu báo cáo có đề cập cloud, tên miền hoặc production; không đưa mật khẩu hay API key.

> **Vị trí chờ hình:** Sơ đồ môi trường đã triển khai, chỉ ghi những thành phần có thể xác nhận; che thông tin nhạy cảm.

*Hình 4.1. Mô hình triển khai thực tế. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

## 4.2. Kết quả xây dựng giao diện và các chức năng chính

### 4.2.1. Tài khoản và không gian học tập

Ứng dụng cung cấp luồng xác thực và giao diện không gian học tập. Người dùng có thể quản lý Space và thành viên theo quyền; backend thực hiện kiểm tra quyền tương ứng.

> **Cần cung cấp ảnh:** Màn hình đăng nhập; danh sách Space; giao diện một Space và quản lý thành viên. Dùng dữ liệu minh họa không nhạy cảm.

Luồng sử dụng bắt đầu khi người dùng xác thực và truy cập danh sách Space. Một Space cung cấp phạm vi cho tài liệu và cuộc hội thoại, qua đó kết nối các chức năng vốn có thể tồn tại rời rạc. Khi mô tả ảnh giao diện, cần chú thích thao tác chính và mối liên hệ với yêu cầu chức năng, tránh chỉ liệt kê các thành phần trên màn hình.

> **Vị trí chờ hình:** Ảnh màn hình đăng nhập sử dụng tài khoản minh họa, không lộ mật khẩu.

*Hình 4.2. Giao diện đăng nhập Mora. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

> **Vị trí chờ hình:** Ảnh danh sách Space thể hiện thao tác tạo hoặc tham gia không gian.

*Hình 4.3. Danh sách không gian học tập. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

> **Vị trí chờ hình:** Ảnh giao diện thành viên và vai trò, dùng dữ liệu minh họa.

*Hình 4.4. Quản lý thành viên Space. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 4.2.2. Quản lý và khai thác tài liệu

Người dùng tải PDF vào Space và theo dõi quá trình xử lý trước khi dùng tài liệu để hỏi đáp. Hệ thống lưu tệp gốc cùng nội dung đã xử lý để phục vụ xem và truy xuất.

> **Cần cung cấp ảnh:** Tải PDF, danh sách tài liệu kèm trạng thái và giao diện xem một tài liệu có số trang.

Ảnh minh họa cần thể hiện mối liên hệ giữa tài liệu được tải và trạng thái hiện tại. Một ảnh tài liệu READY chỉ chứng minh trạng thái ở thời điểm chụp, không chứng minh mọi PDF đều xử lý thành công. Nếu trình bày ví dụ bảng hoặc sơ đồ, nên đặt ảnh trang PDF gốc cạnh nội dung hệ thống sử dụng để người đọc dễ đối chiếu.

> **Vị trí chờ hình:** Ảnh màn hình tải tệp hoặc danh sách tài liệu có trạng thái xử lý.

*Hình 4.5. Tải và theo dõi tài liệu PDF. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

> **Vị trí chờ hình:** Ảnh trang PDF có số trang hoặc vị trí dễ nhận biết để đối chiếu.

*Hình 4.6. Giao diện xem tài liệu. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 4.2.3. Chat nhóm và hỏi đáp AI

Giao diện hỗ trợ tin nhắn giữa các thành viên và đặt câu hỏi cho AI. Khi có nguồn phù hợp, câu trả lời chứa thông tin tài liệu và trang để người học đối chiếu; luồng trao đổi sử dụng WebSocket để cập nhật cho các thành viên. Mã nguồn giao diện có xử lý mở tài liệu tương ứng khi chọn trích dẫn và chuyển trình xem PDF đến trang được chỉ định; hành vi này cần được minh chứng bằng kiểm thử và ảnh chụp phiên bản triển khai.

> **Cần cung cấp ảnh:** Hội thoại nhóm; câu hỏi AI cùng câu trả lời có trích dẫn; ví dụ mở nguồn hoặc trang trích dẫn nếu phiên bản triển khai hỗ trợ.

Nên chọn ví dụ có câu hỏi, câu trả lời và ít nhất một vị trí nguồn có thể đọc được. Ảnh cần cho thấy đủ ngữ cảnh để người đọc biết đang truy vấn tài liệu nào, nhưng không được chứa thông tin tài khoản, tài liệu riêng tư hoặc khóa truy cập. Với câu hỏi thiếu căn cứ, một ví dụ bổ sung giúp thể hiện hành vi nêu giới hạn.

> **Vị trí chờ hình:** Ảnh cuộc hội thoại nhóm với dữ liệu minh họa.

*Hình 4.7. Hội thoại nhóm trong Space. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

> **Vị trí chờ hình:** Ảnh câu hỏi, câu trả lời, tên tài liệu và trang trích dẫn hiển thị rõ.

*Hình 4.8. Hỏi đáp AI và trích dẫn nguồn. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

> **Vị trí chờ hình:** Ảnh trang PDF gốc tương ứng với trích dẫn; chỉ sử dụng sau khi xác nhận đúng nguồn và quyền sử dụng.

*Hình 4.9. Đối chiếu trích dẫn với tài liệu. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

> **Vị trí chờ hình:** Ảnh tình huống hệ thống báo giới hạn hoặc thiếu căn cứ từ một lượt thử thực tế.

*Hình 4.10. Phản hồi khi thiếu căn cứ. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 4.2.4. Bộ ôn tập và quản trị

Từ tài liệu trong Space, người dùng có thể tạo bộ ôn tập, xem flashcard và thực hiện quiz. Hệ thống cũng có khu vực quản trị phục vụ theo dõi người dùng, Space và tài liệu.

> **Cần cung cấp ảnh:** Bộ ôn tập, flashcard, màn hình làm hoặc chấm quiz và trang quản trị. Che thông tin cá nhân và dữ liệu thật.

Đối với flashcard và quiz, mô tả nên phân biệt bước tạo nội dung với bước người dùng xem hoặc làm bài. Khi có điểm hoặc đáp án, cần ghi rõ đó là ví dụ giao diện, không sử dụng như thước đo chất lượng hệ thống trừ khi có phương pháp đánh giá độc lập.

> **Vị trí chờ hình:** Ảnh bộ ôn tập được tạo và ví dụ một flashcard.

*Hình 4.11. Danh sách bộ ôn tập và flashcard. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

> **Vị trí chờ hình:** Ảnh một câu quiz và kết quả chấm tương ứng.

*Hình 4.12. Giao diện làm và chấm quiz. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

> **Vị trí chờ hình:** Ảnh dashboard hoặc quản lý tài liệu, Space, người dùng; che thông tin cá nhân.

*Hình 4.13. Giao diện quản trị hệ thống. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

## 4.3. Thiết kế thực nghiệm và đánh giá chất lượng RAG

### 4.3.1. Bộ dữ liệu và môi trường thực nghiệm

Bộ đánh giá nội bộ gồm ba PDF: `doc_slide.pdf` 57 trang, `doc_table.pdf` 19 trang và `doc_tech.pdf` 27 trang, tổng cộng 103 trang theo manifest. Dataset gồm 60 ca: 15 ca phát triển và 45 ca kiểm thử. Vị trí trang tham chiếu tính theo thứ tự trang PDF bắt đầu từ 1.

| Nhóm câu hỏi | Dev | Test |
| --- | ---: | ---: |
| Tra cứu trực tiếp | 3 | 8 |
| Đọc bảng | 3 | 8 |
| Đọc sơ đồ | 2 | 5 |
| Tính toán | 1 | 4 |
| Tổng hợp | 2 | 7 |
| Thiếu căn cứ | 3 | 8 |
| Câu hỏi nối tiếp | 1 | 5 |
| **Tổng** | **15** | **45** |

*Bảng 4.1. Phân bố ca đánh giá theo dataset của dự án.*

> **Cần cung cấp:** Nguồn gốc và quyền sử dụng ba tài liệu; xác nhận bộ câu hỏi, đáp án và trang nguồn đã được người thứ hai rà soát.

Sự phân chia dev/test có vai trò ngăn việc dùng cùng một tập vừa điều chỉnh vừa báo cáo kết quả cuối. Sau khi khảo sát tập dev, cần chốt cấu hình và tránh điều chỉnh theo kết quả của từng câu test. Nếu buộc phải thay đổi hệ thống sau khi đã xem test, báo cáo cần nêu rõ việc đó và xem xét một tập đánh giá độc lập khác.

Các nhóm trong bảng là phân loại tác vụ của dataset, không phải nhãn định tuyến bắt buộc của router. Một ca tổng hợp có thể cần nhiều nguồn; một ca đọc bảng có thể đồng thời yêu cầu tính toán. Phân nhóm giúp phân tích kết quả nhưng không mô tả đầy đủ mọi đặc điểm của câu hỏi.

> **Vị trí chờ hình:** Ảnh một câu hỏi đánh giá cùng trang PDF được gắn nhãn bằng chứng; cần được phép sử dụng.

*Hình 4.14. Ví dụ tài liệu và trang bằng chứng trong benchmark. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 4.3.2. Kịch bản và tiêu chí đánh giá

Sau khi chốt cấu hình, chuẩn bị Space và tải ba PDF đến trạng thái READY; xác minh phiên bản dataset và corpus, bật thu thập trace và chạy tập test. Runner gửi yêu cầu qua API, lưu câu trả lời, trích dẫn, thời gian và trace; các ca nối tiếp sử dụng lịch sử chuẩn. Nhóm bằng chứng bắt buộc được kiểm tra theo trang tương ứng và phạm vi tài liệu đã chọn.

Kết quả cần báo tách biệt số câu đúng nội dung, đúng trích dẫn, đạt đồng thời cả hai và số câu thiếu căn cứ được xử lý phù hợp. Ragas có thể được chạy bổ sung; phải nêu số mẫu được chấm và phương pháp xử lý mẫu lỗi.

Quy trình đề xuất gồm: xác nhận tính toàn vẹn PDF và dataset; chuẩn bị môi trường và Space; kiểm tra trạng thái READY; chốt model và cấu hình; chạy dev để phát hiện lỗi vận hành; chốt phiên bản; sau đó chạy test và lưu toàn bộ artifact. Đối với câu hỏi nối tiếp, runner cung cấp lịch sử chuẩn để các lượt được đánh giá trên cùng ngữ cảnh.

Khi tổng hợp, mẫu số phải tương ứng với từng loại ca. Ca không có kết quả judge, lỗi request hoặc thiếu trace cần được báo riêng. Với đánh giá trích dẫn theo nhóm bằng chứng, cần nêu quy tắc chấp nhận các trang tương đương và cách xử lý trang trích thêm theo đúng phiên bản benchmark.

### 4.3.3. Kết quả đo lường

Hiện chưa có kết quả thực nghiệm được cung cấp để điền vào báo cáo. Các trường dưới đây cần lấy từ kết quả chạy test đã chốt, không suy ra từ số lượng ca trong dataset.

| Chỉ số | Kết quả | Nguồn minh chứng |
| --- | --- | --- |
| Nội dung đúng / số ca có đáp án | **Cần cung cấp** | `report.json`, `samples.jsonl` |
| Trích dẫn đạt / số ca có đáp án | **Cần cung cấp** | `report.json`, dữ liệu từng ca |
| Đúng đồng thời nội dung và trích dẫn | **Cần cung cấp** | `report.json` |
| Xử lý đúng ca thiếu căn cứ | **Cần cung cấp** | `report.json`, kiểm tra mẫu |
| Độ trễ p50 / p95 | **Cần cung cấp** | `report.json` |
| Faithfulness, Answer Relevancy, Context Precision, Context Recall | **Cần cung cấp nếu chạy Ragas** | `ragas_report.json` |

*Bảng 4.2. Khung trình bày kết quả đánh giá; chưa có số liệu.*

> **Cần cung cấp:** Thư mục kết quả benchmark test, cấu hình model và judge, hash dataset/corpus, thời điểm chạy; nếu dùng Ragas, cung cấp báo cáo cùng số ca scored/skipped/errors.

Không nên điền điểm Ragas bằng cách chuyển đổi từ tỷ lệ trích dẫn hoặc ngược lại, bởi các chỉ số đo khía cạnh khác nhau. Kết quả có thể trình bày thêm theo từng nhóm câu hỏi để phát hiện nhóm đọc bảng hoặc câu nối tiếp gặp khó khăn; mỗi tỷ lệ cần đi kèm số ca và số chưa chấm.

Một biểu đồ hoặc bảng theo nhóm phải được tạo từ dữ liệu kết quả đã lưu. Độ trễ có thể thay đổi theo kích thước tài liệu, loại yêu cầu và trạng thái dịch vụ bên ngoài; vì vậy các kết quả chỉ mô tả điều kiện chạy được ghi nhận.

> **Vị trí chờ hình:** Biểu đồ hoặc ảnh bảng tạo từ kết quả test đã chốt, kèm số đạt, mẫu số và chú thích cấu hình.

*Hình 4.15. Tổng hợp kết quả benchmark theo nhóm câu hỏi. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

> **Vị trí chờ hình:** Biểu đồ tạo từ dữ liệu lượt chạy thật, ghi rõ đơn vị, số mẫu và p50/p95.

*Hình 4.16. Phân bố thời gian phản hồi. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 4.3.4. So sánh cấu hình khi có thực nghiệm đối chứng

Một phép so sánh giữa các cấu hình chỉ có ý nghĩa khi dùng cùng corpus, tập test, định nghĩa chỉ số và điều kiện chạy, đồng thời mô tả rõ khác biệt cấu hình. Hiện chưa có bằng chứng về lượt đối chứng Naive RAG hoặc kết quả tương ứng; không kết luận Mora vượt trội trên cơ sở thiết kế.

> **Cần cung cấp nếu có:** Cấu hình đối chứng, mã phiên bản, kết quả từng cấu hình và phương pháp so sánh.

## 4.4. Bàn luận và phân tích lỗi (Error Analysis)

### 4.4.1. Phân tích kết quả đạt được

Phần này phân tích các ca đạt sau khi có kết quả thật. Với mỗi ví dụ, cần trình bày câu hỏi, câu trả lời, trang nguồn tham chiếu và lý do đáp án đáp ứng tiêu chí; tránh chọn ví dụ minh họa thay thế cho kết quả tổng thể.

> **Cần cung cấp:** Một hoặc hai ca đạt có câu trả lời, trích dẫn và trace tương ứng.

### 4.4.2. Phân tích trường hợp chưa đạt

Các lỗi có thể phát sinh ở nhiều giai đoạn: trang PDF được phân tích không đầy đủ, truy xuất bỏ sót bằng chứng, chọn phạm vi sai hoặc tổng hợp không bám sát nội dung. Đối chiếu trace với trang nguồn giúp xác định giai đoạn xảy ra lỗi, nhưng nguyên nhân của từng ca chỉ được kết luận sau khi kiểm tra.

> **Cần cung cấp:** Các ca chưa đạt kèm câu hỏi, câu trả lời, nguồn kỳ vọng, nguồn thực tế và trace.

Một mẫu phân tích lỗi nên ghi: mã ca, câu hỏi, nguồn và trang kỳ vọng, kết quả hệ thống, bước đầu tiên không còn đủ bằng chứng, và giả thuyết nguyên nhân. Ví dụ, nếu văn bản trang gốc đã được trích xuất đúng nhưng không xuất hiện trong tập ứng viên, hướng điều tra là truy xuất hoặc bộ lọc; nếu nguồn được chọn đầy đủ mà câu trả lời sai, cần điều tra tổng hợp và đánh giá.

Phân tích theo quy trình này tránh gán tất cả lỗi cho mô hình ngôn ngữ. Các giả thuyết chỉ trở thành kết luận khi được xác nhận bằng trace, dữ liệu đầu vào và thử nghiệm liên quan.

> **Vị trí chờ hình:** Ảnh trace Phoenix hoặc sơ đồ từ trace thực tế cho thấy các bước liên quan; che dữ liệu nhạy cảm.

*Hình 4.17. Trace phân tích một trường hợp chưa đạt. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 4.4.3. Giới hạn của thực nghiệm

Bộ 45 ca test và ba PDF chỉ phản ánh một phạm vi dữ liệu giới hạn. Chấm tự động có thể không phù hợp với mọi cách diễn đạt; chi phí, cấu hình mô hình và biến thiên trong phản hồi cũng ảnh hưởng đến việc lặp lại. Cần báo cả số mẫu không được chấm và các thất bại thực thi để tránh làm sai lệch cách hiểu kết quả.

# Chương 5. KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN

## 5.1. Kết luận

### 5.1.1. Kết quả đạt được

Dựa trên mã nguồn và tài liệu dự án, Mora được xây dựng với các thành phần ứng dụng web, backend nghiệp vụ và dịch vụ AI; các chức năng được mô tả gồm quản lý Space, tài liệu PDF, trao đổi nhóm, hỏi đáp và bộ ôn tập. Kết luận về chất lượng và mức độ hoạt động phải được hoàn thiện bằng kiểm thử và số liệu thực tế.

### 5.1.2. Mức độ đáp ứng mục tiêu

Mã nguồn thể hiện các thành phần phục vụ không gian học tập, tài liệu chung và hỏi đáp có trích dẫn theo mục tiêu đề cương. Đề cương còn đặt mục tiêu soạn thảo ghi chú chung và đồng bộ giữa các thành viên; trong các thành phần mã nguồn được rà soát chưa thấy chức năng Shared Notes tương ứng, do đó chưa thể coi mục tiêu này đã hoàn thành. Cần kiểm thử chức năng và thực nghiệm theo Chương 4 để xác nhận mức độ đáp ứng; hiện chưa đủ số liệu để kết luận về các tiêu chí định lượng.

> **Cần cung cấp:** Kết quả kiểm thử chức năng và bảng đối chiếu mục tiêu đã được tác giả xác nhận.

## 5.2. Hạn chế của đề tài

Chức năng soạn thảo và đồng bộ ghi chú chung trong đề cương ban đầu chưa được xác nhận trong phiên bản mã nguồn được rà soát. Các giới hạn khác cần được đánh giá trên kết quả thực tế, bao gồm chất lượng phân tích PDF phức tạp, khả năng tìm đủ bằng chứng, độ trễ và chi phí gọi mô hình. Bộ dữ liệu đánh giá hiện có cũng chưa đủ để khái quát cho mọi lĩnh vực, ngôn ngữ và dạng tài liệu.

## 5.3. Hướng phát triển trong tương lai

### 5.3.1. Cải thiện xử lý tài liệu và chất lượng hỏi đáp

Có thể mở rộng đánh giá cho bảng, sơ đồ, tài liệu dài và câu hỏi cần kết hợp nhiều nguồn; dựa trên lỗi quan sát được để cải thiện từng bước phân tích, truy xuất và kiểm tra câu trả lời.

### 5.3.2. Cải tiến chức năng học tập và cộng tác

Các hướng phát triển gồm xây dựng chức năng ghi chú chung với cơ chế lưu trữ và đồng bộ phù hợp, cải thiện trải nghiệm học nhóm và chất lượng các bộ flashcard, câu hỏi trắc nghiệm hiện có.

### 5.3.3. Tối ưu vận hành và đánh giá

Nghiên cứu tối ưu thời gian phản hồi và chi phí, mở rộng bộ câu hỏi độc lập, theo dõi chất lượng giữa các phiên bản và khảo sát mô hình khác khi có đủ điều kiện thực nghiệm.

Một hướng mở rộng là xây dựng tập kiểm thử bổ sung từ lĩnh vực khác và yêu cầu người thứ hai rà soát nhãn. So sánh các biến thể pipeline, chẳng hạn tắt reranking hoặc thay đổi chiến lược truy xuất, chỉ có giá trị khi giữ các điều kiện còn lại ổn định và lưu kết quả từng lượt. Việc khảo sát mô hình khác cũng cần tính cả chi phí, độ trễ và tác động đến bảo mật dữ liệu.

# TÀI LIỆU THAM KHẢO

## Tài liệu tiếng Việt

> Chưa có nguồn tiếng Việt được trích dẫn trong bản thảo. Bổ sung nếu sử dụng, không tạo nguồn giả.

## Tài liệu tiếng Anh

[6] G. V. Cormack, C. L. A. Clarke, and S. Büttcher, “Reciprocal rank fusion outperforms Condorcet and individual rank learning methods,” in *Proc. 32nd Int. ACM SIGIR Conf. Research and Development in Information Retrieval*, 2009. [Trực tuyến]. Available: https://cormack.uwaterloo.ca/cormack/cormacksigir09-rrf.pdf

[3] S. Es, J. James, L. Espinosa Anke, and S. Schockaert, “RAGAs: Automated evaluation of retrieval augmented generation,” in *Proc. 18th Conf. European Chapter of the Association for Computational Linguistics: System Demonstrations*, 2024, pp. 150–158. [Trực tuyến]. Available: https://aclanthology.org/2024.eacl-demo.16/

[1] P. Lewis et al., “Retrieval-augmented generation for knowledge-intensive NLP tasks,” in *Advances in Neural Information Processing Systems*, vol. 33, 2020. [Trực tuyến]. Available: https://arxiv.org/abs/2005.11401

[2] N. F. Liu et al., “Lost in the middle: How language models use long contexts,” *Transactions of the Association for Computational Linguistics*, vol. 12, pp. 157–173, 2024. [Trực tuyến]. Available: https://arxiv.org/abs/2307.03172

[5] S. Robertson and H. Zaragoza, “The probabilistic relevance framework: BM25 and beyond,” *Foundations and Trends in Information Retrieval*, vol. 3, no. 4, pp. 333–389, 2009, doi: 10.1561/1500000019.

[4] J. Saad-Falcon et al., “ARES: An automated evaluation framework for retrieval-augmented generation systems,” in *Proc. 2024 Conf. North American Chapter of the Association for Computational Linguistics*, 2024. [Trực tuyến]. Available: https://aclanthology.org/2024.naacl-long.20/

# PHỤ LỤC

## Phụ lục A. Đặc tả ca sử dụng bổ sung

### A.1. Tải tài liệu PDF

| Nội dung | Mô tả |
| --- | --- |
| Tác nhân | Người dùng có quyền thao tác trong Space |
| Điều kiện trước | Người dùng đã đăng nhập, có quyền truy cập Space và có tệp PDF phù hợp |
| Luồng chính | Chọn Space và tệp; gửi yêu cầu; backend lưu thông tin và khởi tạo xử lý; hệ thống cập nhật trạng thái |
| Luồng thay thế | Tài liệu đang phân tích hoặc lập chỉ mục; người dùng theo dõi trạng thái |
| Ngoại lệ | Không đủ quyền, tệp không hợp lệ hoặc xử lý thất bại |
| Điều kiện sau | Bản ghi tài liệu có trạng thái phản ánh kết quả xử lý |

### A.2. Trao đổi trong Space

| Nội dung | Mô tả |
| --- | --- |
| Tác nhân | Thành viên Space |
| Điều kiện trước | Đã xác thực và có quyền truy cập Space |
| Luồng chính | Nhập tin nhắn; backend kiểm tra quyền, lưu và phát sự kiện đến các client trong Space |
| Ngoại lệ | Phiên không hợp lệ, không đủ quyền hoặc lỗi kết nối |
| Điều kiện sau | Tin nhắn được lưu khi thao tác thành công |

> **Cần cung cấp:** Biểu đồ use case, ERD và biểu đồ tuần tự đầy đủ đã đối chiếu với phiên bản hệ thống được bảo vệ.

## Phụ lục B. Bộ dữ liệu và đánh giá bổ sung

Bộ đánh giá trong dự án gồm ba tệp PDF với tổng 103 trang theo manifest; dataset có 60 ca, gồm 15 ca phát triển và 45 ca kiểm thử. Mỗi ca có thể bao gồm câu hỏi, tài liệu được chọn, đáp án tham chiếu và nhóm bằng chứng cần kiểm tra. Nội dung và quyền sử dụng của tài liệu cần được xác nhận trước khi đưa vào bản nộp.

Quy trình đánh giá gồm xác minh dataset và corpus, chuẩn bị Space, chờ tài liệu READY, cấu hình thu thập trace, chạy tập test và lưu báo cáo. Kết quả đánh giá có thể gồm `report.json`, `samples.jsonl` và capture theo từng ca; kết quả Ragas chỉ bổ sung khi thực sự đã được chạy.

> **Cần cung cấp:** Nguồn tài liệu, quyền sử dụng, phiên bản dữ liệu, báo cáo và trace của lượt chạy đã chốt. Không chèn token, API key hoặc dữ liệu riêng tư.

## Phụ lục C. Hướng dẫn cài đặt và sử dụng hệ thống

### C.1. Chuẩn bị môi trường

Chuẩn bị mã nguồn các thành phần trong cùng workspace, Docker và Docker Compose. Kiểm tra file README và `.env.example` của từng dịch vụ để biết các cấu hình hiện hành. Môi trường sử dụng các dịch vụ bên ngoài cần thông tin truy cập hợp lệ do người vận hành cung cấp; không ghi các giá trị này trong báo cáo hoặc mã nguồn.

### C.2. Khởi động stack local

Tại thư mục `mora-infra`, tạo tệp cấu hình local từ mẫu, điền các giá trị cần thiết theo hướng dẫn dự án, rồi khởi động:

```bash
cp .env.example .env
docker compose --env-file .env up --build
```

Theo README hạ tầng, frontend mặc định tại `http://localhost:5173`; backend có endpoint kiểm tra liveness tại `http://localhost:8080/actuator/health/liveness`. Việc sử dụng AI và lưu trữ phụ thuộc vào cấu hình dịch vụ tương ứng. Xem README của từng thành phần khi có khác biệt cấu hình.

### C.3. Sử dụng các chức năng chính

1. Đăng ký hoặc đăng nhập bằng tài khoản phù hợp.
2. Tạo hoặc tham gia Space; quản lý thành viên theo quyền được cấp.
3. Tải PDF và chờ trạng thái sẵn sàng trước khi sử dụng cho hỏi đáp.
4. Chọn tài liệu, đặt câu hỏi và đối chiếu câu trả lời với nguồn được hiển thị.
5. Trao đổi với thành viên hoặc tạo bộ ôn tập theo các chức năng hiện có.

### C.4. Dừng môi trường

Trong thư mục `mora-infra`, dùng `docker compose down` để dừng stack. Theo README, volume dữ liệu PostgreSQL và Qdrant vẫn được giữ; không sử dụng tùy chọn xóa volume nếu chưa có chủ đích và phương án sao lưu.

> **Cần cung cấp:** Thông tin môi trường và các bước cài đặt đặc thù nếu báo cáo mô tả triển khai thực tế ngoài môi trường local.

## Phụ lục D. Hình ảnh và minh chứng bổ sung

Bổ sung ảnh giao diện, kết quả kiểm thử, bảng số liệu và trace phù hợp với danh sách hình chờ ở cuối bản thảo. Mỗi minh chứng cần có chú thích, nguồn và thời điểm hoặc phiên bản khi cần; che dữ liệu cá nhân và cấu hình nhạy cảm.

## Lưu ý trình bày

Nội dung khóa luận tối thiểu 50 trang A4 và không nên vượt quá 100 trang, không tính các phần ngoài nội dung theo quy định. Dùng Times New Roman 13 pt, giãn dòng 1,5; lề trên 3 cm, dưới 3,5 cm, trái 3,5 cm, phải 2 cm. Đánh số hình và bảng theo chương, bổ sung nguồn và chú thích; đánh số trang từ phần tóm tắt. Cập nhật mục lục và số trang sau khi hoàn thiện báo cáo.

## Danh sách thông tin và minh chứng cần cung cấp

1. Xác nhận tên đề tài theo đề cương; bổ sung khoa, ngành, hệ đào tạo, năm hoàn thành chính thức và thông tin hội đồng.
2. Xác nhận nội dung lời cảm ơn, các mục tiêu và chỉ tiêu đã được phê duyệt, cùng thay đổi phạm vi hoặc công nghệ so với đề cương nếu có.
3. Ảnh chụp các màn hình nêu ở mục 4.2: đăng nhập, Space, thành viên, tài liệu, chat nhóm, câu trả lời kèm nguồn, ôn tập, quiz và quản trị.
4. Phiên bản mã nguồn, cấu hình máy và model, thông tin triển khai thực tế; sơ đồ cloud nếu có. Không cung cấp mật khẩu hoặc khóa API.
5. ERD và biểu đồ use case chi tiết đã xác nhận; thông tin quyền sử dụng và nguồn gốc ba PDF.
6. Kết quả kiểm thử chức năng; báo cáo benchmark test, mẫu đạt và chưa đạt, trace, hash dataset/corpus và kết quả Ragas nếu có.
7. Kết quả đối chứng nếu đã thực hiện và các tài liệu tham khảo bổ sung mà nhóm sử dụng.

## Danh sách hình cần bổ sung

Các hình bên dưới là vị trí chờ; số hình có thể cập nhật sau khi dàn trang. Các sơ đồ Mermaid đã có trong bản thảo cần được xuất thành ảnh nếu trình soạn thảo cuối không hỗ trợ Mermaid.

- Hình 2.1. Kiến trúc RAG cơ bản. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 2.2. Quy trình truy xuất kết hợp. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 2.3. Các khía cạnh đánh giá hệ thống RAG. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 3.1. Biểu đồ ca sử dụng tổng quát. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 3.4. Luồng điều phối và thu thập bằng chứng. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 3.5. Biểu đồ thực thể và quan hệ dữ liệu. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 3.8. Biểu đồ tuần tự chat nhóm. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 3.9. Biểu đồ tuần tự tạo bộ ôn tập. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.1. Mô hình triển khai thực tế. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.2. Giao diện đăng nhập Mora. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.3. Danh sách không gian học tập. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.4. Quản lý thành viên Space. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.5. Tải và theo dõi tài liệu PDF. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.6. Giao diện xem tài liệu. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.7. Hội thoại nhóm trong Space. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.8. Hỏi đáp AI và trích dẫn nguồn. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.9. Đối chiếu trích dẫn với tài liệu. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.10. Phản hồi khi thiếu căn cứ. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.11. Danh sách bộ ôn tập và flashcard. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.12. Giao diện làm và chấm quiz. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.13. Giao diện quản trị hệ thống. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.14. Ví dụ tài liệu và trang bằng chứng trong benchmark. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.15. Tổng hợp kết quả benchmark theo nhóm câu hỏi. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.16. Phân bố thời gian phản hồi. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
- Hình 4.17. Trace phân tích một trường hợp chưa đạt. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.
