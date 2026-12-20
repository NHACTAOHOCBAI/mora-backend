# BẢN THẢO KHÓA LUẬN TỐT NGHIỆP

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
| Chủ tịch hội đồng | [HỌ VÀ TÊN] |
| Thư ký hội đồng | [HỌ VÀ TÊN] |
| Các thành viên | [HỌ VÀ TÊN THEO QUYẾT ĐỊNH] |

---

## LỜI CẢM ƠN

Em xin chân thành cảm ơn quý thầy cô Trường Đại học Công nghệ Thông tin đã truyền đạt kiến thức và tạo điều kiện để em thực hiện khóa luận. Em đặc biệt cảm ơn ThS. Trần Thị Hồng Yến đã hướng dẫn và góp ý trong quá trình xác định phạm vi nghiên cứu, xây dựng hệ thống Mora và hoàn thiện báo cáo.

Em cũng xin cảm ơn gia đình và bạn bè đã động viên, hỗ trợ em trong thời gian thực hiện đề tài. Em trân trọng những ý kiến đóng góp của quý thầy cô và hội đồng để khóa luận được hoàn thiện hơn.

**TP. Hồ Chí Minh, ngày [NGÀY] tháng [THÁNG] năm [NĂM]**

**Nguyễn Đăng Phúc**

---

## MỤC LỤC

- Tóm tắt khóa luận — [trang]
- Chương 1. MỞ ĐẦU — [trang]
  - 1.1. Lý do chọn đề tài — [trang]
  - 1.2. Mục tiêu của đề tài — [trang]
  - 1.3. Đối tượng sử dụng — [trang]
  - 1.4. Đối tượng và phạm vi nghiên cứu — [trang]
  - 1.5. Phương pháp nghiên cứu — [trang]
  - 1.6. Bố cục khóa luận — [trang]
- Chương 2. TỔNG QUAN VÀ CƠ SỞ LÝ THUYẾT — [trang]
  - 2.1. Hệ thống và nghiên cứu liên quan — [trang]
    - 2.1.1. Các hướng tiếp cận và công trình liên quan — [trang]
    - 2.1.2. So sánh và xác định vấn đề — [trang]
  - 2.2. Mô hình ngôn ngữ lớn và RAG — [trang]
    - 2.2.1. Mô hình ngôn ngữ lớn và hiện tượng ảo giác — [trang]
    - 2.2.2. Kiến trúc RAG cơ bản — [trang]
    - 2.2.3. Định tuyến truy vấn và kế hoạch tìm bằng chứng — [trang]
  - 2.3. Truy xuất thông tin và xếp hạng lại — [trang]
    - 2.3.1. Phân đoạn văn bản, embedding và tìm kiếm ngữ nghĩa — [trang]
    - 2.3.2. Tìm kiếm từ khóa bằng BM25 — [trang]
    - 2.3.3. Truy xuất kết hợp và hợp nhất kết quả — [trang]
    - 2.3.4. Xếp hạng lại với FlashRank — [trang]
  - 2.4. Cơ sở đánh giá hệ thống RAG — [trang]
    - 2.4.1. Đánh giá nội dung và trích dẫn — [trang]
    - 2.4.2. Các độ đo Ragas — [trang]
    - 2.4.3. Đánh giá hiệu năng và khả năng theo dõi — [trang]
  - 2.5. Công nghệ và công cụ phát triển — [trang]
    - 2.5.1. Công nghệ giao diện và backend — [trang]
    - 2.5.2. Dịch vụ AI và lưu trữ — [trang]
    - 2.5.3. Môi trường triển khai và đánh giá — [trang]
- Chương 3. PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG — [trang]
  - 3.1. Phân tích yêu cầu và ca sử dụng — [trang]
    - 3.1.1. Yêu cầu chức năng — [trang]
    - 3.1.2. Yêu cầu phi chức năng — [trang]
    - 3.1.3. Tác nhân và biểu đồ ca sử dụng — [trang]
    - 3.1.4. Đặc tả ca sử dụng tiêu biểu — [trang]
  - 3.2. Kiến trúc tổng thể hệ thống — [trang]
    - 3.2.1. Các thành phần và tương tác — [trang]
    - 3.2.2. Vai trò và ranh giới dịch vụ — [trang]
  - 3.3. Thiết kế dữ liệu — [trang]
    - 3.3.1. Thiết kế dữ liệu quan hệ — [trang]
    - 3.3.2. Thiết kế dữ liệu truy xuất — [trang]
  - 3.4. Thiết kế luồng xử lý tài liệu — [trang]
    - 3.4.1. Tiếp nhận và xử lý PDF — [trang]
    - 3.4.2. Phân đoạn và lập chỉ mục — [trang]
    - 3.4.3. Lưu trữ nội dung và thông tin nguồn — [trang]
  - 3.5. Thiết kế trợ lý hỏi đáp theo tài liệu — [trang]
    - 3.5.1. Định tuyến ý định và xác định phạm vi tài liệu — [trang]
    - 3.5.2. Lập kế hoạch và thu thập bằng chứng — [trang]
    - 3.5.3. Truy xuất lai và xếp hạng lại — [trang]
    - 3.5.4. Tổng hợp, kiểm tra và trích dẫn — [trang]
    - 3.5.5. Quản lý lịch sử hội thoại — [trang]
  - 3.6. Biểu đồ tuần tự các luồng chính — [trang]
    - 3.6.1. Tải lên và lập chỉ mục tài liệu — [trang]
    - 3.6.2. Hỏi đáp AI theo tài liệu — [trang]
    - 3.6.3. Trao đổi nhóm và tạo bộ ôn tập — [trang]
- Chương 4. HIỆN THỰC VÀ ĐÁNH GIÁ HỆ THỐNG — [trang]
  - 4.1. Môi trường phát triển và triển khai — [trang]
    - 4.1.1. Môi trường và tổ chức mã nguồn — [trang]
    - 4.1.2. Mô hình triển khai — [trang]
  - 4.2. Giao diện và chức năng chính — [trang]
    - 4.2.1. Tài khoản và không gian học tập — [trang]
    - 4.2.2. Quản lý và đọc tài liệu — [trang]
    - 4.2.3. Trao đổi nhóm — [trang]
    - 4.2.4. Hỏi đáp AI và trích dẫn — [trang]
    - 4.2.5. Bộ ôn tập và quản trị — [trang]
  - 4.3. Thiết kế thực nghiệm đánh giá RAG — [trang]
    - 4.3.1. Bộ dữ liệu và môi trường thực nghiệm — [trang]
    - 4.3.2. Kịch bản và tiêu chí đánh giá — [trang]
  - 4.4. Kết quả thực nghiệm RAG — [trang]
  - 4.5. Bàn luận và phân tích lỗi — [trang]
    - 4.5.1. Phân tích kết quả đạt được — [trang]
    - 4.5.2. Phân tích trường hợp chưa đạt — [trang]
    - 4.5.3. Giới hạn của thực nghiệm — [trang]
- Chương 5. KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN — [trang]
  - 5.1. Kết quả và đóng góp — [trang]
  - 5.2. Hạn chế của đề tài — [trang]
  - 5.3. Hướng phát triển — [trang]
- TÀI LIỆU THAM KHẢO — [trang]
- PHỤ LỤC — [trang]
  - Phụ lục A. Đặc tả ca sử dụng bổ sung — [trang]
  - Phụ lục B. Bộ dữ liệu và đánh giá bổ sung — [trang]
  - Phụ lục C. Hướng dẫn cài đặt và sử dụng hệ thống — [trang]
  - Phụ lục D. Hình ảnh và minh chứng bổ sung — [trang]

---

## DANH MỤC HÌNH

- Hình 3.1. Tác nhân và ca sử dụng chính của Mora — [trang]
- Hình 3.2. Kiến trúc tổng thể Mora — [trang]
- Hình 3.3. Biểu đồ thực thể và quan hệ dữ liệu nghiệp vụ chính — [trang]
- Hình 3.4. Luồng xử lý tài liệu — [trang]
- Hình 3.5. Điều phối hỏi đáp và thu thập bằng chứng — [trang]
- Hình 3.6. Trình tự xử lý tài liệu PDF — [trang]
- Hình 3.7. Trình tự hỏi đáp AI theo tài liệu — [trang]
- Hình 3.8. Trình tự gửi tin nhắn nhóm — [trang]
- Hình 3.9. Trình tự tạo bộ ôn tập — [trang]
- Hình 4.1. Trang tổng quan không gian học tập — [trang]
- Hình 4.2. Quản lý và đọc tài liệu trong Space — [trang]
- Hình 4.3. Khung trao đổi nhóm — [trang]
- Hình 4.4. Hỏi đáp AI và điều hướng đến trang trích dẫn — [trang]
- Hình 4.5. Flashcard và quiz trong bộ ôn tập — [trang]
- Hình 4.6. Khu vực quản trị hệ thống — [trang]

