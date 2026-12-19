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
- Bảng 4.2. Kết quả đánh giá trên tập test của lượt 0018 — [trang]
- Bảng 4.3. Điểm và độ phủ của RAGAS trên lượt 0018 — [trang]
- Bảng 4.4. Số ca đạt Judge theo nhóm tác vụ — [trang]
- Bảng 4.5. Rà soát 11 ca chưa đạt theo Judge — [trang]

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

Khi học theo nhóm, người học cần tra cứu, đối chiếu và chia sẻ thông tin từ nhiều trang tài liệu. Mô hình ngôn ngữ lớn có thể tổng hợp thông tin thiếu căn cứ, nên người học cần biết vị trí nguồn để kiểm tra câu trả lời.

Khóa luận trình bày Mora, nền tảng web hỗ trợ quản lý PDF, thảo luận nhóm, hỏi đáp với AI và tạo bộ ôn tập trong cùng một không gian học tập. Mora sử dụng React cho giao diện, Spring Boot để quản lý phân quyền, dữ liệu nghiệp vụ và hội thoại, cùng FastAPI cho dịch vụ AI.

Mora áp dụng phương pháp sinh tăng cường truy xuất (Retrieval-Augmented Generation, RAG). Hệ thống phân tích, phân đoạn và lập chỉ mục tài liệu theo trang. Tùy ý định và phạm vi câu hỏi, Mora đọc trực tiếp hoặc kết hợp tìm kiếm ngữ nghĩa và từ khóa rồi xếp hạng lại các đoạn tìm được. Hệ thống kiểm tra câu trả lời và trích dẫn, đồng thời thông báo khi thiếu căn cứ.

Chẳng hạn, khi cần kiểm tra một số liệu, người học có thể mở trang được trích dẫn để xem lại tiêu đề bảng, đơn vị đo và ghi chú đi kèm. Khả năng đối chiếu này đặc biệt hữu ích khi các thành viên trong nhóm có cách diễn giải khác nhau về cùng một kết quả.

Bộ đánh giá gồm 60 tình huống trên ba tài liệu PDF, chia thành 15 ca phát triển và 45 ca kiểm thử. Các tác vụ gồm tra cứu, đọc bảng và sơ đồ, tính toán, tổng hợp, hỏi nối tiếp và xử lý trường hợp thiếu căn cứ. Quy trình đánh giá xét nội dung, trích dẫn và thời gian phản hồi. Trên 45 ca test, lượt 0018 đạt 34/45 theo Judge. Trong 37 ca có đáp án, 32 ca đạt đồng thời về nội dung và trích dẫn.

> **Cần hoàn thiện trước khi nộp:** Bổ sung kết quả và kết luận từ lượt thực nghiệm đã chốt; kiểm tra độ dài tóm tắt sau khi dàn trang để đạt 1–2 trang theo quy định.

# Chương 1. MỞ ĐẦU

## 1.1. Lý do chọn đề tài

### 1.1.1. Nhu cầu học tập và khai thác tài liệu số

Khi học với tài liệu số, người học thường phải tra cứu khái niệm, đối chiếu bảng số liệu và tổng hợp kiến thức từ nhiều trang. Nếu mỗi thành viên lưu tệp và ghi chép riêng, cả nhóm khó xác định một nhận xét dựa trên tài liệu nào hoặc theo dõi các trao đổi trước đó.

Mora tổ chức tài liệu và lịch sử hội thoại trong cùng một không gian học tập. Nhờ đó, các thành viên có thể thảo luận trên cùng nguồn và tra lại nội dung khi ôn tập.

Nhu cầu tra cứu cũng thay đổi theo từng giai đoạn học tập. Trước buổi học, sinh viên có thể cần một bản tổng quan để xác định các chủ đề chính. Khi làm bài tập, họ thường cần tìm chính xác một công thức và điều kiện áp dụng. Đến giai đoạn ôn tập, những câu hỏi từng được thảo luận lại là căn cứ để xác định phần kiến thức cần xem lại.

### 1.1.2. Hạn chế của phương pháp hỗ trợ hiện có

Mô hình ngôn ngữ lớn có thể đưa ra câu trả lời đúng về kiến thức chung nhưng khác với định nghĩa trong giáo trình. Việc đưa toàn bộ tài liệu dài vào mô hình còn chịu giới hạn về dung lượng ngữ cảnh và chi phí.

Retrieval-Augmented Generation (RAG) đưa thông tin truy xuất được vào quá trình tạo câu trả lời [1]. Trích dẫn giúp người học đối chiếu nguồn, còn độ chính xác phụ thuộc vào quá trình trích xuất, chọn bằng chứng và tổng hợp.

Vì vậy, Mora cần cho phép người dùng chọn tài liệu, liên kết từng đoạn trích với trang PDF gốc và thông báo khi nguồn thiếu căn cứ.

Một trường hợp điển hình là khi giáo trình chỉ trình bày công thức tổng quát, còn đề bài yêu cầu tính một giá trị cụ thể nhưng thiếu dữ kiện. Phản hồi hữu ích trong trường hợp này cần chỉ ra công thức có thể sử dụng, dẫn nguồn và cho biết dữ kiện nào còn thiếu. Nếu tự giả định giá trị đầu vào, hệ thống có thể đưa ra kết quả khiến người học hiểu sai nội dung giáo trình.

## 1.2. Mục tiêu của đề tài

### 1.2.1. Mục tiêu về nền tảng học tập

