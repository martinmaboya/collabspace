# CollabDocs - Collaborative Document Editor

A real-time collaborative document editor with rich text editing, file upload, and document sharing capabilities.

## Features

✅ **User Authentication**
- JWT-based authentication
- User registration and login
- Secure password hashing with BCrypt

✅ **Document Management**
- Create, read, update, delete documents
- Rich text editor with Tiptap
- Auto-save (1-second debounce)
- Real-time content persistence

✅ **Rich Text Editing**
- Bold, Italic, Underline
- Headings (H1, H2, H3)
- Bullet lists
- Numbered lists

✅ **File Upload**
- Support for .txt, .md, and .docx files
- Automatic content extraction
- Markdown to HTML conversion

✅ **Document Sharing**
- Share documents with other users by email
- READ permission (view only)
- WRITE permission (edit access)
- Remove share access

✅ **Responsive UI**
- Clean, modern interface
- Mobile-friendly design
- Intuitive document management

## Tech Stack

### Backend
- **Framework**: Spring Boot 3.2.1
- **Language**: Java 17
- **Database**: H2 (file-based, production-ready)
- **Security**: Spring Security + JWT
- **Build Tool**: Maven
- **File Processing**: Apache POI (DOCX), CommonMark (Markdown)

### Frontend
- **Framework**: React 18 + TypeScript
- **Build Tool**: Vite
- **Editor**: Tiptap (ProseMirror-based)
- **Styling**: Tailwind CSS
- **HTTP Client**: Axios
- **Routing**: React Router v6

## Project Structure

```
CollabSpace/
├── server/                 # Spring Boot backend
│   ├── src/main/java/
│   │   └── com/ajaia/collabdocs/
│   │       ├── config/     # Security, CORS, Data Seeder
│   │       ├── controller/ # REST endpoints
│   │       ├── dto/        # Data Transfer Objects
│   │       ├── model/      # JPA entities
│   │       ├── repository/ # Database repositories
│   │       ├── security/   # JWT, Auth filters
│   │       └── service/    # Business logic
│   ├── src/main/resources/
│   │   └── application.yml # Configuration
│   └── pom.xml            # Maven dependencies
│
├── client/                # React frontend
│   ├── src/
│   │   ├── components/    # Reusable UI components
│   │   ├── pages/         # Page components
│   │   ├── services/      # API services
│   │   ├── types/         # TypeScript types
│   │   └── App.tsx        # Main app component
│   ├── package.json       # npm dependencies
│   └── vite.config.ts     # Vite configuration
│
├── ARCHITECTURE.md        # Technical architecture
├── DEPLOYMENT.md          # Deployment guide
├── DEPLOYMENT_STEPS.md    # Step-by-step deployment
└── README.md              # This file
```

## Quick Start

### Prerequisites
- Java 17+
- Node.js 18+
- Maven 3.9+

### Backend Setup

1. Navigate to server directory:
   ```bash
   cd server
   ```

2. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   
   On Windows:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

3. Backend runs at: `http://localhost:8080`
4. H2 Console: `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:file:./data/collabdocs`
   - Username: `sa`
   - Password: (empty)

### Frontend Setup

1. Navigate to client directory:
   ```bash
   cd client
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Start development server:
   ```bash
   npm run dev
   ```

4. Frontend runs at: `http://localhost:5173`

### Test Accounts

The application seeds three test accounts on startup:

| Email | Password | Name |
|-------|----------|------|
| alice@test.com | password123 | Alice Johnson |
| bob@test.com | password123 | Bob Smith |
| charlie@test.com | password123 | Charlie Brown |

## Usage Guide

### 1. Register/Login
- Open `http://localhost:5173`
- Login with test account or create new account

### 2. Create Document
- Click "+ New Document" button
- Start typing in the editor
- Document auto-saves after 1 second

### 3. Rich Text Editing
- Use toolbar buttons for formatting:
  - **B** = Bold
  - *I* = Italic
  - <u>U</u> = Underline
  - H1/H2/H3 = Headings
  - • List = Bullet list
  - 1. List = Numbered list

### 4. Upload Document
- Drag and drop file onto upload area, or click to browse
- Supported formats: .txt, .md, .docx
- File content automatically extracted and displayed

### 5. Share Document
- Click "Share" button (only visible to document owner)
- Enter collaborator's email
- Choose permission:
  - **Read Only**: Can view but not edit
  - **Read & Write**: Can view and edit
