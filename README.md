# AI Resume Analyzer

An automated, recruiter-focused ATS (Applicant Tracking System) Resume Audit platform. The application allows candidates and recruiters to upload PDF resumes, parse their text content, compare them against target job descriptions, calculate an overall alignment score (based on weighted algorithms), highlight matched and missing skills, and receive actionable suggestions for improvement.

---

## 🚀 Tech Stack

### Backend
- **Core**: Java 21, Spring Boot 3.3.x, Spring Data JPA, Spring Security, JWT (HMAC-256)
- **Document Parsing**: Apache PDFBox 3.0.x
- **Build & Management**: Maven
- **Database**: MySQL 8.x

### Frontend
- **Core**: React 18, React Router v6, Axios client
- **Style Foundations**: Custom CSS Variable Tokens (Deep Ocean Dark Theme with Glassmorphism)
- **Build Engine**: Vite

---

## 📁 Repository Directory Structure

```
ai-resume-analyzer/
├── backend/                         # Spring Boot Maven application
│   ├── pom.xml                      # Dependency specifications
│   ├── src/main/java/com/analyzer/  # Class files (configs, controllers, entities, services)
│   ├── src/main/resources/          # application.yml and static files
│   └── src/test/java/               # Junit unit tests for scoring engine
└── frontend/                        # Vite React SPA client
    ├── package.json                 # Node modules
    ├── src/components/              # Reusable UI component blocks
    ├── src/services/                # Axios and API interface clients
    └── src/index.css                # Global design system variables
```

---

## 🛠️ Local Development Setup

### 1. Database Setup (MySQL)
Create a database named `ai_resume_analyzer`:
```sql
CREATE DATABASE ai_resume_analyzer CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Backend Configurations
Navigate to the `backend/` directory. Copy `.env.example` to `.env` (or configure your shell's environment variables):
```bash
# Database
DB_HOST=localhost
DB_PORT=3306
DB_NAME=ai_resume_analyzer
DB_USERNAME=root
DB_PASSWORD=your_password

# JWT
JWT_SECRET=your-secure-256-bit-key-here-minimum-64-characters
```

Build and execute the Spring Boot service:
```bash
# Compile and package
mvn clean package -DskipTests

# Run application
java -jar target/ai-resume-analyzer-0.0.1-SNAPSHOT.jar
```
The server starts on `http://localhost:8080/api/v1`.

### 3. Frontend Configurations
Navigate to the `frontend/` directory. Install node modules and run the Vite dev server:
```bash
# Install dependencies
npm install

# Run development server
npm run dev
```
The client opens on `http://localhost:5173`.

---

## 🌐 Production Deployment

### Step 1: Managed Cloud Database Setup
Deploy a cloud MySQL database using managed instances:
1. Register a database instance on **Aiven**, **Clever Cloud**, or **PlanetScale**.
2. Create the target schema (`ai_resume_analyzer`).
3. Note the connection URI, port, database user, and password credentials.

### Step 2: Backend Deployment on Render
Deploy the Java Spring Boot service as a **Web Service** on **Render**:
1. Connect your Github repository to your Render account.
2. Create a new **Web Service** and choose the `backend/` subdirectory.
3. Configure the runtime parameters:
   - **Runtime**: `Docker` or `Java` (If using Native Java runtime, configure the build and start commands).
   - **Build Command**: `mvn clean package -DskipTests`
   - **Start Command**: `java -jar target/ai-resume-analyzer-0.0.1-SNAPSHOT.jar`
4. Set the following **Environment Variables** in the Render Dashboard under the service's "Environment" tab:
   - `DB_HOST`: *[Your Cloud MySQL Host]*
   - `DB_PORT`: *[Your Cloud MySQL Port]*
   - `DB_NAME`: *[Your Cloud MySQL DB Name]*
   - `DB_USERNAME`: *[Your Cloud MySQL User]*
   - `DB_PASSWORD`: *[Your Cloud MySQL Password]*
   - `JWT_SECRET`: *[A Secure, Long String (e.g. 64 hex characters)]*
   - `SPRING_PROFILES_ACTIVE`: `prod`
5. Click **Deploy**. Note the generated HTTPS URL (e.g., `https://ai-resume-analyzer.onrender.com`).

### Step 3: Frontend Deployment on Vercel
Deploy the React application as a static single-page application (SPA) on **Vercel**:
1. Create a new project on **Vercel** and connect your Github repository.
2. Select the `frontend/` subdirectory as the project root.
3. Configure the build parameters:
   - **Framework Preset**: `Vite` (or `Other` if Vite is auto-detected)
   - **Build Command**: `npm run build`
   - **Output Directory**: `dist`
4. Add the following **Environment Variable** in the Vercel project settings:
   - `VITE_API_URL`: `https://[your-render-app-url]/api/v1` (The secure HTTPS URL from your Render backend deployment).
5. Click **Deploy**.

---

## 🔒 Security Summary
- **Stateless Authentication**: Protected by Spring Security and JWT.
- **Passwords**: Hashed on save using `BCryptPasswordEncoder`.
- **IDOR Protection**: All endpoints verifying resource IDs ensure ownership check against the context principal.
- **CORS Policies**: Whitelisted cross-origin domains strictly defined for frontend domains.