Đề tài hướng đến xây dựng ứng dụng web cho phép người dùng tạo và tham gia không gian học tập (Space), quản lý thành viên, tải PDF và thảo luận nhóm. Chương 5 đối chiếu kết quả hiện thực với mục tiêu ghi chú chung trong đề cương.

Kiểm thử cần bao quát cả luồng sử dụng thông thường và các trường hợp thiếu quyền hoặc dữ liệu chưa sẵn sàng.

Chẳng hạn, với cùng một tệp PDF, thành viên trong Space cần theo dõi được trạng thái xử lý sau khi tải lên. Người ngoài Space không được phép đọc nội dung tệp, kể cả khi biết định danh tài liệu. Hai tình huống này giúp kiểm tra đồng thời chức năng quản lý tài liệu và phạm vi chia sẻ của nhóm.

### 1.2.2. Mục tiêu về trợ lý AI

Trợ lý AI cần xác định phạm vi câu hỏi, tìm bằng chứng trong các tài liệu được phép truy cập và trả lời kèm nguồn khi phù hợp. Người dùng cũng có thể tạo và sử dụng flashcard, câu hỏi trắc nghiệm từ tài liệu đã chọn trong Space.

Đối với hoạt động ôn tập, flashcard giúp người học tự nhớ lại khái niệm trước khi xem đáp án, còn câu hỏi trắc nghiệm cho phép kiểm tra khả năng phân biệt các phương án. Việc chọn tài liệu đầu vào giúp người học giới hạn nội dung ôn tập theo từng bài hoặc chủ đề đang học.

### 1.2.3. Mục tiêu đánh giá

Đề tài xây dựng quy trình đánh giá có thể lặp lại dựa trên câu hỏi, đáp án và trang tham chiếu. Các tiêu chí gồm nội dung, trích dẫn, cách xử lý câu hỏi nối tiếp và trường hợp thiếu căn cứ, cùng thời gian phản hồi.

## 1.3. Đối tượng và phạm vi nghiên cứu

### 1.3.1. Đối tượng nghiên cứu

Đề tài nghiên cứu nhu cầu học nhóm và các kỹ thuật phân tích PDF, biểu diễn ngữ nghĩa, truy xuất thông tin và sinh câu trả lời dựa trên bằng chứng.

### 1.3.2. Phạm vi hệ thống

Hệ thống gồm giao diện web, backend và dịch vụ AI. Mỗi Space xác định phạm vi dữ liệu và quyền truy cập. Bộ đánh giá nội bộ chỉ gồm ba tệp PDF nên kết quả khó khái quát cho mọi loại tài liệu và nhóm người dùng.

> **Cần xác nhận:** Chuyên ngành và các thay đổi phạm vi so với đề cương đã đăng ký, nếu có.

Do quá trình trích xuất và truy xuất có thể làm mất thông tin, đề tài đánh giá toàn bộ quy trình từ đọc PDF đến tạo câu trả lời.

## 1.4. Phương pháp nghiên cứu

### 1.4.1. Nghiên cứu lý thuyết và khảo sát

Tác giả khảo sát các công trình về mô hình ngôn ngữ, RAG, truy xuất thông tin và đánh giá hệ thống hỏi đáp, từ đó đối chiếu phương pháp, mục tiêu và phạm vi đánh giá.

### 1.4.2. Phương pháp xây dựng và thực nghiệm

Quá trình xây dựng gồm phân tích yêu cầu, thiết kế, hiện thực và kiểm thử từng thành phần. Tác giả đối chiếu mã nguồn, cấu hình và nhật ký xử lý (trace) để mô tả hoạt động của hệ thống.

Quy trình thực nghiệm dùng tập phát triển (dev) để điều chỉnh và tập kiểm thử (test) để đánh giá sau khi chốt cấu hình. Mỗi lượt chạy cần lưu phiên bản mã nguồn, dữ liệu, cấu hình, môi trường và kết quả của cả các ca thất bại hoặc chưa thể đánh giá.

Ngoài điểm trung bình, tác giả xem xét lỗi ở từng bước đọc PDF, truy xuất và tổng hợp bằng chứng.

Để xác định nguyên nhân, có thể lần lượt đối chiếu trang PDF gốc, văn bản đã trích xuất, các đoạn được chọn làm ngữ cảnh và câu trả lời cuối cùng. Cách đối chiếu này giúp xác định bước đầu tiên làm mất hoặc sai lệch thông tin, từ đó lựa chọn thành phần cần điều chỉnh.

## 1.5. Bố cục khóa luận

Khóa luận gồm năm chương: Chương 1 trình bày bài toán và mục tiêu; Chương 2 trình bày tổng quan và cơ sở lý thuyết; Chương 3 phân tích và thiết kế; Chương 4 trình bày hiện thực và đánh giá; Chương 5 kết luận, nêu hạn chế và hướng phát triển.

# Chương 2. TỔNG QUAN VÀ CƠ SỞ LÝ THUYẾT

## 2.1. Khảo sát các hệ thống và nghiên cứu liên quan

### 2.1.1. Các hướng tiếp cận và công trình liên quan

Lewis và cộng sự đề xuất kết hợp mô hình sinh với bộ nhớ ngoài được truy xuất để giải quyết các tác vụ cần tri thức [1]. Hướng tiếp cận này tạo cơ sở cho việc đưa nội dung tài liệu vào ngữ cảnh trả lời, song chất lượng đầu ra vẫn phụ thuộc vào cả truy xuất và sinh.