- Click "Share"

### 6. Collaborate
- Login as different user in incognito window
- Shared documents appear in dashboard
- Users with WRITE permission can edit

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login and get JWT token

### Documents
- `GET /api/documents` - Get all accessible documents
- `GET /api/documents/{id}` - Get document by ID
- `POST /api/documents` - Create new document
- `PUT /api/documents/{id}` - Update document
- `DELETE /api/documents/{id}` - Delete document
- `POST /api/documents/upload` - Upload file

### Sharing
- `POST /api/documents/{id}/share` - Share document
- `DELETE /api/documents/{id}/share/{userId}` - Remove share

## Development

### Run Tests
```bash
cd server
./mvnw test
```

### Build for Production
```bash
# Backend
cd server
./mvnw clean package

# Frontend
cd client
npm run build
```

### Code Quality
- Backend follows Spring Boot best practices
- Frontend uses TypeScript for type safety
- ESLint for code linting
- Responsive design with Tailwind CSS

## Deployment

### Option 1: Railway + Vercel (Recommended)

#### Backend (Railway)
1. Create account at https://railway.app
2. Click "New Project" → "Deploy from GitHub repo"
3. Select this repository
4. Configure:
   - Root Directory: `server`
   - Build Command: `./mvnw clean package -DskipTests`
   - Start Command: `java -Dserver.port=$PORT -jar target/*.jar`
5. Add environment variables:
   - `JWT_SECRET`: (generate random 32+ character string)
   - `CORS_ALLOWED_ORIGINS`: (will update after frontend deploy)
   - `H2_CONSOLE_ENABLED`: `false`
   - `LOG_LEVEL`: `INFO`
6. Deploy and note your Railway URL

#### Frontend (Vercel)
1. Update `client/.env.production` with your Railway backend URL
2. Push changes to GitHub
3. Create account at https://vercel.com
4. Click "Import Project" → select your repository
5. Configure:
   - Framework: Vite
   - Root Directory: `client`
   - Build Command: `npm run build`
   - Output Directory: `dist`
6. Add environment variable:
   - `VITE_API_URL`: `https://your-railway-url.railway.app/api`
7. Deploy and note your Vercel URL
8. Update Railway's `CORS_ALLOWED_ORIGINS` with your Vercel URL
9. Redeploy Railway backend

### Option 2: Local Demo
For quick testing without deployment:
```bash
# Terminal 1 - Backend
cd server
./mvnw spring-boot:run

# Terminal 2 - Frontend
cd client
npm install
npm run dev
```
Access at `http://localhost:5173`

## Known Limitations

### File Upload
- **DOCX**: Extracts paragraphs only. Tables, images, and complex formatting are not preserved.
- **Markdown**: Converts to HTML, but advanced markdown features may not render perfectly.
- **File Size**: Limited to 10MB per file.

### Collaboration
- **Not Real-time**: Changes are saved to database but not pushed to other users in real-time. Users must refresh to see updates.
- **No Conflict Resolution**: If two users edit simultaneously, last write wins.

### Security
- **JWT in localStorage**: Vulnerable to XSS attacks. Use httpOnly cookies in production.
- **No Rate Limiting**: API endpoints not rate-limited.
- **No Email Verification**: Users can register without email confirmation.

### Database
- **H2 File-based**: Suitable for development and small deployments. Consider PostgreSQL for high traffic.
- **No Backup**: Manual backup required for H2 database file.

## Future Enhancements

- [ ] Real-time collaboration with WebSockets
- [ ] Conflict resolution for concurrent edits
- [ ] Version history and document restore
- [ ] Comments and annotations
- [ ] Export to PDF/DOCX
- [ ] Advanced permissions (edit specific sections)
- [ ] Team workspaces
- [ ] Search across documents
- [ ] Rich media support (images, videos)
- [ ] Mobile app (React Native)

## License

This project was created for the Ajaia AI-Native Full Stack Developer Assessment.

## Author

Developed as part of the Ajaia assessment submission.

---

**Documentation:**
- [ARCHITECTURE.md](./ARCHITECTURE.md) - Technical architecture and design decisions
- [AI_WORKFLOW.md](./AI_WORKFLOW.md) - AI-assisted development process
- [SUBMISSION.md](./SUBMISSION.md) - Assessment submission details
