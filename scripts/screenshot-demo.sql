\set ON_ERROR_STOP on
\encoding UTF8
BEGIN;
DO $$
BEGIN
  IF current_database() <> 'mora_screenshot_demo' THEN
    RAISE EXCEPTION 'This seed is only for mora_screenshot_demo';
  END IF;
END $$;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO users (id, email, full_name, password, role, active, plan_tier, created_at,
  updated_at, email_verified_at, terms_accepted_version, terms_accepted_at,
  privacy_accepted_version, privacy_accepted_at, plan_period_started_at, plan_period_ends_at)
SELECT id, email, name, crypt(:'demo_password', gen_salt('bf')), role, true, plan,
  now() - interval '20 days', now(), now(), '1.0', now(), '1.0', now(),
  now() - interval '10 days', now() + interval '20 days'
FROM (VALUES
  (91001, 'minh.anh@example.test', 'Nguyễn Minh Anh', 'ROLE_USER', 'PRO'),
  (91002, 'quan.tri@example.test', 'Trần Gia Huy', 'ROLE_ADMIN', 'FREE')
) AS accounts(id,email,name,role,plan)
ON CONFLICT (id) DO UPDATE SET full_name=EXCLUDED.full_name;

INSERT INTO spaces (id, name, description, user_id, created_at, updated_at, last_activity_at) VALUES
  (91101, 'Hệ điều hành & Mạng máy tính', 'Ôn tập kiến trúc máy tính, hệ điều hành và các giao thức truyền dữ liệu.', 91001, now()-interval '13 days', now(), now()-interval '30 minutes'),
  (91102, 'Công nghệ may', 'Đọc bản vẽ, bảng thông số và hướng dẫn sản xuất quần yếm.', 91001, now()-interval '10 days', now(), now()-interval '1 day'),
  (91103, 'Kỹ năng nghiên cứu', 'Cùng đọc tài liệu, ghi lại câu hỏi nghiên cứu và chuẩn bị bài trình bày.', 91002, now()-interval '8 days', now(), now()-interval '2 days')
ON CONFLICT (id) DO UPDATE SET name=EXCLUDED.name, description=EXCLUDED.description;

INSERT INTO space_members (space_id, user_id, role, joined_at) VALUES
  (91101,91001,'OWNER',now()), (91101,91002,'EDITOR',now()),
  (91102,91001,'OWNER',now()), (91103,91002,'OWNER',now())
ON CONFLICT (space_id,user_id) DO NOTHING;

INSERT INTO space_member_invitations (id,space_id,inviter_id,invitee_id,role,status,created_at)
VALUES (91201,91103,91002,91001,'EDITOR','PENDING',now()-interval '2 hours')
ON CONFLICT (id) DO NOTHING;
INSERT INTO space_invitations (id,space_id,inviter_id,invite_code,role,status,expires_at,created_at)
VALUES (91202,91101,91001,gen_random_uuid()::text,'EDITOR','REVOKED',now()-interval '1 day',now()-interval '4 days')
ON CONFLICT (id) DO NOTHING;

-- Upload the three original files via /api/documents/upload before this section.
CREATE TEMP TABLE demo_files ON COMMIT DROP AS
SELECT id, name FROM documents WHERE name IN ('doc_slide.pdf','doc_table.pdf','doc_tech.pdf')
  AND status='READY' AND space_id IN (91101,91102);
DO $$
BEGIN
  IF (SELECT count(DISTINCT name) FROM demo_files) <> 3 OR (SELECT count(*) FROM demo_files) <> 3 THEN
    RAISE EXCEPTION 'Expected three ready demo PDFs';
  END IF;
END $$;
SELECT id AS slide_id FROM demo_files WHERE name='doc_slide.pdf' \gset
SELECT id AS table_id FROM demo_files WHERE name='doc_table.pdf' \gset
SELECT id AS tech_id FROM demo_files WHERE name='doc_tech.pdf' \gset

