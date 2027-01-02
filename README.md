# Mora Backend

Backend Spring Boot của Mora. Service này cung cấp REST API, xác thực JWT, WebSocket thời gian thực và điều phối dữ liệu giữa web client, PostgreSQL, lưu trữ tệp và AI Service.

## Kiến trúc hệ thống

```mermaid
flowchart LR
  FE[React Frontend] -->|REST /api + JWT| BE[Spring Boot\n:8080]
  FE <-->|STOMP/WebSocket| BE
  BE --> PG[(PostgreSQL\n:5433)]
  BE --> R2[Cloudflare R2\nTài liệu tải lên]
  BE -->|HTTP| AI[FastAPI AI Service\n:8000]
  AI --> Q[(Qdrant\n:6333 / :6334)]
  AI --> OpenAI[OpenAI]
```

Khi người dùng tải tài liệu, Backend lưu metadata và tệp, sau đó xử lý bất đồng bộ: gọi AI Service để phân tích PDF, chunk/index nội dung vào Qdrant. Khi chat, Backend xác thực người dùng, chuyển yêu cầu phù hợp tới AI Service và phát các sự kiện space qua WebSocket.

## Khả năng chính

- Xác thực email/mật khẩu bằng JWT, hồ sơ, avatar, đổi/khôi phục mật khẩu và chấp nhận văn bản pháp lý.
- Tạo, quản lý và tham gia Space; quản lý thành viên, lời mời và phân quyền theo vai trò trong Space.
- Tải/xóa PDF, lưu metadata và điều phối parse/index qua AI Service.
- Chat nhóm và hỏi AI trong Space; lịch sử, citation, ghim tin nhắn và typing indicator qua STOMP.
- Tạo, lấy, chấm điểm và xóa bộ ôn tập/quiz theo Space.
- Trung tâm quản trị cho Admin: dashboard vận hành, người dùng, Space và tài liệu.

## Trung tâm thông báo

Trong ứng dụng, mở chuông cạnh avatar để xem 8 mục gần nhất hoặc vào `/notifications` để xem lịch sử, lọc và tải thêm 20 mục mỗi lần. Xóa thông báo chỉ ẩn mục trong hộp thư cá nhân. Lời mời vẫn có thể được xử lý trên Dashboard.

| Sự kiện | Người nhận |
| --- | --- |
| Lời mời trực tiếp | Người được mời, có thể chấp nhận hoặc từ chối từ chuông |
| Tham gia, tự rời nhóm, bị xóa | Lần lượt là Owner và Editor, chủ Space, người bị xóa |
| PDF chuyển sang READY hoặc FAILED | Người tải lên còn quyền trong Space |
| Tạo bộ ôn tập | Các thành viên khác. Bộ có cả quiz và flashcard chỉ gửi một mục |
| Hạn mức AI | Chủ tài khoản chịu quota, một lần mỗi ngưỡng 80% và 100% trong kỳ. Vượt cả hai cùng lúc chỉ báo 100% |

Spring Boot tạo bảng `notifications` qua JPA theo cấu hình hiện có. Không tạo thông báo cho hoạt động trước ngày triển khai. STOMP tại `/ws` dùng JWT với đích cá nhân `/user/queue/notifications`. Sau khi giao dịch hoàn tất, sự kiện chỉ yêu cầu tải lại dữ liệu từ REST. Khi mở lại hoặc kết nối lại, client đọc lịch sử từ máy chủ. Trong lúc mất kết nối STOMP, client đang hiển thị kiểm tra lại mỗi 60 giây. Không gửi email hoặc push ngoài trình duyệt.