## DANH MỤC BẢNG

- Bảng 3.1. Yêu cầu chức năng của Mora — [trang]
- Bảng 3.2. Đặc tả ca sử dụng hỏi đáp AI — [trang]
- Bảng 3.3. Các bảng nghiệp vụ chính của Mora — [trang]
- Bảng 4.1. Thành phần phát triển và hiện thực Mora — [trang]
- Bảng 4.2. Các màn hình và chức năng chính của Mora — [trang]
- Bảng 4.3. Hai bộ dữ liệu đánh giá RAG — [trang]
- Bảng 4.4. Tiêu chí và cách ghi nhận kết quả đánh giá — [trang]
- Bảng 4.5. Kết quả đầu cuối theo từng bộ đánh giá — [trang]
- Bảng 4.6. Kết quả và độ phủ các chỉ số Ragas — [trang]

## DANH MỤC TỪ VIẾT TẮT

| Từ viết tắt | Tên đầy đủ | Ý nghĩa trong báo cáo |
| --- | --- | --- |
| AI | Artificial Intelligence | Trí tuệ nhân tạo |
| API | Application Programming Interface | Giao diện lập trình ứng dụng |
| BM25 | Best Matching 25 | Phương pháp xếp hạng theo từ khóa |
| ERD | Entity–Relationship Diagram | Biểu đồ thực thể và quan hệ |
| LLM | Large Language Model | Mô hình ngôn ngữ lớn |
| PDF | Portable Document Format | Định dạng tài liệu đầu vào |
| RAG | Retrieval-Augmented Generation | Sinh tăng cường truy xuất |
| REST | Representational State Transfer | Kiểu giao tiếp của API nghiệp vụ |
| RRF | Reciprocal Rank Fusion | Hợp nhất kết quả theo thứ hạng |
| STOMP | Simple Text Oriented Messaging Protocol | Giao thức trao đổi sự kiện qua WebSocket |

---

## Tóm tắt khóa luận

**Vấn đề nghiên cứu.** Khi sử dụng tài liệu PDF để học theo nhóm, người học thường phải tìm lại nội dung đã thảo luận và xác định trang nguồn trước khi sử dụng thông tin. Trợ lý ngôn ngữ giúp giải thích tài liệu, nhưng câu trả lời chỉ có giá trị đối chiếu khi người dùng có thể nhận ra căn cứ của từng thông tin quan trọng.

**Hướng tiếp cận.** Khóa luận nghiên cứu phương pháp sinh tăng cường truy xuất (RAG) và xây dựng Mora, một nền tảng web hỗ trợ học tập cộng tác. Mora tổ chức tài liệu, hội thoại nhóm và bộ ôn tập trong cùng một không gian học tập. React được sử dụng cho giao diện, Spring Boot cho nghiệp vụ và FastAPI cho dịch vụ AI.

**Giải pháp.** Mora phân tích PDF theo trang và lưu các đoạn nội dung cùng thông tin nguồn. Khi nhận câu hỏi, trợ lý xác định phạm vi tài liệu rồi lập kế hoạch tìm hoặc đọc bằng chứng. Nhánh tìm kiếm phối hợp truy xuất ngữ nghĩa và từ khóa trước khi xếp hạng lại. Phản hồi được kiểm tra với ngữ cảnh và trích dẫn để người dùng có thể mở trang nguồn. Với yêu cầu mơ hồ hoặc thiếu căn cứ, trợ lý phản hồi theo tình trạng của bằng chứng.

**Kết quả đạt được.** Khóa luận hiện thực các chức năng quản lý không gian, đọc PDF, thảo luận, hỏi đáp AI và ôn tập. Quy trình đánh giá sử dụng bộ câu hỏi gắn nhãn, đối chiếu nội dung và nguồn, đồng thời ghi độ trễ và dấu vết xử lý trên từng ca. Kết quả định lượng · [Chờ kết quả benchmark đã chốt]

**Từ khóa** · học tập cộng tác, hỏi đáp theo tài liệu, RAG, trích dẫn, PDF.

---

# Chương 1. MỞ ĐẦU

Chương này trình bày lý do hình thành đề tài, nhóm người dùng, phạm vi hệ thống và phương pháp thực hiện khóa luận.

## 1.1. Lý do chọn đề tài

Trong quá trình học tập, sinh viên thường sử dụng giáo trình, bài giảng và tài liệu tham khảo dưới dạng PDF. Khi học theo nhóm, tài liệu có thể được chia sẻ qua một kênh, trong khi câu hỏi và lời giải lại nằm trong các cuộc trao đổi khác. Để kiểm tra một công thức hay số liệu đã được nhắc đến, người học phải tìm lại đúng tệp, đúng trang và đúng đoạn nội dung.

Mô hình ngôn ngữ lớn có thể hỗ trợ diễn giải nội dung, nhưng một câu trả lời phù hợp về kiến thức chung vẫn có thể khác với cách trình bày trong giáo trình. Phương pháp sinh tăng cường truy xuất (Retrieval-Augmented Generation, RAG) bổ sung bằng chứng được truy xuất vào đầu vào của mô hình [4]. Trong môi trường học tập, nguồn đi kèm câu trả lời còn giúp người đọc tự đối chiếu định nghĩa, đơn vị đo hoặc điều kiện áp dụng.

Từ nhu cầu đó, khóa luận xây dựng Mora, một ứng dụng web tổ chức tài liệu, thảo luận và hoạt động ôn tập trong cùng một không gian học tập. Trợ lý AI hỗ trợ tìm thông tin trong các PDF thuộc phạm vi được phép truy cập và cung cấp trích dẫn để người học kiểm tra nguồn.

## 1.2. Mục tiêu của đề tài

- Xây dựng ứng dụng học tập cộng tác cho phép người dùng tạo hoặc tham gia không gian học tập, chia sẻ PDF, trao đổi và sử dụng bộ ôn tập.
- Thiết kế trợ lý hỏi đáp theo tài liệu có khả năng xác định phạm vi câu hỏi, truy xuất bằng chứng, liên kết câu trả lời với trang nguồn và xử lý trường hợp cần làm rõ hoặc thiếu căn cứ.
- Xây dựng quy trình đánh giá có thể lặp lại để đo chất lượng nội dung, trích dẫn, cách xử lý câu thiếu bằng chứng và độ trễ.

## 1.3. Đối tượng sử dụng

Đối tượng chính của Mora là sinh viên và các nhóm tự học sử dụng PDF làm tài liệu chung. Thành viên nhóm có thể tìm lại nội dung đã trao đổi, tra cứu theo tài liệu và ôn tập. Người tổ chức nhóm tạo không gian học tập, mời thành viên và quản lý quyền trong nhóm. Quản trị viên hệ thống sử dụng khu vực quản trị để theo dõi người dùng, không gian và tài liệu.

## 1.4. Đối tượng và phạm vi nghiên cứu

Khóa luận nghiên cứu quy trình đưa tài liệu PDF vào hệ thống RAG, từ xử lý theo trang, lập chỉ mục, tìm bằng chứng đến sinh câu trả lời và kiểm tra trích dẫn. Hệ thống được hiện thực dưới dạng ứng dụng web, tập trung vào quản lý không gian học tập, quản lý PDF, trò chuyện nhóm, hỏi đáp AI và tạo flashcard, quiz.

Phần đánh giá tập trung vào chất lượng hỏi đáp theo tài liệu trên các bộ câu hỏi có nhãn. Hiệu quả học tập dài hạn, mức độ hài lòng của người dùng và khả năng chịu tải ở quy mô lớn nằm ngoài phạm vi phép đo này.

## 1.5. Phương pháp nghiên cứu

Khóa luận khảo sát các hướng tiếp cận về RAG, truy xuất thông tin và đánh giá câu trả lời có căn cứ. Từ yêu cầu sử dụng, tác giả xây dựng mô hình dữ liệu, thiết kế các dịch vụ và hiện thực từng luồng chức năng của Mora.

Quy trình đánh giá đối chiếu câu trả lời và trích dẫn với đáp án, trang nguồn hoặc nhãn thiếu bằng chứng. Dữ liệu thu được theo từng câu cho phép xem xét kết quả đầu cuối và lần theo các bước xử lý khi phân tích lỗi.

## 1.6. Bố cục khóa luận

Chương 1 giới thiệu đề tài. Chương 2 trình bày công trình liên quan và cơ sở lý thuyết. Chương 3 mô tả yêu cầu, kiến trúc, dữ liệu và các luồng xử lý. Chương 4 trình bày sản phẩm và thiết kế đánh giá. Chương 5 tổng hợp đóng góp, hạn chế và hướng phát triển.

