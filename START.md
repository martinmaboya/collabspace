# Quick Start Guide

## Fastest Way to Run CollabDocs

### Step 1: Start Backend (Terminal 1)

```powershell
cd server
mvn spring-boot:run
```

Wait for: `Started CollabDocsApplication`

### Step 2: Start Frontend (Terminal 2)

```powershell
cd client
npm install
npm run dev
```

### Step 3: Open Browser

Navigate to: `http://localhost:5173`

### Step 4: Login

Use any test account:
- **Email:** `alice@test.com`
- **Password:** `password123`

Other accounts: `bob@test.com`, `charlie@test.com` (same password)

---

## What to Try

1. **Create Document** → Click "New Document"
2. **Rich Text** → Use toolbar (Bold, Italic, Headings, Lists)
3. **Upload File** → Click "Upload File" (.txt, .md, .docx)
4. **Share** → Open document → Click "Share" → Enter email
5. **Test Sharing** → Login as different user → See shared doc

---

## Troubleshooting

**Backend won't start?**
- Check Java 17+ installed: `java -version`
- Check Maven installed: `mvn -version`

**Frontend won't start?**
- Check Node.js: `node -version` (need 18+)
- Try: `cd client && rm -rf node_modules && npm install`

**Can't login?**
- Backend must be running on port 8080
- Check console for errors

---

## Project Structure

```
CollabSpace/
├── server/           # Spring Boot backend
│   ├── src/
│   └── pom.xml
├── client/           # React frontend
│   ├── src/
│   └── package.json
├── README.md         # Full documentation
├── ARCHITECTURE.md   # Technical details
├── AI_WORKFLOW.md    # AI usage notes
└── SUBMISSION.md     # Submission info
```

---

## Next Steps

1. Read `README.md` for detailed setup
2. See `ARCHITECTURE.md` for technical design
3. Check `AI_WORKFLOW.md` for AI tool usage
4. Review `SUBMISSION.md` for deliverables

---

**Need help?** See README.md or contact maboyamartin6@gmail.com
