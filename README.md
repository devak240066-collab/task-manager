# Real-Time Task Manager

A real-time task management application built with **React**, **Spring Boot**, and **Firebase Realtime Database**.

## Architecture

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│   React         │────▶│   Spring Boot   │────▶│   Firebase      │
│   Frontend      │◀────│   Backend       │◀────│   Realtime DB    │
│   (Port 3000)   │     │   (Port 8080)   │     │                 │
└─────────────────┘     └─────────────────┘     └─────────────────┘
```

## Project Structure

```
ex-12(dbms)
├── backend/                    # Spring Boot Backend
│   └── src/main/java/com/realtime/taskmanager/
├── frontend/                   # React Frontend
├── Dockerfile                  # Docker for backend
├── render.yaml                 # Render deployment config
└── README.md
```

## Deploy to Render

### Prerequisites
1. Push this project to a GitHub repository
2. Create account at [render.com](https://render.com)
3. Create Firebase project with Realtime Database enabled

### Step 1: Get Firebase Credentials
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create project → Enable Realtime Database
3. Project Settings → Service Accounts → Generate new private key
4. Download `serviceAccountKey.json`

### Step 2: Deploy Backend
1. Go to Render Dashboard → New → Web Service
2. Connect your GitHub repo
3. Configure:
   - **Name**: `task-manager-backend`
   - **Runtime**: Docker
   - **Dockerfile Path**: `./Dockerfile`
   - **Health Check Path**: `/api/health`
4. Add Environment Variables:
   - `FIREBASE_DATABASE_URL`: `https://YOUR_PROJECT-default-rtdb.firebaseio.com`
5. Add Secret File:
   - Upload your `serviceAccountKey.json` as `/etc/secrets/serviceAccountKey.json`
6. Deploy

### Step 3: Deploy Frontend
1. Render Dashboard → New → Static Site
2. Connect your GitHub repo
3. Configure:
   - **Name**: `task-manager-frontend`
   - **Build Command**: `npm install && npm run build`
   - **Publish Directory**: `frontend/dist`
4. Add Environment Variable:
   - `VITE_API_URL`: Your backend URL (e.g., `https://task-manager-backend.onrender.com`)
5. Deploy

### Step 4: Configure Firebase Client
Update `frontend/src/firebase.js` with your Firebase config:
```javascript
const firebaseConfig = {
  apiKey: "YOUR_API_KEY",
  authDomain: "YOUR_PROJECT.firebaseapp.com",
  databaseURL: "https://YOUR_PROJECT-default-rtdb.firebaseio.com",
  projectId: "YOUR_PROJECT",
  storageBucket: "YOUR_PROJECT.appspot.com",
  messagingSenderId: "YOUR_SENDER_ID",
  appId: "YOUR_APP_ID"
};
```

---

## Local Development

### Backend
```bash
cd backend
# Add serviceAccountKey.json to src/main/resources/
mvn spring-boot:run
```

### Frontend
```bash
cd frontend
npm install
npm run dev
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/health` | Health check |
| GET | `/api/tasks` | Get all tasks |
| POST | `/api/tasks` | Create task |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |

## Tech Stack

- **Frontend**: React 18, Vite, Firebase Client SDK
- **Backend**: Spring Boot 3.2, Firebase Admin SDK
- **Database**: Firebase Realtime Database
- **Deploy**: Docker, Render