# Chương 2. TỔNG QUAN VÀ CƠ SỞ LÝ THUYẾT

Chương này khảo sát các hướng hỗ trợ tra cứu tài liệu và trình bày những kỹ thuật làm cơ sở cho thiết kế trợ lý Mora.

## 2.1. Hệ thống và nghiên cứu liên quan

### 2.1.1. Các hướng tiếp cận và công trình liên quan

Một không gian lưu trữ tài liệu chung giúp nhóm duy trì tập PDF và lịch sử trao đổi. Công cụ tìm kiếm theo từ khóa hỗ trợ xác định vị trí xuất hiện của thuật ngữ, nhưng người học vẫn phải đọc các đoạn liên quan để trả lời câu hỏi. Một hướng khác là đưa nội dung tài liệu vào mô hình ngôn ngữ. Nghiên cứu của Liu và cộng sự cho thấy hiệu quả khai thác ngữ cảnh dài có thể thay đổi theo vị trí của thông tin cần tìm [5].

Lewis và cộng sự đề xuất RAG để phối hợp mô hình sinh và nguồn tri thức bên ngoài [4]. Cách tiếp cận này tạo cơ sở cho việc chọn các đoạn liên quan trước khi sinh câu trả lời. Các công trình RAGAs và ARES nghiên cứu cách đánh giá riêng chất lượng ngữ cảnh và câu trả lời trong hệ thống RAG [2], [8].

Google Gemini Notebook minh họa cách người dùng chọn nguồn, đặt câu hỏi và mở đoạn được trích dẫn [3]. Moodle minh họa cách tài nguyên tệp được cung cấp trong một khóa học, gồm hiển thị PDF trong trình duyệt [6]. Hai ví dụ cung cấp cơ sở đối chiếu về tra cứu có nguồn và tổ chức học liệu.

### 2.1.2. So sánh và xác định vấn đề

| Hướng tiếp cận | Quản lý và cộng tác | Cách tra cứu | Cách đối chiếu nguồn |
| --- | --- | --- | --- |
| Không gian tài liệu và thảo luận | Duy trì tài liệu, thành viên và trao đổi chung | Dựa vào trình xem hoặc tính năng tìm kiếm của ứng dụng | Người dùng mở tài liệu để xác định đoạn liên quan |
| Tìm kiếm trong PDF | Phụ thuộc hệ thống lưu trữ | Tìm chuỗi hoặc từ khóa trong văn bản | Trỏ trực tiếp đến vị trí khớp |
| Hỏi đáp dựa trên tài liệu bằng RAG | Phụ thuộc ứng dụng tích hợp | Truy xuất bằng chứng rồi sinh câu trả lời | Có thể liên kết câu trả lời với tài liệu hoặc trang nếu hệ thống giữ thông tin nguồn |

Mora kết hợp không gian cộng tác với trợ lý RAG. Bài toán thiết kế là duy trì quan hệ giữa phạm vi tài liệu, bằng chứng được đưa vào mô hình và trang PDF mà người dùng có thể mở để kiểm tra.

## 2.2. Mô hình ngôn ngữ lớn và RAG

### 2.2.1. Mô hình ngôn ngữ lớn và hiện tượng ảo giác

Mô hình ngôn ngữ lớn (Large Language Model, LLM) tạo văn bản dựa trên lời nhắc và ngữ cảnh đầu vào. Với câu hỏi theo giáo trình, sai lệch có thể xuất hiện dưới dạng định nghĩa khác nguồn, số liệu sai hàng hoặc đơn vị, hay suy luận vượt quá dữ kiện. Vì vậy, chất lượng trình bày cần được đánh giá cùng mức độ bám sát bằng chứng.

### 2.2.2. Kiến trúc RAG cơ bản

Một hệ thống RAG có hai giai đoạn chính. Giai đoạn chuẩn bị chuyển tài liệu thành các đơn vị có thể tra cứu và lập chỉ mục. Giai đoạn hỏi đáp truy xuất các đơn vị phù hợp, đưa bằng chứng vào ngữ cảnh của mô hình và sinh phản hồi [4]. Với Mora, mỗi đơn vị giữ thông tin tài liệu và trang để có thể quy về nguồn khi hiển thị.

### 2.2.3. Định tuyến truy vấn và kế hoạch tìm bằng chứng

Câu hỏi tra cứu một giá trị cần bằng chứng tập trung, trong khi câu hỏi tổng quan có thể cần đọc nhiều phần của tài liệu. Định tuyến giúp xác định loại yêu cầu và phạm vi tìm kiếm. Kế hoạch tìm bằng chứng chia yêu cầu thành các thao tác tìm hoặc đọc, chẳng hạn tìm đoạn nói về một công thức rồi đọc trang chứa điều kiện áp dụng. Với câu hỏi nối tiếp, lịch sử trao đổi giúp xác định đối tượng được nhắc lại.

## 2.3. Truy xuất thông tin và xếp hạng lại

### 2.3.1. Phân đoạn văn bản, embedding và tìm kiếm ngữ nghĩa

Phân đoạn đưa văn bản dài về các đơn vị có thể truy xuất. Độ dài đoạn ảnh hưởng đến lượng thông tin đi cùng một kết quả. Biểu diễn vector (embedding) mã hóa câu hỏi và đoạn văn để tìm những đoạn gần về nghĩa, kể cả khi hai bên dùng từ khác nhau. Metadata về trang, tài liệu và không gian đi cùng đoạn trong chỉ mục.

### 2.3.2. Tìm kiếm từ khóa bằng BM25

BM25 xếp hạng tài liệu dựa trên mức độ xuất hiện và độ phân biệt của từ trong truy vấn, có điều chỉnh theo độ dài văn bản [7]. Trong hỏi đáp tài liệu, tìm kiếm từ khóa hữu ích với tên riêng, ký hiệu, mã hoặc thuật ngữ cụ thể. Tìm kiếm ngữ nghĩa bổ sung các đoạn liên quan diễn đạt bằng từ ngữ khác.

### 2.3.3. Truy xuất kết hợp và hợp nhất kết quả

Truy xuất lai kết hợp danh sách ứng viên từ tìm kiếm ngữ nghĩa và từ khóa. Reciprocal Rank Fusion (RRF) cộng điểm dựa trên vị trí của mỗi ứng viên trong các danh sách [1]. Với đoạn $d$, điểm có dạng $\sum_i 1/(k+r_i(d))$, trong đó $r_i(d)$ là hạng của đoạn trong danh sách có chứa nó và $k$ là hằng số làm giảm ảnh hưởng của các vị trí đầu.

### 2.3.4. Xếp hạng lại với FlashRank

Sau khi hợp nhất, Mora sử dụng FlashRank để chấm lại các ứng viên theo cặp truy vấn và đoạn văn. Bước này xử lý tập ứng viên đã thu hẹp trước khi chọn bằng chứng cho mô hình sinh. Hiệu quả của bước xếp hạng lại cần được xem xét cùng độ phủ bằng chứng và độ trễ của hệ thống.

## 2.4. Cơ sở đánh giá hệ thống RAG

### 2.4.1. Đánh giá nội dung và trích dẫn

Một câu trả lời được xem xét theo các ý bắt buộc trong đáp án tham chiếu và theo nguồn hỗ trợ từng ý. Truy xuất được đúng trang và dẫn đúng trang là hai quan sát riêng. Một trang có thể xuất hiện trong ngữ cảnh nhưng vắng mặt trong trích dẫn cuối. Với câu thiếu bằng chứng, tiêu chí tập trung vào việc hệ thống nhận diện giới hạn và tránh khẳng định dữ kiện chưa được cung cấp.

### 2.4.2. Các độ đo Ragas

RAGAs đề xuất đánh giá chất lượng câu trả lời và ngữ cảnh theo nhiều chiều [2]. Trong quy trình Mora, Faithfulness xem xét mức độ câu trả lời được hỗ trợ bởi ngữ cảnh. Answer Relevancy xem xét mức độ câu trả lời hướng vào câu hỏi. Context Precision phản ánh độ phù hợp và thứ tự của các đoạn truy xuất. Context Recall xem xét các thông tin cần thiết trong đáp án tham chiếu có được ngữ cảnh bao phủ hay không. Mỗi chỉ số cần được báo cáo cùng số ca thực sự được chấm.

### 2.4.3. Đánh giá hiệu năng và khả năng theo dõi

