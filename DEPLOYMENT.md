# Deployment Guide

## Backend Deployment (Railway)

### Prerequisites
- Railway account (https://railway.app)
- GitHub repository pushed

### Steps

1. **Create New Project on Railway**
   - Go to https://railway.app/new
   - Click "Deploy from GitHub repo"
   - Select your CollabSpace repository
   - Railway will auto-detect Spring Boot

2. **Configure Root Directory**
   - Go to Settings
   - Set "Root Directory" to `server`
   - Set "Build Command" to `./mvnw clean package -DskipTests`
   - Set "Start Command" to `java -Dserver.port=$PORT $JAVA_OPTS -jar target/*.jar`

3. **Add Environment Variables**
   Go to Variables tab and add:
   ```
   JWT_SECRET=your-secure-random-secret-key-at-least-256-bits
   CORS_ALLOWED_ORIGINS=https://your-frontend-url.vercel.app
   H2_CONSOLE_ENABLED=false
   LOG_LEVEL=INFO
   ```

   **To generate a secure JWT_SECRET:**
   ```bash
   # On Linux/Mac
   openssl rand -base64 32
   
   # On Windows (PowerShell)
   [Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Minimum 0 -Maximum 256 }))
   ```

4. **Deploy**
   - Railway will automatically build and deploy
   - Note your backend URL: `https://your-app.railway.app`

### Optional: PostgreSQL Database

If you want to use PostgreSQL instead of H2:

1. **Add PostgreSQL to Railway**
   - In your project, click "+ New"
   - Select "Database" → "PostgreSQL"
   - Railway will create and link it

2. **Update pom.xml** (add PostgreSQL dependency)
   ```xml
   <dependency>
       <groupId>org.postgresql</groupId>
       <artifactId>postgresql</artifactId>
       <scope>runtime</scope>
   </dependency>
   ```

3. **Add Environment Variables**
   ```
   DATABASE_URL=jdbc:postgresql://host:port/database
   DB_DRIVER=org.postgresql.Driver
   DB_USERNAME=postgres
   DB_PASSWORD=your-password
   DB_DIALECT=org.hibernate.dialect.PostgreSQLDialect
   ```

---

## Frontend Deployment (Vercel)

### Prerequisites
- Vercel account (https://vercel.com)
- Backend deployed and URL available

### Steps

1. **Update API URL**
   - Edit `client/src/services/api.ts`
   - Change `baseURL` to your Railway backend URL:
   ```typescript
   const API_BASE_URL = import.meta.env.VITE_API_URL || 'https://your-backend.railway.app/api';
   ```

2. **Create Environment File**
   - Create `client/.env.production`:
   ```
   VITE_API_URL=https://your-backend.railway.app/api
   ```

3. **Deploy to Vercel**
   - Go to https://vercel.com/new
   - Import your GitHub repository
   - Configure:
     - Framework Preset: Vite
     - Root Directory: `client`
     - Build Command: `npm run build`
     - Output Directory: `dist`
   - Add Environment Variable:
     - `VITE_API_URL` = `https://your-backend.railway.app/api`

4. **Deploy**
   - Click "Deploy"
   - Vercel will build and deploy
   - Note your frontend URL: `https://your-app.vercel.app`

5. **Update Backend CORS**
   - Go back to Railway
   - Update `CORS_ALLOWED_ORIGINS` to your Vercel URL:
   ```
   CORS_ALLOWED_ORIGINS=https://your-app.vercel.app
   ```
   - Redeploy backend

---

## Verification

1. **Test Backend**
   ```bash
   curl https://your-backend.railway.app/api/auth/register \
     -H "Content-Type: application/json" \
     -d '{"email":"test@test.com","password":"test123","name":"Test User"}'
   ```

2. **Test Frontend**
   - Visit `https://your-app.vercel.app`
   - Register a new account
   - Create a document
   - Share it with another user

---

## Troubleshooting

### Backend Issues

**Build fails:**
- Check Java version is set to 17 in `system.properties`
- Verify Maven wrapper has execute permissions

**CORS errors:**
- Ensure CORS_ALLOWED_ORIGINS matches your Vercel URL exactly
- Include protocol (https://)
- No trailing slash

**Database errors:**
- For H2: Check disk space on Railway
- For PostgreSQL: Verify DATABASE_URL connection string

### Frontend Issues

**API calls fail:**
- Check VITE_API_URL in Vercel environment variables
- Verify backend is running on Railway
- Check browser console for CORS errors

**Build fails:**
- Ensure all dependencies are in package.json
- Check Node version (Vercel uses latest LTS by default)

---

## Production Checklist

- [ ] Backend deployed to Railway
- [ ] PostgreSQL database added (optional)
- [ ] JWT_SECRET is a secure random value
- [ ] CORS_ALLOWED_ORIGINS set to Vercel URL
- [ ] H2_CONSOLE_ENABLED=false in production
- [ ] Frontend deployed to Vercel
- [ ] VITE_API_URL points to Railway backend
- [ ] Test user registration
- [ ] Test document creation
- [ ] Test document sharing
- [ ] Test file upload
- [ ] Test auto-save
- [ ] Test all rich text features
