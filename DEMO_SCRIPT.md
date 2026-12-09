# Demo Script for Walkthrough Video

This script will help you create a 3-5 minute walkthrough video demonstrating all features.

---

## Setup Before Recording

1. **Start both servers** (Backend + Frontend)
2. **Clear browser data** for clean demo
3. **Prepare sample files:**
   - `sample.txt` with some text
   - `sample.md` with markdown formatting
   - `sample.docx` with Word content
4. **Have test account emails ready**

---

## Video Script (3-5 minutes)

### Introduction (15 seconds)

**Say:**
> "Hi, I'm Martin. This is CollabDocs, a collaborative document editor I built for the Ajaia assessment. Let me show you how it works."

**Show:**
- Login page
- Mention tech stack briefly

---

### Part 1: Authentication (20 seconds)

**Say:**
> "The app uses JWT authentication with Spring Security. I've seeded three test users."

**Do:**
1. Click Alice's test account button
2. Show auto-fill of credentials
3. Click Login
4. **Point out:** Redirects to dashboard

---

### Part 2: Document Creation & Editing (60 seconds)

**Say:**
> "Let's create a new document and try the rich text editor."

**Do:**
1. Click **"New Document"**
2. Type title: "Project Proposal"
3. Press Enter

**Say:**
> "The editor supports all required formatting."

**Do:**
4. Type: "Introduction"
5. Select it → Click **H1** button
6. Type a paragraph
7. Select some words → Make **Bold**
8. Select other words → Make **Italic**
9. Select a phrase → Make **Underline**
10. Add another heading (H2)
11. Click **Bullet List** → Add 2-3 items
12. Click **Numbered List** → Add 2-3 items

**Say:**
> "Notice the auto-save indicator in the top right. Changes save automatically."

**Do:**
13. Wait for "Saved" checkmark
14. Rename document by clicking title
15. Type: "2024 Project Proposal"

---

### Part 3: File Upload (45 seconds)

**Say:**
> "Now let's test file upload. The system supports txt, markdown, and Word documents."

**Do:**
1. Click **Back** to dashboard
2. Click **"Upload File"**
3. Select `sample.txt`
4. **Show:** Document created with content
5. Go back to dashboard
6. Upload `sample.md`
7. **Show:** Markdown converted to HTML formatting
8. Go back to dashboard  
9. Upload `sample.docx`
10. **Show:** Word document parsed

**Say:**
> "All three formats work. The content is immediately editable."

---

### Part 4: Sharing (60 seconds)

**Say:**
> "Let's demonstrate sharing. I'll share a document with another user."

**Do:**
1. Open "Project Proposal" document
2. Click **"Share"** button
3. Enter email: `bob@test.com`
4. Select permission: **"Read & Write"**
5. Click **"Share"**
6. **Show:** Bob appears in shared users list

**Say:**
> "Now let me login as Bob to see the shared document."

**Do:**
7. Click user menu → **Logout**
8. Login as Bob (`bob@test.com` / `password123`)
9. **Point out:** "Shared with Me" section
10. **Show:** Project Proposal document
11. **Show:** "Owner: Alice Johnson" label
12. Edit the document (add some text)
13. **Show:** Auto-save works

**Say:**
> "Bob can edit because he has Write permission. Let me show read-only access."

**Do:**
14. Logout, login as Alice
15. Open Project Proposal
16. Click Share again
17. Remove Bob's share
18. Share with Charlie as **"Read Only"**
19. Logout, login as Charlie
20. Open shared document
21. **Show:** No edit toolbar (read-only)

---

### Part 5: Document Management (20 seconds)

**Say:**
> "Finally, let's show document management."

**Do:**
1. Logout, login as Alice
2. **Show:** Document list with owned vs shared
3. **Show:** "Shared with X users" labels
4. Click **Delete** on a test document
5. Confirm deletion
6. **Show:** Document removed from list

---

### Part 6: Code Walkthrough (40 seconds)

**Say:**
> "Let me quickly show you the architecture."

**Do:**
1. Open VS Code
2. **Show:** Project structure
   ```
   server/  - Spring Boot backend
   client/  - React frontend
   ```

3. Open `server/src/main/java/com/ajaia/collabdocs/`
   - **Show:** Clean layer structure
   - Point to: controllers, services, repositories, models

4. Open `DocumentService.java`
   - **Show:** File processing methods
   - **Show:** Access control checks

5. Open `client/src/pages/DocumentEditor.tsx`
   - **Show:** Tiptap integration
   - **Show:** Auto-save logic

6. Open `README.md`
   - **Show:** Complete documentation

---

### Conclusion (20 seconds)

**Say:**
> "This demonstrates all core requirements: document creation, rich text editing, file uploads in three formats, sharing with permissions, and full persistence. I used Spring Boot for the backend with JWT security, React with Tiptap for the frontend, and H2 database that's PostgreSQL-ready. Everything is documented in the README, architecture doc, and AI workflow notes. Thanks for watching!"

---

## Recording Tips

### Setup
- **Screen Resolution:** 1920x1080 or 1280x720
- **Recording Tool:** Loom, OBS, or Windows Game Bar
- **Audio:** Test microphone before recording
- **Browser:** Use Chrome in Incognito mode (clean session)

### During Recording
- **Speak clearly** and at moderate pace
- **Pause briefly** between sections
- **Show, don't just tell** - let viewers see the UI
- **Highlight mouse** cursor if possible
- **Keep energy up** - enthusiasm shows engagement

### Common Mistakes to Avoid
- ❌ Going too fast through features
- ❌ Forgetting to show auto-save indicator
- ❌ Not demonstrating permission differences
- ❌ Skipping error handling
- ❌ Code walkthrough too detailed (keep high-level)

### If Something Goes Wrong
- **Don't panic** - pause and fix
- **Can edit out** mistakes in post
- **Alternative:** Record in sections, combine later

---

## Post-Recording

1. **Review the video**
   - Check audio quality
   - Verify all features shown
   - Ensure video is 3-5 minutes

2. **Upload**
   - YouTube (unlisted) or Loom
   - Add title: "CollabDocs - Ajaia Assessment Demo"
   - Add description with feature list

3. **Get the link**
   - Copy shareable URL
   - Add to SUBMISSION.md

---

## Alternative: Screen Recording Tips

**For Windows:**
```
Win + G → Start recording
```

**For Mac:**
```
Cmd + Shift + 5 → Record selected portion
```

**For Professional:**
- Use Loom (easiest)
- OBS Studio (most control)
- Camtasia (best editing)

---

## Sample Timeline

```
0:00 - 0:15   Introduction
0:15 - 0:35   Login/Authentication
0:35 - 1:35   Document creation & rich text editing
1:35 - 2:20   File upload (all 3 formats)
2:20 - 3:20   Sharing demonstration
3:20 - 3:40   Document management
3:40 - 4:20   Code walkthrough
4:20 - 4:40   Conclusion
```

**Total:** ~4:40 (ideal length)

---

## Backup Plan

If live demo has issues:
1. Have screenshots ready
2. Pre-record smooth sections
3. Record multiple takes
4. Use editing software to combine best parts

---

## Checklist Before Recording

- [ ] Backend running (port 8080)
- [ ] Frontend running (port 5173)
- [ ] Test files prepared (.txt, .md, .docx)
- [ ] Browser in clean state
- [ ] Script memorized/reviewed
- [ ] Microphone tested
- [ ] Screen recording software ready
- [ ] No notifications will interrupt
- [ ] Comfortable speaking pace practiced

---

**You got this! Record confidently and show off your work!** 🎥✨