- `GET /api/notifications` nhận `category` (ALL, SPACE, DOCUMENT, STUDY, QUOTA), `unreadOnly`, `size` (1–50) và `cursor` lấy từ `nextCursor` của trang trước.
- `GET /api/notifications/unread-count` trả về số mục chưa đọc.
- `PATCH /api/notifications/{id}/read`, `PATCH /api/notifications/{id}/unread` và `PATCH /api/notifications/read-all` cập nhật trạng thái đọc.
- `DELETE /api/notifications/{id}` xóa mềm một thông báo.
- `GET /api/spaces/dashboard?invitationId=...` ưu tiên lời mời được chọn trong danh sách chờ của người dùng.

Khi chạy nhiều instance Spring Boot, simple broker chỉ gửi realtime trong cùng instance. Lịch sử được lưu chung trong PostgreSQL. Bộ kiểm thử `NotificationHttpTest` và `NotificationInboxTest` dùng H2, có thể chạy riêng trên Windows bằng `.\mvnw.cmd "-Dtest=Notification*Test" test`.

## Công nghệ và thành phần

- Java 26, Spring Boot 4, Maven Wrapper.
- Spring Web MVC, Validation, Spring Data JPA, PostgreSQL và Hibernate.
- Spring Security + JWT cho xác thực; STOMP/WebSocket cho chat nhóm.
- Springdoc OpenAPI/Swagger, PDFBox, AWS SDK S3 tương thích Cloudflare R2.

```text
src/main/java/com/mora/backend/
├── controller/  # REST endpoint
├── service/     # Interface và nghiệp vụ; impl/ là hiện thực
├── repository/  # JPA repository
├── model/       # Entity và DTO request/response/event
├── security/    # JWT, UserDetails, WebSocket auth
├── config/      # Security, CORS, OpenAPI, storage, seed dữ liệu
├── client/      # HTTP client gọi AI Service
└── exception/   # Lỗi nghiệp vụ và error handler
```

## Nhóm API

API có prefix `/api`. Schema tương tác có tại `http://localhost:8080/swagger-ui.html`; OpenAPI JSON tại `http://localhost:8080/api-docs`.

| Nhóm | Ví dụ endpoint |
| --- | --- |
| Auth & tài khoản | `/api/auth/*`, `/api/users/me`, `/api/users/profile` |
| Space & lời mời | `/api/spaces`, `/api/spaces/{id}/members`, `/api/spaces/join/{inviteCode}` |
| Tài liệu | `/api/documents/upload`, `/api/documents/space/{spaceId}` |
| Chat & pin | `/api/chat/space`, `/api/chat/space/message`, `/api/chat/space/{spaceId}/pins` |
| Ôn tập | `/api/spaces/{spaceId}/study-sets`, `/api/study-sets/{id}/quiz/grade` |
| Ghi chú và thư viện | `/api/spaces/{spaceId}/notes`, `/api/library/documents`, `/api/library/bookmarks` |
| Thông báo và gói sử dụng | `/api/notifications`, `/api/billing/plans`, `/api/billing/entitlement` |
| Admin | `/api/admin/dashboard`, `/api/admin/users`, `/api/admin/spaces`, `/api/admin/documents` |


## Điều phối chatbot

Backend là lớp bảo mật, lưu vết và realtime của chatbot; Frontend không gọi AI Service trực tiếp.

1. `POST /api/chat/space` xác thực JWT và kiểm tra quyền truy cập space.
2. Backend xác định tài liệu và lịch sử hội thoại, lưu `AI_QUERY` và phát tới `/topic/spaces/{spaceId}/messages`.
3. Backend gọi `POST /api/chat` tại `AI_SERVICE_URL`. Theo chiều ngược lại, AI dùng `BACKEND_URL` để đọc `GET /api/internal/ai-settings/runtime`, lấy trang trong phạm vi được cấp qua `POST /api/internal/chat-pages` và báo tiến độ qua `POST /api/internal/chat-progress`.
4. Backend lưu phản hồi cùng citation và phát `AI_RESPONSE` để frontend hiển thị câu trả lời và mở trang nguồn.
5. Sau mỗi 6 phản hồi assistant trong một space, Backend kích hoạt tác vụ tóm tắt hội thoại để cập nhật context dùng ở các lượt sau.