Trong các thí nghiệm hỏi đáp trên nhiều tài liệu và truy xuất giá trị, Liu và cộng sự ghi nhận hiệu năng của một số mô hình có thể giảm khi thông tin cần tìm nằm giữa ngữ cảnh dài [2].

Ragas đánh giá chất lượng ngữ cảnh và mức độ câu trả lời bám sát ngữ cảnh [3]. ARES kết hợp bộ đánh giá theo tác vụ với dữ liệu gán nhãn để ước lượng chất lượng RAG [4]. Khi diễn giải kết quả tự động, cần xét dữ liệu, cấu hình và sai số của bộ đánh giá.

### 2.1.2. So sánh và xác định vấn đề

Các công trình trên tập trung vào những vấn đề bổ sung cho nhau: Lewis và cộng sự nghiên cứu phương pháp kết hợp truy xuất với sinh [1]; Liu và cộng sự phân tích việc sử dụng ngữ cảnh dài [2]; Ragas và ARES tập trung vào đánh giá [3], [4]. Chúng không trực tiếp chứng minh chất lượng hoặc ưu thế của Mora.

Mora kết hợp thảo luận nhóm với hỏi đáp có trích dẫn trên các tài liệu được chọn. Bộ đánh giá nội bộ xem xét riêng nội dung, độ phù hợp của nguồn và cách xử lý khi thiếu căn cứ. Việc so sánh với hệ thống khác cần có thực nghiệm đối chứng.

## 2.2. Cơ sở lý thuyết về Mô hình ngôn ngữ lớn (LLM) và RAG

### 2.2.1. Mô hình ngôn ngữ lớn và hiện tượng ảo giác

Mô hình ngôn ngữ lớn sinh phản hồi dựa trên ngữ cảnh và các quy luật đã học từ dữ liệu. Một phản hồi lưu loát vẫn có thể chứa nội dung sai hoặc không được nguồn hỗ trợ. Do đó, trong bài toán học tập theo tài liệu, cần phân biệt tính mạch lạc của câu trả lời với tính đúng đắn và khả năng đối chiếu nguồn.

Mô hình tạo văn bản theo xác suất dựa trên chỉ dẫn và ngữ cảnh. Khả năng khai thác chi tiết phụ thuộc vào cấu hình mô hình và cách bố trí thông tin trong ngữ cảnh [2].

Ba dạng lỗi cần phân biệt gồm tự bổ sung thông tin thiếu căn cứ, diễn đạt sai hoặc bỏ sót điều kiện trong bằng chứng và trả lời theo nguồn khác với yêu cầu.

Chẳng hạn, tài liệu có thể nêu một kết quả chỉ đúng trong điều kiện nhiệt độ nhất định. Nếu mô hình giữ nguyên con số nhưng bỏ điều kiện nhiệt độ, câu trả lời đã mở rộng phạm vi áp dụng của kết quả. Việc chấm dựa trên sự xuất hiện của từ khóa hoặc con số khó phát hiện được dạng sai lệch này.

### 2.2.2. Kiến trúc RAG cơ bản

RAG gồm hai giai đoạn [1]. Khi chuẩn bị dữ liệu, hệ thống phân tích tài liệu thành các đoạn có thể tìm kiếm và lưu thông tin nguồn để trích dẫn. Khi trả lời, hệ thống chuyển câu hỏi thành truy vấn, truy xuất các đoạn liên quan và chọn ngữ cảnh cho mô hình sinh.

Ví dụ, nếu quá trình trích xuất làm sai số liệu trong bảng, mô hình có thể lặp lại đúng số liệu đã lập chỉ mục nhưng sai so với PDF gốc. Vì vậy, cần đánh giá riêng mức độ bám sát ngữ cảnh (faithfulness) và độ chính xác so với tài liệu.

> **Vị trí chờ hình:** Sơ đồ tự xây dựng thể hiện tài liệu → phân đoạn/lập chỉ mục → truy xuất theo câu hỏi → mô hình sinh → câu trả lời và nguồn.

*Hình 2.1. Kiến trúc RAG cơ bản. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 2.2.3. Định tuyến truy vấn và kế hoạch tìm bằng chứng

Bộ định tuyến xác định loại yêu cầu và phạm vi nguồn để chọn cách tìm kiếm hoặc đọc tài liệu. Một vài đoạn liên quan có thể đủ để giải thích một khái niệm. Tóm tắt toàn văn cần bao quát các phần chính, còn yêu cầu “đọc trang 12” đòi hỏi xác định đúng vị trí.

Với câu hỏi nối tiếp như “giải thích thêm phần đó”, hệ thống dựa vào lịch sử hội thoại và tài liệu đã chọn trên giao diện. Nếu vẫn chưa xác định được đối tượng, hệ thống cần hỏi lại.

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

Có thể minh họa sự bổ trợ này qua truy vấn “Làm thế nào để giảm thời gian chờ khi tải trang?”. Tìm kiếm ngữ nghĩa có thể nhận ra đoạn mô tả việc giảm độ trễ dù tác giả dùng cách diễn đạt khác. Nếu người học bổ sung một mã lỗi cụ thể vào câu hỏi, tìm kiếm từ khóa lại có lợi thế trong việc xác định những đoạn chứa chính xác mã đó.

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

