USE nihongo_master;

INSERT INTO roles (name) VALUES ('ROLE_USER'), ('ROLE_ADMIN');

INSERT INTO site_settings (
  id, site_name, tagline, announcement, registration_open, contact_email, contact_url
) VALUES (
  1, 'Nihongo Master', 'Học tiếng Nhật theo nhịp độ của bạn', NULL, TRUE, NULL, NULL
);

INSERT INTO jlpt_levels (code, name, description) VALUES
('N5', 'JLPT N5', 'Cơ bản'),
('N4', 'JLPT N4', 'Sơ cấp'),
('N3', 'JLPT N3', 'Trung cấp'),
('N2', 'JLPT N2', 'Tiền cao cấp'),
('N1', 'JLPT N1', 'Cao cấp');

INSERT INTO vocabulary (jlpt_level_id, kanji, hiragana, romaji, meaning_vi, word_type)
SELECT id, '学生', 'がくせい', 'gakusei', 'học sinh, sinh viên', 'Danh từ'
FROM jlpt_levels WHERE code = 'N5';

INSERT INTO vocabulary (jlpt_level_id, kanji, hiragana, romaji, meaning_vi, word_type)
SELECT id, '食べる', 'たべる', 'taberu', 'ăn', 'Động từ'
FROM jlpt_levels WHERE code = 'N5';

INSERT INTO vocabulary (jlpt_level_id, hiragana, romaji, meaning_vi, word_type)
SELECT id, 'ありがとう', 'arigatou', 'cảm ơn', 'Tình thái từ'
FROM jlpt_levels WHERE code = 'N5';

INSERT INTO kanji (jlpt_level_id, `character`, hiragana, on_reading, kun_reading, meaning_vi, stroke_count, radical)
SELECT id, '学', 'がく', 'ガク', 'まなぶ', 'học', 8, '子'
FROM jlpt_levels WHERE code = 'N5';

INSERT INTO kanji (jlpt_level_id, `character`, hiragana, on_reading, kun_reading, meaning_vi, stroke_count, radical)
SELECT id, '日', 'ひ', 'ニチ・ジツ', 'ひ・か', 'ngày, mặt trời', 4, '日'
FROM jlpt_levels WHERE code = 'N5';

INSERT INTO grammar (jlpt_level_id, title, structure_text, meaning_vi, usage_detail)
SELECT id, '～です', 'N + です', 'là', 'Dùng để khẳng định danh từ hoặc trạng thái lịch sự.'
FROM jlpt_levels WHERE code = 'N5';

INSERT INTO quizzes (jlpt_level_id, title, description, quiz_type, section, time_limit_seconds, is_mock_test)
SELECT id, 'JLPT N5 - Từ vựng mẫu', 'Bài luyện từ vựng tự biên soạn', 'VOCABULARY', 'VOCABULARY', 600, FALSE
FROM jlpt_levels WHERE code = 'N5';