Chat nhóm không đi qua AI: `POST /api/chat/space/message` chỉ kiểm tra quyền, lưu message và broadcast. Lịch sử được lấy qua `GET /api/chat/space/{spaceId}`; chỉ OWNER hoặc ADMIN được xóa qua `DELETE /api/chat/space/{spaceId}`.

WebSocket dùng STOMP tại `/ws`. Khi `CONNECT`, `WebSocketAuthInterceptor` xác thực JWT từ header `Authorization`; khi `SUBSCRIBE`, interceptor kiểm tra người dùng là chủ sở hữu/thành viên space hoặc admin trước khi cho phép theo dõi `/topic/spaces/{spaceId}/...`. Client cũng có thể gửi typing indicator tới `/app/spaces/{spaceId}/typing`.

```mermaid
sequenceDiagram
  participant FE as Frontend
  participant BE as ChatService
  participant DB as PostgreSQL
  participant AI as AI Service
  participant WS as STOMP topic

  FE->>BE: POST /api/chat/space + JWT
  BE->>DB: Kiểm tra user, space, key và lưu AI_QUERY
  BE-->>WS: Broadcast câu hỏi
  BE->>AI: POST /api/chat (context, history, summary)
  AI-->>BE: answer + citations + metadata
  BE->>DB: Lưu AI_RESPONSE và metadata
  BE-->>WS: Broadcast phản hồi AI
```

