# Step-by-Step Deployment Instructions

## Overview
This guide walks you through deploying CollabDocs with:
- **Backend**: Railway (free tier with 500 hours/month)
- **Frontend**: Vercel (free tier, unlimited bandwidth)
- **Database**: H2 (file-based, included) or PostgreSQL (optional)

---

## Part 1: Push to GitHub

1. **Initialize Git** (if not already done)
   ```bash
   git init
   git add .
   git commit -m "Initial commit - CollabDocs app"
   ```

2. **Create GitHub Repository**
   - Go to https://github.com/new
   - Name: `collabspace` or any name
   - Don't initialize with README
   - Click "Create repository"

3. **Push Code**
   ```bash
   git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git
   git branch -M main
   git push -u origin main
   ```

---

## Part 2: Deploy Backend to Railway

### Step 1: Create Railway Account
- Go to https://railway.app
- Sign up with GitHub
- Verify your email

### Step 2: Create New Project
1. Click "New Project"
2. Select "Deploy from GitHub repo"
3. Connect your GitHub account if needed
4. Select your `collabspace` repository
5. Click "Deploy Now"

### Step 3: Configure Build Settings
1. After deployment starts, click on your service
2. Go to "Settings" tab
3. Configure:
   - **Root Directory**: `server`
   - **Build Command**: `./mvnw clean package -DskipTests`
   - **Start Command**: `java -Dserver.port=$PORT -jar target/*.jar`
4. Click "Save"

### Step 4: Generate JWT Secret
Open PowerShell and run:
```powershell
-join ((65..90) + (97..122) + (48..57) | Get-Random -Count 32 | ForEach-Object {[char]$_})
```
Copy the output (this is your JWT secret).

### Step 5: Add Environment Variables
1. Go to "Variables" tab
2. Click "New Variable" and add each of these:

```
JWT_SECRET=paste-your-generated-secret-here
CORS_ALLOWED_ORIGINS=http://localhost:5173
H2_CONSOLE_ENABLED=false
LOG_LEVEL=INFO
```

3. Click "Deploy" (top right) to redeploy with new variables

### Step 6: Get Your Backend URL
1. Go to "Settings" tab
2. Under "Domains", you'll see: `your-app-name.railway.app`
3. **Copy this URL** - you'll need it for frontend

**Example:** `https://collabdocs-production.railway.app`

### Step 7: Test Backend
Open PowerShell and test:
```powershell
Invoke-WebRequest -Uri "https://YOUR-RAILWAY-URL.railway.app/api/auth/register" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{"email":"test@example.com","password":"test123","name":"Test User"}'
```

If you get a response (not 404), backend is working! ✅

---

## Part 3: Deploy Frontend to Vercel

### Step 1: Update Frontend Configuration
1. Open `client/.env.production`
2. Replace with your Railway URL:
   ```
   VITE_API_URL=https://YOUR-RAILWAY-URL.railway.app/api
   ```
3. Save the file

### Step 2: Commit Changes
```bash
git add client/.env.production
git commit -m "Update production API URL"
git push
```

### Step 3: Create Vercel Account
- Go to https://vercel.com/signup
- Sign up with GitHub
- Allow Vercel to access your repositories

### Step 4: Import Project
1. Go to https://vercel.com/new
2. Click "Import Git Repository"
3. Find your `collabspace` repository
4. Click "Import"

### Step 5: Configure Project
On the configuration page:
- **Framework Preset**: Vite
- **Root Directory**: Click "Edit" → Select `client`
- **Build Command**: `npm run build`
- **Output Directory**: `dist` (should auto-detect)

### Step 6: Add Environment Variable
1. Click "Environment Variables"
2. Add:
   - **Name**: `VITE_API_URL`
   - **Value**: `https://YOUR-RAILWAY-URL.railway.app/api`
3. Click "Add"

### Step 7: Deploy
1. Click "Deploy"
2. Wait 1-2 minutes for build
3. You'll see "Congratulations!" when done
4. Click "Visit" to see your app

**Your frontend URL will be:** `https://your-project.vercel.app`