Độ trễ đầu cuối là thời gian từ lúc gửi yêu cầu đến lúc nhận phản hồi. Phân vị p50 mô tả mức trung vị, còn p95 thể hiện đuôi của phân bố thời gian xử lý. Dấu vết theo từng bước giúp xác định yêu cầu dành thời gian ở định tuyến, truy xuất, sinh hay kiểm tra câu trả lời. Lỗi thực thi và lỗi bộ chấm được ghi riêng để giải thích độ phủ của phép đo.

## 2.5. Công nghệ và công cụ phát triển

### 2.5.1. Công nghệ giao diện và backend

React và TypeScript được sử dụng để xây dựng màn hình không gian học tập, trình xem PDF, khung trò chuyện và ôn tập. Spring Boot cung cấp API nghiệp vụ, áp dụng quyền truy cập và lưu dữ liệu qua Spring Data JPA. STOMP trên WebSocket chuyển các sự kiện hội thoại đến máy khách trong không gian tương ứng.

### 2.5.2. Dịch vụ AI và lưu trữ

FastAPI cung cấp các điểm gọi xử lý PDF, lập chỉ mục, hỏi đáp và tạo nội dung ôn tập. Dịch vụ AI gọi mô hình OpenAI để đọc trang, tạo embedding và sinh nội dung. PostgreSQL lưu dữ liệu nghiệp vụ, Qdrant lưu vector cùng metadata, còn Cloudflare R2 là kho lưu trữ tệp PDF theo cấu hình của backend.

### 2.5.3. Môi trường triển khai và đánh giá

Docker Compose chuẩn bị PostgreSQL và Qdrant cho môi trường phát triển. Bộ công cụ đánh giá dùng trình chạy benchmark, dữ liệu gắn nhãn và công cụ chấm Ragas. Cấu hình lượt chạy và dấu vết theo ca giúp nối kết bảng tổng hợp với phản hồi và bằng chứng gốc.

# Chương 3. PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG

Chương này trình bày các yêu cầu của Mora, kiến trúc các dịch vụ, mô hình dữ liệu và trình tự thực hiện những chức năng chính.

## 3.1. Phân tích yêu cầu và ca sử dụng

### 3.1.1. Yêu cầu chức năng

| Nhóm chức năng | Yêu cầu |
| --- | --- |
| Tài khoản | Đăng nhập để truy cập không gian học tập và quản lý hồ sơ cá nhân. |
| Không gian học tập | Tạo hoặc tham gia Space, quản lý lời mời, thành viên và vai trò theo quyền. |
| Tài liệu | Tải PDF, theo dõi trạng thái xử lý và mở tài liệu trong Space. |
| Hội thoại | Gửi và đọc tin nhắn nhóm, nhận cập nhật khi có tin nhắn mới. |
| Hỏi đáp AI | Chọn tài liệu, gửi câu hỏi, mở nguồn được trích dẫn và nhận phản hồi khi cần làm rõ. |
| Ôn tập | Tạo bộ ôn tập từ tài liệu, xem flashcard và làm quiz. |
| Quản trị | Theo dõi người dùng, Space và tài liệu qua khu vực quản trị hệ thống. |

*Bảng 3.1. Yêu cầu chức năng của Mora.*

### 3.1.2. Yêu cầu phi chức năng

Máy chủ kiểm tra quyền truy cập không gian đối với các thao tác nghiệp vụ. Kênh cập nhật thời gian thực cũng gắn với người dùng đã xác thực và phạm vi không gian được phép truy cập. Quá trình xử lý PDF cần báo trạng thái để người dùng phân biệt tệp đang xử lý, đã sẵn sàng và xử lý thất bại. Trích dẫn cần mang định danh tài liệu và số trang để có thể đối chiếu. Độ trễ và khả năng theo dõi lỗi được xem xét trong thiết kế đánh giá ở Chương 4.

### 3.1.3. Tác nhân và biểu đồ ca sử dụng

Người dùng đã đăng nhập có thể tạo hoặc tham gia Space. Trong Space, hệ thống phân biệt các vai trò OWNER, EDITOR và VIEWER. Quyền thao tác được quyết định theo vai trò và nghiệp vụ. Quyền quản trị hệ thống được kiểm tra riêng với vai trò trong từng Space.

```mermaid
flowchart LR
    U["Người dùng đã đăng nhập"] --> Join(["Tạo hoặc tham gia Space"])
    M["Thành viên Space"] --> Docs(["Xem PDF và theo dõi trạng thái"])
    M --> Chat(["Trao đổi nhóm"])
    M --> Ask(["Hỏi AI và mở nguồn"])
    M --> Review(["Ôn tập bằng flashcard hoặc quiz"])
    O["Thành viên có quyền quản lý"] --> Manage(["Quản lý Space, thành viên hoặc tài liệu"])
    A["Quản trị viên hệ thống"] --> Admin(["Theo dõi người dùng, Space và tài liệu"])
```

*Hình 3.1. Tác nhân và ca sử dụng chính của Mora.*

### 3.1.4. Đặc tả ca sử dụng tiêu biểu

| Thành phần | Hỏi đáp AI theo tài liệu |
| --- | --- |
| Tác nhân | Thành viên có quyền truy cập Space. |
| Tiền điều kiện | Phiên đăng nhập hợp lệ. Với câu hỏi theo PDF, tài liệu được chọn nằm trong phạm vi truy cập và có dữ liệu sẵn sàng. |
| Luồng chính | Thành viên chọn tài liệu và nhập câu hỏi. Backend kiểm tra quyền, lưu yêu cầu rồi gọi dịch vụ AI. Dịch vụ tìm bằng chứng và trả nội dung cùng trích dẫn. Người dùng chọn trích dẫn để mở trang nguồn. |
| Luồng thay thế | Hệ thống yêu cầu làm rõ phạm vi hoặc đối tượng. Khi tài liệu thiếu bằng chứng, hệ thống phản hồi theo trạng thái tương ứng và phân biệt thông tin kiến thức chung nếu có. |
| Ngoại lệ | Yêu cầu bị từ chối nếu thiếu quyền. Lỗi dịch vụ được xử lý như lỗi yêu cầu. |
| Hậu điều kiện | Câu hỏi và phản hồi thành công được lưu trong hội thoại của Space. |

*Bảng 3.2. Đặc tả ca sử dụng hỏi đáp AI.*

## 3.2. Kiến trúc tổng thể hệ thống

### 3.2.1. Các thành phần và tương tác

Mora gồm giao diện web, backend nghiệp vụ và dịch vụ AI. Giao diện gọi API của backend để thực hiện thao tác và nhận sự kiện qua WebSocket. Backend điều phối dữ liệu giữa PostgreSQL, kho tệp PDF và dịch vụ AI. Dịch vụ AI sử dụng mô hình bên ngoài và Qdrant để xử lý nội dung tài liệu.

```mermaid
flowchart LR
    FE["React frontend"] <-->|REST và WebSocket| BE["Spring Boot backend"]
    BE --> PG[("PostgreSQL")]
    BE --> R2[("Kho tệp Cloudflare R2")]
    BE -->|HTTP nội bộ| AI["FastAPI"]
    AI --> Q[("Qdrant")]
    AI --> MODEL["Dịch vụ mô hình"]
```

*Hình 3.2. Kiến trúc tổng thể Mora.*

### 3.2.2. Vai trò và ranh giới dịch vụ

Backend kiểm tra người dùng và quyền trong Space trước khi gửi phạm vi tài liệu đến dịch vụ AI. Backend cũng lưu trạng thái tài liệu, tin nhắn và trích dẫn. Dịch vụ AI xử lý nội dung trong phạm vi được cấp, rồi trả phản hồi có cấu trúc để backend lưu và hiển thị. Giao diện trình bày trạng thái, câu trả lời và thông tin điều hướng nguồn.

## 3.3. Thiết kế dữ liệu

### 3.3.1. Thiết kế dữ liệu quan hệ

| Bảng hoặc nhóm bảng | Dữ liệu chính và quan hệ |
| --- | --- |
| `users`, `spaces`, `space_members` | Tài khoản, không gian và vai trò của tài khoản trong từng không gian. Cặp thành viên và không gian được ràng buộc duy nhất. |
| `documents`, `document_pages` | Tệp, trạng thái, Space của tài liệu và nội dung từng trang theo khóa tài liệu. |
| `chat_messages` | Tin nhắn trong Space, người gửi hoặc loại tin AI, thông tin tài liệu và trích dẫn khi có. |
| `study_sets`, `study_set_documents` | Bộ ôn tập trong Space và bảng liên kết các tài liệu đầu vào. |
| `flashcards`, `quiz_questions` | Các mục ôn tập liên kết với bộ ôn tập. |

*Bảng 3.3. Các bảng nghiệp vụ chính của Mora.*

