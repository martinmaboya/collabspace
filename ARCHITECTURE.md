# CollabDocs Architecture

## Overview

CollabDocs is a working MVP of a collaborative document editor built for the Ajaia assessment. The architecture demonstrates clean separation of concerns, practical security implementation, and clear extension points for future features.

**Current Status:** Fully functional locally with H2 database. Designed for straightforward cloud deployment.

## Technology Stack

### Backend
- **Framework**: Spring Boot 3.2.1
- **Language**: Java 17
- **Security**: Spring Security + JWT
- **Database**: H2 (file-based, with PostgreSQL migration path)
- **ORM**: Spring Data JPA + Hibernate
- **File Processing**: Apache POI (DOCX), CommonMark (Markdown)

### Frontend
- **Framework**: React 18 + TypeScript
- **Build Tool**: Vite
- **Editor**: Tiptap (ProseMirror-based)
- **Styling**: TailwindCSS
- **HTTP Client**: Axios
- **Routing**: React Router v6

## Request Flow

```
User Action (Tiptap Editor)
        ↓
React Component (auto-save debounce)
        ↓
Axios API Client (JWT in Authorization header)
        ↓
Spring Security Filter (validate JWT)
        ↓
Controller (route & validate request)
        ↓
Service Layer (business logic + access checks)
        ↓
Repository (JPA query)
        ↓
H2 Database (file: ./data/collabdocs.mv.db)
```

## Backend Architecture

**Layered Design:**

| Layer | Files | Responsibility |
|-------|-------|----------------|
| **Controllers** | AuthController, DocumentController | HTTP request handling, response formatting |
| **Services** | AuthService, DocumentService | Business logic, file processing, access control |
| **Repositories** | UserRepository, DocumentRepository, DocumentShareRepository | Database queries, JPA operations |
| **Models** | User, Document, DocumentShare | JPA entities, relationships |
| **Security** | JwtTokenProvider, JwtAuthenticationFilter, UserPrincipal | Authentication, JWT validation |
| **DTOs** | LoginRequest, DocumentResponse, etc. | API contracts, validation |

**Key Pattern:** Controllers delegate to services; services enforce access control before repository calls.

## Frontend Architecture

**Component Organization:**

| Layer | Files | Responsibility |
|-------|-------|----------------|
| **Pages** | Login, Dashboard, DocumentEditor | Route containers, main user flows |
| **Components** | Editor (Tiptap) | Reusable rich text editor |
| **Context** | AuthContext | Global authentication state |
| **Services** | api.ts | Axios client, JWT injection |
| **Types** | index.ts | TypeScript interfaces |

**Key Pattern:** Pages own state, services handle API calls, context manages auth.

## Data Model

### Entity Relationships

```
User ──┬── owns ──→ Document
       └── has ──→ DocumentShare ──→ Document
```

**User:** Owns documents, receives shares  
**Document:** Has one owner, can have multiple shares  
**DocumentShare:** Links user to document with permission (READ/WRITE)

### Database Schema

```sql
users (id, email, password, name, created_at, updated_at)
documents (id, title, content, owner_id, created_at, updated_at)
document_shares (id, document_id, user_id, permission, shared_at)
  UNIQUE(document_id, user_id)
```

**Current Storage:** H2 file-based database at `./data/collabdocs.mv.db`

**PostgreSQL Migration:** JPA dialect can be switched in `application-prod.yml`. Schema generation is compatible.

## Security Implementation

### Authentication Flow

1. User submits credentials → `/api/auth/login`
2. Spring Security validates via BCrypt
3. JWT generated with user ID as subject
4. Token returned to client
5. **Client stores token in localStorage**
6. Token sent in `Authorization: Bearer <token>` header
7. `JwtAuthenticationFilter` validates on each request
8. User principal loaded into `SecurityContext`

**Security Note:** JWT in localStorage is a simplified approach for this assessment. It carries XSS risk. Production applications should consider:
- HttpOnly cookies
- Short-lived tokens with refresh mechanism
- Token rotation on sensitive operations

### Authorization Model

**Document Access:**
- **Owner:** Full access (read, write, delete, share management)
- **Shared (WRITE):** Read and edit
- **Shared (READ):** View only
- **None:** Access denied (403)

**Enforcement:** Service layer checks ownership/sharing before repository operations.

### Password Security

- BCrypt hashing with Spring Security defaults
- Salted and adaptive cost factor
- Test accounts use same password for demo purposes

## File Processing

### Upload Flow

1. User selects file via browser
2. `FormData` sent to `/api/documents/upload`
3. Spring Boot receives `MultipartFile` (10 MB limit)
4. File extension determines parser:
   - `.txt` → Direct UTF-8 string
   - `.md` → CommonMark parser → HTML
   - `.docx` → Apache POI → Paragraph extraction → HTML
5. Document created with parsed content
6. User redirected to editor

**Validation:** Basic file extension check only. No content-type verification or virus scanning.

