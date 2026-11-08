# CareRoute AI Emergency Hospital Matching & Ranking Service

> **Role**: AI Developer Component for the Emergency Hospital project.  
> **Core Mission**: Provide intelligent, real-time emergency hospital matching & multi-criteria ranking, comparing patient needs with hospital capabilities, specialist availability, bed capacity, and travel time.

---

## 1. Architectural Role in Your Team

```
┌─────────────────────────────────┐
│     React Frontend (CareRoute)  │
│  (App.jsx, MapView.jsx, Leaflet)│
└────────────────┬────────────────┘
                 │
                 │ HTTP POST /api/hospitals/match
                 ▼
┌────────────────────────────────────────────────────────┐
│             AI Service (FastAPI / Python)              │
│ ┌────────────────────────────────────────────────────┐ │
│ │ 1. ESI Clinical Triage Engine                      │ │
│ │    • Evaluates condition, urgency & age            │ │
│ │    • Dynamically sets MCDA weights                 │ │
│ │ 2. Multi-Criteria Ranking Algorithm                │ │
│ │    • Proximity score (Haversine + ETA)             │ │
│ │    • Capability score (Specialist + Diagnostics)   │ │
│ │    • Resource score (ICU beds + Hospital status)   │ │
│ │ 3. Explainable AI (XAI) Justification Generator    │ │
│ └────────────────────────────────────────────────────┘ │
└────────────────▲──────────────────────▲────────────────┘
                 │                      │
                 │ POST /api/v1/rank    │
┌────────────────┴────────────────┐     │
│   Java Spring Boot Backend      │     │
│   (Database Coordinator)        │     │
└────────────────┬────────────────┘     │
                 │                      │
                 ▼                      ▼
┌─────────────────────────────────┐
│ Database (PostgreSQL / MySQL)   │
└─────────────────────────────────┘
```

---

## 2. Mathematical Matching & Ranking Engine (MCDA)

### A. Dynamic Triage Acuity & Adaptive Weights
Based on the Emergency Severity Index (ESI):

| Urgency Level | Clinical Criteria | Travel Weight ($w_{travel}$) | Capability Weight ($w_{cap}$) | Resource Weight ($w_{res}$) |
|---|---|---|---|---|
| **Critical (ESI 1-2)** | Cardiac arrest, Stroke, Severe bleeding | **0.45** (Golden Hour) | **0.35** | **0.20** |
| **High (ESI 3)** | Road traffic accident, Acute pain | **0.30** | **0.45** | **0.25** |
| **Moderate (ESI 4-5)** | Stable fractures, Non-critical injury | **0.20** | **0.50** | **0.30** |

$$\sum w = 1.0$$

### B. Multi-Criteria Scoring Formulation

$$\text{Final Score} = \min\left(99, \left(w_{travel} \times S_{travel}\right) + \left(w_{cap} \times S_{cap}\right) + \left(w_{res} \times S_{res}\right)\right)$$

1. **Travel / Proximity Score ($S_{travel}$)**:
   - Uses the **Haversine Great-Circle formula**:
     $$d = 2 R \cdot \arcsin\left(\sqrt{\sin^2\left(\frac{\Delta\phi}{2}\right) + \cos(\phi_1)\cos(\phi_2)\sin^2\left(\frac{\Delta\lambda}{2}\right)}\right)$$
   - Decay function:
     $$S_{travel} = 100 \times \exp\left(-\frac{d}{10.0}\right)$$
   - Ambulance ETA estimated with urban emergency vehicle speed (~32 km/h) plus dispatch reaction time.

2. **Capability Score ($S_{cap}$)**:
   - Specialist on-duty: $+45$ pts
   - Emergency/Critical care department: $+20$ pts
   - Doctor listed & active: $+20$ pts
   - Equipment operational: $+15$ pts
   - Missing required specialist / equipment: $-25$ to $-30$ pts penalty

3. **Resource Score ($S_{res}$)**:
   - ICU beds availability: $\ge 4 \rightarrow 60$, $2-3 \rightarrow 45$, $1 \rightarrow 25$, $0 \rightarrow -40$ pts
   - Operational status: `Available` $\rightarrow 40$ pts, `Limited` $\rightarrow 15$ pts

4. **Hard Clinical Constraints**:
   - If patient needs an ICU bed and hospital has 0 beds: **Score is strictly capped at $\le 38\%$** with a critical warning tag.
   - If equipment is required and missing: **Score is strictly capped at $\le 42\%$**.

---

## 3. API Endpoints

### 1. `POST /api/hospitals/match`
Directly matches what your frontend teammate's `App.jsx` calls:
```json
{
  "patientName": "Ramesh Kumar",
  "age": 62,
  "gender": "Male",
  "phone": "9876543210",
  "condition": "Chest pain",
  "urgency": "Critical",
  "specialist": "Cardiology",
  "icu": "Yes",
  "equipment": "Required",
  "location": "12.9716, 77.5946",
  "patientLocation": { "lat": 12.9716, "lng": 77.5946 }
}
```

**Response Format**:
```json
[
  {
    "id": 1,
    "name": "CityCare Multispeciality Hospital",
    "address": "Residency Road, Bengaluru",
    "lat": 12.9719,
    "lng": 77.6011,
    "phone": "08023456789",
    "beds": 4,
    "specialties": ["Cardiology", "Emergency Medicine", "Critical Care", "Neurology"],
    "doctorAvailable": true,
    "equipment": true,
    "status": "Available",
    "score": 99,
    "distance": 0.71,
    "eta_minutes": 4,
    "match_reasons": [
      "✓ Close proximity: 0.7 km away (~4 min ETA)",
      "✓ Dedicated specialist in Cardiology present",
      "✓ Emergency & critical care department active",
      "✓ High ICU availability (4 beds open)",
      "✓ Hospital status: Full operating readiness"
    ],
    "warnings": []
  }
]
```

### 2. `POST /api/v1/rank` (For Java Backend)
Your Java backend teammate can send the patient details and a list of candidate hospitals fetched from MySQL/PostgreSQL:
```json
{
  "patient": { ... },
  "candidate_hospitals": [ ... ]
}
```

---

## 4. Java Backend Integration Example (Spring Boot)

Provide this code snippet to your Java backend teammate:

```java
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

@Service
public class HospitalMatchingClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String AI_SERVICE_URL = "http://localhost:8000/api/v1/rank";

    public MatchResponse rankHospitalsForPatient(PatientDTO patient, List<HospitalDTO> candidateHospitals) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        RankRequest requestPayload = new RankRequest(patient, candidateHospitals);
        HttpEntity<RankRequest> entity = new HttpEntity<>(requestPayload, headers);

        ResponseEntity<MatchResponse> response = restTemplate.postForEntity(
            AI_SERVICE_URL,
            entity,
            MatchResponse.class
        );

        return response.getBody();
    }
}
```

---

## 5. How to Run the AI Service

1. Open a terminal in this directory:
   ```powershell
   cd C:\Users\Janushree\.gemini\antigravity\scratch\emergency-hospital\ai-service
   ```
2. Start the FastAPI microservice:
   ```powershell
   python main.py
   ```
3. Open your browser:
   - **Interactive API Documentation (Swagger UI)**: [http://localhost:8000/docs](http://localhost:8000/docs)
   - **Health check**: [http://localhost:8000/health](http://localhost:8000/health)

4. Run unit tests anytime:
   ```powershell
   python test_ai_service.py
   ```