Chi tiết về Router/Retrieval/Synthesis/Evaluator, RAG và fallback nằm tại [kiến trúc chatbot của AI Service](../mora-ai/README.md#kiến-trúc-chatbot).

## Yêu cầu

- JDK 26 (phiên bản được khai báo trong `pom.xml`).
- Docker và Docker Compose để chạy PostgreSQL + Qdrant local.
- AI Service đang chạy tại `http://localhost:8000` nếu dùng chức năng AI/document.

## Cấu hình môi trường

Sao chép file mẫu rồi thay giá trị thật:

```bash
cp .env.example .env
```

Các biến bắt buộc cho local:

```env
DB_URL=jdbc:postgresql://localhost:5433/mora_db
DB_USERNAME=postgres
DB_PASSWORD=postgres
```

AI cần thêm `AI_SETTINGS_ENCRYPTION_KEY` và `AI_SERVICE_INTERNAL_KEY`; key nội bộ này phải trùng với `mora-ai/.env`. Các biến tùy chọn gồm `PORT` (mặc định `8080`), `AI_SERVICE_URL` (mặc định `http://localhost:8000`) và cấu hình R2: `R2_ENDPOINT`, `R2_ACCESS_KEY`, `R2_SECRET_KEY`, `R2_BUCKET`, `R2_PUBLIC_URL`. Không commit `.env`.

Các nhóm cấu hình còn lại trong `.env.example` gồm `CORS_ALLOWED_ORIGINS`, `JWT_SECRET`, `JWT_EXPIRATION_MS`, seed admin local (`MORA_ADMIN_*`) và SMTP/khôi phục mật khẩu (`PASSWORD_RECOVERY_*`, `MAIL_*`). `JWT_SECRET` phải dài tối thiểu 32 byte.

## Chạy local

1. Khởi động PostgreSQL và Qdrant:

   ```bash
   docker compose up -d
   ```

   PostgreSQL được mở ở cổng `5433`; Qdrant dùng HTTP `6333` và gRPC `6334`.

2. Khởi động AI Service theo hướng dẫn ở [`../mora-ai/README.md`](../mora-ai/README.md).

3. Chạy Backend:

   ```bash
   chmod +x mvnw
   ./mvnw spring-boot:run
   ```

Trên Windows, chạy `.\mvnw.cmd spring-boot:run` từ thư mục backend. Kiểm tra `GET /actuator/health/liveness` trả về `status` bằng `UP`.

Backend sẽ lắng nghe tại `http://localhost:8080`. Hibernate cập nhật schema rồi Spring chạy `src/main/resources/schema.sql`. Swagger UI có tại `http://localhost:8080/swagger-ui.html`.

[Script dữ liệu chụp màn hình](scripts/screenshot-demo.sql) chỉ chạy trên database `mora_screenshot_demo` đã có schema và Space demo. Trước khi chạy, tải `doc_slide.pdf`, `doc_table.pdf` và `doc_tech.pdf` qua API tài liệu. Trong hai Space 91101 và 91102 phải có đúng một bản READY của mỗi tên. Nếu thiếu, script dừng và giao dịch được hoàn tác. Khi đủ dữ liệu, chạy từ thư mục backend bằng tài khoản PostgreSQL có quyền ghi:

```powershell
psql -h localhost -p 5433 -U postgres -d mora_screenshot_demo -v demo_password='mat-khau-demo-local' -f scripts/screenshot-demo.sql
```

Lệnh kiểm tra/build:

```bash
./mvnw test
./mvnw clean package
```

## Chạy bằng Docker image

`Dockerfile` đóng gói riêng Backend theo multi-stage build. Hạ tầng PostgreSQL/Qdrant vẫn do `docker-compose.yml` quản lý:

```bash
docker build -t mora-backend .
docker run --env-file .env -p 8080:8080 mora-backend
```

Container cần truy cập được database, Qdrant và AI Service theo các URL đã cấu hình.

## Health check, cấu hình triển khai và Docker Compose

`GET /actuator/health/liveness` là liveness endpoint công khai cho Docker/ECS;
nó không gọi database, AI hay Qdrant. Các biến `JWT_SECRET` (tối thiểu 32 byte)
và `JWT_EXPIRATION_MS` là bắt buộc. CORS REST/WebSocket dùng
`CORS_ALLOWED_ORIGINS` (danh sách origin, phân tách bằng dấu phẩy).

Backend không còn tự tạo admin. Chỉ bật seed ở local khi đặt
`MORA_ADMIN_SEED_ENABLED=true` cùng đủ bốn biến `MORA_ADMIN_*`.

Xem [hướng dẫn triển khai](../deploy/README.md) để chạy các service cùng nhau.

## Lập lại chỉ mục OpenAI

Đặt `AI_REINDEX_ON_STARTUP=true` để chạy tác vụ backend đọc lại `document_pages` và index qua AI Service. Tác vụ báo kết quả từng tài liệu và tổng thành công/thất bại; có lỗi sẽ không hoàn tất startup. Sau khi thành công, đặt biến này về `false` và bật retrieval tại AI Service. Xem [quy trình chuyển đổi](../mora-ai/README.md#chuyển-chỉ-mục-sang-openai).

Backend không lưu hoặc truyền key/model AI của người dùng. Không còn API `/api/user/ai-settings` và kiểm tra key. Các bảng cũ được giữ nhưng ngừng sử dụng; schema mới không tạo chúng.

## Repository liên quan

- [Mora Frontend](../mora-frontend/README.md): web client, landing page, Space và khu quản trị.
- [Mora AI Service](../mora-ai/README.md): phân tích PDF, RAG, citation và ôn tập.
- [Cấu hình triển khai](../deploy/README.md): chạy toàn bộ stack bằng Docker Compose.


### Tài khoản và đăng nhập

Đăng nhập nhận `{ "email": "person@example.com", "password": "..." }`; đăng ký nhận `email`, `fullName` và `password`. Thêm thành viên nhận `email` và `role`. Phản hồi tài khoản không còn account handle; chat hiển thị `fullName`, còn phản hồi thành viên có `email`.

Frontend dùng Google Identity Services để lấy ID token và gửi tới `POST /api/auth/google`. Đặt `GOOGLE_CLIENT_ID` của backend bằng `VITE_GOOGLE_CLIENT_ID` của frontend để backend kiểm tra audience của token. Cấu hình origin của frontend cho Web client trên Google.

JWT subject là user ID bất biến với `tokenVersion: 2`, vì vậy phiên cũ cần đăng nhập lại. Seed Admin nhận diện tài khoản qua `MORA_ADMIN_EMAIL`.

Trước khi triển khai từ schema cũ, hãy backup PostgreSQL và dừng Backend cũ; triển khai Frontend và Backend cùng lúc. `schema.sql` xóa cột `users.username` đã lỗi thời bằng `DROP COLUMN IF EXISTS` không kèm `CASCADE`. User ID, password hash, role và bản ghi liên quan được giữ lại; khởi động lặp lại an toàn. Vì SQL initialization tiếp tục khi có lỗi, cần xác nhận cột đã được xóa; nếu dependency ngoài chặn thao tác, xử lý rõ ràng trước khi mở lại traffic. Rollback cần bản backup vì handle đã xóa không thể khôi phục. Không chạy application context test vào database production.

## Khôi phục mật khẩu qua SMTP

Frontend có /forgot-password và /reset-password?token=..., truy cập được cả
khi đã đăng nhập. Backend cung cấp POST /api/auth/forgot-password (email) và
POST /api/auth/reset-password (token, newPassword).

Cấu hình môi trường backend (xem [.env.example](.env.example)):

    PASSWORD_RECOVERY_ENABLED=true
    PASSWORD_RECOVERY_FRONTEND_URL=https://mora.example.com
    MAIL_FROM=Mora <no-reply@example.com>
    MAIL_HOST=smtp.example.com
    MAIL_PORT=587
    MAIL_USERNAME=your-smtp-user
    MAIL_PASSWORD=your-smtp-password
    MAIL_SMTP_AUTH=true
    MAIL_STARTTLS=true
    MAIL_STARTTLS_REQUIRED=true

Dùng mật khẩu ứng dụng nếu nhà cung cấp yêu cầu. Không commit thông tin SMTP.
URL frontend là cấu hình tin cậy, không lấy từ Host header của yêu cầu.
Dùng HTTPS trong môi trường production.

Tính năng mặc định tắt: API yêu cầu khôi phục trả 503 thống nhất khi chưa bật.
Sau cấu hình, khởi động lại backend. Hãy gửi thử tới hộp thư do bạn kiểm soát,
kiểm tra cả thư rác và hoàn thành luồng trước khi mở cho người dùng.

Yêu cầu gửi email trả cùng thông báo cho email không tồn tại, tài khoản bị khóa
và email hợp lệ. Email gửi bất đồng bộ sau khi commit, có cả văn bản và HTML.
SMTP lỗi hoặc hàng đợi đầy chỉ được ghi log tổng quát, không tiết lộ tài khoản
qua API; theo dõi log “Password recovery email delivery failed” và
“Password recovery email queue is full”. Không log token hoặc nội dung email.

Liên kết có hiệu lực 30 phút, dùng một lần; mật khẩu tối thiểu 6 ký tự, tối đa
72 byte UTF-8. Server giới hạn 1 yêu cầu/email/phút, 5 yêu cầu/IP/15 phút và
20 lần đặt lại/IP/15 phút. Bộ giới hạn nằm trong bộ nhớ, giới hạn 10.000 bucket;
khởi động lại sẽ xóa hạn mức. Khi chạy nhiều instance cần rate limit dùng chung
ở proxy hoặc kho dữ liệu chung. IP dùng getRemoteAddr, không tin trực tiếp
header X-Forwarded-For; cấu hình proxy tin cậy của server nếu có reverse proxy.

Hibernate tạo bảng password_reset_tokens; cột users.credential_version có
mặc định 0, giữ tương thích JWT đang dùng. Token cũ thiếu claim này được hiểu là
0. Sau khôi phục, JWT cũ bị từ chối ở HTTP và lần kết nối WebSocket tiếp theo;
WebSocket đang mở không bị đóng chủ động trong phiên bản này. Các liên kết khôi
phục khác của tài khoản cũng bị vô hiệu hóa. Không tự đăng nhập sau đặt lại.

Có thể kiểm thử email cục bộ với Mailpit: MAIL_HOST=localhost, MAIL_PORT=1025,
MAIL_FROM=no-reply@mora.test, MAIL_SMTP_AUTH=false, MAIL_STARTTLS=false,
MAIL_STARTTLS_REQUIRED=false. Cấu hình này chỉ dành cho môi trường phát triển.

## Removing legacy AI trace tables

After deploying the frontend, Spring and Python changes together, verify chat
and run the Phoenix smoke benchmark. Stop all Spring instances from the previous
version before dropping the tables.

Verify the table schema in the target PostgreSQL database. The Spring default
is `public`. If the legacy tables exist, export them with `pg_dump` before
running the cleanup. Replace `<database>` with the verified connection target.

```sh
pg_dump --dbname="<database>" --format=custom --file=legacy-ai-trace.dump --table=public.ai_trace_run --table=public.ai_trace_setting
psql --dbname="<database>" -v trace_schema=public -f scripts/drop_legacy_ai_trace.sql
```

If only one table exists, include only that table in the backup command. Verify
both tables are absent after restarting Spring. Restore the backup with
`pg_restore` before starting a previous version if rolling back.

## Hạn mức PDF trong Space

Mỗi PDF tối đa 15 MB (15.728.640 byte). Hạn mức dùng chung theo gói của chủ Space, gồm Free 10, Pro 15 và Team 20 PDF. Space do quản trị viên sở hữu được miễn giới hạn số tệp. Không đặt hạn mức số trang.

Mọi trạng thái đều chiếm chỗ, kể cả tệp lỗi. Thử lại không chiếm thêm chỗ. Khi hạ gói, hệ thống giữ tài liệu cũ và chỉ cho tải thêm khi số tệp thấp hơn hạn mức.

API gói và Space trả về `maxDocumentsPerSpace` và `maxDocumentSizeBytes`. Lỗi 1054 (HTTP 409) trả số tài liệu và hạn mức trong `result`. Tệp quá lớn trả HTTP 413. Giới hạn multipart toàn yêu cầu là 16 MB để chứa phần bao. Khi triển khai, proxy phải chấp nhận ít nhất 16 MB cho yêu cầu upload. Không cần migration.

## Phê duyệt nâng gói

Mỗi tài khoản có tối đa một yêu cầu đang chờ. Quyền lợi hiện tại được giữ nguyên đến khi Admin duyệt. Chu kỳ mới bắt đầu lúc duyệt. Chưa tích hợp thanh toán.

- Người dùng gửi `POST /api/billing/upgrade-requests` với `{"plan":"PRO"}` hoặc `{"plan":"TEAM"}`. GET cùng đường dẫn trả lịch sử phân trang (10 mục, page từ 0). DELETE theo /{id} hủy yêu cầu của chính mình. Entitlement trả pendingUpgrade nếu có.
- Admin dùng GET /api/admin/plan-requests (status, plan, q, page), /stats và /{id}. POST /{id}/approve để duyệt hoặc /{id}/reject với trường reason từ 1 đến 500 ký tự. Xử lý trùng trả 409. API plan-change của người dùng trả 403 nếu gọi nâng gói trực tiếp.
- Triển khai backend trước frontend. Kiểm tra bảng plan_upgrade_requests, chỉ mục PostgreSQL one_pending_upgrade_per_user và ràng buộc notifications_type_check sau khi khởi động vì SQL init cho phép tiếp tục sau lỗi. Không chạy lại toàn bộ schema bằng tay trên dữ liệu đang dùng.
- Ghi chú cho báo cáo KLTN: bổ sung use case gửi, hủy và xét duyệt, bảng plan_upgrade_requests và màn hình quản trị. plan_change_history chỉ ghi khi đổi gói thực sự.
