"""
CareRoute AI Matching Service
FastAPI REST microservice for intelligent emergency hospital matching,
multi-criteria ranking, and explainable recommendation.
"""
from typing import List, Union
from fastapi import FastAPI, HTTPException, Body
from fastapi.middleware.cors import CORSMiddleware

from models import (
    PatientInput,
    HospitalBase,
    HospitalMatch,
    MatchResponse,
    TriageAssessment,
    JavaRankRequest
)
from triage_engine import assess_patient_triage
from matching_engine import rank_hospitals
from hospital_registry import get_default_hospitals

app = FastAPI(
    title="CareRoute AI Emergency Matching Service",
    description=(
        "Intelligent multi-criteria emergency hospital matching engine for CareRoute. "
        "Evaluates clinical requirements, specialist availability, bed capacity, and travel time."
    ),
    version="1.0.0"
)

# Enable CORS for React Frontend and Java Backend
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/", tags=["General"])
def root():
    return {
        "service": "CareRoute AI Emergency Matching Service",
        "status": "operational",
        "version": "1.0.0",
        "interactive_docs": "/docs",
        "endpoints": [
            "POST /api/hospitals/match (Direct Frontend & Java endpoint)",
            "POST /api/v1/rank (Java Backend microservice endpoint)",
            "POST /api/v1/triage (Clinical Triage AI assessment)",
            "GET /api/v1/hospitals (Hospital directory)",
            "GET /health (Health check)"
        ]
    }


@app.get("/health", tags=["General"])
def health_check():
    return {
        "status": "healthy",
        "service": "emergency-hospital-ai",
        "engine": "MCDA Multi-Criteria Optimization"
    }


@app.get("/api/v1/hospitals", response_model=List[HospitalBase], tags=["Hospitals"])
def list_hospitals():
    """Retrieve all emergency hospitals currently registered in the system."""
    return get_default_hospitals()


@app.post("/api/v1/triage", response_model=TriageAssessment, tags=["Triage"])
def triage_patient(patient: PatientInput):
    """
    Evaluates patient condition and produces:
    - ESI urgency level
    - Required and auxiliary clinical specialties
    - ICU and equipment necessity
    - Adaptive multi-criteria decision weights
    """
    return assess_patient_triage(patient)


@app.post(
    "/api/hospitals/match",
    response_model=List[HospitalMatch],
    tags=["Frontend Integration"]
)
def match_hospitals_frontend(patient: PatientInput):
    """
    Primary endpoint called by the React frontend (`App.jsx`).
    Matches patient requirements against hospital treatment capabilities,
    bed capacity, doctor availability, and distance, returning a ranked list.
    """
    # 1. Run Clinical Triage
    triage = assess_patient_triage(patient)

    # 2. Get registered hospitals
    hospitals = get_default_hospitals()

    # 3. Perform Multi-Criteria Decision Ranking
    ranked_list = rank_hospitals(
        patient=patient,
        hospitals=hospitals,
        triage=triage
    )

    return ranked_list


@app.post(
    "/api/v1/rank",
    response_model=MatchResponse,
    tags=["Java Backend Integration"]
)
def rank_hospitals_backend(request: JavaRankRequest):
    """
    Dedicated integration endpoint for the Java Spring Boot backend.
    The Java backend can supply candidate hospitals from its SQL database.
    If no hospitals are supplied, the default registry is used.
    Returns triage assessment, score breakdown, and ranked recommendations.
    """
    patient = request.patient
    hospitals = request.candidate_hospitals or get_default_hospitals()

    if not hospitals:
        raise HTTPException(
            status_code=400,
            detail="No candidate hospitals provided or available in registry."
        )

    triage = assess_patient_triage(patient)
    ranked_list = rank_hospitals(
        patient=patient,
        hospitals=hospitals,
        triage=triage
    )

    return MatchResponse(
        total_evaluated=len(hospitals),
        triage_assessment=triage,
        recommendations=ranked_list
    )


if __name__ == "__main__":
    import uvicorn
    uvicorn.run("main:app", host="0.0.0.0", port=8000, reload=True)
