# CareRoute: Emergency Hospital Matching System

CareRoute is an intelligent multi-criteria emergency hospital matching and referral coordination system connecting paramedics, emergency dispatchers, and hospitals.

---

## 🏗️ Architecture & Services

| Service | Technology | Port | Directory | Description |
| :--- | :--- | :---: | :--- | :--- |
| **Frontend** | React 19, Vite, Lucide Icons, Leaflet | `5173` | `frontend/` | Paramedic triage UI, live map & referral tracker |
| **Backend** | Spring Boot (Java 21), Spring Data JPA | `8080` | `careroute-main/` | Core referral management & orchestration |
| **AI Service** | FastAPI (Python 3.11+), Scikit-Learn ML, MCDA | `8000` | `ai-service/` | Clinical triage & ML hospital ranking model |
| **Database** | PostgreSQL / Neon DB (with H2 standalone fallback) | `5432` | `database/` | Relational storage for hospitals, beds, referrals & audit logs |

---

## 🚀 How to Open and Run in VS Code

### Step 1: Open in VS Code
You can open the project in VS Code in either of two ways:
1. **Double-click:** `open_in_vscode.bat` at the project root.
2. **Or inside VS Code:** Click `File` -> `Open Folder...` -> Select `C:\Users\Janushree\OneDrive\Desktop\emergency-hospital-matching-system`.

> 💡 **Important VS Code Tip**:
> If VS Code only shows *"Java Projects / Maven"* in the sidebar, look at the top left of the left sidebar and click the **File Explorer icon** (or press `Ctrl + Shift + E`). This displays all folders: `frontend`, `backend`, `ai-service`, and `database`.

---

### Step 2: Running the Project

#### 🌟 Option A: 1-Click Startup (Recommended for Teacher Demo)
Double-click `run_all_standalone.bat` in the project root:
* Automatically starts the **Python AI Service** on `http://localhost:8000`
* Automatically starts the **Java Backend** on `http://localhost:8080` with in-memory seeded hospital database
* Automatically starts the **React Frontend** on `http://localhost:5173`
* Open your browser to: **`http://localhost:5173`**

#### 🌟 Option B: Manual VS Code Terminals
Open 3 integrated terminal tabs in VS Code (`Ctrl + ` `):

* **Terminal 1 (AI Service):**
  ```powershell
  cd ai-service
  .\venv\Scripts\activate
  python -m uvicorn main:app --host 0.0.0.0 --port 8000 --reload
  ```
  *Verify:* Open `http://localhost:8000/health` (returns `{"status": "healthy"}`).

* **Terminal 2 (Java Backend):**
  ```powershell
  cd careroute-main
  .\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
  ```
  *Verify:* Open `http://localhost:8080/api/ai/health` (returns `{"status": "CONNECTED"}`).

* **Terminal 3 (Frontend):**
  ```powershell
  cd frontend
  npm run dev
  ```
  *Verify:* Open `http://localhost:5173`.

---

## 🧪 Live Teacher Demo Checklist (Zero-Error Walkthrough)

1. **Hospital Search & AI Ranking:**
   - In the web app (`http://localhost:5173`), select Emergency Condition: **"Chest pain"** and Specialist: **"Cardiology"**.
   - Click **"Find matching hospitals"**.
   - Notice the top recommended hospital displays:
     - Composite match score (e.g. `99% match`)
     - Real-time ambulance travel ETA
     - Explainable AI reasons including **`🤖 Scikit-Learn Model Acceptance Confidence: 97%`**
2. **Request Emergency Referral:**
   - Enter patient details: Name (e.g. *John Doe*), Age (*58*), Gender (*Male*), Phone (*9876543210*).
   - Click **"Request referral"**.
   - The app dispatches the referral and transitions to the **Referral tracking** workspace showing referral ID `CR-1`.
3. **Hospital Acceptance & Audit Trail:**
   - On the referral card, click **"Accept"** or **"Reject"**.
   - Notice the status changes smoothly with real-time audit logs stored in the database.

---

## 🤖 Machine Learning Integration Details
- **Algorithm:** Scikit-Learn `RandomForestClassifier` with feature scaling.
- **Features Evaluated:** Urgency level (1-4), Specialist availability match (0/1), ICU bed occupancy ratio, Doctor standby readiness (0/1), Medical equipment operational status (0/1), Distance in km, and Traffic travel time in minutes.
- **Model Artifact:** Exported via `joblib` to `ai-service/models/acceptance_model.joblib`.
- **Retraining:** Run `cd ai-service; .\venv\Scripts\python.exe train_model.py` to retrain the model at any time (Accuracy: 97.33%, ROC-AUC: 0.9952).
