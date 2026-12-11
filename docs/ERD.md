# Nihongo Master - Database ERD

## Quan hệ

```text
roles M <-- user_roles --> M users

jlpt_levels 1 --> * vocabulary
jlpt_levels 1 --> * kanji
jlpt_levels 1 --> * grammar
jlpt_levels 1 --> * quizzes
jlpt_levels 1 --> * questions

users 1 --> * favorites
users 1 --> * user_vocabulary
users 1 --> * quiz_results
users 1 --> * study_history
users 1 --> * flashcard_sets

vocabulary 1 --> * examples
kanji 1 --> * examples
grammar 1 --> * examples

vocabulary M <-- user_vocabulary --> M users

quizzes 1 --> * questions
questions 1 --> * answers
users 1 --> * quiz_results
quizzes 1 --> * quiz_results

flashcard_sets 1 --> * flashcards
```

## Quy tắc khóa và dữ liệu

- Tất cả bảng chính dùng `BIGINT` identity.
- Mỗi bảng nghiệp vụ có `created_at` và `updated_at`.
- Mối quan hệ nhiều-nhiều được hiện thực bằng khóa tổng hợp hoặc khóa thay thế.
- Xóa vocabulary/kanji/grammar sử dụng quan hệ cascade phù hợp ở dữ liệu con.
- Điểm JLPT được lưu theo level ở entity trực tiếp để truy vấn nhanh.
- `favorites.target_type` nhận `VOCABULARY`, `KANJI`, `GRAMMAR`.