```mermaid
erDiagram
    USERS ||--o{ SPACE_MEMBERS : tham_gia
    SPACES ||--o{ SPACE_MEMBERS : co
    SPACES ||--o{ DOCUMENTS : chua
    DOCUMENTS ||--o{ DOCUMENT_PAGES : gom
    SPACES o|--o{ CHAT_MESSAGES : luu
    SPACES ||--o{ STUDY_SETS : chua
    STUDY_SETS ||--o{ STUDY_SET_DOCUMENTS : chon
    DOCUMENTS ||--o{ STUDY_SET_DOCUMENTS : duoc_chon
    STUDY_SETS ||--o{ FLASHCARDS : gom
    STUDY_SETS ||--o{ QUIZ_QUESTIONS : gom
    SPACE_MEMBERS {
        bigint id PK
        bigint space_id FK
        bigint user_id FK
        string role
    }
    DOCUMENT_PAGES {
        bigint id PK
        bigint document_id FK
        int page_number
    }
    STUDY_SET_DOCUMENTS {
        bigint id PK
        bigint study_set_id FK
        bigint document_id FK
    }
```

*Hình 3.3. Biểu đồ thực thể và quan hệ dữ liệu nghiệp vụ chính.*

### 3.3.2. Thiết kế dữ liệu truy xuất

Mỗi điểm trong Qdrant lưu embedding cùng metadata của đoạn, gồm định danh Space, định danh tài liệu và số trang. Metadata này giới hạn truy xuất và liên kết ứng viên với PDF nguồn. Chỉ mục BM25 phục vụ nhánh từ khóa được dịch vụ AI quản lý theo Space, còn nội dung trang và metadata nghiệp vụ được lưu ở backend.

## 3.4. Thiết kế luồng xử lý tài liệu

### 3.4.1. Tiếp nhận và xử lý PDF

Khi nhận tệp, backend kiểm tra quyền, tiếp nhận PDF và ghi thông tin tài liệu. Tác vụ xử lý chạy bất đồng bộ. Dịch vụ AI kết xuất trang PDF thành ảnh để mô hình đọc nội dung theo trang. Backend lưu kết quả theo tài liệu, sau đó yêu cầu lập chỉ mục.

```mermaid
flowchart LR
    A["Tải PDF và kiểm tra quyền"] --> B["Lưu tệp và metadata"]
    B --> C["Phân tích nội dung theo trang"]
    C --> D["Lưu nội dung trang"]
    D --> E["Phân đoạn, tạo embedding và lập chỉ mục"]
    E --> F["READY"]
    C -->|Lỗi| G["FAILED"]
    E -->|Lỗi| G
```

*Hình 3.4. Luồng xử lý tài liệu.*

### 3.4.2. Phân đoạn và lập chỉ mục

Dịch vụ AI chia nội dung thành các đoạn có thể dùng làm ứng viên truy xuất. Mỗi đoạn được tạo embedding và lưu cùng metadata vào Qdrant. Các đoạn cũng phục vụ tìm kiếm từ khóa. Trạng thái tài liệu đi qua các bước tải lên, phân tích và lập chỉ mục trước khi hiển thị là sẵn sàng. Khi lỗi làm gián đoạn quá trình, trạng thái thất bại cho biết tài liệu chưa thể được sử dụng như một nguồn đã xử lý hoàn chỉnh.

### 3.4.3. Lưu trữ nội dung và thông tin nguồn

Tệp PDF được giữ để người dùng mở lại. PostgreSQL lưu nội dung trang và quan hệ của tài liệu với Space. Chỉ mục lưu các đoạn phục vụ truy vấn. Số trang đi cùng dữ liệu từ khâu phân tích đến khâu chọn trích dẫn, giúp giao diện định vị nguồn trên PDF.

## 3.5. Thiết kế trợ lý hỏi đáp theo tài liệu

### 3.5.1. Định tuyến ý định và xác định phạm vi tài liệu

Bộ định tuyến xem xét câu hỏi, lịch sử trao đổi, bản tóm tắt hội thoại và danh mục tài liệu được phép sử dụng. Câu hỏi được phân vào nhánh hỏi đáp theo tài liệu hoặc hội thoại chung. Trong nhánh RAG, hệ thống xác định nhu cầu tra cứu chi tiết, đọc tổng quan hoặc đọc theo phạm vi trang. Với yêu cầu mơ hồ về đối tượng hoặc nguồn, phản hồi có thể là câu hỏi làm rõ.

### 3.5.2. Lập kế hoạch và thu thập bằng chứng

Kế hoạch bằng chứng gồm các tác vụ tìm kiếm hoặc đọc trang. Tác vụ tìm kiếm hỗ trợ tra cứu đoạn chi tiết. Tác vụ đọc lấy nội dung trang trong phạm vi được phép. Với câu hỏi nhiều ý, kế hoạch có thể thu thập bằng chứng ở nhiều phần trước khi chuyển sang bước sinh câu trả lời.

```mermaid
flowchart TD
    A["Câu hỏi, lịch sử và phạm vi tài liệu"] --> B{"Định tuyến"}
    B -->|Hội thoại chung| C["Sinh phản hồi chung"]
    B -->|RAG| D["Lập kế hoạch tìm hoặc đọc"]
    D -->|Cần làm rõ| E["Hỏi lại người dùng"]
    D --> F["Thu thập bằng chứng"]
    F --> G["Sinh câu trả lời và đề xuất trích dẫn"]
    G --> H["Kiểm tra nội dung và nguồn"]
    H -->|Đạt| I["Trả lời kèm trích dẫn"]
    H -->|Cần sửa| G
    F -->|Thiếu bằng chứng| J["Thông báo giới hạn"]
    H -->|Hết lượt kiểm tra lại| J
```

*Hình 3.5. Điều phối hỏi đáp và thu thập bằng chứng.*

### 3.5.3. Truy xuất lai và xếp hạng lại

Nhánh tìm kiếm lấy ứng viên từ truy vấn vector và BM25 trong phạm vi Space và tài liệu. RRF hợp nhất hai danh sách trước khi FlashRank xếp hạng lại. Khi bước xếp hạng lại gặp lỗi, thứ tự hợp nhất được dùng làm phương án dự phòng. Tập đoạn được chọn trở thành một phần ngữ cảnh của bước sinh câu trả lời.

### 3.5.4. Tổng hợp, kiểm tra và trích dẫn

Mô hình sinh phản hồi và đề xuất các trích dẫn tương ứng với tài liệu, trang và đoạn nguồn. Hệ thống kiểm tra các nguồn đề xuất với bằng chứng đã cung cấp, sau đó đánh giá mức độ bám nguồn và các lỗi nội dung như số liệu thiếu căn cứ. Nếu phát hiện lỗi có thể sửa, hệ thống dùng phản hồi kiểm tra để tạo lại trong số lượt giới hạn. Khi không đủ bằng chứng, hệ thống thông báo giới hạn của tài liệu. Nếu có bổ sung kiến thức chung ở nhánh dự phòng, phần này được phân biệt với câu trả lời có nguồn PDF.

### 3.5.5. Quản lý lịch sử hội thoại

Backend lưu câu hỏi và phản hồi theo Space. Các lượt hỏi sau có thể dùng lịch sử gần và bản tóm tắt do hệ thống tạo để xác định nội dung đang được nhắc đến. Phạm vi tài liệu được kiểm tra trong từng yêu cầu, kể cả khi các câu hỏi có liên hệ với nhau.

## 3.6. Biểu đồ tuần tự các luồng chính

### 3.6.1. Tải lên và lập chỉ mục tài liệu

```mermaid
sequenceDiagram
    actor U as Thành viên
    participant F as Giao diện
    participant B as Backend
    participant A as Dịch vụ AI
    participant Q as Qdrant
    U->>F: Chọn tệp PDF
    F->>B: Gửi tệp và định danh Space
    B->>B: Kiểm tra quyền, lưu tệp và metadata
    B-->>F: Trả thông tin tài liệu đang xử lý
    B->>A: Yêu cầu phân tích PDF
    A-->>B: Nội dung theo trang
    B->>B: Lưu nội dung và chuyển sang lập chỉ mục
    B->>A: Yêu cầu lập chỉ mục
    A->>Q: Ghi vector và metadata
    alt Xử lý thành công
        A-->>B: Kết quả lập chỉ mục
        B->>B: Đặt trạng thái READY
    else Xử lý lỗi
        B->>B: Đặt trạng thái FAILED
    end
    F->>B: Đọc trạng thái tài liệu
    B-->>F: Trả trạng thái hiện tại
```

*Hình 3.6. Trình tự xử lý tài liệu PDF.*

### 3.6.2. Hỏi đáp AI theo tài liệu