UPDATE documents SET summary_status='READY', summary_json=content
FROM (VALUES
  (:slide_id,'{"overview":"Bài giảng giới thiệu vai trò của hệ điều hành và cách tổ chức hệ thống máy tính.","keyPoints":[{"text":"Hệ điều hành điều phối việc sử dụng phần cứng giữa các chương trình.","pageNumbers":[5]},{"text":"Nội dung gồm kiến trúc máy tính và các thao tác trong hệ điều hành.","pageNumbers":[3]}]}'),
  (:table_id,'{"overview":"Tài liệu trình bày cách các giao thức RDT xử lý lỗi và mất gói tin.","keyPoints":[{"text":"RDT2.2 chỉ sử dụng ACK.","pageNumbers":[1]},{"text":"RDT3.0 xét cả trường hợp mất gói dữ liệu hoặc ACK.","pageNumbers":[4]}]}'),
  (:tech_id,'{"overview":"Bộ tài liệu kỹ thuật cho mẫu quần yếm nữ PEACH1602.","keyPoints":[{"text":"Bản vẽ mô tả mặt trước và mặt sau của mẫu.","pageNumbers":[4]},{"text":"Bảng thông số kích thước dùng khi sản xuất.","pageNumbers":[5]}]}')
) AS summaries(doc_id,content) WHERE id=doc_id;
UPDATE documents SET outline_status='READY', outline_json=content
FROM (VALUES
  (:slide_id,'{"status":"READY","source":"HEADING","items":[{"title":"Mục tiêu","pageNumber":2,"level":1},{"title":"Nội dung","pageNumber":3,"level":1},{"title":"Tổng quan về hệ điều hành","pageNumber":4,"level":1}]}'),
  (:tech_id,'{"status":"READY","source":"HEADING","items":[{"title":"Mục lục","pageNumber":3,"level":1},{"title":"Hình vẽ mô tả mẫu","pageNumber":4,"level":1},{"title":"Thông số kích thước","pageNumber":5,"level":1}]}')
) AS outlines(doc_id,content) WHERE id=doc_id;

DELETE FROM notifications WHERE recipient_id=91001 AND type='DOCUMENT_FAILED' AND target_id BETWEEN 1 AND 9;
DELETE FROM notifications WHERE recipient_id=91001 AND type='DOCUMENT_READY' AND target_id IN (:slide_id,:table_id,:tech_id) AND id < 91800;
DELETE FROM documents WHERE id BETWEEN 1 AND 6 AND status='FAILED' AND name IN ('doc_slide.pdf','doc_table.pdf','doc_tech.pdf');
DELETE FROM study_set_documents WHERE study_set_id=91601 AND document_id=91301;
DELETE FROM document_user_states WHERE user_id=91001 AND document_id BETWEEN 91301 AND 91304;
DELETE FROM document_bookmarks WHERE user_id=91001 AND document_id BETWEEN 91301 AND 91304;
DELETE FROM documents WHERE id BETWEEN 91301 AND 91304 AND storage_url LIKE 'http://127.0.0.1:18000/mora-demo/%';
DELETE FROM space_note_updates WHERE note_id=91501;
DELETE FROM space_notes WHERE id=91501 AND title='Sổ tay ôn tập · Cây và đồ thị';

INSERT INTO chat_messages (id,space_id,user_id,sender,message_type,text,created_at)
VALUES
  (91401,91101,91002,'user','USER_MESSAGE','Trang 3 của slide hệ điều hành có danh sách các chủ đề cần ôn cho buổi thảo luận.',now()-interval '50 minutes'),
  (91402,91101,91001,'user','USER_MESSAGE','Mình sẽ ghi lại phần giao thức RDT trong tài liệu mạng máy tính nhé.',now()-interval '40 minutes'),
  (91403,91101,91001,'user','AI_QUERY','Trong rdt2.2, bên nhận báo lỗi thế nào khi không dùng NAK?',now()-interval '31 minutes'),
  (91404,91101,91001,'assistant','AI_RESPONSE','Bên nhận gửi lại **ACK của gói cuối cùng đã nhận thành công**, kèm số thứ tự của gói đó. Khi nhận ACK trùng, bên gửi truyền lại gói đang chờ xác nhận.',now()-interval '30 minutes')
ON CONFLICT (id) DO UPDATE SET text=EXCLUDED.text;

INSERT INTO space_notes (id,space_id,created_by_id,title,revision,updated_at) VALUES
  (91503,91101,91001,'Sổ tay ôn tập · Hệ điều hành',0,now()),
  (91502,91101,91002,'Checklist trước buổi thảo luận',0,now()-interval '1 day')
ON CONFLICT (id) DO UPDATE SET title=EXCLUDED.title;