Với câu hỏi yêu cầu so sánh hai phương pháp được trình bày ở hai trang khác nhau, mỗi trang có thể chỉ cung cấp căn cứ cho một vế. Khi đó, một trích dẫn đúng vị trí vẫn có thể chưa đủ để kiểm chứng toàn bộ phép so sánh. Việc tổ chức bằng chứng theo nhóm cho phép kiểm tra từng phần thông tin cần thiết cho câu trả lời.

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

Thành viên chỉ được trao đổi và đặt câu hỏi trong Space mà họ có quyền truy cập. Quyền quản lý phụ thuộc vào vai trò của từng người dùng.

Các yêu cầu về tài liệu bao gồm theo dõi trạng thái xử lý và liên hệ kết quả với tệp gốc. Đối với AI, yêu cầu đầu ra không chỉ là một chuỗi văn bản mà còn gồm nguồn, tình trạng có tìm thấy câu trả lời và thông tin phục vụ hiển thị hoặc kiểm tra khi có.

### 3.1.2. Yêu cầu phi chức năng

Hệ thống cần lưu nguồn để người dùng đối chiếu và kiểm tra quyền truy cập Space trên cả API lẫn kênh thời gian thực. Thời gian phản hồi và khả năng chịu tải cần được đo trong môi trường cụ thể.

> **Cần cung cấp:** Các chỉ tiêu phi chức năng hoặc yêu cầu bảo mật đã được nhóm và giảng viên thống nhất, nếu có.

Kiểm thử bảo mật cần xác minh danh tính, quyền đăng ký kênh WebSocket, khả năng bảo vệ kết nối giữa các dịch vụ và cách quản lý thông tin cấu hình nhạy cảm.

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

Backend quản lý danh tính, phân quyền, nghiệp vụ Space và lịch sử hội thoại. AI Service phụ trách phân tích PDF, tạo embedding, truy xuất và sinh câu trả lời. Mỗi dịch vụ có thể dùng môi trường và thư viện riêng.

Cách phân chia này thể hiện rõ trong một lượt hỏi đáp. Backend xác định người gửi có quyền sử dụng những tài liệu nào trong Space. Trên phạm vi đó, dịch vụ AI lựa chọn các đoạn phù hợp với câu hỏi. Sau khi nhận phản hồi, backend lưu kết quả vào đúng cuộc hội thoại để các thành viên có thể tiếp tục trao đổi.

Khi kết nối tới AI Service, dịch vụ embedding hoặc kho vector gặp lỗi, giao diện cần thông báo trạng thái cho người dùng. Nhật ký vận hành cần chỉ rõ thành phần gặp lỗi và bảo mật thông tin nhạy cảm.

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

Có thể xem xét vai trò của từng định danh qua trường hợp hai giáo trình trong cùng Space đều có bảng số liệu ở trang 12. Số trang chỉ có ý nghĩa khi đi kèm định danh tài liệu. Khi người dùng chọn một trích dẫn, giao diện cần dùng cả hai thông tin để mở đúng tệp và chuyển đến vị trí cần kiểm tra.

## 3.4. Thiết kế kiến trúc Chatbot định tuyến đa chiến lược (Routed RAG Pipeline)

### 3.4.1. Định tuyến ý định và xác định phạm vi tài liệu

Router dựa vào câu hỏi, lịch sử và bản tóm tắt hội thoại để phân biệt hội thoại chung (GENERAL) với hỏi đáp theo tài liệu (RAG). Với RAG, router xác định tài liệu, khoảng trang và phạm vi xử lý gồm tra cứu chi tiết (targeted), tổng quan (overview) hoặc đọc theo trang (page).

Ví dụ, yêu cầu “tìm định nghĩa X” phù hợp với phạm vi chi tiết, còn “tóm tắt trang 5 đến 10” có ràng buộc trang. Nếu câu hỏi tiếp theo là “giải thích thêm”, nội dung lịch sử giúp xác định đối tượng; nếu lịch sử không đủ thì hệ thống cần hỏi rõ.

### 3.4.2. Lập kế hoạch và thu thập bằng chứng

Mỗi kế hoạch gồm tối đa bốn tác vụ tìm chi tiết (search) hoặc đọc theo phạm vi (read). Hệ thống có thể diễn giải lại câu hỏi nối tiếp dựa trên lịch sử hoặc yêu cầu làm rõ nếu chưa xác định được đối tượng và phạm vi.

Ngoài số tác vụ, quy trình còn giới hạn thời gian, lượng nội dung và số nhóm đọc để kiểm soát tài nguyên.

Ví dụ, người học có thể yêu cầu so sánh kết quả của hai thí nghiệm được mô tả ở các phần khác nhau trong giáo trình. Nếu chỉ tìm theo cụm từ chung, các đoạn có thứ hạng cao có thể tập trung vào một thí nghiệm. Việc tìm riêng theo tên từng thí nghiệm giúp kiểm tra xem đã có số liệu cho cả hai bên hay chưa trước khi tổng hợp.

Khi phạm vi quá rộng hoặc thông tin không đủ, một phản hồi nêu giới hạn giúp người dùng thu hẹp yêu cầu. Đây cũng là hành vi cần ghi nhận khi đánh giá, thay vì mặc định mọi câu trả lời ngắn đều là lỗi.

> **Vị trí chờ hình:** Sơ đồ thể hiện RAG/GENERAL, phạm vi tài liệu, lập kế hoạch search/read, chọn bằng chứng và xử lý yêu cầu làm rõ.

*Hình 3.4. Luồng điều phối và thu thập bằng chứng. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 3.4.3. Truy xuất lai và xếp hạng lại