```mermaid
sequenceDiagram
    actor U as Thành viên
    participant F as Giao diện
    participant B as Backend
    participant A as Dịch vụ AI
    U->>F: Chọn tài liệu và nhập câu hỏi
    F->>B: Gửi câu hỏi và phạm vi
    B->>B: Kiểm tra quyền và lưu câu hỏi
    B-->>F: Sự kiện câu hỏi qua WebSocket
    B->>A: Gửi yêu cầu, lịch sử và tài liệu được phép
    A->>A: Định tuyến, thu bằng chứng, sinh và kiểm tra
    A-->>B: Phản hồi và trích dẫn nếu có
    B->>B: Lưu phản hồi
    B-->>F: Sự kiện phản hồi qua WebSocket
    U->>F: Chọn trích dẫn để mở trang PDF
```

*Hình 3.7. Trình tự hỏi đáp AI theo tài liệu.*

### 3.6.3. Trao đổi nhóm và tạo bộ ôn tập

Trong luồng trò chuyện nhóm, backend xác nhận quyền, lưu tin nhắn và phát sự kiện đến các máy khách trong Space.

```mermaid
sequenceDiagram
    actor U as Thành viên
    participant F as Giao diện
    participant B as Backend
    participant R as Máy khách trong Space
    U->>F: Soạn tin nhắn
    F->>B: Gửi tin nhắn nhóm
    B->>B: Kiểm tra quyền và lưu tin
    B-->>R: Phát sự kiện tin nhắn
```

*Hình 3.8. Trình tự gửi tin nhắn nhóm.*

Trong luồng ôn tập, người dùng chọn tài liệu nguồn và loại nội dung. Backend gọi dịch vụ AI để sinh nội dung, rồi lưu bộ ôn tập và các mục liên quan.

```mermaid
sequenceDiagram
    actor U as Thành viên
    participant F as Giao diện
    participant B as Backend
    participant A as Dịch vụ AI
    U->>F: Chọn nguồn và loại nội dung ôn tập
    F->>B: Yêu cầu tạo bộ ôn tập
    B->>B: Kiểm tra quyền và dữ liệu nguồn
    B->>A: Gửi nội dung để sinh flashcard hoặc quiz
    A-->>B: Nội dung được tạo
    B->>B: Lưu bộ ôn tập
    B-->>F: Trả thông tin bộ ôn tập
```

*Hình 3.9. Trình tự tạo bộ ôn tập.*

# Chương 4. HIỆN THỰC VÀ ĐÁNH GIÁ HỆ THỐNG

Chương này trình bày môi trường phát triển, các màn hình của Mora và quy trình đánh giá trợ lý hỏi đáp theo tài liệu.

## 4.1. Môi trường phát triển và triển khai

### 4.1.1. Môi trường và tổ chức mã nguồn

| Thành phần | Môi trường theo mã nguồn và cấu hình |
| --- | --- |
| Giao diện web | React, TypeScript và Vite trên Node.js. |
| Backend nghiệp vụ | Java 26, Spring Boot 4 và Maven Wrapper. |
| Dịch vụ AI | Python 3.11, FastAPI và Uvicorn. |
| Dữ liệu và lưu trữ | PostgreSQL 16 và Qdrant 1.17.1 theo Compose. Kho PDF dùng cấu hình Cloudflare R2. |
| Đánh giá | Trình chạy Python trong thư mục `eval`, bộ dữ liệu gắn nhãn và công cụ chấm Ragas. |

*Bảng 4.1. Thành phần phát triển và hiện thực Mora.*

### 4.1.2. Mô hình triển khai

Trong cấu hình local, PostgreSQL và Qdrant chạy bằng Docker Compose. Backend và dịch vụ AI được khởi động riêng, còn frontend chạy qua Vite. Giao diện kết nối backend qua REST và WebSocket. Backend gọi dịch vụ AI qua HTTP nội bộ. Các bước cấu hình và khởi động được trình bày trong Phụ lục C.

## 4.2. Giao diện và chức năng chính

| Màn hình hoặc khu vực | Thao tác chính | Thông tin hiển thị |
| --- | --- | --- |
| Đăng nhập | Nhập thông tin tài khoản và xác thực | Kết quả xác thực hoặc lỗi nhập liệu |
| Không gian học tập | Tạo, tham gia hoặc mở Space | Danh sách Space và thông tin thành viên |
| Tài liệu | Tải PDF và mở tài liệu | Tên tệp, trạng thái xử lý và nội dung trang |
| Trao đổi nhóm | Gửi tin nhắn trong Space | Nội dung trao đổi và cập nhật theo thời gian thực |
| Hỏi đáp AI | Chọn tài liệu, gửi câu hỏi và mở nguồn | Câu trả lời, trích dẫn hoặc thông báo cần làm rõ |
| Bộ ôn tập | Tạo bộ, lật flashcard, làm quiz | Nội dung ôn tập và kết quả chấm quiz |
| Quản trị | Mở danh sách nghiệp vụ | Thông tin người dùng, Space và tài liệu |

*Bảng 4.2. Các màn hình và chức năng chính của Mora.*

### 4.2.1. Tài khoản và không gian học tập

Sau khi đăng nhập, người dùng mở trang tổng quan để xem các Space mình tham gia hoặc tạo mới. Trong Space, người có quyền quản lý có thể xem thành viên, xử lý lời mời và điều chỉnh vai trò theo nghiệp vụ.

[Chờ ảnh giao diện — mở trang tổng quan và chọn một Space minh họa.]

*Hình 4.1. Trang tổng quan không gian học tập.*

### 4.2.2. Quản lý và đọc tài liệu

Người dùng có quyền tải PDF chọn tệp trong Space và theo dõi trạng thái xử lý trên danh sách. Khi mở trình xem, người dùng có thể di chuyển giữa các trang và đọc tệp trong cùng không gian. Trạng thái READY cho biết dữ liệu phục vụ hỏi đáp đã được xử lý.

[Chờ ảnh giao diện — tải PDF, xem trạng thái và mở trang tài liệu.]

*Hình 4.2. Quản lý và đọc tài liệu trong Space.*

### 4.2.3. Trao đổi nhóm

Thành viên soạn và gửi tin nhắn trong khung trò chuyện của Space. Tin nhắn được lưu cùng lịch sử hội thoại. Máy khách khác đang mở Space có thể nhận sự kiện cập nhật qua WebSocket.

[Chờ ảnh giao diện — gửi một tin nhắn và quan sát tin trong hội thoại nhóm.]

*Hình 4.3. Khung trao đổi nhóm.*

### 4.2.4. Hỏi đáp AI và trích dẫn

Người dùng chọn tài liệu rồi đặt câu hỏi trong Space. Khi có phản hồi kèm nguồn, người dùng có thể chọn trích dẫn để mở trang PDF tương ứng. Với câu hỏi về bảng số liệu, trang nguồn giúp đối chiếu hàng, cột và đơn vị của giá trị được trả lời.

[Chờ ảnh giao diện — gửi câu hỏi theo PDF và mở trang nguồn từ trích dẫn.]

*Hình 4.4. Hỏi đáp AI và điều hướng đến trang trích dẫn.*

### 4.2.5. Bộ ôn tập và quản trị

Thành viên chọn nguồn để tạo bộ ôn tập và sử dụng flashcard hoặc quiz trong Space. Màn hình quiz tiếp nhận lựa chọn của người dùng và hiển thị kết quả chấm. Khu vực quản trị cung cấp các danh sách người dùng, Space và tài liệu cho tài khoản có quyền tương ứng.

[Chờ ảnh giao diện — mở một flashcard, nộp quiz và xem kết quả.]

*Hình 4.5. Flashcard và quiz trong bộ ôn tập.*

[Chờ ảnh giao diện — mở danh sách quản trị bằng tài khoản minh họa.]

*Hình 4.6. Khu vực quản trị hệ thống.*

## 4.3. Thiết kế thực nghiệm đánh giá RAG

### 4.3.1. Bộ dữ liệu và môi trường thực nghiệm

| Bộ đánh giá | Thành phần | Mục đích |
| --- | --- | --- |
| Defense v1 | Ba PDF gốc, 15 ca phát triển và 45 ca kiểm thử theo bộ dữ liệu hiện có. | Đánh giá theo các tình huống phục vụ bảo vệ, gồm tra cứu, đọc bảng, sơ đồ, tính toán, hội thoại nối tiếp và thiếu căn cứ. |
| Generalization v1 | Bốn PDF mới và 16 câu hỏi theo phiên bản dữ liệu hiện có. | Kiểm tra khả năng xử lý tài liệu ngoài tập PDF gốc. |

*Bảng 4.3. Hai bộ dữ liệu đánh giá RAG.*

