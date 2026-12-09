# Troubleshooting Guide

Quick solutions to common issues you might encounter.

---

## 🖥️ Backend Issues

### Issue: Maven Build Fails

**Error:**
```
[ERROR] Failed to execute goal on project collabdocs
```

**Solutions:**

1. **Clear Maven cache:**
```powershell
cd server
mvn clean install -U
```

2. **Check Java version:**
```powershell
java -version
```
Need Java 17 or higher. Install from: [adoptium.net](https://adoptium.net)

3. **Delete Maven repository:**
```powershell
Remove-Item -Recurse -Force ~/.m2/repository
mvn clean install
```

---

### Issue: Application Won't Start

**Error:**
```
Port 8080 was already in use
```

**Solution:**

**Find and kill the process:**
```powershell
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

Or change port in `application.yml`:
```yaml
server:
  port: 8081
```

---

### Issue: Database Connection Failed

**Error:**
```
Failed to configure a DataSource
```

**Solution:**

Check `application.yml` has correct H2 configuration:
```yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/collabdocs
    driver-class-name: org.h2.Driver
```

Create data directory:
```powershell
New-Item -ItemType Directory -Path server/data
```

---

### Issue: JWT Token Invalid

**Error:**
```
JWT signature does not match locally computed signature
```

**Solution:**

Ensure JWT_SECRET is at least 256 bits (32 characters).

In `application.yml`:
```yaml
app:
  jwt:
    secret: collabdocs-secret-key-change-in-production-minimum-256-bits-long
```

---

## 🌐 Frontend Issues

### Issue: npm install Fails

**Error:**
```
npm ERR! code ERESOLVE
```

**Solutions:**

1. **Use legacy peer deps:**
```powershell
cd client
npm install --legacy-peer-deps
```

2. **Clear cache:**
```powershell
npm cache clean --force
Remove-Item -Recurse -Force node_modules
Remove-Item package-lock.json
npm install
```

3. **Update Node:**
```powershell
node -v  # Should be 18+
```

Download latest from [nodejs.org](https://nodejs.org)

---

### Issue: Vite Dev Server Won't Start

**Error:**
```
Error: Cannot find module '@vitejs/plugin-react'
```

**Solution:**

Reinstall dependencies:
```powershell
cd client
Remove-Item -Recurse -Force node_modules
npm install
npm run dev
```

---

### Issue: API Calls Return 404

**Error in browser console:**
```
GET http://localhost:5173/api/auth/login 404 (Not Found)
```

**Solution:**

1. **Check backend is running:**
```powershell
curl http://localhost:8080/api/auth/login
```
Should return 400 (bad request), not 404

2. **Check Vite proxy in `vite.config.ts`:**
```typescript
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true,
    }
  }
}
```

3. **Restart Vite dev server**

---

### Issue: CORS Error

**Error in browser console:**
```
Access to XMLHttpRequest blocked by CORS policy
```

**Solution:**

Check `SecurityConfig.java`:
```java
configuration.setAllowedOrigins(Arrays.asList(
    "http://localhost:5173",
    "http://localhost:3000"
));
```

Restart backend after changes.

---

## 🔐 Authentication Issues

### Issue: Can't Login

**Error:**
```
Invalid credentials
```

**Solutions:**

1. **Check test users are seeded:**

Look for in backend logs:
```
Test users seeded successfully!
```

2. **Use correct credentials:**
- Email: `alice@test.com`
- Password: `password123`

3. **Check database:**

Visit: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./data/collabdocs`
- Username: `sa`
- Password: (leave empty)

Query: `SELECT * FROM USERS`

4. **Reseed users:**

Delete database and restart:
```powershell
Remove-Item server/data/collabdocs.mv.db
cd server
mvn spring-boot:run
```

---

### Issue: Token Expired

**Error:**
```
JWT token is expired
```

**Solution:**

This is expected after 24 hours. Just login again.

To extend token lifetime, edit `application.yml`:
```yaml
app:
  jwt:
    expiration: 86400000  # milliseconds (24 hours)
```

---

## 📝 Editor Issues

### Issue: Rich Text Toolbar Not Working

**Problem:** Clicking Bold/Italic does nothing

**Solutions:**

1. **Check editor is loaded:**

Look for Tiptap in browser console (no errors)

2. **Clear browser cache:**
```
Ctrl + Shift + Delete
```

3. **Check Editor component:**

Ensure `editable={true}` is set

---

### Issue: Content Not Saving

**Problem:** Changes lost on refresh

**Solutions:**

1. **Check auto-save indicator:**

Should see "Saving..." then "✓ Saved"

2. **Check browser console:**

Look for API errors

3. **Verify document ID:**

Check URL has document ID: `/document/1`

4. **Check backend logs:**

Should see PUT requests: `PUT /api/documents/1`

---

## 📤 File Upload Issues

### Issue: Upload Fails

**Error:**
```
Unsupported file type
```

**Solution:**

Only these formats supported:
- `.txt` (plain text)
- `.md` (Markdown)
- `.docx` (Word 2007+)

Check file extension is correct.

---

### Issue: File Too Large

**Error:**
```
Maximum upload size exceeded
```

**Solution:**