Với tác vụ tìm kiếm, hệ thống tạo embedding, truy vấn dense trên Qdrant và truy xuất từ khóa BM25 trong phạm vi phù hợp. Các danh sách được hợp nhất bằng RRF và đưa qua FlashRank để chọn đoạn liên quan; nếu reranker không hoạt động, thứ hạng RRF được dùng dự phòng. Việc chọn nguồn không bảo đảm bằng chứng đã đầy đủ cho mọi câu hỏi.

Các bước truy xuất cần được quan sát theo thứ tự: phạm vi đầu vào, danh sách ứng viên dense, danh sách BM25, kết quả hợp nhất và các đoạn giữ lại sau rerank. Nếu trang kỳ vọng có trong ứng viên nhưng biến mất sau xếp hạng, nguyên nhân cần được phân tích ở bước chọn thay vì quy toàn bộ cho phân tích PDF.

Trong đánh giá, các ca có nhiều nhóm bằng chứng cần xét đủ các nhóm tương ứng. Một trang đúng duy nhất có thể không đủ cho câu hỏi tổng hợp nhiều tài liệu.

### 3.4.4. Tổng hợp, kiểm tra và trích dẫn

Bước tổng hợp nhận câu hỏi và các đoạn bằng chứng để tạo phản hồi cùng thông tin nguồn. Thành phần đánh giá kiểm tra tính bám sát bằng chứng, độ đầy đủ và nhất quán số liệu; hệ thống có thể thử lại hoặc trả thông báo giới hạn khi không đủ căn cứ. Với hội thoại GENERAL, phản hồi không nhất thiết dựa trên tài liệu.

Hệ thống đối chiếu định danh và vị trí trong trích dẫn với bằng chứng đã chọn. Ngay cả khi vị trí khớp, người đọc vẫn cần kiểm tra xem nội dung có hỗ trợ kết luận và các điều kiện kèm theo hay không.

Thành phần đánh giá sau tổng hợp có thể phát hiện thiếu ý, nội dung không được hỗ trợ hoặc sai lệch số liệu. Việc dùng mô hình để đánh giá một mô hình khác cũng có sai số; kết quả này là một lớp kiểm tra trong pipeline, không phải chứng nhận tính đúng tuyệt đối.

### 3.4.5. Quản lý lịch sử hội thoại

Backend lưu câu hỏi, phản hồi và metadata liên quan, đồng thời phát sự kiện tới các thành viên qua WebSocket. Lịch sử gần đây và tóm tắt hội thoại được dùng để xử lý các lượt tiếp theo; backend cập nhật tóm tắt theo chu kỳ được cấu hình trong mã nguồn.

Trong hội thoại nhóm, chủ đề có thể thay đổi giữa hai lượt hỏi AI. Chẳng hạn, sau khi nhóm chuyển từ thảo luận chương đầu sang một bảng ở chương sau, cụm từ “kết quả trên” có thể chỉ bảng vừa được đề cập. Khi kiểm thử câu hỏi nối tiếp, cần xem xét cả thứ tự tin nhắn và phạm vi tài liệu mà người dùng đang chọn.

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

Giao diện hiển thị trạng thái tổng quát, còn nhật ký cần phân biệt lỗi lưu tệp, phân tích trang và lập chỉ mục. Khả năng chạy lại phụ thuộc vào cơ chế phục hồi của từng bước.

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

API khởi tạo lượt hỏi đáp, còn các sự kiện hội thoại cập nhật kết quả cho thành viên trong Space. Backend phải xác thực người dùng và kiểm tra tư cách thành viên trước khi truy cập dữ liệu hoặc phát sự kiện. Mục 3.4 trình bày các bước tổng hợp, kiểm tra và dự phòng.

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

Sau khi đăng nhập, người dùng chọn Space để truy cập tài liệu và lịch sử thảo luận của nhóm.

> **Vị trí chờ hình:** Ảnh màn hình đăng nhập sử dụng tài khoản minh họa, không lộ mật khẩu.

*Hình 4.2. Giao diện đăng nhập Mora. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

> **Vị trí chờ hình:** Ảnh danh sách Space thể hiện thao tác tạo hoặc tham gia không gian.

*Hình 4.3. Danh sách không gian học tập. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

> **Vị trí chờ hình:** Ảnh giao diện thành viên và vai trò, dùng dữ liệu minh họa.

*Hình 4.4. Quản lý thành viên Space. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 4.2.2. Quản lý và khai thác tài liệu

Người dùng tải PDF vào Space và theo dõi quá trình xử lý trước khi dùng tài liệu để hỏi đáp. Hệ thống lưu tệp gốc cùng nội dung đã xử lý để phục vụ xem và truy xuất.

> **Cần cung cấp ảnh:** Tải PDF, danh sách tài liệu kèm trạng thái và giao diện xem một tài liệu có số trang.

Ảnh minh họa cần cho thấy trạng thái xử lý của từng tệp. Với bảng hoặc sơ đồ, nên đặt trang PDF gốc cạnh nội dung đã trích xuất để đối chiếu.

> **Vị trí chờ hình:** Ảnh màn hình tải tệp hoặc danh sách tài liệu có trạng thái xử lý.

*Hình 4.5. Tải và theo dõi tài liệu PDF. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

> **Vị trí chờ hình:** Ảnh trang PDF có số trang hoặc vị trí dễ nhận biết để đối chiếu.