**Limitations:**
- DOCX parsing preserves text and paragraphs only (no tables, images, complex formatting)
- Markdown conversion is basic (no custom extensions)
- 10 MB limit enforced by Spring Boot multipart config

## API Design

### RESTful Endpoints

**Authentication:**
- `POST /api/auth/login`: Login and receive JWT

**Documents:**
- `GET /api/documents`: List accessible documents
- `POST /api/documents`: Create new document
- `GET /api/documents/{id}`: Get document details
- `PUT /api/documents/{id}`: Update document
- `DELETE /api/documents/{id}`: Delete document (owner only)

**File Upload:**
- `POST /api/documents/upload`: Upload and convert file

**Sharing:**
- `POST /api/documents/{id}/share`: Share with user
- `DELETE /api/documents/{id}/share/{userId}`: Remove share

### Request/Response Patterns

**Standard Response Format:**
```json
{
  "id": 1,
  "title": "Document Title",
  "content": "<p>HTML content</p>",
  "ownerId": 1,
  "ownerName": "Alice Johnson",
  "isOwner": true,
  "shares": [
    {
      "userId": 2,
      "userEmail": "bob@test.com",
      "permission": "WRITE"
    }
  ]
}
```

**Error Handling:**
- 401: Unauthorized (invalid/missing JWT)
- 403: Forbidden (insufficient permissions)
- 404: Not Found
- 400: Bad Request (validation errors)

## Deployment Architecture

### Development Setup
- Backend: `mvn spring-boot:run` (port 8080)
- Frontend: `npm run dev` (port 5173)
- Vite proxy forwards `/api` to backend

### Production Options

**Backend (Spring Boot):**
- Railway / Render / Heroku
- Docker container
- JAR deployment
- PostgreSQL database

**Frontend (React):**
- Vercel / Netlify
- Static build (`npm run build`)
- Environment variable for API URL

**Database:**
- Development: H2 (embedded, file-based)
- Production: PostgreSQL (via DATABASE_URL)

## Key Design Decisions

### Why These Choices?

**Spring Boot + JPA**
- Strong type safety and compile-time checks
- Mature ecosystem for CRUD operations
- Excellent security framework integration

**H2 Database**
- Zero external dependencies for local development
- File-based persistence (data survives restart)
- JPA dialect switch enables PostgreSQL migration

**JWT in localStorage**
- Stateless (enables horizontal scaling)
- Simple client implementation
- Trade-off: XSS vulnerability vs. implementation speed

**Tiptap Editor**
- Professional editing experience
- ProseMirror foundation (extensible)
- Good formatting support out of the box

**Layered Architecture**
- Clear separation of concerns
- Testable in isolation
- Standard Spring Boot pattern

### What Was Intentionally Simplified

**Real-time Collaboration**
- Would require WebSocket + CRDT
- Complex conflict resolution
- Out of scope for time-boxed assessment

**Document Version History**
- Requires event sourcing or snapshot strategy
- Storage overhead
- Can be added with audit tables

**Advanced Permissions**
- Team/group-based access
- Role hierarchies
- Simple owner + share model sufficient for MVP

**Content Validation**
- Basic file extension check only
- No MIME type verification
- No virus scanning

## Deployment Considerations

**Current State:** Runs locally with H2  
**Cloud-Ready:** Dockerfile included, environment variable configuration prepared

**To Deploy:**
1. Set `DATABASE_URL` for PostgreSQL
2. Set `JWT_SECRET` (256+ bits)
3. Update CORS to allow production frontend URL
4. Set `SPRING_PROFILES_ACTIVE=prod`

**Not Production-Ready Without:**
- PostgreSQL testing and migration
- HTTPS enforcement
- Rate limiting
- Input sanitization hardening
- File upload content validation
- Security header configuration

## Summary

CollabDocs is a working MVP that demonstrates clean architecture, practical security, and extensible design. The layered structure, type safety, and RESTful API make it maintainable and straightforward to enhance. Built for assessment constraints, it establishes clear patterns for production hardening and feature expansion.

## Testing

### Automated Tests

**Test File:** `DocumentServiceTest.java`  
**Framework:** JUnit 5 + Mockito  
**Coverage:** Core document CRUD operations

**Test Cases Run:**

1. **`createDocument_ShouldCreateSuccessfully`**
   - ✅ PASS - Document created with correct title and owner

2. **`getDocument_WithValidAccess_ShouldReturnDocument`**
   - ✅ PASS - Owner can retrieve their document

3. **`deleteDocument_AsOwner_ShouldDeleteSuccessfully`**
   - ✅ PASS - Owner can delete document

**Run Command:**
```bash
cd server
mvn test
```

**Result:** All tests pass. Coverage limited to service layer with mocked repositories.

**What's Not Tested:**
- Integration tests with real database
- File upload with actual files
- End-to-end API flows
- Frontend component tests


