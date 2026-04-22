# 🌿 Chatbot Hỏi Đáp Cây Dược Liệu Việt Nam

## Giới thiệu

Hệ thống Chatbot thông minh sử dụng mô hình RAG (Retrieval Augmented Generation) để trả lời các câu hỏi về cây dược liệu Việt Nam. Hệ thống kết hợp công nghệ AI tiên tiến với cơ sở dữ liệu phong phú về dược liệu truyền thống.

## Kiến trúc hệ thống

```text
┌─────────────────┐     ┌──────────────────────┐     ┌─────────────────┐
│   ReactJS        │────▶│  Spring Boot REST API │────▶│ PostgreSQL (pgvector)│
│   Frontend       │◀────│  (Backend)             │◀────│                  │
│   (Vite + TW)    │     │                        │     └─────────────────┘
└─────────────────┘     │  ┌──────────────────┐  │
                         │  │   RAG Engine       │  │
                         │  │  - Embedding       │  │
                         │  │  - Vector Search   │  │
                         │  │  - LLM (Gemini)    │  │
                         │  └──────────────────┘  │
                         └──────────────────────┘
```

## Công nghệ sử dụng

### Frontend

- ReactJS 18 (Vite)
- TailwindCSS 3
- Axios
- React Router DOM v6
- Context API

### Backend

- Java 17 / Spring Boot 3.2
- Spring Security 6 + JWT
- Spring Data JPA
- PostgreSQL 16 + pgvector
- Springdoc OpenAPI (Swagger)
- SLF4J Logging

### AI/Chatbot

- Google Gemini API (LLM)
- Sentence Embeddings
- pgvector (Vector Search)
- RAG (Retrieval Augmented Generation)

### DevOps

- Docker & Docker Compose
- Nginx (reverse proxy)

## Sequence Diagram

```text
User          Frontend        Backend         RAG Engine     PostgreSQL      Gemini API
 │               │               │               │              │              │
 │  Gửi câu hỏi │               │               │              │              │
 │──────────────▶│  POST /api/chat               │              │              │
 │               │──────────────▶│               │              │              │
 │               │               │  Verify JWT   │              │              │
 │               │               │──────┐        │              │              │
 │               │               │◀─────┘        │              │              │
 │               │               │               │              │              │
 │               │               │  Tạo embedding│              │              │
 │               │               │──────────────▶│              │              │
 │               │               │               │  Query vectors│             │
 │               │               │               │─────────────▶│              │
 │               │               │               │  Top-K results│             │
 │               │               │               │◀─────────────│              │
 │               │               │               │              │              │
 │               │               │               │  Build prompt + context     │
 │               │               │               │─────────────────────────────▶│
 │               │               │               │          AI Response         │
 │               │               │               │◀─────────────────────────────│
 │               │               │◀──────────────│              │              │
 │               │               │               │              │              │
 │               │               │  Lưu chat history            │              │
 │               │               │─────────────────────────────▶│              │
 │               │               │              │               │              │
 │               │  JSON Response│              │               │              │
 │               │◀──────────────│              │               │              │
 │  Hiển thị     │               │              │               │              │
 │◀──────────────│               │              │               │              │
```

## ERD Database

```text
┌──────────────────┐       ┌──────────────────┐       ┌──────────────────┐
│     users          │       │     roles          │       │   user_roles      │
├──────────────────┤       ├──────────────────┤       ├──────────────────┤
│ id (PK, BIGINT)   │       │ id (PK, INT)       │       │ user_id (FK)      │
│ username VARCHAR   │◀──┐  │ name VARCHAR       │  ┌──▶│ role_id (FK)      │
│ email VARCHAR      │   │  │ created_at         │  │   └──────────────────┘
│ password VARCHAR   │   │  └──────────────────┘  │
│ full_name VARCHAR  │   │          │               │
│ enabled BOOLEAN    │   │          └───────────────┘
│ created_at         │   │
│ updated_at         │   │
└──────────────────┘   │
        │                │
        │  ┌─────────────┘
        ▼  ▼
┌──────────────────┐       ┌──────────────────┐
│  chat_history      │       │  refresh_tokens    │
├──────────────────┤       ├──────────────────┤
│ id (PK, BIGINT)   │       │ id (PK, BIGINT)    │
│ user_id (FK)       │       │ user_id (FK)        │
│ session_id VARCHAR │       │ token VARCHAR       │
│ user_message TEXT  │       │ expiry_date         │
│ bot_response TEXT  │       │ created_at          │
│ created_at         │       └──────────────────┘
└──────────────────┘

┌──────────────────┐       ┌──────────────────┐
│     herbs          │       │ herb_embeddings    │
├──────────────────┤       ├──────────────────┤
│ id (PK, BIGINT)   │       │ id (PK, BIGINT)    │
│ name VARCHAR       │       │ herb_id (FK)        │
│ scientific_name    │       │ chunk_text TEXT     │
│ family VARCHAR     │       │ embedding BLOB     │
│ description TEXT   │       │ chunk_index INT     │
│ usage TEXT         │       │ created_at          │
│ preparation TEXT   │       └──────────────────┘
│ side_effects TEXT  │
│ image_url VARCHAR  │
│ created_at         │
│ updated_at         │
└──────────────────┘
```

## Cài đặt & Chạy

### Yêu cầu

- Docker & Docker Compose
- (Hoặc) Java 17+, Node.js 18+, PostgreSQL 16

### Chạy bằng Docker Compose

```bash
# Clone project
git clone <repo-url>
cd Chatbot

# Tạo file .env
cp .env.example .env
# Chỉnh sửa .env với API key và cấu hình

# Chạy toàn bộ hệ thống
docker-compose up -d

# Truy cập
# Frontend: http://localhost:3000
# Backend API: http://localhost:8080
# Swagger UI: http://localhost:8080/swagger-ui.html
```

### Chạy thủ công (Development)

```bash
# Backend
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Frontend
cd frontend
npm install
npm run dev
```

## API Documentation

Swagger UI: `http://localhost:8080/swagger-ui.html`

### Endpoints chính

| Method | Endpoint | Mô tả | Auth |
| ------ | -------- | ----- | ---- |
| POST | /api/auth/register | Đăng ký | No |
| POST | /api/auth/login | Đăng nhập | No |
| POST | /api/auth/refresh | Refresh token | No |
| POST | /api/chat | Gửi câu hỏi | JWT |
| GET | /api/chat/history | Lịch sử chat | JWT |
| GET | /api/herbs | Danh sách dược liệu | No |
| GET | /api/herbs/{id} | Chi tiết dược liệu | No |
| POST | /api/admin/herbs | Thêm dược liệu | ADMIN |
| PUT | /api/admin/herbs/{id} | Sửa dược liệu | ADMIN |
| DELETE | /api/admin/herbs/{id} | Xóa dược liệu | ADMIN |

## Tác giả

Bài tập lớn - Nghiên cứu xây dựng Chatbot hỏi đáp cây dược liệu Việt Nam