*Hình 4.6. Giao diện xem tài liệu. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 4.2.3. Chat nhóm và hỏi đáp AI

WebSocket cập nhật tin nhắn nhóm và phản hồi của AI trong Space. Khi người dùng chọn trích dẫn, giao diện mở PDF tại trang tương ứng. Cần xác minh thao tác này bằng kiểm thử và ảnh chụp phiên bản triển khai.

Để kiểm tra trọn vẹn thao tác đối chiếu nguồn, có thể chọn một câu hỏi về bảng số liệu trong tài liệu nhiều trang. Sau khi nhận phản hồi, người dùng mở trích dẫn và kiểm tra tên tệp, số trang, hàng và cột chứa giá trị được nêu. Qua đó có thể phân biệt lỗi điều hướng của trình xem PDF với lỗi chọn bằng chứng của dịch vụ AI.

> **Cần cung cấp ảnh:** Hội thoại nhóm; câu hỏi AI cùng câu trả lời có trích dẫn; ví dụ mở nguồn hoặc trang trích dẫn nếu phiên bản triển khai hỗ trợ.

Ví dụ minh họa cần thể hiện câu hỏi, câu trả lời, vị trí nguồn và trường hợp thiếu căn cứ. Ảnh chụp cần ẩn thông tin tài khoản, tài liệu riêng tư và khóa truy cập.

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

Chỉ dùng tập dev để điều chỉnh cấu hình. Nếu thay đổi hệ thống sau khi xem kết quả test, cần ghi rõ thay đổi và cân nhắc đánh giá lại trên một tập độc lập.

Các nhóm trong bảng là phân loại tác vụ của dataset, không phải nhãn định tuyến bắt buộc của router. Một ca tổng hợp có thể cần nhiều nguồn; một ca đọc bảng có thể đồng thời yêu cầu tính toán. Phân nhóm giúp phân tích kết quả nhưng không mô tả đầy đủ mọi đặc điểm của câu hỏi.

> **Vị trí chờ hình:** Ảnh một câu hỏi đánh giá cùng trang PDF được gắn nhãn bằng chứng; cần được phép sử dụng.

*Hình 4.14. Ví dụ tài liệu và trang bằng chứng trong benchmark. Nguồn: Tác giả, cần bổ sung và xác nhận khi chèn hình.*

### 4.3.2. Kịch bản và tiêu chí đánh giá

Trước khi chạy, cần kiểm tra phiên bản bộ dữ liệu và ba tệp PDF, tải chúng vào Space và đợi trạng thái READY. Sau khi chạy dev và chốt cấu hình, bật thu thập trace rồi chạy test. Runner gửi câu hỏi qua API, dùng lịch sử chuẩn cho các câu nối tiếp và lưu câu trả lời, trích dẫn, độ trễ cùng trace. Mỗi nhóm bằng chứng bắt buộc được đối chiếu theo trang và phạm vi tài liệu đã chọn.

Kết quả cần báo tách biệt số câu đúng nội dung, đúng trích dẫn, đạt đồng thời cả hai và số câu thiếu căn cứ được xử lý phù hợp. Ragas có thể được chạy bổ sung; phải nêu số mẫu được chấm và phương pháp xử lý mẫu lỗi.

Theo phân bố ở Bảng 4.1, tập test có 8 ca thiếu căn cứ và 37 ca có đáp án. Với 37 ca có đáp án, việc thống kê riêng các trường hợp đúng nội dung nhưng sai trích dẫn giúp nhận diện những phản hồi khó kiểm chứng. Với 8 ca còn lại, cần xem hệ thống có nhận ra giới hạn của nguồn và tránh đưa ra kết luận vượt quá dữ liệu hay không.

Khi tổng hợp, mẫu số phải tương ứng với từng loại ca. Ca không có kết quả judge, lỗi request hoặc thiếu trace cần được báo riêng. Với đánh giá trích dẫn theo nhóm bằng chứng, cần nêu quy tắc chấp nhận các trang tương đương và cách xử lý trang trích thêm theo đúng phiên bản benchmark.

### 4.3.3. Kết quả đo lường

Lượt 0018 là lần đánh giá độc lập đầu tiên trên 45 ca test, gồm 37 ca có đáp án và 8 ca thiếu căn cứ. Cấu hình ghi nhận sử dụng `gpt-6-luna` để sinh câu trả lời, `text-embedding-3-small` để tạo embedding và `gpt-4o-mini` để chấm. Truy xuất được bật. Hash SHA-256 của bộ dữ liệu và corpus được lưu trong báo cáo. [Báo cáo lượt 0018](../../eval/results/0018/report.json)

| Chỉ số | Kết quả | Tỷ lệ |
| --- | ---: | ---: |
| Đạt toàn bộ ý bắt buộc theo Judge | 34/45 | 75,56% |
| Đúng nội dung | 32/37 | 86,49% |
| Trích dẫn đạt | 34/37 | 91,89% |
| Đúng đồng thời nội dung và trích dẫn | 32/37 | 86,49% |
| Context có trang cho từng nhóm bằng chứng (Page Hit) | 36/37 | 97,30% |
| Có trả lời trên nhóm có đáp án | 36/37 | 97,30% |
| Từ chối sai trên nhóm có đáp án | 1/37 | 2,70% |
| Đạt Judge trên nhóm thiếu căn cứ | 2/8 | 25,00% |
| Trace khớp với yêu cầu | 45/45 | 100% |

