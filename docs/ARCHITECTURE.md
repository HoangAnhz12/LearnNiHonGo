# Nihongo Master - Kiến trúc hệ thống

## Tổng quan

Nihongo Master là hệ thống full-stack học tiếng Nhật và luyện thi JLPT N5-N1.

- Frontend: Angular, TypeScript, Angular Router, Reactive Forms, HttpClient
- Backend: Java 8, Spring Boot, Spring Security, JWT, JPA/Hibernate
- Database: MySQL 8
- Build tools: Maven và Angular CLI

## Kiến trúc backend

```text
src/main/java/com/nihongomaster/
  controller/       REST endpoints
  service/          business logic
  repository/       truy cập JPA
  entity/           ánh xạ database
  dto/
    request/
    response/
  mapper/           Entity <-> DTO
  security/         JWT và Spring Security
  config/           CORS, security, application beans
  exception/        exception tập trung
  validation/       validation tùy chỉnh
src/test/java/com/nihongomaster/
  service/
  repository/
  controller/
```

Mọi truy cập dữ liệu đi qua `Repository`; nghiệp vụ học tập, chấm điểm và thống kê nằm trong `Service`. Controller chỉ validate request, gọi service và trả `ApiResponse<T>`.

## Kiến trúc frontend

```text
src/app/
  core/         auth guard, interceptor, API và auth services
  shared/       layout, components và pipes/directives dùng chung
  auth/
  dashboard/
  vocabulary/
  kanji/
  grammar/
  flashcard/
  quiz/
  mock-test/
  profile/
  admin/
```

Angular sử dụng lazy-loaded feature routes. HTTP interceptor tự gắn JWT và chuyển hướng đăng nhập khi nhận HTTP 401.

## Luồng xác thực

1. Người dùng đăng ký hoặc đăng nhập.
2. Backend xác thực thông tin và trả JWT cùng thông tin người dùng.
3. Angular lưu JWT trong local storage.
4. Interceptor thêm `Authorization: Bearer <token>` vào request.
5. `SecurityFilterChain` kiểm tra JWT và role `USER` hoặc `ADMIN`.

## Quy tắc bảo mật

- Password được mã hóa bằng BCrypt.
- Endpoint quản trị yêu cầu role `ADMIN`.
- API CRUD nội dung yêu cầu đăng nhập; quyền sửa/xóa do backend kiểm tra.
- Thêm CORS chỉ cho origin frontend cấu hình.
- Không lưu password hoặc JWT trong log.
- File cấu hình nội bộ không commit secret thật.

## Mô hình dữ liệu chính

- `users` - `roles`: Many-to-Many qua `user_roles`.
- `jlpt_levels` - vocabulary/kanji/grammar/questions/quizzes: One-to-Many.
- `users` - vocabulary/kanji/grammar: theo dõi tiến độ qua các bảng tiến độ.
- `favorites`: bookmark cho vocabulary, kanji hoặc grammar.
- `quizzes` - `questions`: One-to-Many.
- `questions` - `answers`: One-to-Many.
- `quiz_results`: lịch sử làm bài và điểm số.
- `flashcard_sets` - `flashcards`: One-to-Many.
- `study_history`: timeline tiến độ học tập.

## API response

```json
{
  "success": true,
  "message": "OK",
  "data": {},
  "timestamp": "2026-12-10T17:35:09"
}
```

Lỗi validation được trả bằng HTTP 400; không tìm thấy bằng 404; không có quyền bằng 403; xác thực thất bại bằng 401.