INSERT INTO study_sets (id,title,space_id,created_by_id,created_at)
VALUES (91601,'Ôn tập giữa kỳ · Hệ điều hành và mạng',91101,91001,now()-interval '1 day')
ON CONFLICT (id) DO UPDATE SET title=EXCLUDED.title;
INSERT INTO study_set_documents (study_set_id,document_id) VALUES (91601,:slide_id),(91601,:table_id)
ON CONFLICT (study_set_id,document_id) DO NOTHING;
INSERT INTO flashcards (id,study_set_id,front,back,document_id,document_name,page_number) VALUES
  (91611,91601,'Slide giới thiệu những chủ đề nào về hệ điều hành?','Tổng quan, hoạt động bên trong máy tính, kiến trúc và các thao tác trong hệ điều hành.',:slide_id,'doc_slide.pdf',3),
  (91612,91601,'Giao thức rdt2.2 dùng tín hiệu nào để xác nhận?','ACK kèm số thứ tự của gói đã nhận.',:table_id,'doc_table.pdf',1),
  (91613,91601,'RDT2.1 xử lý lỗi ACK hoặc NAK bằng cách nào?','Đánh số thứ tự gói tin bằng 0 và 1.',:table_id,'doc_table.pdf',3)
ON CONFLICT (id) DO UPDATE SET document_id=EXCLUDED.document_id, page_number=EXCLUDED.page_number, front=EXCLUDED.front, back=EXCLUDED.back, document_name=EXCLUDED.document_name;
INSERT INTO quiz_questions (id,study_set_id,question,options_json,correct_option_index,explanation,document_id,document_name,page_number) VALUES
  (91621,91601,'Chủ đề nào xuất hiện trong slide tổng quan hệ điều hành?','["Kiến trúc hệ thống máy tính","Thiết kế giao diện","Truy vấn SQL","Đồ họa 3D"]',0,'Trang 3 liệt kê kiến trúc hệ thống máy tính trong nội dung bài học.',:slide_id,'doc_slide.pdf',3),
  (91622,91601,'Giao thức nào chỉ dùng ACK và không cần NAK?','["RDT1.0","RDT2.2","RDT2.0","RDT2.1"]',1,'RDT2.2 dùng ACK trùng để báo cho bên gửi truyền lại gói tin.',:table_id,'doc_table.pdf',3)
ON CONFLICT (id) DO UPDATE SET document_id=EXCLUDED.document_id, page_number=EXCLUDED.page_number, question=EXCLUDED.question, options_json=EXCLUDED.options_json, explanation=EXCLUDED.explanation, document_name=EXCLUDED.document_name;

INSERT INTO document_user_states (id,user_id,document_id,is_favorite,last_read_page,page_count,last_opened_at,created_at,updated_at) VALUES
  (91701,91001,:slide_id,true,12,57,now()-interval '30 minutes',now(),now()),
  (91702,91001,:table_id,false,5,19,now()-interval '1 day',now(),now()),
  (91703,91001,:tech_id,true,4,27,now()-interval '2 days',now(),now())
ON CONFLICT (id) DO UPDATE SET document_id=EXCLUDED.document_id,page_count=EXCLUDED.page_count,last_read_page=EXCLUDED.last_read_page;
INSERT INTO document_bookmarks (id,user_id,document_id,page_number,label,created_at,updated_at) VALUES
  (91711,91001,:slide_id,3,'Nội dung bài giảng',now(),now()),
  (91712,91001,:tech_id,5,'Bảng thông số kích thước',now(),now())
ON CONFLICT (id) DO UPDATE SET document_id=EXCLUDED.document_id, page_number=EXCLUDED.page_number, label=EXCLUDED.label;

INSERT INTO notifications (id,recipient_id,actor_id,type,space_id,target_id,event_key,metadata,read_at,created_at) VALUES
  (91801,91001,91002,'SPACE_INVITATION',91103,91201,'demo-invite','{}',null,now()-interval '2 hours'),
  (91802,91001,91001,'DOCUMENT_READY',91101,:table_id,'demo-document','{"documentName":"doc_table.pdf"}',null,now()-interval '4 hours'),
  (91803,91001,null,'FLASHCARD_CREATED',91101,91601,'demo-study','{"studySetTitle":"Ôn tập giữa kỳ · Hệ điều hành và mạng"}',now(),now()-interval '1 day')
ON CONFLICT (id) DO UPDATE SET actor_id=EXCLUDED.actor_id,target_id=EXCLUDED.target_id, metadata=EXCLUDED.metadata;

INSERT INTO ai_usage_events (id,operation,model,input_tokens,output_tokens,cached_input_tokens,total_tokens,
  estimated_cost_vnd,pricing_version,space_id,document_id,user_id,created_at)
SELECT 91900 + day, 'CHAT', 'gpt-4.1-mini', 12000 + day*740, 2400 + day*150, 0,
  14400 + day*890, 150 + day*18, 'demo', 91101, :slide_id, 91001, now()-make_interval(days => day)
FROM generate_series(0,9) AS day
ON CONFLICT (id) DO UPDATE SET document_id=EXCLUDED.document_id;

COMMIT;