Limit is 10MB. In `application.yml`:
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB
```

Increase if needed, restart backend.

---

### Issue: DOCX Parsing Fails

**Problem:** Word document uploads but content is empty

**Explanation:**

Complex formatting (tables, images, charts) is not preserved.

Basic paragraphs and text should work.

**Workaround:**

Save Word doc as plain text (.txt) first.

---

## 🤝 Sharing Issues

### Issue: Can't Find User to Share With

**Error:**
```
User not found with email: ...
```

**Solution:**

1. **Check email is exactly correct:**
   - `bob@test.com` (not `bob@example.com`)

2. **Available test accounts:**
   - alice@test.com
   - bob@test.com
   - charlie@test.com

3. **Can't share with yourself**

---

### Issue: Shared User Can't Edit

**Problem:** Shared user sees read-only editor

**Solution:**

Check permission was set to WRITE, not READ.

To fix:
1. Login as owner
2. Remove share
3. Re-share with WRITE permission

---

## 🚀 Deployment Issues

### Issue: Backend Deploy Fails (Railway)

**Error:**
```
Error building image
```

**Solutions:**

1. **Check Dockerfile exists:**
```
server/Dockerfile
```

2. **Set correct root directory:**

In Railway settings: Root Directory = `server`

3. **Check Java version:**

Dockerfile should use Java 17:
```dockerfile
FROM eclipse-temurin:17-jre
```

---

### Issue: Frontend Deploy Fails (Vercel)

**Error:**
```
Build failed
```

**Solutions:**

1. **Set correct build settings:**
   - Framework: Vite
   - Root Directory: `client`
   - Build Command: `npm run build`
   - Output Directory: `dist`

2. **Check dependencies:**

Ensure `package.json` has all deps listed

3. **Check build locally:**
```powershell
cd client
npm run build
```

Should create `dist/` folder

---

### Issue: Deployed App Shows White Screen

**Problem:** Frontend deploys but shows blank page

**Solutions:**

1. **Check browser console:**

Look for errors, especially:
- API URL not set
- CORS errors
- 404 errors

2. **Set environment variable:**

In Vercel/Netlify:
```
VITE_API_URL=https://your-backend.railway.app/api
```

3. **Check backend CORS:**

Must allow production frontend URL

4. **Check backend is running:**

Visit backend URL directly

---

### Issue: Can't Connect Frontend to Backend

**Problem:** CORS or connection refused

**Solutions:**

1. **Check environment variable:**
```
VITE_API_URL=https://your-backend-url/api
```

2. **Update backend CORS in `SecurityConfig.java`:**
```java
configuration.setAllowedOrigins(Arrays.asList(
    "https://your-frontend.vercel.app"
));
```

3. **Both must use HTTPS**

Mixed content (HTTP/HTTPS) blocked by browsers

---

## 🎥 Video Recording Issues

### Issue: No Audio in Recording

**Solution:**

1. **Windows:** 
   - Settings → Privacy → Microphone
   - Allow apps to access microphone

2. **In recording software:**
   - Check microphone is selected
   - Test audio before recording

---

### Issue: Video File Too Large

**Solution:**

1. **Reduce resolution:** Use 720p instead of 1080p

2. **Compress video:**
   - Use Handbrake
   - Or upload to YouTube (auto-compresses)

3. **Use Loom:** Handles compression automatically

---

### Issue: Can't Share Video

**Solution:**

**YouTube:**
1. Upload as "Unlisted" (not Private)
2. Copy link
3. Test in incognito window

**Loom:**
1. Upload
2. Set to "Anyone with link"
3. Copy link

---

## 🔍 Debugging Tips

### Enable Verbose Logging

**Backend (`application.yml`):**
```yaml
logging:
  level:
    com.ajaia.collabdocs: DEBUG
    org.springframework.web: DEBUG
```

**Frontend:**

Add to `api.ts`:
```typescript
api.interceptors.response.use(
  response => {
    console.log('API Response:', response);
    return response;
  },
  error => {
    console.error('API Error:', error);
    return Promise.reject(error);
  }
);
```

---

### Check Browser Console

**Chrome:** F12 → Console tab

Look for:
- Red errors
- Failed network requests
- Authentication issues

---

### Check Backend Logs

**Spring Boot logs show:**
- Incoming requests
- Database queries
- Exceptions
- Security events

---

### Test API Directly

**Using PowerShell:**

```powershell
# Test login
Invoke-WebRequest -Uri http://localhost:8080/api/auth/login `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body '{"email":"alice@test.com","password":"password123"}'
```

---

## 📞 Still Stuck?

1. **Check documentation:**
   - README.md
   - ARCHITECTURE.md
   - DEPLOYMENT.md

2. **Search error message:**
   - Google the exact error
   - Stack Overflow often has solutions

3. **Start fresh:**
   - Restart both servers
   - Clear browser cache
   - Try incognito mode

4. **Last resort:**
   - Delete everything
   - Re-clone from Git
   - Follow setup from scratch

---

## ✅ Quick Health Check

**Everything working if:**

- [ ] Backend starts without errors
- [ ] Frontend shows login page
- [ ] Can login with test account
- [ ] Can create document
- [ ] Can edit with rich text
- [ ] Can upload files
- [ ] Can share document
- [ ] Can logout and login
- [ ] Data persists after refresh

**If all checked → You're good to go!** ✨

---

**Most issues are solved by restarting servers and clearing cache.** 

**When in doubt, check the logs!** 📋