*Bảng 4.2. Kết quả đánh giá trên tập test của lượt 0018.*

Lượt chạy có 0 lỗi thực thi và 0 lỗi thực thi Judge. Độ trễ đo từ runner trên 45 yêu cầu có p50 là 8,406 giây và p95 là 31,359 giây.

| Chỉ số RAGAS | Trung bình | Số ca chấm trên 37 ca có đáp án | Số ca bỏ qua trên 45 ca | Lỗi |
| --- | ---: | ---: | ---: | ---: |
| Faithfulness | 88,41% | 36/37 | 9 | 0 |
| Answer Relevancy | 36,35% | 36/37 | 9 | 0 |
| Answer Relevancy Vi | 61,47% | 36/37 | 9 | 0 |
| Context Precision | 80,86% | 37/37 | 8 | 0 |
| Context Recall | 89,64% | 37/37 | 8 | 0 |

*Bảng 4.3. Điểm và độ phủ của RAGAS trên lượt 0018.*

RAGAS 0.4.4 bỏ qua tám ca thiếu căn cứ theo thiết kế. Một ca có đáp án bị hệ thống từ chối nên chỉ được chấm hai chỉ số truy xuất. Answer Relevancy Vi yêu cầu sinh câu hỏi ngược bằng tiếng Việt và dùng cùng mô hình embedding với cấu hình mặc định. [Báo cáo RAGAS](../../eval/results/0018/ragas_report.json)

| Nhóm câu hỏi | Ca đạt Judge |
| --- | ---: |
| Tra cứu trực tiếp | 7/8 |
| Đọc bảng | 7/8 |
| Sơ đồ | 5/5 |
| Tính toán | 3/4 |
| Tổng hợp và so sánh | 5/7 |
| Hội thoại nối tiếp | 5/5 |
| Thiếu căn cứ | 2/8 |

*Bảng 4.4. Số ca đạt Judge theo nhóm tác vụ.*

> **Vị trí chờ hình:** Biểu đồ số ca đạt theo nhóm và phân bố độ trễ từ dữ liệu từng yêu cầu.

*Hình 4.15. Kết quả benchmark theo nhóm câu hỏi.*

*Hình 4.16. Phân bố thời gian phản hồi trên 45 ca test.*

### 4.3.4. So sánh cấu hình khi có thực nghiệm đối chứng

Một phép so sánh giữa các cấu hình chỉ có ý nghĩa khi dùng cùng corpus, tập test, định nghĩa chỉ số và điều kiện chạy, đồng thời mô tả rõ khác biệt cấu hình. Hiện chưa có bằng chứng về lượt đối chứng Naive RAG hoặc kết quả tương ứng; không kết luận Mora vượt trội trên cơ sở thiết kế.

> **Cần cung cấp nếu có:** Cấu hình đối chứng, mã phiên bản, kết quả từng cấu hình và phương pháp so sánh.

## 4.4. Bàn luận và phân tích lỗi (Error Analysis)

### 4.4.1. Phân tích kết quả đạt được

Context chứa trang phù hợp cho từng nhóm chứng cứ ở 36/37 ca có đáp án. Có 32/37 ca đạt đồng thời về nội dung và trích dẫn. Chênh lệch giữa hai tỷ lệ phản ánh phần công việc còn lại sau khi đã tìm thấy trang, gồm chọn đúng đoạn và tổng hợp đủ ý.

Cả năm ca sơ đồ và năm ca hội thoại nối tiếp đều đạt theo Judge. Hai nhóm này có ít mẫu, nên kết quả mô tả phạm vi bộ test. [Kết quả từng ca](../../eval/results/0018/samples.jsonl)

### 4.4.2. Phân tích trường hợp chưa đạt

| Ca hoặc nhóm | Quan sát từ phản hồi và trace |
| --- | --- |
| `test-storage-criteria` | Trang 21 tụt từ hạng 2 sau RRF xuống hạng 8 sau xếp hạng lại. Context cuối thiếu trang này. Hệ thống dẫn trang 23 và bỏ sót tiêu chí tốc độ, chi phí. |
| `test-cut-pocket` | Hàng túi sau trang 14 ghi số lượng 2. Phản hồi nêu 9 chi tiết, phù hợp với cách đọc câu hỏi theo tổng số dòng. Cách diễn đạt câu hỏi tạo ra hai cách hiểu. |
| `test-gbn-vs-sr` | Context có nguồn về cả hai giao thức. QC bác cả hai lần sinh vì bỏ sót cách Selective Repeat truyền lại gói. Cuối cùng hệ thống từ chối. |
| `test-packing-procedure` | Context có trang 27 nhưng các đoạn được đưa vào thiếu dòng bước 7. Phản hồi dẫn trang 26, 8 và 18. Bước gài miệng túi nằm trong tiêu chí chấm và vượt ra ngoài cách hiểu hẹp của câu hỏi về loại túi. |
| Sáu ca thiếu căn cứ | Bốn ca từ chối chung chung. Hai ca nhận ra dữ kiện còn thiếu nhưng trả trạng thái `answered` kèm trích dẫn, trong đó một ca nêu thêm số đo của cỡ khác. |
| `test-packing-area` | Câu trả lời và đáp án đều ghi 35 × 31 = 1.085 cm², nhưng Judge đánh sai. Phép tính và kích thước ở trang 27 xác nhận kết quả. |

*Bảng 4.5. Rà soát 11 ca chưa đạt theo Judge.*