Bộ câu hỏi lưu đáp án hoặc tiêu chí tham chiếu. Với câu có căn cứ, nhãn ghi nhóm trang cần tìm hoặc cần dẫn. Với câu thiếu căn cứ, nhãn mô tả điều kiện để một phản hồi nhận biết đúng giới hạn dữ liệu. Bộ Defense v1 đã được sử dụng trong các vòng phát triển. Kết quả trên bộ này được trình bày riêng với Generalization v1. Khi các lỗi quan sát được trên một bộ được dùng để điều chỉnh hệ thống, kết quả đo lại trên bộ đó cần được diễn giải trong bối cảnh đã có tiếp xúc với dữ liệu.

Mỗi lượt đánh giá cần ghi phiên bản mã nguồn, bộ dữ liệu, corpus, cấu hình parser và chỉ mục, mô hình sinh, embedding, mô hình chấm và môi trường chạy. Các thông tin của lượt đưa vào khóa luận sẽ được điền cùng kết quả.

### 4.3.2. Kịch bản và tiêu chí đánh giá

Trình chạy kiểm tra bộ dữ liệu và đối chiếu các tệp trong manifest. Tài liệu được chuẩn bị trong Space đánh giá và đưa vào sử dụng khi đạt trạng thái READY. Runner làm sạch lịch sử giữa các ca độc lập. Những lượt hỏi trước cần thiết cho ca hội thoại được tái tạo theo dữ liệu đánh giá. Sau mỗi yêu cầu, runner ghi phản hồi, nguồn, thời gian và tình trạng dấu vết.

| Tiêu chí | Cách ghi nhận |
| --- | --- |
| Nội dung | Bộ chấm đối chiếu các ý bắt buộc với đáp án hoặc tiêu chí tương ứng của từng ca. |
| Trích dẫn và Page Hit | Kiểm tra nhóm trang tham chiếu trong trích dẫn cuối và trong bằng chứng truy xuất, theo định nghĩa của trình chạy. |
| Thiếu bằng chứng | Kiểm tra hệ thống có nhận biết giới hạn hay đưa ra khẳng định thiếu căn cứ. Báo cáo riêng các ca có đáp án nhưng bị từ chối. |
| Ragas | Chấm ngữ cảnh hoặc câu trả lời theo điều kiện áp dụng của từng độ đo. Ghi số ca được chấm, bỏ qua hoặc lỗi. |
| Độ trễ và độ ổn định | Báo cáo p50, p95, lỗi thực thi, lỗi bộ chấm và tình trạng dấu vết theo từng lượt. |

*Bảng 4.4. Tiêu chí và cách ghi nhận kết quả đánh giá.*

## 4.4. Kết quả thực nghiệm RAG

**Phiên bản mã nguồn, cấu hình mô hình và mã lượt chạy** · [Chờ kết quả benchmark đã chốt]

| Chỉ số | Defense v1 | Generalization v1 |
| --- | --- | --- |
| Số ca thực thi hợp lệ / tổng số ca | [Chờ kết quả benchmark đã chốt] | [Chờ kết quả benchmark đã chốt] |
| Số ca đạt nội dung / số ca có đáp án được chấm | — | — |
| Số ca đạt nội dung và trích dẫn / số ca có đáp án được chấm | — | — |
| Số ca đạt tiêu chí thiếu bằng chứng / số ca thiếu bằng chứng được chấm | — | — |
| Page Hit / số ca áp dụng | — | — |
| Số ca có đáp án bị từ chối / số ca có đáp án | — | — |
| Độ trễ p50 / p95 (giây) và số ca được tính | — | — |
| Số lỗi thực thi, lỗi chấm và ca thiếu dấu vết | — | — |

*Bảng 4.5. Kết quả đầu cuối theo từng bộ đánh giá.*

| Độ đo | Defense v1: điểm / độ phủ | Generalization v1: điểm / độ phủ |
| --- | --- | --- |
| Context Precision | [Chờ kết quả benchmark đã chốt] | [Chờ kết quả benchmark đã chốt] |
| Context Recall | — | — |
| Faithfulness | — | — |
| Answer Relevancy | — | — |

*Bảng 4.6. Kết quả và độ phủ các chỉ số Ragas.*

## 4.5. Bàn luận và phân tích lỗi

### 4.5.1. Phân tích kết quả đạt được

[Chờ kết quả benchmark đã chốt]

Kết quả được phân tích theo từng bộ đánh giá và các nhóm câu hỏi. Việc đối chiếu số ca đạt nội dung với số ca đạt cả nội dung và trích dẫn giúp xác định phần chất lượng thay đổi ở câu trả lời hoặc ở việc chọn nguồn. Kết quả đối chứng được trình bày tại đây khi có cấu hình so sánh và dữ liệu tương ứng.

### 4.5.2. Phân tích trường hợp chưa đạt

[Chờ kết quả benchmark đã chốt]

Mỗi ca điển hình được đối chiếu từ trang PDF đến dữ liệu trích xuất, danh sách bằng chứng, câu trả lời và kết quả kiểm tra nguồn. Nếu nội dung thiếu ngay ở bản trích xuất, vấn đề được xem xét ở bước đọc tài liệu. Nếu nội dung có trong chỉ mục nhưng vắng mặt trong ngữ cảnh, phân tích tập trung vào lựa chọn và xếp hạng đoạn. Nếu nguồn đã có trong ngữ cảnh, cần kiểm tra cách mô hình sử dụng dữ kiện và tạo trích dẫn. Với lỗi thực thi hoặc lỗi bộ chấm, ghi rõ bước xảy ra lỗi và tác động lên mẫu số.

### 4.5.3. Giới hạn của thực nghiệm

Các bộ đánh giá chỉ bao phủ một số nhóm PDF và dạng câu hỏi. Bộ Defense đã được dùng trong quá trình phát triển. Kết quả chấm tự động còn phụ thuộc vào đáp án tham chiếu, tiêu chí, mô hình chấm và độ đầy đủ của dữ liệu ghi lại. Độ trễ chịu ảnh hưởng của cấu hình dịch vụ, lượng bằng chứng và thời gian phản hồi từ nhà cung cấp mô hình. Những yếu tố này giới hạn phạm vi diễn giải kết quả.

# Chương 5. KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN

Chương này tổng hợp các kết quả của khóa luận, những giới hạn còn tồn tại và các hướng phát triển tiếp theo.

## 5.1. Kết quả và đóng góp

Khóa luận đã xây dựng Mora với các chức năng quản lý không gian học tập, chia sẻ PDF, trao đổi nhóm, hỏi đáp theo tài liệu và tạo bộ ôn tập. Các chức năng này đưa tài liệu, cuộc trao đổi và hoạt động ôn tập về cùng một phạm vi sử dụng.

Giải pháp hỏi đáp tổ chức quá trình từ phân tích PDF theo trang, lập chỉ mục và thu thập bằng chứng đến sinh phản hồi và kiểm tra trích dẫn. Người học có thể mở trang nguồn từ câu trả lời để kiểm tra thông tin được sử dụng.

Khóa luận xây dựng quy trình đánh giá với câu hỏi, đáp án, trang tham chiếu và dấu vết xử lý. Quy trình cho phép xem riêng chất lượng nội dung, trích dẫn, xử lý thiếu bằng chứng và độ trễ.

**Mức độ đáp ứng các mục tiêu định lượng** · [Chờ kết quả benchmark đã chốt]

## 5.2. Hạn chế của đề tài

Chất lượng phản hồi phụ thuộc vào việc đọc đúng văn bản, bảng và sơ đồ trong PDF. Sai lệch ở bước trích xuất có thể ảnh hưởng đến quá trình chọn bằng chứng. Việc thực hiện nhiều công đoạn gọi mô hình cũng khiến thời gian xử lý thay đổi theo câu hỏi.

Quy trình thực nghiệm tập trung vào chất lượng hỏi đáp trên các bộ PDF đã chọn. Những phép đo này chưa bao quát hiệu quả học tập dài hạn hoặc khả năng chịu tải khi nhiều nhóm sử dụng đồng thời.

## 5.3. Hướng phát triển

- Mở rộng kiểm thử với tài liệu có bố cục phức tạp, bảng nhiều cấp và sơ đồ, đồng thời kiểm tra liên kết giữa giá trị được trả lời và vị trí nguồn.
- Mở rộng bộ câu hỏi trên các tài liệu chưa dùng để tinh chỉnh, bổ sung rà soát thủ công cho các trường hợp cần suy luận hoặc có nhiều cách trả lời.
- Đo chi phí và độ trễ theo từng bước, sau đó đánh giá tác động của việc thay đổi ngân sách truy xuất, số đoạn xếp hạng lại và số lượt sinh.

# TÀI LIỆU THAM KHẢO