### Step 8: Update Backend CORS
1. Go back to Railway
2. Go to "Variables" tab
3. Edit `CORS_ALLOWED_ORIGINS`:
   ```
   CORS_ALLOWED_ORIGINS=https://your-project.vercel.app
   ```
4. Click "Deploy" to restart backend

---

## Part 4: Final Testing

### Test Complete Flow

1. **Visit Your Deployed App**
   - Go to `https://your-project.vercel.app`

2. **Register Account**
   - Click "Sign up"
   - Email: `alice@test.com`
   - Password: `password123`
   - Name: `Alice Johnson`

3. **Create Document**
   - Click "+ New Document"
   - Type some text
   - Try bold, italic, headings
   - Wait 1 second - should see "✓ Saved"

4. **Test File Upload**
   - Create a simple .txt file on your computer
   - Drag it into the upload area
   - Should create new document with content

5. **Test Sharing**
   - Open private/incognito window
   - Register another user: `bob@test.com` / `password123`
   - In first window (Alice), share document with `bob@test.com`
   - In second window (Bob), refresh - should see shared document
   - Bob should be able to edit if given WRITE permission

---

## Troubleshooting

### Backend Won't Start
**Check Railway Logs:**
1. Go to Railway project
2. Click on your service
3. Go to "Deployments" tab
4. Click latest deployment
5. Check logs for errors

**Common issues:**
- Build failed: Check `mvnw` has execute permissions
- Port binding error: Railway automatically sets $PORT
- Out of memory: Railway free tier has 512MB RAM

### Frontend Can't Connect to Backend
**Check Browser Console** (F12 → Console):
- **CORS error**: Backend CORS_ALLOWED_ORIGINS doesn't match frontend URL
- **Network error**: Backend URL in VITE_API_URL is wrong
- **404 error**: Backend not deployed or crashed

**Fix CORS:**
1. Go to Railway → Variables
2. Update `CORS_ALLOWED_ORIGINS` to exact Vercel URL
3. No trailing slash
4. Include `https://`
5. Redeploy

### Vercel Build Fails
**Check Build Logs:**
1. Go to Vercel project
2. Click "Deployments"
3. Click failed deployment
4. Check logs

**Common issues:**
- Root directory not set to `client`
- Missing dependencies in package.json
- TypeScript errors (should have been caught locally)

---

## Production Checklist

After deployment, verify:

- [ ] Backend is accessible at Railway URL
- [ ] Frontend is accessible at Vercel URL
- [ ] User registration works
- [ ] User login works
- [ ] Can create new document
- [ ] Can edit document (auto-save works)
- [ ] Can upload .txt file
- [ ] Can share document with another user
- [ ] Shared user can see document
- [ ] Shared user can edit (if WRITE permission)
- [ ] Bold/Italic/Underline work
- [ ] Headings work (H1, H2, H3)
- [ ] Lists work (bullet and numbered)
- [ ] No CORS errors in browser console
- [ ] No authentication errors

---

## URLs to Document

After successful deployment, save these URLs:

```
Backend URL: https://______________________.railway.app
Frontend URL: https://______________________.vercel.app

Test Accounts:
alice@test.com / password123
bob@test.com / password123
```

---

## Optional: Custom Domain

### For Vercel (Frontend)
1. Go to Vercel project → Settings → Domains
2. Add your domain
3. Follow DNS configuration instructions

### For Railway (Backend)
1. Go to Railway service → Settings → Domains
2. Click "Add Domain"
3. Enter custom domain
4. Configure DNS with provided CNAME

**Don't forget to update CORS_ALLOWED_ORIGINS after adding custom domain!**

---

## Cost Estimate

**Current Setup (Free Tier):**
- Railway: 500 hours/month free ($0)
- Vercel: Unlimited free ($0)
- **Total: $0/month**

**If You Exceed Free Tier:**
- Railway: $5/month for Hobby plan (1000 hours + 8GB RAM)
- Vercel: $20/month for Pro (more bandwidth, features)

For this assessment and demo purposes, free tier is sufficient.