Điểm Judge gốc là 34/45. Nếu hiệu chỉnh riêng ca phép tính đã xác minh thì kết quả rà soát là 35/45 (77,78%). [Mẫu và phán quyết](../../eval/results/0018/samples.jsonl) · [Trace](../../eval/results/0018/captures/)

Ba trong bốn ca chậm nhất mất thêm từ 12,73 đến 19,69 giây cho lần sinh và đánh giá thứ hai. Ca `test-buffer-two-domains` mất 31,36 giây với một lần sinh. Truy xuất chiếm 14,08 giây, gồm 5,03 giây lập kế hoạch bổ sung và 7,02 giây cho một tác vụ đọc ở vòng hai. [Phân tích độ trễ](../../eval/BENCHMARK_IMPROVEMENT_PLAN.md)

Sau khi rà soát 0018, các lượt dev được dùng để kiểm tra từng thay đổi. Lượt 0019 đạt 3/6 và lượt 0020 đạt 5/6 theo Judge. Cả hai trả đúng trạng thái cho ba ca thiếu căn cứ. Trong 0020, rà soát ca 5XL xác nhận lời từ chối nêu đúng dữ kiện thiếu, dù Judge bác phần khớp chủ đề. Lượt 0021 đạt 15/15 trên tập dev. Lượt 0022 đạt 3/3 ca kiểm tra truy xuất, tra số lượng và tổng hợp. Lượt 0023 đạt 3/3 ca độ trễ với một lần sinh mỗi ca. Câu hỏi bộ đệm ở 0023 đã được diễn đạt lại, nên chênh lệch độ trễ còn chịu tác động của cách đặt câu hỏi. [Kết quả các lượt dev](../../eval/BENCHMARK_IMPROVEMENT_PLAN.md)

> **Vị trí chờ hình:** Trace từ lượt 0018 cho thấy trang 21 tụt hạng sau reranking.

*Hình 4.17. Trace của ca phân tầng hệ thống lưu trữ.*

### 4.4.3. Giới hạn của thực nghiệm

Bộ 45 ca test và ba PDF chỉ phản ánh một phạm vi dữ liệu giới hạn. Chấm tự động có thể không phù hợp với mọi cách diễn đạt; chi phí, cấu hình mô hình và biến thiên trong phản hồi cũng ảnh hưởng đến việc lặp lại. Cần báo cả số mẫu không được chấm và các thất bại thực thi để tránh làm sai lệch cách hiểu kết quả.

# Chương 5. KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN

## 5.1. Kết luận

### 5.1.1. Kết quả đạt được

Mora gồm giao diện web, backend và dịch vụ AI. Các chức năng chính gồm quản lý Space và tài liệu PDF, thảo luận nhóm, hỏi đáp có trích dẫn và tạo bộ ôn tập.

### 5.1.2. Mức độ đáp ứng mục tiêu

Mã nguồn đã thể hiện các chức năng học nhóm và hỏi đáp theo tài liệu. Tuy nhiên, quá trình rà soát chưa xác nhận được chức năng soạn thảo và đồng bộ ghi chú chung (Shared Notes) trong đề cương. Mức độ đáp ứng các mục tiêu còn lại cần được xác minh qua kiểm thử và thực nghiệm ở Chương 4.

> **Cần cung cấp:** Kết quả kiểm thử chức năng và bảng đối chiếu mục tiêu đã được tác giả xác nhận.

## 5.2. Hạn chế của đề tài

Bộ đánh giá gồm ba PDF nên chưa đại diện cho nhiều lĩnh vực, ngôn ngữ và dạng tài liệu. Chất lượng xử lý PDF phức tạp, độ đầy đủ của bằng chứng, độ trễ và chi phí gọi mô hình vẫn cần được đo lường.

Một giới hạn khác nằm ở cách đánh giá câu hỏi nối tiếp. Việc dùng lịch sử chuẩn giúp so sánh các lần chạy trong cùng điều kiện, nhưng chưa phản ánh đầy đủ tình huống một câu trả lời sai ở lượt trước ảnh hưởng đến các lượt sau. Để khảo sát tác động này, cần đánh giá thêm các cuộc hội thoại liên tục với phản hồi thực tế của hệ thống.

## 5.3. Hướng phát triển trong tương lai

### 5.3.1. Cải thiện xử lý tài liệu và chất lượng hỏi đáp

Có thể mở rộng đánh giá cho bảng, sơ đồ, tài liệu dài và câu hỏi cần kết hợp nhiều nguồn; dựa trên lỗi quan sát được để cải thiện từng bước phân tích, truy xuất và kiểm tra câu trả lời.

### 5.3.2. Cải tiến chức năng học tập và cộng tác

Các hướng phát triển gồm xây dựng chức năng ghi chú chung với cơ chế lưu trữ và đồng bộ phù hợp, cải thiện trải nghiệm học nhóm và chất lượng các bộ flashcard, câu hỏi trắc nghiệm hiện có.

### 5.3.3. Tối ưu vận hành và đánh giá

Cần theo dõi chất lượng, độ trễ và chi phí qua từng phiên bản. Khi thử mô hình mới, cần đánh giá thêm tác động đến bảo mật dữ liệu.

Có thể bổ sung câu hỏi từ lĩnh vực khác và nhờ người thứ hai rà soát nhãn. Khi thử tắt bước xếp hạng lại hoặc thay đổi chiến lược truy xuất, cần giữ ổn định các điều kiện còn lại và lưu kết quả từng lượt.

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