## Tài liệu tiếng Việt

## Tài liệu tiếng Anh

[1] G. V. Cormack, C. L. A. Clarke, and S. Büttcher, “Reciprocal rank fusion outperforms Condorcet and individual rank learning methods,” in *Proc. 32nd Int. ACM SIGIR Conf. Research and Development in Information Retrieval*, 2009, pp. 758–759. [Online]. Available: https://cormack.uwaterloo.ca/cormack/cormacksigir09-rrf.pdf

[2] S. Es, J. James, L. Espinosa Anke, and S. Schockaert, “RAGAs: Automated evaluation of retrieval augmented generation,” in *Proc. 18th Conf. European Chapter of the Association for Computational Linguistics: System Demonstrations*, 2024, pp. 150–158. [Online]. Available: https://aclanthology.org/2024.eacl-demo.16/

[3] Google, “Use chat in Gemini Notebook,” *Gemini Notebook Help*. [Online]. Available: https://support.google.com/gemininotebook/answer/16179559?hl=en

[4] P. Lewis et al., “Retrieval-augmented generation for knowledge-intensive NLP tasks,” in *Advances in Neural Information Processing Systems*, vol. 33, 2020, pp. 9459–9474. [Online]. Available: https://arxiv.org/abs/2005.11401

[5] N. F. Liu et al., “Lost in the middle: How language models use long contexts,” *Transactions of the Association for Computational Linguistics*, vol. 12, pp. 157–173, 2024. [Online]. Available: https://arxiv.org/abs/2307.03172

[6] MoodleDocs, “File resource settings.” [Online]. Available: https://docs.moodle.org/500/en/File_module_settings

[7] S. Robertson and H. Zaragoza, “The probabilistic relevance framework: BM25 and beyond,” *Foundations and Trends in Information Retrieval*, vol. 3, no. 4, pp. 333–389, 2009, doi: 10.1561/1500000019.

[8] J. Saad-Falcon, O. Khattab, C. Potts, and M. Zaharia, “ARES: An automated evaluation framework for retrieval-augmented generation systems,” in *Proc. 2024 Conf. North American Chapter of the Association for Computational Linguistics: Human Language Technologies (Volume 1: Long Papers)*, 2024, pp. 338–354. [Online]. Available: https://aclanthology.org/2024.naacl-long.20/

# PHỤ LỤC

## Phụ lục A. Đặc tả ca sử dụng bổ sung

### A.1. Tải tài liệu PDF

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Thành viên có quyền tải tài liệu trong Space. |
| Tiền điều kiện | Phiên hợp lệ, Space tồn tại và tệp đáp ứng yêu cầu tải lên. |
| Luồng chính | Chọn PDF, gửi tệp, lưu tài liệu, phân tích theo trang và lập chỉ mục. |
| Ngoại lệ | Backend từ chối thao tác nếu thiếu quyền hoặc tệp không hợp lệ. Lỗi phân tích hoặc lập chỉ mục được phản ánh ở trạng thái xử lý. |
| Hậu điều kiện | Tài liệu có trạng thái READY nếu hoàn tất hoặc FAILED nếu xử lý thất bại. |

### A.2. Trao đổi trong Space

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Thành viên có quyền trao đổi trong Space. |
| Tiền điều kiện | Phiên hợp lệ và người dùng có quyền gửi tin. |
| Luồng chính | Nhập nội dung, gửi yêu cầu, kiểm tra quyền, lưu tin nhắn và phát sự kiện đến máy khách trong Space. |
| Ngoại lệ | Yêu cầu không hợp lệ được trả lỗi. Khi kết nối thời gian thực bị gián đoạn, lịch sử đã lưu có thể được tải lại từ backend. |
| Hậu điều kiện | Tin nhắn thành công xuất hiện trong lịch sử hội thoại. |

## Phụ lục B. Bộ dữ liệu và đánh giá bổ sung

| Minh chứng | Tệp lưu trong dự án |
| --- | --- |
| Tập câu hỏi phục vụ bảo vệ | `eval/datasets/golden_defense_v1.jsonl` |
| Manifest của các PDF gốc | `eval/datasets/corpus_smoke_v1.json` |
| Tập câu hỏi tài liệu mới | `eval/datasets/golden_generalization_v1.jsonl` |
| Manifest của bộ tài liệu mới | `eval/datasets/corpus_generalization_v1.json` |
| Quy trình đánh giá | `eval/README.md` và `eval/BENCHMARK_GUIDE.md` |
| Báo cáo tổng hợp, kết quả từng ca và dấu vết của lượt dùng trong khóa luận | [Chờ kết quả benchmark đã chốt] |

Khi đính kèm dữ liệu, ghi nguồn PDF và điều kiện sử dụng. Một ca minh họa nên gồm câu hỏi, đáp án hoặc tiêu chí tham chiếu, trang cần dẫn, phản hồi của Mora và căn cứ phân loại kết quả.

## Phụ lục C. Hướng dẫn cài đặt và sử dụng hệ thống

### C.1. Chuẩn bị môi trường

Chuẩn bị Java 26, Python 3.11, Node.js LTS và Docker Compose. Cấu hình kết nối PostgreSQL, Qdrant, kho tệp và mô hình theo README và mẫu môi trường của từng dịch vụ. Khóa kết nối nội bộ phải khớp giữa backend và dịch vụ AI. Các khóa và thông tin tài khoản được cấp qua cấu hình riêng của môi trường chạy.

### C.2. Khởi động stack local

Từ thư mục `mora-backend`, khởi động hai dịch vụ dữ liệu bằng `docker compose up -d`. Tại `mora-ai`, tạo môi trường Python, cài `requirements.txt` và khởi động `uvicorn app.main:app --host 127.0.0.1 --port 8000`. Chạy `./mvnw.cmd spring-boot:run` trong `mora-backend` trên Windows sau khi cấu hình dịch vụ. Tại `mora-frontend`, chạy `npm install` và `npm run dev`. Mở URL được Vite hiển thị để truy cập giao diện.

### C.3. Sử dụng các chức năng chính

Đăng nhập bằng tài khoản minh họa và mở Space. Tải một PDF được phép sử dụng rồi chờ trạng thái READY. Gửi tin nhắn nhóm, chọn PDF và đặt một câu hỏi có thể đối chiếu bằng trang cụ thể. Mở nguồn từ trích dẫn, sau đó tạo và sử dụng một bộ ôn tập từ tài liệu đã chọn.

### C.4. Dừng môi trường

Dừng frontend, backend và Uvicorn tại các terminal đang chạy. Dùng `docker compose stop` tại `mora-backend` để dừng các dịch vụ dữ liệu của cấu hình local và giữ lại dữ liệu cho lần chạy tiếp theo.

## Phụ lục D. Hình ảnh và minh chứng bổ sung

Phụ lục lưu các ảnh bổ sung để minh họa kết quả thao tác và các tình huống biên. Mỗi ảnh cần ghi phiên bản ứng dụng, thao tác thực hiện và trạng thái quan sát được. Dữ liệu minh họa dùng tài khoản, tài liệu được phép sử dụng và đã ẩn thông tin cá nhân.

[Chờ minh chứng — ảnh PDF xử lý thất bại hoặc chưa sẵn sàng, phản hồi khi thiếu bằng chứng và một ca mở trích dẫn thành công.]

---

## Ghi chú hoàn thiện bản thảo

- Xác nhận tên khoa, ngành, hệ đào tạo, năm nộp, ngày ký, thông tin hội đồng và tên đề tài chính thức trên hai trang bìa.
- Chụp sáu hình ở Chương 4 và các minh chứng bổ sung trong Phụ lục D từ phiên bản dùng để bảo vệ. Bản hiện tại đặt chỗ theo từng thao tác đã mô tả.
- Tìm cụm `[Chờ kết quả benchmark đã chốt]` để cập nhật tóm tắt, bảng kết quả, bàn luận, kết luận và Phụ lục B từ cùng bộ lượt chạy đã xác nhận. Điền mẫu số, lỗi, độ phủ, phiên bản mô hình và dữ liệu tương ứng.
- Rà nguồn PDF, điều kiện sử dụng và mục tài liệu tiếng Việt. Mục tiếng Việt dành cho các nguồn tiếng Việt thực sự được trích dẫn.
- Khi đưa sang Word, áp dụng Times New Roman 13 pt, giãn dòng 1,5, lề trên 3 cm, dưới 3,5 cm, trái 3,5 cm, phải 2 cm. Tạo mục lục và danh mục tự động, đánh số trang từ Tóm tắt khóa luận, kiểm tra tóm tắt dài 1–2 trang và đối chiếu dung lượng phần nội dung với hướng dẫn của khoa.
